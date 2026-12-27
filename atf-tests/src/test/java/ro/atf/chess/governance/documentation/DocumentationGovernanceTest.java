package ro.atf.chess.governance.documentation;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.release.archives.ArchivedReleaseEvidence;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.web.evidence.ChessPublicationRoutes;
import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.DocumentationProseRules;
import atf.governance.evidence.CanonicalFiles;
import atf.testkit.AtfComponentTest;
import atf.governance.maven.MavenProject;
import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.links.DocumentationLinkTargets;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.links.MarkdownAnchorIndex;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import ro.atf.chess.governance.documentation.diagram.MarkdownVisualContract;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathNodes;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.release.ReleaseEvidence;
import static atf.governance.documentation.DocumentationGovernanceSupport.violation;

@AtfComponentTest
@Tag("governance")
@Tag("rag-shared-documentation")
@ExtendWith(ExtentAudit.class)
class DocumentationGovernanceTest {
    private static final int MAX_DOCUMENTATION_ENTRIES = 8;
    private static final List<String> WEB_GUIDES = List.of("web/README.md", "web/parity.md");
    private static final Pattern CODE_SPAN = Pattern.compile("`([^`]+)`");
    private static final Pattern GRADLE_INCLUDE = Pattern.compile("(?m)^\\h*include\\h*\\(?([^\\r\\n]*)");
    private static final Pattern GRADLE_SOURCE = Pattern.compile("(?m)^\\h*sourceSets\\.main\\.(java|resources)\\.srcDir\\h*(['\"])([^'\"]+)\\2\\h*$");
    private static final Pattern GRADLE_LITERAL = Pattern.compile("(['\"])([^'\"]+)\\1");

    @TempDir Path folder;

    @Test void currentDocumentationResolvesEveryLocalTargetAndHeading(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        Path readme = root.resolve("README.md");
        var documents = new ArrayList<>(List.of(readme, root.resolve("atf-tests/README.md"), root.resolve("artifacts/releases/README.md"), root.resolve("release-tools/README.md"),
                root.resolve("release-tools/.atf-signing/README.md")));
        WEB_GUIDES.stream().map(root::resolve).forEach(documents::add);
        try (var libraries = Files.newDirectoryStream(root.resolve("lib"), "README*.md")) {
            for (Path library : libraries) if (Files.isRegularFile(library)) documents.add(library);
        }
        String tag = ReleaseEvidence.gameLinks(Files.readString(readme)).getFirst();
        String current = tag.substring(tag.lastIndexOf('/') + 2);
        String previous = jsonValue(Files.readString(root.resolve("artifacts/releases/index.json")), "previousVersion");
        for (String version : List.of(current, previous)) {
            if (!version.matches("[0-9]+\\.[0-9]+\\.[0-9]+")) continue;
            Path release = root.resolve("artifacts/releases").resolve(version);
            documents.add(release.resolve("README.md"));
            documents.add(release.resolve("reports/README.md"));
        }
        try (var paths = Files.walk(root.resolve("docs"))) {
            paths.filter(path -> path.toString().endsWith(".md")).sorted().forEach(documents::add);
        }
        var failures = new ArrayList<String>();
        for (Path document : documents) {
            if (!Files.isRegularFile(document)) {
                failures.add(root.relativize(document) + " is missing");
                continue;
            }
            for (String broken : brokenLinks(root, document)) failures.add(root.relativize(document) + " → " + broken);
        }
        check.same("Local links resolve in the guides, both retained editions and feedback", List.of(), failures);
    }

    @Test void authoredGuidesKeepPortableMarkdownAndExplainedDiagrams(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        var outputs = Set.of(".git", ".idea", ".gradle", "artifacts", "build", "node_modules", "target");
        var failures = new ArrayList<String>();
        for (var entry : CanonicalFiles.inventory(root, outputs)) {
            String name = entry.relative();
            if (entry.directory() || !name.endsWith(".md") || name.matches("release/[0-9][^/]*/.*")) continue;
            if (entry.escaped()) {
                failures.add(name + ": Markdown source must be inside the checkout");
                continue;
            }
            for (String violation : MarkdownVisualContract.inspect(root, entry.path(), Files.readAllLines(entry.path()))) {
                failures.add(name + ":" + violation);
            }
        }
        check.same("Authored guides keep short diagram labels, closed legends and real source references", List.of(), failures);
    }


    @Test void testingAndGovernanceGuidesKeepBriefVisibleProse(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        for (String guide : List.of("docs/testing/README.md", "docs/testing/ATF_TestingStrategy.md", "docs/governance/README.md")) {
            var path = root.resolve(guide);
            check.same(guide + " follows the shared rapid-scan prose rules", List.of(),
                    visibleProseFindings(root, path, Files.readAllLines(path)));
        }
    }

    @Test void sharedProseRulesLocateDenseParagraphsAndIgnoreCollapsedExamples(Checks check) {
        var path = folder.resolve("docs/testing/README.md");
        var paragraph = List.of("# Strategy", "", "Choose a level. Run a check. Read Extent. Keep the receipt.", "",
                "<details>", "<summary>Secondary rationale</summary>", "", "One. Two. Three. Four.", "", "</details>",
                "", "```text", "One. Two. Three. Four.", "```");
        check.same("Only the visible four-sentence paragraph is reported", List.of("DOC-PROSE-DENSE:3"),
                visibleProseFindings(folder, path, paragraph).stream().map(issue -> issue.code() + ":" + issue.line()).toList());

        var consecutive = List.of("# Strategy", "", "Choose a level. Use a fixture.", "",
                "Run the check. Open the report.", "", "Read the assertion. Keep the receipt.");
        check.same("Three consecutive dense paragraphs identify the last paragraph", List.of("DOC-PROSE-RUN:7"),
                visibleProseFindings(folder, path, consecutive).stream().map(issue -> issue.code() + ":" + issue.line()).toList());
    }

