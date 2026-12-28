package ro.atf.chess.release.policy;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import atf.governance.maven.MavenProject;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathNodes;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.xml.sax.InputSource;
import ro.atf.chess.release.rag.ReleaseRag;
import ro.atf.chess.release.ReleaseWorkspace;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class ReleaseModuleLayoutTest {
    @TempDir Path folder;

    @Test void reactorConsumesOneIndependentReleaseArtifact(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        check.same("The reactor, production dependency and module boundary agree", List.of(), topology(
                Files.readString(root.resolve("pom.xml")), Files.readString(root.resolve("atf-tests/pom.xml")),
                Files.readString(root.resolve("release-tools/pom.xml"))));
        String origin = ReleaseRag.class.getProtectionDomain().getCodeSource().getLocation().toString();
        check.same("Release classes come from their module or its JAR", true,
                origin.contains("release-tools") && !origin.contains("atf-tests/target/classes"));
        check.same("A previous consumer build cannot shadow the extracted module", false,
                Files.exists(root.resolve("atf-tests/target/classes/ro/atf/chess/release")));
        check.same("Legacy root signing is absent", false, Files.exists(root.resolve(".atf-signing")));
        String signing = Files.readString(root.resolve("release-tools/scripts/Initialize-J7Signing.ps1"));
        check.same("Generated signing work defaults to the system temporary directory", true,
                signing.contains("[IO.Path]::Combine([IO.Path]::GetTempPath(), \"chess-signing\")"));
        check.same("The signer does not recreate the retired studies root", false,
                signing.contains("C:\\work\\sah\\studii\\"));
        for (String name : List.of("Initialize-J7Signing.ps1", "verify-signing-continuity.ps1",
                "verify-authenticated-download.ps1", "sync-published-release.ps1")) {
            String adapter = Files.readString(root.resolve("release-tools/scripts").resolve(name));
            check.same("Delivery adapter resolves its own workspace: " + name, true, adapter.contains("Get-ChessReleaseWorkspace"));
            check.same("Delivery adapter has no consumer-class fallback: " + name, false, adapter.contains("atf-tests/target/classes"));
        }
    }

    @Test void duplicateSourcesMissingDependencyAndGameCouplingFail(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        String reactor = Files.readString(root.resolve("pom.xml"));
        String consumer = Files.readString(root.resolve("atf-tests/pom.xml"));
        String module = Files.readString(root.resolve("release-tools/pom.xml"));
        check.same("Removing the module loses the documented reactor", true,
                topology(reactor.replace("<module>release-tools</module>", ""), consumer, module).contains("reactor"));
        check.same("A test-scoped module cannot supply production CLI classes", true,
                topology(reactor, consumer.replace("chess-release-tools</artifactId>", "chess-release-tools</artifactId><scope>test</scope>"), module).contains("dependency"));
        check.same("Adding the old source merger is rejected even with the JAR present", true,
                topology(reactor, consumer.replace("<plugins>", "<plugins><plugin><artifactId>build-helper-maven-plugin</artifactId></plugin>"), module).contains("source merger"));
        String coupled = module.replace("<dependencies>",
                "<dependencies><dependency><groupId>ro.atf</groupId><artifactId>chess-core</artifactId></dependency>");
        check.same("Release tooling cannot acquire a dependency on the game", true, topology(reactor, consumer, coupled).contains("module dependencies"));
    }

    @Test void javaAndPowerShellLocateTheSameRelocatedCheckout(Checks check) throws Exception {
        Path root = fixture();
        Path scripts = root.resolve("release-tools/scripts");
        var layout = ReleaseWorkspace.locate(scripts);
        check.same("Java walks from the nested module to its owning checkout", root.toRealPath(), layout.root());
        var observed = powershell(". " + quote(helper()) + "; Get-ChessReleaseWorkspace -ScriptDirectory " + quote(scripts) + " | ConvertTo-Json -Compress");
        check.same("PowerShell resolves independently of the current directory", 0, observed.exit());
        var json = new ObjectMapper().readTree(observed.output());
        check.same("Both adapters identify the same project root", layout.root(), Path.of(json.path("ProjectRoot").asText()).toRealPath());
        check.same("Both adapters identify the relocated identity", layout.signing(), Path.of(json.path("Signing").asText()).normalize());
        // The JUnit temporary directory itself can have a Chess checkout as an ancestor.
        Path orphan = folder.toRealPath().getRoot();
        check.rejects("Java rejects an unrelated folder", IOException.class, () -> ReleaseWorkspace.locate(orphan));
        var rejected = powershell(". " + quote(helper()) + "; Get-ChessReleaseWorkspace -ScriptDirectory " + quote(orphan));
        check.same("PowerShell rejects the same unrelated folder", true, rejected.exit() != 0 && rejected.output().contains("No Chess release workspace"));
    }

    @Test void signingRecoveryNeverCreatesOrOverwritesAMissingOrPartialIdentity(Checks check) throws Exception {
        Path root = fixture();
        Path scripts = root.resolve("release-tools/scripts");
        Path original = ProjectRoot.locate().resolve("release-tools/scripts/Initialize-J7Signing.ps1");
        Files.copy(original, scripts.resolve(original.getFileName()));
        Files.copy(helper(), scripts.resolve("ReleaseWorkspace.ps1"));
        Files.writeString(root.resolve("artifacts/releases/index.json"), "{\"currentVersion\":\"0.17.1\"}");
        Path reports = Files.createDirectories(root.resolve("artifacts/releases/0.17.1/reports"));
        Files.writeString(reports.resolve("qualification.json"), "{\"version\":\"0.17.1\",\"signingCertificateSha256\":\"" + "1".repeat(64) + "\"}");
        String command = ". " + quote(scripts.resolve("Initialize-J7Signing.ps1")) + " -ProjectIdentity -WorkRoot " + quote(folder.resolve("private logs"));
        var missing = powershell(command);
        check.same("Missing published identity requires explicit recovery", true,
                missing.exit() != 0 && missing.output().contains("published J7 signer is missing"));
        Path identity = root.resolve("release-tools/.atf-signing");
        check.same("Recovery did not silently create a new key directory", false, Files.exists(identity));
        Files.createDirectories(identity);
        Path certificate = identity.resolve("certificate.der");
        Files.writeString(certificate, "preserve partial record");
        var partial = powershell(command);
        check.same("Partial records fail before DPAPI or key generation", true,
                partial.exit() != 0 && partial.output().contains("Incomplete J7 signing identity"));
        check.same("Existing partial material is untouched", "preserve partial record", Files.readString(certificate));
        Files.createDirectories(root.resolve(".atf-signing"));
        var legacy = powershell(command);
        check.same("An old root identity cannot be silently mixed with the new location", true,
                legacy.exit() != 0 && legacy.output().contains("Legacy root signing record still exists"));
    }

    @Test void outputAndClasspathChecksFailBeforeCredentialsAreUsed(Checks check) throws Exception {
        Path root = fixture();
        var internal = powershell(". " + quote(helper()) + "; Assert-ChessExternalDirectory -Path " + quote(root.resolve("logs")) + " -ProjectRoot " + quote(root));
        check.same("Signing and download output cannot enter the source checkout", true,
                internal.exit() != 0 && internal.output().contains("outside the checkout"));
        Path existing = Files.createDirectory(folder.resolve("existing output"));
        var fresh = powershell(". " + quote(helper()) + "; Assert-ChessExternalDirectory -Path " + quote(existing) + " -ProjectRoot " + quote(root) + " -MustBeFresh");
        check.same("A download cannot overwrite an existing external directory", true, fresh.exit() != 0 && fresh.output().contains("fresh external"));
        var missing = powershell(". " + quote(helper()) + "; Get-ChessReleaseClasspath -ModuleRoot " + quote(root.resolve("release-tools")));
        check.same("Unbuilt tools cannot fall back to the consumer's stale classes", true,
                missing.exit() != 0 && missing.output().contains("Build the release-tools module"));
        Path project = ProjectRoot.locate();
        Path module = root.resolve("release-tools");
        copyTree(project.resolve("release-tools/target/classes"), module.resolve("target/classes"));
        copyTree(project.resolve("release-tools/target/lib"), module.resolve("target/lib"));
        Files.createDirectories(root.resolve("lib"));
        Files.copy(project.resolve("lib/library-provenance.json"), root.resolve("lib/library-provenance.json"));
        String classpath = ". " + quote(helper()) + "; $cp = Get-ChessReleaseClasspath -ModuleRoot " + quote(module);
        var admitted = powershell(classpath + "; Write-Output 'PINNED_RUNTIME_ACCEPTED'");
        check.same("The relocated tool admits the actual pinned runtime", true,
                admitted.exit() == 0 && admitted.output().contains("PINNED_RUNTIME_ACCEPTED"));
        var manifest = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile());
        Path selected = module.resolve("target/lib").resolve(Path.of(manifest.required("governanceKit").required("jar").asText()).getFileName());
        byte[] binary = Files.readAllBytes(selected);
        Files.writeString(selected, "changed runtime");
        var tampered = powershell(classpath);
        check.same("A changed shared binary fails before any delivery command", true,
                tampered.exit() != 0 && tampered.output().contains("Selected runtime binary is missing or changed"));
        Files.write(selected, binary);
        Files.delete(selected);
        var absent = powershell(classpath);
        check.same("A missing shared binary cannot use an arbitrary cached implementation", true,
                absent.exit() != 0 && absent.output().contains("Selected runtime binary is missing or changed"));
        Files.write(selected, binary);
        Path notes = Files.copy(project.resolve("README.md"), folder.resolve("standalone-links.md"));
        var standalone = powershell(classpath + "; & " + quote(Path.of(System.getProperty("java.home"), "bin", "java.exe"))
                + " -cp $cp ro.atf.chess.release.ReleaseGate links " + quote(notes) + "; exit $LASTEXITCODE");
        check.same("The repaired standalone tool starts without consumer test classes: " + standalone.output(), 0, standalone.exit());
        Path receipts = Files.createDirectory(folder.resolve("external-xml"));
        Files.writeString(receipts.resolve("TEST-ro.atf.chess.governance.documentation.DocumentationGovernanceTest.xml"),
                "<!DOCTYPE testsuite [<!ENTITY x SYSTEM 'file:///must-not-be-read'>]><testsuite/>");
        var blocked = powershell(classpath + "; $base = git -C " + quote(project) + " rev-parse HEAD^; & "
                + quote(Path.of(System.getProperty("java.home"), "bin", "java.exe"))
                + " -cp $cp ro.atf.chess.release.ReleaseGate record-preflight " + quote(receipts) + " "
                + quote(project) + " $base " + "'11111111111111111111111111111111'; exit $LASTEXITCODE");
        check.same("Standalone receipt recording reaches shared XML admission and rejects a declaration. "+blocked.output(), true,
                blocked.exit() != 0 && blocked.output().contains("GOV-XML") && !blocked.output().contains("NoClassDefFoundError"));
    }

    @Test void ragCoversTheModuleIdentityAndDeliveryScripts(Checks check) throws Exception {
        var paths = List.of("release-tools/pom.xml", "release-tools/scripts/Initialize-J7Signing.ps1",
                "release-tools/scripts/sync-published-release.ps1", "release-tools/.atf-signing/certificate.der");
        var result = ReleaseRag.inspect(ProjectRoot.locate(), paths);
        check.same("Every moved responsibility has an advisory owner", List.of(), result.needsReview());
        check.same("The module selects its component boundary checks", true,
                result.citations().stream().anyMatch(citation -> citation.check().contains("ReleaseModuleLayoutTest")));
        boolean romanian = Files.readString(ProjectRoot.locate().resolve("README.md"))
                .lines().anyMatch("## Jocul"::equals);
        String continuity = romanian ? "continuitatea identității de semnare" : "signer continuity";
        check.same("Identity changes retain the localized signer-continuity guidance", true,
                result.citations().stream().anyMatch(citation -> citation.check().contains(continuity)));
    }

    @Test void gitPipesCompleteWithOneVirtualThreadCarrier(Checks check) throws Exception {
        Path output = Files.createTempFile(folder, "git-pipes-", ".txt");
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        String java = Path.of(System.getProperty("java.home"), "bin", executable).toString();
        var process = new ProcessBuilder(java, "-Xmx64m", "-XX:ActiveProcessorCount=1",
                "-Djdk.virtualThreadScheduler.parallelism=1", "-Djdk.virtualThreadScheduler.maxPoolSize=1",
                "-cp", System.getProperty("java.class.path"), "ro.atf.chess.release.GitPipeProbe", ProjectRoot.locate().toString())
                .redirectErrorStream(true).redirectOutput(output.toFile()).start();
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("Git pipe probe did not terminate");
        }
        String observed = Files.readString(output);
        check.same("Independent pipe readers and writer complete under one carrier: " + observed, 0, process.exitValue());
        check.same("Large stdin and repeated binary batches are complete", true, observed.contains("PASS hash=262144 batch=16"));
    }

    private Path fixture() throws IOException {
        Path root = Files.createTempDirectory(folder, "checkout with spaces-");
        Files.createDirectories(root.resolve("release-tools/scripts"));
        Files.createDirectories(root.resolve("chess-core"));
        Files.createDirectories(root.resolve("artifacts/releases"));
        Files.writeString(root.resolve("pom.xml"), "<project/>");
        Files.writeString(root.resolve("release-tools/pom.xml"), "<project/>");
        Files.writeString(root.resolve("artifacts/releases/index.json"), "{}");
        return root;
    }

    private Path helper() { return ProjectRoot.locate().resolve("release-tools/scripts/ReleaseWorkspace.ps1"); }

    private static void copyTree(Path source, Path target) throws IOException {
        try (var paths = Files.walk(source)) {
            for (Path path : paths.toList()) {
                Path copy = target.resolve(source.relativize(path));
                if (Files.isDirectory(path)) Files.createDirectories(copy);
                else Files.copy(path, copy);
            }
        }
    }
    private String quote(Path value) { return "'" + value.toString().replace("'", "''") + "'"; }
    private record Execution(int exit, String output) { }

    private Execution powershell(String command) throws Exception {
        Path script = Files.createTempFile(folder, "probe-", ".ps1");
        Files.writeString(script, "$ErrorActionPreference = 'Stop'\n" + command);
        Path output = Files.createTempFile(folder, "output-", ".txt");
        var process = new ProcessBuilder(System.getProperty("chess.pwsh", "pwsh"), "-NoProfile", "-File", script.toString())
                .directory(folder.toFile()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        if (!process.waitFor(60, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("Release workspace probe did not terminate");
        }
        return new Execution(process.exitValue(), Files.readString(output, StandardCharsets.UTF_8));
    }

    private static List<String> topology(String reactor, String consumer, String module) throws Exception {
        var xpath = XPathFactory.newInstance().newXPath();
        var parent = MavenProject.parse(reactor);
        var tests = MavenProject.parse(consumer);
        var release = MavenProject.parse(module);
        var errors = new ArrayList<String>();
        if (!parent.modules().equals(List.of("release-tools", "atf-tests"))) errors.add("reactor");
        var selected = tests.dependencies().stream().filter(dependency -> dependency.groupId().equals("ro.atf")
                && dependency.artifactId().equals("chess-release-tools")).toList();
        if (selected.size() != 1 || !List.of("", "compile").contains(selected.getFirst().scope())
                || !selected.getFirst().version().equals("${project.version}")) errors.add("dependency");
        if (xpath.evaluateExpression("//*[local-name()='plugin'][*[local-name()='artifactId']='build-helper-maven-plugin']",
                tests.document(), XPathNodes.class).size() != 0) errors.add("source merger");
        var dependencies = release.dependencies().stream().filter(dependency -> !dependency.scope().equals("test")).toList();
        var coordinates = dependencies.stream().map(dependency -> dependency.groupId() + ":" + dependency.artifactId())
                .collect(java.util.stream.Collectors.toSet());
        var governance = dependencies.stream().filter(dependency -> dependency.groupId().equals("atf.api")
                && dependency.artifactId().equals("atf-governance-kit")).toList();
        if (dependencies.size() != 2 || !release.artifactId().equals("chess-release-tools")
                || !coordinates.equals(java.util.Set.of("org.yaml:snakeyaml", "atf.api:atf-governance-kit"))
                || governance.size() != 1 || !governance.getFirst().version().equals("${atf.governance.version}"))
            errors.add("module dependencies");
        return errors;
    }
}
