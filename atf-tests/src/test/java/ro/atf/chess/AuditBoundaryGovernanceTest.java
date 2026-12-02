package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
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
        var failures = new ArrayList<String>();
        for (String area : List.of("audit", "governance/documentation")) {
            try (var files = Files.walk(root.resolve(area))) {
                var sources = files.filter(p -> p.toString().endsWith(".java"))
                        .filter(p -> !area.equals("audit") || !p.startsWith(root.resolve("audit/contract"))).toList();
                check.same("The boundary has actual Java sources: " + area, true, sources.size() >= 2);
                for (var file : sources) {
                    for (String dependency : dependencies(Files.readString(file), area.equals("audit"))) {
                        failures.add(root.relativize(file) + " imports " + dependency);
                    }
                }
            }
        }
        check.same("Public audit and extracted governance are independent of root helpers and game types", List.of(), failures);
        var guidance = ro.atf.chess.release.ReleaseRag.inspect(ProjectRoot.locate(),
                List.of("atf-tests/src/test/java/ro/atf/chess/audit/Checks.java"));
        check.same("Audit changes cite the public owner and both consumer proofs", true, guidance.citations().stream()
                .anyMatch(c -> c.path().equals("atf-tests/README.md") && c.check().contains("AuditApiComponentTest")
                        && c.check().contains("ExtentGovernanceTest")));
    }

    @Test void dependencyInspectionRejectsImportsAndQualifiedTypesButIgnoresText(Checks check) throws IOException {
        for (String source : List.of("import ro.atf.chess.Checks; class Probe {}",
                "class Probe { ro.atf.chess.ChessPosition position; }")) {
            check.same("An actual dependency cannot hide outside the import list", false, dependencies(source, true).isEmpty());
        }
        check.same("Quoted imports and comments are not dependencies", List.of(), dependencies("""
                // import ro.atf.chess.Checks;
                class Probe { String example = "ro.atf.chess.Checks"; }
                """, true));
        check.same("The diagram owner may use the public audit API", List.of(),
                dependencies("import ro.atf.chess.audit.Checks; class Probe {}", false));
        check.same("Audit does not depend back on a domain governance package", false,
                dependencies("import ro.atf.chess.governance.documentation.MarkdownVisualContract; class Probe {}", true).isEmpty());
    }

    @Test void malformedSourceCannotBecomeAnEmptySuccessfulScan(Checks check) {
        check.rejects("Syntax errors prevent a boundary verdict", IOException.class,
                () -> dependencies("class Broken {", true));
    }

    private static List<String> dependencies(String source, boolean auditOnly) throws IOException {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IOException("JDK compiler is required for the source-boundary check");
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        var input = new SimpleJavaFileObject(URI.create("string:///Boundary.java"), JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignoreErrors) { return source; }
        };
        try (var manager = compiler.getStandardFileManager(diagnostics, null, null)) {
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics, List.of("-proc:none"), null, List.of(input));
            var result = new java.util.TreeSet<String>();
            var scanner = new TreeScanner<Void, Void>() {
                @Override public Void visitMemberSelect(MemberSelectTree node, Void ignored) {
                    String name = node.toString();
                    var allowed = auditOnly ? List.of("ro.atf.chess.audit")
                            : List.of("ro.atf.chess.audit", "ro.atf.chess.governance.documentation");
                    if (name.startsWith("ro.atf.chess.") && allowed.stream().noneMatch(prefix -> name.equals(prefix)
                            || name.startsWith(prefix + ".") || prefix.startsWith(name + "."))) result.add(name);
                    return super.visitMemberSelect(node, ignored);
                }
            };
            for (var unit : task.parse()) scanner.scan(unit, null);
            if (diagnostics.getDiagnostics().stream().anyMatch(d -> d.getKind() == Diagnostic.Kind.ERROR)) {
                throw new IOException("Invalid Java source: " + diagnostics.getDiagnostics());
            }
            return List.copyOf(result);
        }
    }
}
