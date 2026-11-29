package ro.atf.chess.release;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Admission policy over a reviewed Git diff. Advisory RAG is deliberately not a dependency. */
public final class PromotionQualification {
    private PromotionQualification() { }
    public record Result(String source, String base, String runId, int components, int nativeAssertions,
                         List<String> changedPaths, List<String> requiredUi) { }

    public static List<String> requiredUi(List<String> paths) {
        var scopes = new LinkedHashSet<String>();
        for (String path : paths) {
            if ((path.startsWith("android/app/src/main/java/ro/atf/chess/android/")
                    && !path.endsWith("/AndroidStockfish.java") && !path.endsWith("/ChessProgressStore.java")
                    ) || path.startsWith("android/app/src/main/res/")) {
                scopes.add("analysis-compact"); scopes.add("replay-compact");
            }
            if (path.startsWith("web/src/main/web/") || path.startsWith("web/src/main/java/")
                    || path.startsWith("web/tools/")) scopes.add("web-compact");
            if ((path.startsWith("chess-core/src/main/java/ro/atf/chess/")
                    && List.of("Layout.java", "Viewport.java", "UiChrome.java", "HintPreview.java", "HintArrow.java",
                            "HintReplayPresentation.java", "ChessPieceArtwork.java", "MatchControls.java", "OpeningTheory.java", "OpeningLesson.java")
                    .stream().anyMatch(path::endsWith)) || path.equals("chess-core/src/main/resources/openings.yaml")) {
                scopes.add("analysis-compact"); scopes.add("replay-compact"); scopes.add("web-compact");
            }
        }
        return scopes.stream().sorted().toList();
    }

    public static Result verify(ReleaseEvidence.Candidate candidate, Path apk, Path request) throws IOException {
        var data = PromotionDocument.read(request);
        PromotionDocument.keys(data, Set.of("schema", "checkout", "reviewBase", "governance", "preflightRunId",
                "components", "componentExtent", "nativeRun", "nativeExtent", "ui"), "promotion request");
        PromotionDocument.require(Integer.valueOf(1).equals(data.get("schema")), "Unsupported promotion schema");
        Path parent = request.toAbsolutePath().normalize().getParent();
        Path checkout = PromotionDocument.path(parent,data,"checkout");
        String base = PromotionDocument.text(data,"reviewBase");
        var before = reviewed(checkout, base, candidate.commit());
        ReleaseGate.preflight(PromotionDocument.path(parent,data,"governance"), checkout, base,
                PromotionDocument.text(data,"preflightRunId"));
        List<String> changed = paths(checkout, base, candidate.commit());
        List<String> required = requiredUi(changed);
        var ui = PromotionDocument.map(data.get("ui"), "UI evidence");
        PromotionDocument.require(Set.of("analysis-compact", "replay-compact", "web-compact").containsAll(ui.keySet()),
                "Unknown UI evidence scope");
        PromotionDocument.require(ui.keySet().containsAll(required), "Missing mandatory UI evidence from reviewed diff: "
                + required.stream().filter(scope -> !ui.containsKey(scope)).toList());
        ReleaseEvidence.apk(candidate, apk);
        var nativeResult = NativeQualification.verify(candidate, PromotionDocument.path(parent,data,"nativeRun"),
                PromotionDocument.path(parent,data,"nativeExtent"));
        int components = ComponentQualification.verify(candidate, nativeResult.runId(),
                PromotionDocument.path(parent,data,"components"), PromotionDocument.path(parent,data,"componentExtent"));
        for (String scope : ui.keySet().stream().sorted().toList()) {
            var input = PromotionDocument.map(ui.get(scope), scope);
            PromotionDocument.keys(input, scope.equals("web-compact") ? Set.of("root","extent","bundle") : Set.of("root","extent"), scope);
            UiPromotionEvidence.verify(scope, candidate, nativeResult.runId(), PromotionDocument.path(parent,input,"root"),
                    PromotionDocument.path(parent,input,"extent"), scope.equals("web-compact") ? PromotionDocument.path(parent,input,"bundle") : null);
        }
        var after = reviewed(checkout, base, candidate.commit());
        PromotionDocument.require(before.equals(after) && changed.equals(paths(checkout,base,candidate.commit())),
                "Reviewed source changed during promotion");
        ReleaseEvidence.apk(candidate, apk);
        return new Result(candidate.commit(), base, nativeResult.runId(), components, nativeResult.assertions(), changed, required);
    }
    private static GitTestChanges.Snapshot reviewed(Path root,String base,String commit) throws IOException {
        var snapshot=GitTestChanges.read(root,base);
        PromotionDocument.require(snapshot.clean() && snapshot.head().equals(commit) && !base.equals(commit),
                "Promotion needs the clean qualified source and a distinct reviewed ancestor");
        return snapshot;
    }
    private static List<String> paths(Path root,String base,String commit) throws IOException {
        // No renames: both the deletion and addition participate in scope selection.
        return GitTestChanges.fields(GitTestChanges.command(root,"diff","--no-ext-diff","--no-textconv","--no-relative",
                "--no-renames","--name-only","-z",base,commit,"--")).stream().distinct().sorted().toList();
    }
}
