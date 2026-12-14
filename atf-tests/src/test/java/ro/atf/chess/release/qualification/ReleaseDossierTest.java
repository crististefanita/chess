package ro.atf.chess.release.qualification;

import ro.atf.chess.release.ReleaseEvidence;
import ro.atf.chess.release.PromotionDocument;
import ro.atf.chess.release.rag.RagRouteCatalog;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class ReleaseDossierTest {
    @TempDir Path temp;

    @Test void retainedEditionsReplayFromTheCheckout(Checks check) throws IOException {
        var editions = ReleaseDossier.verify(Path.of("artifacts/releases"));
        check.same("The catalog replays its current and comparison editions", 2, editions.size());
        for (var edition : editions) {
            check.same(edition.version() + " replays original archives and a nonempty Extent suite",
                    true, edition.files() > edition.archives() && edition.archives() >= 2 && edition.componentCases() > 0);
        }
    }

    @Test void gameReviewSummaryMustReconcileAllOriginalPhases(Checks check) throws IOException {
        var catalog = PromotionDocument.read(Path.of("artifacts/releases/index.json"));
        String version = PromotionDocument.text(catalog, "currentVersion");
        Path reports = Path.of("artifacts/releases", version, "reports");
        var qualified = PromotionDocument.read(reports.resolve("qualification.json"));
        var candidate = new ReleaseEvidence.Candidate(version, PromotionDocument.text(qualified, "sourceCommit"),
                ((Number) qualified.get("apkBytes")).longValue(), PromotionDocument.text(qualified, "apkSha256"));
        String run = PromotionDocument.text(qualified, "qualificationRunId");
        var android = PromotionDocument.map(qualified.get("android"), "Android reports");
        var gameReview = PromotionDocument.map(android.get("game-review"), "Game Review");
        Path archive = reports.resolve("native-receipts.zip");
        Path extent = reports.resolve(PromotionDocument.text(gameReview, "report"));
        Path summary = reports.resolve(PromotionDocument.text(gameReview, "execution"));
        Object assertions = gameReview.get("nativeAssertions");
        var original = PromotionDocument.read(summary);
        var phases = PromotionDocument.map(original.get("phases"), "Game Review phases");
        var json = new ObjectMapper();
        Path changed = temp.resolve("execution.json");

        json.writeValue(changed.toFile(), phases.get("game-review"));
        check.rejects("The first phase cannot stand in for all of Game Review", IOException.class,
                () -> ReleaseDossier.verifyGameReview(candidate, run, archive, extent, changed, assertions));

        var replacedSummary = new LinkedHashMap<>(original);
        replacedSummary.remove("phases");
        json.writeValue(changed.toFile(), replacedSummary);
        check.rejects("A summary with the correct total still needs the individual phases", IOException.class,
                () -> ReleaseDossier.verifyGameReview(candidate, run, archive, extent, changed, assertions));

        var replacedPhase = new LinkedHashMap<>(PromotionDocument.map(phases.get("game-review-why-restore"), "restore phase"));
        var firstPhase = PromotionDocument.map(phases.get("game-review"), "first phase");
        replacedPhase.put("receiptSha256", firstPhase.get("receiptSha256"));
        var replacedPhases = new LinkedHashMap<>(phases);
        replacedPhases.put("game-review-why-restore", replacedPhase);
        replacedSummary.put("phases", replacedPhases);
        json.writeValue(changed.toFile(), replacedSummary);
        check.rejects("An unchanged summary total cannot hide a substituted restart receipt", IOException.class,
                () -> ReleaseDossier.verifyGameReview(candidate, run, archive, extent, changed, assertions));
    }

    @Test void everyArtifactHasOneDirectIndexLink(Checks check) throws IOException {
        Files.writeString(temp.resolve("components.html"), "<html>Original</html>");
        index("[Extent](components.html)");
        check.same("The direct link matches the on-disk artifact", Set.of("components.html"), ReleaseDossier.verifyIndex(temp));

        index("[Extent](components.html) and [copy](components.html)");
        check.rejects("A repeated link cannot masquerade as another result", IOException.class, () -> ReleaseDossier.verifyIndex(temp));
        index("[Extent](Components.html)");
        check.rejects("A case mismatch fails before GitHub publication", IOException.class, () -> ReleaseDossier.verifyIndex(temp));
        index("[Missing anchor](#wrong)");
        check.rejects("An invalid internal anchor fails", IOException.class, () -> ReleaseDossier.verifyIndex(temp));
        index("Only text");
        check.rejects("An unindexed report fails", IOException.class, () -> ReleaseDossier.verifyIndex(temp));
    }

    @Test void groupAndReportIdentityRejectCopiesAndSubstitution(Checks check) throws IOException {
        Path edition = Files.createDirectory(temp.resolve("reports"));
        Path extent = Files.writeString(edition.resolve("components.html"), "<html>Original</html>");
        String identity = ReleaseEvidence.digest(extent);
        Path index = Files.writeString(edition.resolve("README.md"), "# Reports\n\n[Extent](components.html)\n");
        check.same("The qualified digest identifies the original Extent", extent,
                ReleaseDossier.verifyExtent(edition, ReleaseDossier.verifyIndex(edition), "components.html", identity));
        Files.writeString(index, "# Reports\n\n[Extent](components.html) · [Alias](../reports/components.html)\n");
        check.rejects("A parent path cannot bypass the unique link rule", IOException.class, () -> ReleaseDossier.verifyIndex(edition));
        Files.writeString(index, "# Reports\n\n[Extent](components.html)\n");
        Files.copy(extent, edition.resolve("copy.html"));
        check.rejects("Identical HTML cannot be published twice", IOException.class, () -> ReleaseDossier.verifyIndex(edition));
        Files.delete(edition.resolve("copy.html"));
        Files.writeString(extent, "<html>Replaced</html>");
        check.rejects("A replaced Extent fails even with a valid index", IOException.class,
                () -> ReleaseDossier.verifyExtent(edition, ReleaseDossier.verifyIndex(edition), "components.html", identity));
        Files.createDirectory(edition.resolve("misc"));
        check.rejects("An undocumented owner folder fails", IOException.class, () -> ReleaseDossier.verifyIndex(edition));
    }

    @Test void receiptInventoryChecksCoverageBytesAndZipPaths(Checks check) throws IOException {
        var archive = temp.resolve("native-receipts.zip");
        writeZip(archive, "android/summary.json");
        var files = Set.of("native-receipts.zip");
        writeInventory(archive);
        check.same("A declared ZIP with original bytes can be replayed", files, ReleaseDossier.verifyArchives(temp, files));
        check.rejects("An undeclared archive fails", IOException.class,
                () -> ReleaseDossier.verifyArchives(temp, Set.of("native-receipts.zip", "rogue.zip")));
        writeZip(archive, "android/another.json");
        check.rejects("A replacement ZIP cannot reuse the original inventory", IOException.class,
                () -> ReleaseDossier.verifyArchives(temp, files));
        writeZip(archive, "../outside.json");
        writeInventory(archive);
        check.rejects("Even a correctly fingerprinted ZIP must contain safe paths", IOException.class,
                () -> ReleaseDossier.verifyArchives(temp, files));
    }

    @Test void theReportRouteSelectsTheOfflineContract(Checks check) {
        var topic = RagRouteCatalog.Topic.RELEASE_DOSSIER;
        var routes = RagRouteCatalog.ROUTES.stream().filter(route -> route.topic() == topic).toList();
        check.same("HTML and report indexes select the dossier checks", true,
                routes.stream().anyMatch(route -> route.matches("artifacts/releases/0.18.2/reports/web/compact.html"))
                        && routes.stream().anyMatch(route -> route.matches("artifacts/releases/0.18.1/reports/README.md")));
        check.same("The route identifies an auditable JVM test and a replay command", List.of("ReleaseDossierTest", "ReleaseGate report-dossier"),
                topic.checks());
        check.same("A version note alone does not require the report audit", false,
                routes.stream().anyMatch(route -> route.matches("artifacts/releases/0.18.2/README.md")));
    }

    private void index(String body) throws IOException {
        Files.writeString(temp.resolve("README.md"), "# Reports\n\n" + body + "\n");
    }

    private void writeInventory(Path archive) throws IOException {
        Files.writeString(temp.resolve("receipt-archives.json"),
                """
                {"files":{"native-receipts.zip":{"bytes":%d,"sha256":"%s"}}}
                """.formatted(Files.size(archive), ReleaseEvidence.digest(archive)));
    }

    private static void writeZip(Path path, String name) throws IOException {
        try (var zip = new ZipOutputStream(Files.newOutputStream(path))) {
            zip.putNextEntry(new ZipEntry(name));
            zip.write("{}".getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
    }
}