    private static List<Violation> visibleProseFindings(Path root, Path document, List<String> lines) {
        var findings = new ArrayList<Violation>();
        DocumentationProseRules.validate(document, root, lines, findings);
        return findings;
    }

    @Test void documentationStaysInSmallIndexedGroups(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        check.same("Every documentation group is indexed and has at most eight immediate entries",
                List.of(), documentationGroupFindings(root));
    }

    @Test void aNinthEntryAndAnUnindexedSubgroupRequireAResponsibilitySplit(Checks check) throws IOException {
        var docs = Files.createDirectory(folder.resolve("docs"));
        Files.writeString(docs.resolve("README.md"), "# Testing");
        for (int i = 1; i <= 7; i++) Files.writeString(docs.resolve("guide-" + i + ".md"), "# Guide");
        Files.writeString(docs.resolve("picture.svg"), "<svg/>");
        check.same("The index and seven guides fit, and the image is not a navigation entry",
                List.of(), documentationGroupFindings(folder));

        var engine = Files.createDirectory(docs.resolve("engine"));
        Files.writeString(engine.resolve("status.md"), "# Engine status");
        check.same("A child group counts as the ninth entry and needs its own README",
                List.of("DOC-DIRECTORY-SIZE", "DOC-DIRECTORY-INDEX"),
                documentationGroupFindings(folder).stream().map(Violation::code).toList());

        Files.move(docs.resolve("guide-7.md"), engine.resolve("guide-7.md"));
        Files.writeString(engine.resolve("README.md"), "# Engine evidence");
        check.same("An indexed responsibility split repairs the two groups",
                List.of(), documentationGroupFindings(folder));
    }

