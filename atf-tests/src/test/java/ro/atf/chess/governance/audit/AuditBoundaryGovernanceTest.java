package ro.atf.chess.governance.audit;

import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.release.changes.TestChangeProof;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceParser;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class AuditBoundaryGovernanceTest {
    @Test void replacementProofCanUseAPublicAuditConsumer(@TempDir Path folder, Checks check) throws IOException {
        String method = "ro.atf.chess.audit.contract.AuditApiComponentTest#recordsComparisonsRejectionsAndOriginalVerdicts";
        Path report = folder.resolve("public-api-proof.html");
        TestChangeProof.verify(java.util.Set.of(method), java.util.Set.of(), report);
        check.same("A foreign-package replacement preserves audited assertion rows", true,
                Files.readString(report).contains("Every verdict remains recorded"));
    }

    @Test void auditAndDiagramPackagesDoNotImportRootTests(Checks check) throws IOException {
        var root = ProjectRoot.locate().resolve("atf-tests/src/test/java/ro/atf/chess");
        var selected = new ArrayList<Path>();
        for (String area : List.of("audit", "governance/documentation/diagram")) {
            try (var files = Files.walk(root.resolve(area))) {
                var sources = files.filter(p -> p.toString().endsWith(".java"))
                        .filter(p -> !area.equals("audit") || !p.startsWith(root.resolve("audit/contract"))).toList();
                check.same("The boundary has actual Java sources: " + area, true, sources.size() >= 2);
                selected.addAll(sources);
            }
        }
        var failures = new ArrayList<String>();
        try (var context = JavaSourceContext.analyze(root, selected)) {
            for (var source : context.sources()) {
                boolean auditOnly = source.relativePath().startsWith("audit");
                for (String dependency : dependencies(source.facts(), auditOnly)) {
                    failures.add(source.relativePath() + " imports " + dependency);
                }
            }
        }
        check.same("Public audit and extracted governance are independent of root helpers and game types", List.of(), failures);
        var guidance = ro.atf.chess.release.rag.ReleaseRag.inspect(ProjectRoot.locate(),
                List.of("atf-tests/src/test/java/ro/atf/chess/audit/Checks.java"));
        check.same("Audit changes cite the public owner and both consumer proofs", true, guidance.citations().stream()
                .anyMatch(c -> c.path().equals("atf-tests/README.md") && c.check().contains("AuditApiComponentTest")
                        && c.check().contains("ExtentGovernanceTest")));
    }

    @Test void dependencyInspectionRejectsImportsAndQualifiedTypesButIgnoresText(Checks check) throws IOException {
        for (String source : List.of("import ro.atf.chess.Checks; class Probe {}",
                "class Probe { ro.atf.chess.position.ChessPosition position; }")) {
            check.same("An actual dependency cannot hide outside the import list", false, dependencies(source, true).isEmpty());
        }
        check.same("Quoted imports and comments are not dependencies", List.of(), dependencies("""
                // import ro.atf.chess.Checks;
                class Probe { String example = "ro.atf.chess.Checks"; }
                """, true));
        check.same("The diagram owner may use the public audit API", List.of(),
                dependencies("import ro.atf.chess.audit.Checks; class Probe {}", false));
        check.same("Audit does not depend back on a domain governance package", false,
                dependencies("import ro.atf.chess.governance.documentation.diagram.MarkdownVisualContract; class Probe {}", true).isEmpty());
    }

    @Test void malformedSourceCannotBecomeAnEmptySuccessfulScan(@TempDir Path folder, Checks check) throws IOException {
        check.rejects("Syntax errors prevent a boundary verdict", IOException.class,
                () -> dependencies("class Broken {", true));
        var good = Files.writeString(folder.resolve("Valid.java"), "class Valid {}");
        var broken = Files.writeString(folder.resolve("Broken.java"), "class Broken {");
        check.rejects("A valid source cannot mask another invalid file in the same inventory",
                JavaSourceContext.AnalysisException.class, () -> JavaSourceContext.analyze(folder, List.of(good, broken)));
    }

    private static List<String> dependencies(String source, boolean auditOnly) throws IOException {
        try {
            return dependencies(JavaSourceFacts.parse(source), auditOnly);
        } catch (JavaSourceParser.SyntaxException invalid) {
            throw new IOException("Invalid Java source: " + invalid.getMessage(), invalid);
        }
    }

    private static List<String> dependencies(JavaSourceFacts facts, boolean auditOnly) {
        var allowed = auditOnly ? List.of("ro.atf.chess.audit")
                : List.of("ro.atf.chess.audit", "ro.atf.chess.governance.documentation");
        return facts.references().stream().map(JavaSourceFacts.Reference::name)
                .filter(name -> name.startsWith("ro.atf.chess."))
                .filter(name -> allowed.stream().noneMatch(prefix -> name.equals(prefix)
                        || name.startsWith(prefix + ".") || prefix.startsWith(name + ".")))
                .distinct().sorted().toList();
    }
}
