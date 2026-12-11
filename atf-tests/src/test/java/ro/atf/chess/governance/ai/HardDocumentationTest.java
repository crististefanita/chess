package ro.atf.chess.governance.ai;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.engine.hard.HardMasterPolicy;
import ro.atf.chess.engine.hard.puzzle.HardPuzzleStudyBenchmarkTest;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Language-neutral routes and identifiers; prose is reviewed separately in the EN/RO pair. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class HardDocumentationTest {
    @Test void puzzlePublicationKeepsVerdictsCompactAndSelectorsOutsideTheTable(Checks check) throws IOException {
        var path = ProjectRoot.locate().resolve("docs/testing/engine/puzzles/hard-puzzle-study.md");
        var parsed = MarkdownSource.parse(Files.readString(path));
        int start = parsed.lines().stream()
                .filter(line -> List.of("## Publish and interpret", "## Publicare și interpretare").contains(line.text()))
                .mapToInt(MarkdownSource.Line::number).findFirst().orElseThrow();
        int end = parsed.lines().stream()
                .filter(line -> line.number() > start && line.text().startsWith("## "))
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(parsed.lines().size() + 1);
        var tables = parsed.tables().stream().filter(table -> table.start() > start && table.end() < end).toList();
        check.same("The publication section keeps one verdict table", 1, tables.size());
        var table = tables.getFirst();
        check.same("The verdict table fits the compact visible-run budget", List.of(),
                MarkdownChecks.tableFit(table, 24));
        var rows = table.rows();
        check.same("The verdict table has two columns in the header, separator and both data rows", List.of(2, 2, 2, 2),
                rows.stream().map(List::size).toList());
        var labels = List.of(rows.getFirst().getFirst(), rows.get(2).getFirst(), rows.getLast().getFirst());
        check.same("The compact column contains only the localized verdict labels", true,
                List.of(List.of("Extent verdict", "Integrity", "All solved"),
                        List.of("Verdict Extent", "Integritate", "Toate rezolvate")).contains(labels));

        var methods = Arrays.stream(HardPuzzleStudyBenchmarkTest.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Test.class))
                .map(java.lang.reflect.Method::getName).sorted().toList();
        check.same("Executable identifiers stay out of the comparison table", true,
                rows.stream().flatMap(List::stream).noneMatch(cell -> cell.contains("`")
                        || methods.stream().anyMatch(cell::contains)));
        var selectors = methods.stream().map(method -> HardPuzzleStudyBenchmarkTest.class.getSimpleName() + "#" + method).toList();
        check.same("The separate command block contains both executable selectors", selectors,
                parsed.blocks().stream().filter(block -> block.start() > start && block.end() < end
                                && block.closed() && block.language().equals("text"))
                        .flatMap(block -> block.body().lines()).sorted().toList());
    }

    @Test void verificationGuidesKeepSelectedReaderTablesCompact(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        assertCompactTable(check, root.resolve("docs/testing/ATF_TestingStrategy.md"), "Change", "Schimbare");
        assertCompactTable(check, root.resolve("docs/testing/android/apk-review.md"), "Layer", "Strat");
        assertCompactTable(check, root.resolve("web/verification.md"), "Adapter", "Adaptor");
    }

    private static void assertCompactTable(Checks check, Path guide, String english, String romanian)
            throws IOException {
        var parsed = MarkdownSource.parse(Files.readString(guide));
        var selected = parsed.tables().stream()
                .filter(table -> List.of(english, romanian).contains(table.rows().getFirst().getFirst()))
                .toList();
        check.same("One selected comparison table in " + guide.getFileName(), 1, selected.size());
        check.same("Visible runs fit the reading budget in " + guide.getFileName(), List.of(),
                MarkdownChecks.tableFit(selected.getFirst(), 36));
    }


    @Test void currentFeedbackRoutesToTheOrderedProcessAndSeparateCoachingOwner(Checks check)throws Exception {
        var root=ProjectRoot.locate();String feedback=Files.readString(root.resolve("docs/feedback/hard.md"));
        String process=Files.readString(root.resolve("docs/testing/engine/search/hard-progress.md"));
        check.same("Open priorities link to the ordered improvement process",true,feedback.contains("](../testing/engine/search/hard-progress.md)"));
        check.same("The process keeps common A/B rules in their owner",true,process.contains("](../../hard-ab-elo.md)"));
        check.same("Calculated coaching routes to its independent owner",true,process.contains("](../../../feedback/stockfish-web.md)"));
    }
    @Test void bothOwnerIndexesExposeTheirExperimentalHardGuide(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        check.same("The board index links directly to its experimental search contract", true,
                Files.readString(root.resolve("docs/board/README.md")).contains("](hard-candidates.md)"));
        check.same("The feedback index links directly to the separate experimental backlog", true,
                Files.readString(root.resolve("docs/feedback/README.md")).contains("](hard.md)"));
        check.same("The experimental contract exists at the shared EN/RO path", true,
                Files.isRegularFile(root.resolve("docs/board/hard-candidates.md")));
        check.same("The experimental feedback exists at the shared EN/RO path", true,
                Files.isRegularFile(root.resolve("docs/feedback/hard.md")));
    }

    @Test void bothGuidesNameTheActualTechnicalRuntimeSelector(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        String technicalSelector = "`" + HardMasterPolicy.RUNTIME.name() + "`";
        for (String path : new String[]{"docs/board/hard-candidates.md", "docs/feedback/hard.md"}) {
            check.same("The documented selector follows its executable policy in " + path, true,
                    Files.readString(root.resolve(path)).contains(technicalSelector));
        }
    }
    @Test void hardProceduresReferToReproducibleTestsInsteadOfStudyRuns(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        var runDetail = Pattern.compile("\\btraining-\\d+\\b|\\.studii/|publication-named-gate|publication-continuations");
        for (String document : List.of("docs/board/hard-candidates.md", "docs/testing/native-diagnostics.md")) {
            var prose = Files.readString(root.resolve(document));
            check.same(document + " leaves per-run records with executable evidence", List.of(),
                    runDetail.matcher(prose).results().map(java.util.regex.MatchResult::group).toList());
            check.same(document + " locates executable evidence", true, prose.contains("](../../atf-tests/src/test/"));
        }
    }
}