    private static List<Violation> documentationGroupFindings(Path root) throws IOException {
        var docs = root.resolve("docs");
        var groups = new TreeMap<Path, Set<String>>();
        groups.put(docs, new TreeSet<>());
        try (var files = Files.walk(docs)) {
            for (var file : files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".md")).toList()) {
                for (var entry = file; !entry.equals(docs); entry = entry.getParent()) {
                    groups.computeIfAbsent(entry.getParent(), unused -> new TreeSet<>()).add(entry.getFileName().toString());
                }
            }
        }
        var findings = new ArrayList<Violation>();
        for (var group : groups.entrySet()) {
            var index = group.getKey().resolve("README.md");
            var entries = group.getValue();
            if (!Files.isRegularFile(index) || !entries.contains("README.md")) {
                findings.add(violation("DOC-DIRECTORY-INDEX", root, index, 1, "Missing group index",
                        "Each documentation group has a README.md", "Add an index with links to the group and its parent"));
            }
            if (entries.size() > MAX_DOCUMENTATION_ENTRIES) {
                findings.add(violation("DOC-DIRECTORY-SIZE", root, index, 1, entries.size() + " entries: " + entries,
                        "At most eight immediate Markdown files and child groups, including the index",
                        "Split by responsibility and update relative links"));
            }
        }
        return List.copyOf(findings);
    }

    @Test void rejectsUnlabelledDiagramAndUntypedExample(Checks check) {
        check.same("A diagram without a relationship label or adjacent legend fails and an untyped block fails",
                List.of("2 diagram edge needs a label", "5 diagram needs an adjacent collapsed legend", "7 fence needs a language"),
                MarkdownVisualContract.inspect(List.of("# Guide", "```mermaid", "flowchart LR", "    A --> B", "```", "",
                        "```", "ignored --> example", "```")));
    }

    @Test void archivedReceiptsKeepTheSameReleaseAcrossTheRepositoryRename(Checks check) {
        String tag = "tag/v0.15.2";
        String apk = "download/v0.15.2/ChessLab-0.15.2.apk";
        String current = ChessPublicationRoutes.RELEASES;
        String previous = "https://github.com/crististefanita/atf_j7/releases/";
        check.same("A current receipt keeps the exact release URL", true,
                ChessPublicationRoutes.archivedReleaseUrlMatches(current + tag, current + tag));
        check.same("A preserved receipt under the old repository still identifies the same release", true,
                ChessPublicationRoutes.archivedReleaseUrlMatches(previous + tag, current + tag));
        check.same("A preserved receipt under the old repository still identifies the same APK", true,
                ChessPublicationRoutes.archivedReleaseUrlMatches(previous + apk, current + apk));
        check.same("The previous name does not permit another tag", false,
                ChessPublicationRoutes.archivedReleaseUrlMatches(previous + "tag/v0.15.1", current + tag));
        check.same("The previous name does not permit another APK", false,
                ChessPublicationRoutes.archivedReleaseUrlMatches(previous + apk.replace("ChessLab-", "Other-"), current + apk));
        check.same("The same tag in another owner repository is rejected", false,
                ChessPublicationRoutes.archivedReleaseUrlMatches(previous.replace("crististefanita", "other") + tag, current + tag));
    }

    @Test void mainReadmeLinksOnlyToAReleaseWithCompletePublicationEvidence(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        List<String> links = ReleaseEvidence.gameLinks(Files.readString(root.resolve("README.md")));
        String releaseUrl = links.getFirst();
        String assetUrl = links.getLast();
        String tag = releaseUrl.substring(releaseUrl.lastIndexOf("/tag/") + 5);
        Path reports = root.resolve("artifacts/releases").resolve(tag.substring(1)).resolve("reports");
        Path githubRelease = reports.resolve("github-release.json");
        Path publicDownload = reports.resolve("public-download.json");
        Path authenticatedDownload = reports.resolve("distribution-verification.json");
        Path qualification = reports.resolve("qualification.json");
        Path buildArtifact = reports.resolve("build-artifact.json");
        Path installationException = reports.resolve("publication-exception.json");
        Path supplementalSanity = reports.resolve("android-signed-sanity.json");
        Path supplementalExecution = reports.resolve("android-signed-sanity-execution.json");
        Path signingTransition = reports.resolve("signing-transition.json");
        Path supplementalExtent = reports.resolve("android-signed-sanity.html");
        boolean evidenceExists = List.of(githubRelease, publicDownload, authenticatedDownload)
                .stream().allMatch(Files::isRegularFile);
        boolean complete = false;
        if (evidenceExists) {
            String release = Files.readString(githubRelease);
            String direct = Files.readString(publicDownload);
            String authenticated = Files.readString(authenticatedDownload);
            String sourceCommit = "";
            String apkSha = "";
            String apkBytes = "";
            boolean qualifiedOrException = false;
            if (Files.isRegularFile(qualification)) {
                var candidate = ArchivedReleaseEvidence.verify(reports, tag.substring(1));
                sourceCommit = candidate.commit();
                apkSha = candidate.apkSha256();
                apkBytes = Long.toString(candidate.apkBytes());
                qualifiedOrException = true;
            } else if (List.of(buildArtifact, installationException, supplementalSanity, supplementalExecution,
                    signingTransition, supplementalExtent).stream().allMatch(Files::isRegularFile)) {
                String build = Files.readString(buildArtifact);
                sourceCommit = jsonValue(build, "sourceCommit");
                apkSha = jsonValue(build, "apkSha256");
                apkBytes = jsonValue(build, "apkBytes");
                String sanity = Files.readString(supplementalSanity);
                String execution = Files.readString(supplementalExecution);
                String signing = Files.readString(signingTransition);
                String exception = Files.readString(installationException);
                try {
                    var candidate = new ReleaseEvidence.Candidate(jsonValue(build, "version"), sourceCommit,
                            Long.parseLong(apkBytes), apkSha);
                    var receipt = new ReleaseEvidence.InstallationException(jsonValue(exception, "status"),
                            jsonValue(exception, "scope"), jsonValue(exception, "authorization"),
                            jsonValue(exception, "reason"), jsonValue(exception, "candidateCommit"),
                            jsonValue(exception, "candidateApkSha256"), jsonValue(exception, "supplementalApkSha256"),
                            Integer.parseInt(jsonValue(exception, "supplementalAssertions")),
                            jsonValue(exception, "distributionInstalled").equals("true"),
                            jsonValue(exception, "signingStatus"), jsonValue(exception, "supplementalExtentSha256"),
                            supplementalExtent);
                    ReleaseEvidence.installationException(candidate, receipt);
                    String extentSha = ReleaseEvidence.digest(supplementalExtent);
                    qualifiedOrException = candidate.version().equals(tag.substring(1))
                            && jsonValue(build, "signatureV2Verified").equals("true")
                            && jsonValue(build, "zipalignVerified").equals("true")
                            && jsonValue(build, "status").equals("PASS")
                            && jsonValue(sanity, "sourceCommit").equals(sourceCommit)
                            && jsonValue(sanity, "status").equals("PASS_SUPPLEMENTAL_ONLY")
                            && jsonValue(sanity, "distributionPackageInstalled").equals("false")
                            && jsonValue(exception, "supplementalApkSha256").equals(jsonValue(sanity, "apkSha256"))
                            && jsonValue(exception, "supplementalAssertions").equals(jsonValue(sanity, "assertions"))
                            && jsonValue(sanity, "extentSha256").equals(extentSha)
                            && jsonValue(execution, "sourceCommit").equals(sourceCommit)
                            && jsonValue(execution, "status").equals("PASS")
                            && jsonValue(execution, "apkSha256").equals(jsonValue(sanity, "apkSha256"))
                            && jsonValue(execution, "assertions").equals(jsonValue(sanity, "assertions"))
                            && jsonValue(execution, "extentSha256").equals(extentSha)
                            && jsonValue(signing, "result").equals("CLEAN_INSTALL_REQUIRED")
                            && jsonValue(signing, "apkSha256").equals(apkSha)
                            && jsonValue(signing, "candidateCertificateSha256").equals(jsonValue(build, "certificateSha256"))
                            && jsonValue(exception, "status").equals("PUBLISHED_WITH_INSTALL_EXCEPTION");
                } catch (IllegalArgumentException | IOException invalidReceipt) {
                    qualifiedOrException = false;
                }
            }
            String releaseCommit = jsonValue(release, "targetCommit");
            if (releaseCommit.isBlank()) releaseCommit = jsonValue(release, "candidateCommit");
            complete = qualifiedOrException
                    && jsonValue(release, "tag").equals(tag)
                    && ChessPublicationRoutes.archivedReleaseUrlMatches(jsonValue(release, "releaseUrl"), releaseUrl)
                    && ChessPublicationRoutes.archivedReleaseUrlMatches(jsonValue(release, "assetUrl"), assetUrl)
                    && releaseCommit.equals(sourceCommit)
                    && jsonValue(direct, "status").equals("PASS")
                    && ChessPublicationRoutes.archivedReleaseUrlMatches(jsonValue(direct, "assetUrl"), assetUrl)
                    && jsonValue(direct, "httpStatus").equals("200")
                    && jsonValue(direct, "zipCrc").equals("PASS")
                    && jsonValue(direct, "sha256").equals(apkSha)
                    && jsonValue(direct, "bytes").equals(apkBytes)
                    && jsonValue(authenticated, "status").equals("PASS")
                    && jsonValue(authenticated, "tag").equals(tag)
                    && jsonValue(authenticated, "targetCommit").equals(sourceCommit)
                    && ChessPublicationRoutes.archivedReleaseUrlMatches(jsonValue(authenticated, "releaseUrl"), releaseUrl)
                    && ChessPublicationRoutes.archivedReleaseUrlMatches(jsonValue(authenticated, "assetUrl"), assetUrl)
                    && jsonValue(authenticated, "channel").toLowerCase(Locale.ROOT).contains("authenticated")
                    && jsonValue(authenticated, "httpStatus").equals("200")
                    && jsonValue(authenticated, "zipCrc").equals("PASS")
                    && jsonValue(authenticated, "sha256").equals(apkSha)
                    && jsonValue(authenticated, "bytes").equals(apkBytes);
        }
        check.same("The main README links only to a release with strict qualification or a scoped, evidenced install exception and complete downloads",
                true, complete);
    }

    @Test void strictReleaseRejectsChangedReportsAndForeignAndroidReceipts(Checks check) throws IOException {
        Path reports = Files.createDirectory(folder.resolve("reports"));
        Path components = reports.resolve("components.html");
        Path android = reports.resolve("android-game-review.html");
        Path execution = reports.resolve("game-review-execution.json");
        Files.writeString(components, "<html><body>Component evidence</body></html>");
        String nativeReport = "<html><body>Android evidence</body></html>";
        Files.writeString(android, nativeReport);
        String commit = "a".repeat(40);
        String apk = "b".repeat(64);
        var json = new ObjectMapper();
        var qualified = json.createObjectNode().put("version", "0.13.3").put("qualificationGate", "PASS")
                .put("sourceCommit", commit).put("apkSha256", apk).put("apkBytes", 1042)
                .put("componentTests", 7).put("componentExtentSha256", ReleaseEvidence.digest(components));
        var nativeQualification = qualified.putObject("android").putObject("game-review")
                .put("sourceCommit", commit).put("nativeAssertions", 2).put("extentSha256", ReleaseEvidence.digest(android))
                .put("report", android.getFileName().toString()).put("execution", execution.getFileName().toString());
        Path qualification = reports.resolve("qualification.json");
        json.writeValue(qualification.toFile(), qualified);
        ObjectNode receipt = json.createObjectNode().put("status", "PASS").put("scope", "game-review")
                .put("sourceCommit", commit).put("apkSha256", apk).put("variant", "release").put("assertions", 2);
        json.writeValue(execution.toFile(), receipt);

        check.same("The original local reports and receipt identify the qualified candidate",
                new ReleaseEvidence.Candidate("0.13.3", commit, 1042, apk), ArchivedReleaseEvidence.verify(reports, "0.13.3"));
        Files.writeString(components, "<html><body>Unrelated component report</body></html>");
        check.rejects("A substituted component report is rejected", IOException.class,
                () -> ArchivedReleaseEvidence.verify(reports, "0.13.3"));
        Files.writeString(components, "<html><body>Component evidence</body></html>");
        Files.writeString(android, "<html><body>Unrelated Android report</body></html>");
        check.rejects("A different valid HTML report is rejected", IOException.class,
                () -> ArchivedReleaseEvidence.verify(reports, "0.13.3"));
        Files.delete(android);
        check.rejects("A missing Android report is rejected", IOException.class,
                () -> ArchivedReleaseEvidence.verify(reports, "0.13.3"));
        Files.writeString(android, nativeReport);
        receipt.put("sourceCommit", "c".repeat(40));
        json.writeValue(execution.toFile(), receipt);
        check.rejects("A foreign receipt with the same assertion count is rejected", IOException.class,
                () -> ArchivedReleaseEvidence.verify(reports, "0.13.3"));
        receipt.put("sourceCommit", commit).put("variant", "sanity");
        json.writeValue(execution.toFile(), receipt);
        check.rejects("A supplemental sanity receipt cannot stand in for release", IOException.class,
                () -> ArchivedReleaseEvidence.verify(reports, "0.13.3"));
        receipt.put("variant", "release");
        json.writeValue(execution.toFile(), receipt);
        Files.writeString(folder.resolve("external.html"), nativeReport);
        nativeQualification.put("report", "../external.html");
        json.writeValue(qualification.toFile(), qualified);
        check.rejects("Even matching bytes outside the edition are rejected", IOException.class,
                () -> ArchivedReleaseEvidence.verify(reports, "0.13.3"));
    }

    @Test void theComparisonEditionKeepsReadableArchivedQualification(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        String version = jsonValue(Files.readString(root.resolve("artifacts/releases/index.json")), "previousVersion");
        if (!version.matches("[0-9]+\\.[0-9]+\\.[0-9]+")) {
            check.same("The comparison edition must have a valid version", true, false);
            return;
        }
        Path reports = root.resolve("artifacts/releases").resolve(version).resolve("reports");
        if (Files.isRegularFile(reports.resolve("qualification.json"))) {
            check.same("The retained comparison edition passes offline archive verification", version,
                    ArchivedReleaseEvidence.verify(reports, version).version());
        } else {
            check.same("A comparison edition without strict qualification has an installation exception and build evidence", true,
                    List.of("publication-exception.json", "build-artifact.json", "github-release.json").stream()
                            .map(reports::resolve).allMatch(Files::isRegularFile));
        }
    }

    @Test void releaseCatalogKeepsTheCurrentAndOneComparisonVersion(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        String catalog = Files.readString(root.resolve("artifacts/releases/index.json"));
        List<String> links = ReleaseEvidence.gameLinks(Files.readString(root.resolve("README.md")));
        String current = jsonValue(catalog, "currentVersion");
        String linkedTag = links.getFirst().substring(links.getFirst().lastIndexOf("/tag/") + 5);
        var versionBlock = Pattern.compile("\\\"versions\\\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(catalog);
        List<String> versions = new ArrayList<>();
        if (versionBlock.find()) {
            var entries = Pattern.compile("\\\"([^\\\"]+)\\\"").matcher(versionBlock.group(1));
            while (entries.find()) versions.add(entries.group(1));
        }
        String android = Files.readString(root.resolve("android/app/build.gradle"));
        var androidVersion = Pattern.compile("(?m)^\\s*versionName '([0-9]+\\.[0-9]+\\.[0-9]+)'$").matcher(android);
        var androidCode = Pattern.compile("(?m)^\\s*versionCode ([0-9]+)$").matcher(android);
        String catalogVersion = jsonValue(catalog, "version");
        String catalogCode = jsonValue(catalog, "versionCode");
        String previous = jsonValue(catalog, "previousVersion");
        boolean candidate = !catalogVersion.isBlank() && !catalogVersion.equals(current);
        List<String> expectedVersions = List.of(current, previous);
        var releaseIndex = prose(root.resolve("artifacts/releases/README.md"));
        boolean releaseReadmeMatches = releaseIndex.stream().anyMatch(line -> line.startsWith("| Curentă | " + current + " |")
                && line.contains("(" + current + "/README.md)"))
                && releaseIndex.stream().anyMatch(line -> line.startsWith("| Precedentă | " + previous + " |")
                        && line.contains("(" + previous + "/README.md)"));
        boolean aligned = androidVersion.find() && androidCode.find() && current.equals(linkedTag.substring(1))
                && versions.equals(expectedVersions)
                && releaseReadmeMatches
                && (candidate ? catalogVersion.equals(androidVersion.group(1)) && !previous.isBlank()
                        : catalogVersion.equals(current) && !previous.isBlank() && !previous.equals(current))
                && catalogCode.equals(androidCode.group(1))
                && jsonValue(catalog, "repository").equals(ChessPublicationRoutes.REPOSITORY);
        check.same("The root points only to the current APK while the catalog retains at most one immediate comparison release", true, aligned);
        if (aligned) {
            try (var directories = Files.list(root.resolve("artifacts/releases"))) {
                List<String> local = directories.filter(Files::isDirectory).map(path -> path.getFileName().toString())
                        .filter(name -> name.matches("[0-9]+\\.[0-9]+\\.[0-9]+"))
                        .toList();
                List<String> expectedLocal = candidate
                        ? java.util.stream.Stream.concat(versions.stream(), java.util.stream.Stream.of(catalogVersion)).toList()
                        : versions;
                check.same("Local release evidence keeps only current, immediate predecessor, and active candidate", true,
                        local.size() == expectedLocal.size() && local.containsAll(expectedLocal));
            }
        }
    }

    @Test void publishedEditionIndexesEveryRetainedEvidenceFile(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        check.same("The old root release directory stays absent", true, Files.notExists(root.resolve("release")));
        var catalog = root.resolve("artifacts/releases/index.json");
        String current = new ObjectMapper().readTree(catalog.toFile()).path("currentVersion").asText();
        if (!current.matches("[0-9]+\\.[0-9]+\\.[0-9]+")) throw new IOException("Invalid published edition: " + current);

        var edition = catalog.resolveSibling(current);
        var reports = edition.resolve("reports");
        check.same("The release catalog links the current evidence index", true,
                linksTo(prose(catalog.resolveSibling("README.md")), current + "/reports/README.md"));
        check.same("The edition notes link their own evidence index", true,
                linksTo(prose(edition.resolve("README.md")), "reports/README.md"));

        var evidenceLinks = prose(reports.resolve("README.md"));
        try (var files = Files.walk(reports)) {
            var artifacts = files.filter(Files::isRegularFile)
                    .map(reports::relativize)
                    .map(path -> path.toString().replace('\\', '/'))
                    .filter(name -> !name.equals("README.md")).sorted().toList();
            check.same("The current evidence directory contains original Extent reports", true,
                    artifacts.stream().anyMatch(name -> name.endsWith(".html")));
            check.same("Every retained evidence file is linked from the edition index", List.of(),
                    artifacts.stream().filter(name -> !linksTo(evidenceLinks, name)).toList());
        }
    }

    @Test void releaseAndTestingGuidesLeadToTheirEvidenceOwners(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        var release = prose(root.resolve("docs/release/README.md"));
        var testing = prose(root.resolve("docs/testing/README.md"));
        check.same("Release guidance links to suite commands and audit criteria", true,
                release.stream().anyMatch(line -> line.contains("../testing/README.md#suite-jvm"))
                        && release.stream().anyMatch(line -> line.contains("../testing/README.md#raportare-extent")));
        check.same("Audit guidance links to the qualification owner", true,
                testing.stream().anyMatch(line -> line.contains("../release/README.md#calificare-și-publicare")));
        check.same("The test strategy defines the level before the test inventory", true,
                testing.indexOf("## Alegerea nivelului") >= 0 && testing.indexOf("## Alegerea nivelului") < testing.indexOf("## Suite JVM"));
        check.same("The catalog leads to the owner of the progress verification", true,
                prose(root.resolve("docs/board/quest-curation.md")).stream().anyMatch(line -> line.contains("../testing/README.md#progresul-problemelor")));
    }

    @Test void androidVisualAssertionsMapScreenCoordinatesToCapturePixels(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        String sanity = Files.readString(root.resolve("android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java"));
        var testing = prose(root.resolve("docs/testing/README.md"));
        boolean scalesBothAxes = sanity.contains("getDefaultDisplay().getRealMetrics(display)")
                && sanity.contains("(double) image.getWidth() / display.widthPixels")
                && sanity.contains("(double) image.getHeight() / display.heightPixels");
        check.same("Android pixel checks map real screen bounds to both captured bitmap axes", true, scalesBothAxes);
        check.same("The test strategy records why raster and display dimensions can differ", true,
                testing.stream().anyMatch(line -> line.contains("Captura UI Automation")
                        && line.contains("dimensiuni raster") && line.contains("bitmapului")));
    }

    @Test void documentationStartsFromTheLocalOwnersAndTheirVerification(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        check.same("The project README links to its documentation index", true,
                prose(root.resolve("README.md")).stream().anyMatch(line -> line.contains("](docs/README.md)")));
        var index = prose(root.resolve("docs/README.md"));
        var targets = new ArrayList<>(List.of("board/README.md", "board/quest-curation.md", "testing/README.md#alegerea-nivelului",
                "testing/README.md#raportare-extent", "release/README.md#calificare-și-publicare",
                "../artifacts/releases/README.md", "feedback/README.md"));
        WEB_GUIDES.forEach(guide -> targets.add("../" + guide));
        check.same("The index routes readers to each local owner", List.of(), targets.stream()
                .filter(target -> index.stream().noneMatch(line -> line.contains("](" + target + ")"))).toList());
        check.same("The document verification has a stable section", true, anchors(root.resolve("docs/README.md")).contains("verificarea-documentației"));
    }

    @Test void projectReadmeKeepsAnArchitectureMapAndDirectRoutes(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        check.same("README.md: architecture owners, release, testing and feedback are directly navigable",
                List.of(), missingReadmeRoutes(prose(root.resolve("README.md"))));
    }

    @Test void mainReadmeUsesTheLocalizedGameSectionAndOneDirectBrowserLink(Checks check) throws IOException {
        var readme = prose(ProjectRoot.locate().resolve("README.md"));
        String address = ChessPublicationRoutes.HOME_URL;
        check.same("Main README uses exactly one Jocul section", 1L,
                readme.stream().filter(line -> line.equals("## Jocul")).count());
        check.same("Main README does not expose an untranslated play heading", 0L,
                readme.stream().filter(line -> line.equals("## Play") || line.equals("## Game")).count());
        var game = readme.stream().dropWhile(line -> !line.equals("## Jocul")).skip(1)
                .takeWhile(line -> !line.startsWith("## ")).filter(line -> !line.isBlank()).toList();
        check.same("Jocul contains exactly two links", 2, game.size());
        check.same("Jocul ends with the canonical browser main menu", "- [Joacă în browser](" + address + ")",
                game.isEmpty() ? "" : game.getLast());
        check.same("The canonical play address appears exactly once", 1L,
                readme.stream().filter(line -> line.contains("](" + address + ")")).count());
    }

    @Test void projectReadmeArchitectureMatchesTheExecutableBuild(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        var declarations = new BuildDeclarations(Files.readString(root.resolve("pom.xml")),
                Files.readString(root.resolve("atf-tests/pom.xml")), Files.readString(root.resolve("android/settings.gradle")),
                Files.readString(root.resolve("android/app/build.gradle")));
        var readme = prose(root.resolve("README.md"));
        check.same("README build topology agrees with Maven and Gradle declarations", List.of(), architectureDrift(readme, declarations));
    }

    @Test void documentedArchitectureRejectsMissingSourcesExtraModulesAndScopeDrift(Checks check) throws Exception {
        var readme = List.of("## Arhitectura Chess",
                "- **Maven** compilează `release-tools`, `atf-tests`, `chess-core/src/main/java`, `chess-core/src/main/resources` și `release-tools/src/main/java`.",
                "- **Gradle** construiește `:app` din `chess-core/src/main/java` și",
                "  `chess-core/src/main/resources`.",
                "- **Biblioteci ATF** folosește `atf-reporting`, `atf-test-kit`, cu scope `test`.",
                "## Puncte de intrare");
        String reactor = "<project><modules><module>release-tools</module><module>atf-tests</module></modules></project>";
        String tests = """
                <project><dependencies>
                  <dependency><groupId>ro.atf</groupId><artifactId>chess-release-tools</artifactId><version>${project.version}</version></dependency>
                  <dependency><groupId>atf.api</groupId><artifactId>atf-reporting</artifactId><scope>test</scope></dependency>
                  <dependency><groupId>atf.api</groupId><artifactId>atf-test-kit</artifactId><scope>test</scope></dependency>
                </dependencies><build>
                  <sourceDirectory>../chess-core/src/main/java</sourceDirectory>
                  <resources><resource><directory>../chess-core/src/main/resources</directory></resource></resources>
                </build></project>
                """;
        String settings = "include ':app'";
        String gradle = """
                sourceSets.main.java.srcDir '../../chess-core/src/main/java'
                sourceSets.main.resources.srcDir '../../chess-core/src/main/resources'
                """;
        var intact = new BuildDeclarations(reactor, tests, settings, gradle);
        check.same("The complete fixture agrees with its build", List.of(), architectureDrift(readme, intact));

        var staleReadme = new ArrayList<>(readme);
        staleReadme.set(3, "  `chess-core/src/main/catalog`.");
        check.same("A renamed Gradle resource path in prose is detected", List.of("Gradle"), architectureDrift(staleReadme, intact));
        check.same("An added Maven module invalidates the documented module set", List.of("Maven"), architectureDrift(readme,
                new BuildDeclarations(reactor.replace("</modules>", "<module>chess-core</module></modules>"), tests, settings, gradle)));
        check.same("A release dependency under test scope cannot own production tools", List.of("Maven"), architectureDrift(readme,
                new BuildDeclarations(reactor, tests.replace("chess-release-tools</artifactId>", "chess-release-tools</artifactId><scope>test</scope>"), settings, gradle)));
        check.same("A commented Gradle resource path does not count", List.of("Gradle"), architectureDrift(readme,
                new BuildDeclarations(reactor, tests, settings, gradle.replace("sourceSets.main.resources", "// sourceSets.main.resources"))));
        String wrongSourceSets = gradle.replace("main.java", "main.tmp").replace("main.resources", "main.java").replace("main.tmp", "main.resources");
        check.same("Swapping Gradle source sets is drift even when the paths are unchanged", List.of("Gradle"),
                architectureDrift(readme, new BuildDeclarations(reactor, tests, settings, wrongSourceSets)));
        check.same("A compile-scoped ATF dependency changes the documented boundary", List.of("Biblioteci ATF"), architectureDrift(readme,
                new BuildDeclarations(reactor, tests.replace("atf-test-kit</artifactId><scope>test", "atf-test-kit</artifactId><scope>compile"), settings, gradle)));
        String extendedTests = tests.replace("</dependencies>",
                "<dependency><groupId>atf.api</groupId><artifactId>atf-governance-kit</artifactId>"
                        + "<scope>test</scope></dependency></dependencies>");
        var extended = new BuildDeclarations(reactor, extendedTests, settings, gradle);
        check.same("A new direct ATF test dependency must appear in the architecture summary", List.of("Biblioteci ATF"),
                architectureDrift(readme, extended));
        var updatedReadme = readme.stream().map(line -> line.contains("**Biblioteci ATF**")
                ? line.replace("`atf-test-kit`", "`atf-test-kit`, `atf-governance-kit`") : line).toList();
        check.same("The updated summary follows the actual test dependencies", List.of(), architectureDrift(updatedReadme, extended));
    }

    private record BuildDeclarations(String reactorPom, String testsPom, String gradleSettings, String gradleApp) { }

    private static List<String> architectureDrift(List<String> readme, BuildDeclarations declarations) throws Exception {
        var architecture = readme.stream().dropWhile(line -> !line.equals("## Arhitectura Chess")).skip(1)
                .takeWhile(line -> !line.startsWith("## ")).toList();
        var reactor = MavenProject.parse(declarations.reactorPom());
        var tests = MavenProject.parse(declarations.testsPom());
        var xpath = XPathFactory.newInstance().newXPath();
        var maven = new HashSet<>(reactor.modules());
        String build = "/*[local-name()='project']/*[local-name()='build']";
        String addedSources = build + "/*[local-name()='plugins']/*[local-name()='plugin']"
                + "[*[local-name()='groupId']='org.codehaus.mojo' and *[local-name()='artifactId']='build-helper-maven-plugin']"
                + "/*[local-name()='executions']/*[local-name()='execution'][*[local-name()='goals']/*[local-name()='goal']='add-source']"
                + "/*[local-name()='configuration']/*[local-name()='sources']/*[local-name()='source']";
        for (String selection : List.of(build + "/*[local-name()='sourceDirectory']", build
                + "/*[local-name()='resources']/*[local-name()='resource']/*[local-name()='directory']", addedSources)) {
            for (var source : xpath.evaluateExpression(selection, tests.document(), XPathNodes.class)) {
                maven.add(repositoryPath("atf-tests", source.getTextContent()));
            }
        }

        var releaseDependencies = tests.dependencies().stream().filter(dependency -> dependency.groupId().equals("ro.atf")
                && dependency.artifactId().equals("chess-release-tools")).toList();
        if (maven.contains("release-tools") && releaseDependencies.size() == 1
                && List.of("", "compile").contains(releaseDependencies.getFirst().scope())) maven.add("release-tools/src/main/java");

        var gradle = new HashSet<String>();
        for (var include : GRADLE_INCLUDE.matcher(declarations.gradleSettings()).results().toList()) {
            GRADLE_LITERAL.matcher(include.group(1)).results().map(literal -> literal.group(2)).forEach(gradle::add);
        }
        var sourceKinds = new HashSet<String>();
        for (var source : GRADLE_SOURCE.matcher(declarations.gradleApp()).results().toList()) {
            String path = repositoryPath("android/app", source.group(3));
            if (path.endsWith("/" + source.group(1))) sourceKinds.add(source.group(1));
            gradle.add(path);
        }

        var libraries = new HashSet<String>();
        var atfDependencies = tests.dependencies().stream().filter(dependency -> dependency.groupId().equals("atf.api")).toList();
        boolean distinctTestDependencies = true;
        for (var dependency : atfDependencies) {
            distinctTestDependencies &= libraries.add(dependency.artifactId()) && dependency.scope().equals("test");
        }
        boolean requiredLibrariesPresent = libraries.containsAll(Set.of("atf-reporting", "atf-test-kit"));
        libraries.add("test");
        var drift = new ArrayList<String>();
        if (!maven.equals(documentedTokens(architecture, "Maven"))) drift.add("Maven");
        if (!sourceKinds.equals(Set.of("java", "resources")) || !gradle.equals(documentedTokens(architecture, "Gradle"))) drift.add("Gradle");
        if (!requiredLibrariesPresent || !distinctTestDependencies
                || !libraries.equals(documentedTokens(architecture, "Biblioteci ATF"))) drift.add("Biblioteci ATF");
        return drift;
    }

    private static String repositoryPath(String owner, String path) {
        return Path.of(owner).resolve(path.strip()).normalize().toString().replace('\\', '/');
    }

    private static Set<String> documentedTokens(List<String> architecture, String label) {
        var claim = Pattern.compile("(?m)^- \\*\\*" + Pattern.quote(label) + "\\*\\*[^\\r\\n]*(?:\\R {2,}[^\\r\\n]+)*")
                .matcher(String.join("\n", architecture));
        if (!claim.find()) return Set.of();
        var tokens = new HashSet<String>();
        CODE_SPAN.matcher(claim.group()).results().map(token -> token.group(1)).forEach(tokens::add);
        return claim.find() ? Set.of() : tokens;
    }

    @Test void movingTheMotorLinkOutOfTheArchitectureMapDoesNotSatisfyTheContract(Checks check) {
        var readme = List.of("## Arhitectura Chess",
                "| [Android](android/app/src/main) | APK |",
                "| [Teste](atf-tests) | JVM |",
                "| [Release](release-tools/src/main) | RAG |",
                "| [Biblioteci](lib/README.md) | JAR |",
                "## Puncte de intrare",
                "- [Motor](chess-core/src/main)",
                "- [Teste](docs/testing/README.md#alegerea-nivelului)",
                "- [Release](docs/release/README.md#calificare-și-publicare)",
                "- [Feedback](docs/feedback/README.md)");
        check.same("A generic link cannot replace the motor row in the architecture section",
                List.of("Arhitectura Chess → chess-core/src/main"), missingReadmeRoutes(readme));
    }

    private static List<String> missingReadmeRoutes(List<String> lines) {
        var missing = new ArrayList<String>();
        var architecture = lines.stream().dropWhile(line -> !line.equals("## Arhitectura Chess")).skip(1)
                .takeWhile(line -> !line.startsWith("## ")).filter(line -> line.startsWith("|")).toList();
        for (String owner : List.of("chess-core/src/main", "android/app/src/main", "atf-tests", "release-tools/src/main", "lib/README.md")) {
            if (!linksTo(architecture, owner)) missing.add("Arhitectura Chess → " + owner);
        }
        for (String guide : List.of("docs/testing/README.md", "docs/release/README.md", "docs/feedback/README.md")) {
            if (!linksTo(lines, guide)) missing.add("README.md → " + guide);
        }
        return missing;
    }

    private static boolean linksTo(List<String> lines, String destination) {
        return MarkdownLinkSyntax.extract(lines, MarkdownLinkSyntax.Mode.INLINE_ONLY, true, false).targets().stream()
                .map(link -> link.destination().split("#", 2)[0]).anyMatch(destination::equals);
    }

    @Test void feedbackKeepsOpenCriteriaAndReportsStayWithTheirEdition(Checks check) throws IOException {
        Path feedback = ProjectRoot.locate().resolve("docs/feedback");
        var backlog = prose(feedback.resolve("README.md"));
        check.same("Feedback exposes the owner area, observation and closure criterion", true,
                backlog.contains("| Prioritate | Zonă | Observație | Criteriu de închidere |"));
        var incomplete = backlog.stream().filter(line -> line.startsWith("| P")).filter(line -> !line.startsWith("| Prioritate"))
                .filter(line -> !line.matches("\\| P[0-9] \\| [^|]+ \\| [^|]+ \\| [^|]+ \\|")).toList();
        check.same("Every open item has an owner area and a concrete closure criterion", List.of(), incomplete);
        try (var files = Files.walk(feedback)) {
            check.same("Generated Extent HTML belongs with release evidence", List.of(),
                    files.filter(path -> path.toString().endsWith(".html")).map(feedback::relativize).toList());
        }
    }

    @Test void catchesMissingFilesAndRenamedAnchorsWithoutReadingCodeExamples(Checks check) throws IOException {
        Path guide = Files.writeString(folder.resolve("guide.md"), """
                <a id="legacy-play"></a>
                ## Mat în două
                ## Mat în două
                ```md
                ## Exemplu
                ```
                """);
        Path source = Files.writeString(folder.resolve("README.md"), """
                [Lecție](guide.md#mat-în-două)
                [Secțiune repetată](guide.md#mat-în-două-1)
                [Ancoră stabilă](guide.md#legacy-play)
                [Referință publică](https://example.test/not-checked)
                [Lipsește](absent.md)
                [Titlu mutat](guide.md#exemplu)
                [În afara checkoutului](../guide.md)
                ```md
                [Exemplu](example.md)
                ```
                """);
        check.same("Headings and explicit stable anchors are indexed",
                Set.of("legacy-play", "mat-în-două", "mat-în-două-1"), anchors(guide));
        check.same("Only broken local targets are reported", List.of("absent.md", "guide.md#exemplu", "../guide.md"), brokenLinks(folder, source));
    }

    private static List<String> brokenLinks(Path root, Path source) throws IOException {
        var broken = new ArrayList<String>();
        var profile = new DocumentationLocalLinks.Profile(MarkdownLinkSyntax.Mode.INLINE_ONLY, true, false, false);
        var lines = Files.readAllLines(source);
        var inventory = MarkdownLinkSyntax.extract(lines, profile.mode(), profile.includeImages(), profile.maskInlineCode());
        for (var link : inventory.targets()) {
            var diagnostics = new ArrayList<Violation>();
            DocumentationLocalLinks.validateTarget(source, root, link.line(), link.destination(), profile, diagnostics);
            if (!diagnostics.isEmpty()) {
                broken.add(link.destination());
                continue;
            }
            var target = DocumentationLinkTargets.resolve(root, source, link.destination());
            if (target.isEmpty()) continue;
            var local = target.get();
            if (!Files.isRegularFile(local.file())) {
                if (!local.anchor().isEmpty() || !Files.isDirectory(local.file())) broken.add(link.destination());
                continue;
            }
            String issue = JavaMethodAnchors.problem(local.file(), local.anchor(), link.destination(), lines.get(link.line() - 1));
            if (issue != null) broken.add(link.line() + " " + issue + " " + link.destination());
        }
        return broken;
    }

    @Test void namedJavaAnchorsResolveToTheirDeclaredMethod(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        Files.copy(root.resolve("atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseGovernanceTest.java"),
                folder.resolve("ReleaseGovernanceTest.java"));
        var guide = Files.writeString(folder.resolve("README.md"), """
                [ReleaseGovernanceTest#qualificationRejectsNativeEvidenceFromAnotherRunOfTheSameBuild](ReleaseGovernanceTest.java#L203)
                [ReleaseGovernanceTest#qualificationRejectsNativeEvidenceFromAnotherRunOfTheSameBuild](ReleaseGovernanceTest.java#L179)
                [ReleaseGovernanceTest#qualificationRejectsNativeEvidenceFromAnotherRunOfTheSameBuild](ReleaseGovernanceTest.java#L9000)
                """);
        check.same("The correct declaration resolves and the other method and missing line are refused", List.of(
                "2 expected Java declaration ReleaseGovernanceTest#qualificationRejectsNativeEvidenceFromAnotherRunOfTheSameBuild"
                        + " at L179, found ReleaseGovernanceTest#qualificationRequiresResultsInBothExtentReports in ReleaseGovernanceTest.java#L179",
                "3 Java line range outside source in ReleaseGovernanceTest.java#L9000"), brokenLinks(folder, guide));
    }

    private static Set<String> anchors(Path document) throws IOException {
        return MarkdownAnchorIndex.anchors(Files.readAllLines(document));
    }

    private static List<String> prose(Path document) throws IOException {
        return MarkdownAnchorIndex.withoutFences(Files.readAllLines(document));
    }

    private static String jsonValue(String source, String name) {
        var matcher = Pattern.compile("\"" + Pattern.quote(name) + "\"\\s*:\\s*(?:\"([^\"]*)\"|([0-9]+)|(true|false))")
                .matcher(source);
        return matcher.find() ? matcher.group(1) != null ? matcher.group(1)
                : matcher.group(2) != null ? matcher.group(2) : matcher.group(3) : "";
    }
}
