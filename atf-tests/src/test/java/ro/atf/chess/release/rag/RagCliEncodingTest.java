package ro.atf.chess.release.rag;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.release.rag.ReleaseRag;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class RagCliEncodingTest {
    private static final String UNICODE = "Șah · Țară ăâîșț ĂÂÎȘȚ é Ω 中文 ♟";
    private static final String HEADING = "## Guvernanță executabilă";
    private static final String DOCUMENT = "# Calitate\r\n\r\n" + HEADING + "\r\n" + UNICODE + "\r\n";
    // Keep launcher argv representable in the Windows native codepage; document text exercises wider Unicode.
    private static final String COVERED = "docs/feedback/cerinte-é.md";
    private static final String UNKNOWN = "surse/învatare-élève.txt";
    @TempDir Path folder;

    @Test void redirectedStdoutPreservesUnicodeAndCitationHashesUnderLegacyCodepages(Checks check) throws Exception {
        Path root = fixture();
        var result = java(root, List.of(COVERED, "docs/code-quality.md", UNKNOWN));
        record(check, "Separate JVM with forced Windows-1252 output defaults", result);
        check.same("The Unicode workspace and changed paths are accepted", 0, result.exit());
        check.same("Raw stdout remains strict UTF-8 despite the JVM output defaults", true, validUtf8(result.out()));
        check.same("Successful RAG has no stderr", "", utf8(result.err()));
        String text = utf8(result.out());
        check.same("Romanian covered path is exact", true, text.contains("COVERED | " + COVERED));
        check.same("Uncovered accented path remains exact", true, text.contains("NEEDS_REVIEW | " + UNKNOWN));
        check.same("The middle-dot feedback heading survives", true, text.contains("# Feedback · Chess Lab"));
        check.same("The Romanian citation heading survives", true, text.contains(HEADING));
        check.same("The bilingual instruction keeps Romanian diacritics", true, text.contains("Documentație bilingvă"));
        boolean romanian = Files.readString(ProjectRoot.locate().resolve("README.md"), StandardCharsets.UTF_8)
                .lines().anyMatch("## Jocul"::equals);
        check.same("The advisory explanation follows the edition", true,
                text.contains(romanian ? "Calificarea și publicarea au starea NOT_RUN."
                        : "Qualification and publication are NOT_RUN by this command."));
        check.same("Localization keeps the executable pair command and argument order", true,
                text.contains("ReleaseGate documentation-pair <Git root> <EN ref> <RO ref>"));
        check.same("The verification label follows the edition", true,
                text.contains(romanian ? "\n  Verifică " : "\n  Verify "));
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(DOCUMENT.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8)));
        check.same("The cited hash still uses the original UTF-8/LF document", true, text.contains("SHA-256 " + hash));
        check.same("Retrieval stays advisory, including uncovered paths", true,
                text.contains("ADVISORY_ONLY") && !text.contains("PASS preflight"));
    }

    @Test void powershellRedirectionKeepsTheSameUtf8Bytes(Checks check) throws Exception {
        Path root = fixture();
        List<String> changed = List.of(COVERED, "docs/code-quality.md", UNKNOWN);
        var direct = java(root, changed);
        record(check, "Direct JVM control", direct);
        Path output = folder.resolve("ieșire-șah.txt"), error = folder.resolve("erori-țară.txt");
        Path script = folder.resolve("redirecționare.ps1");
        String arguments = command(root, changed).stream().skip(1).map(RagCliEncodingTest::quote).collect(java.util.stream.Collectors.joining(", "));
        Files.writeString(script, "#requires -Version 7.4\n$ErrorActionPreference='Stop'\n$arguments=@(" + arguments + ")\n& "
                + quote(command(root, changed).getFirst()) + " @arguments > " + quote(output.toString()) + " 2> " + quote(error.toString())
                + "\nexit $LASTEXITCODE\n", StandardCharsets.UTF_8);
        var shell = execute(List.of(System.getProperty("chess.pwsh", "pwsh"), "-NoProfile", "-File", script.toString()));
        record(check, "PowerShell process and its redirected native files", shell);
        var redirected = new Execution(shell.exit(), Files.exists(output) ? Files.readAllBytes(output) : new byte[0],
                Files.exists(error) ? Files.readAllBytes(error) : new byte[0], List.of("PowerShell redirected Java stdout/stderr"));
        record(check, "Original redirected bytes", redirected);
        check.same("The direct child JVM control succeeds", 0, direct.exit());
        check.same("The real PowerShell redirection succeeds", 0, shell.exit());
        check.same("The redirected file is strict UTF-8", true, validUtf8(redirected.out()));
        check.same("Redirection preserves the exact original CLI bytes", true, Arrays.equals(direct.out(), redirected.out()));
        check.same("The preserved bytes contain the actual Romanian title", true, utf8(redirected.out()).contains(HEADING));
        check.same("A successful redirected command has no error bytes", 0, redirected.err().length);
    }

    @Test void failedCommandsPreserveUnicodeDiagnosticsAndNeverReportSuccess(Checks check) throws Exception {
        Path orphan = Files.createDirectory(fixture().resolve("fara-proiect · é â î"));
        var noWorkspace = java(orphan, List.of(COVERED));
        record(check, "Invalid Unicode source root", noWorkspace);
        check.same("An invalid workspace returns a failing process exit", true, noWorkspace.exit() != 0);
        check.same("An invalid workspace emits no partial success output", 0, noWorkspace.out().length);
        check.same("Failure stderr is strict UTF-8", true, validUtf8(noWorkspace.err()));
        check.same("The diagnostic preserves the full original Unicode path", true, utf8(noWorkspace.err()).contains(orphan.toString()));

        Path root = fixture();
        Files.writeString(root.resolve("docs/code-quality.md"), "# Calitate\nTitlul cerut lipsește\n", StandardCharsets.UTF_8);
        var missing = java(root, List.of("docs/code-quality.md"));
        record(check, "Missing Romanian citation anchor", missing);
        check.same("A missing citation cannot succeed", true, missing.exit() != 0);
        check.same("No advisory success precedes a failed lookup", 0, missing.out().length);
        check.same("The missing-anchor diagnostic is strict UTF-8", true, validUtf8(missing.err()));
        check.same("The exact missing Romanian heading survives in stderr", true, utf8(missing.err()).contains(HEADING));
    }

    @Test void invalidUtf8InputIsRejectedInsteadOfBeingSilentlyReplaced(Checks check) throws Exception {
        Path root = fixture();
        Files.write(root.resolve("docs/code-quality.md"), new byte[]{(byte) 0xc3, 0x28});
        var result = java(root, List.of("docs/code-quality.md"));
        record(check, "Malformed source document", result);
        check.same("Invalid source bytes fail the process", true, result.exit() != 0);
        check.same("Invalid input cannot produce a covered or qualified result", 0, result.out().length);
        check.same("Encoding failure still has strict UTF-8 diagnostics", true, validUtf8(result.err()));
        check.same("The original decoding failure is retained", true, utf8(result.err()).contains("MalformedInputException"));
    }

    @Test void changedCliCodeRoutesToItsUnicodeProcessContract(Checks check) throws Exception {
        var result = ReleaseRag.inspect(ProjectRoot.locate(), List.of(
                "release-tools/src/main/java/ro/atf/chess/release/rag/ReleaseRag.java",
                "atf-tests/src/test/java/ro/atf/chess/release/rag/RagCliEncodingTest.java"));
        check.same("Both CLI responsibilities have documented owners", List.of(), result.needsReview());
        check.same("CLI changes select actual Unicode process checks", true,
                result.citations().stream().anyMatch(citation -> citation.check().contains("RagCliEncodingTest")));
    }

    private Path fixture() throws IOException {
        Path root = Files.createTempDirectory(folder, "Sah · é â î-");
        Files.createDirectories(root.resolve("release-tools"));
        Files.createDirectories(root.resolve("chess-core"));
        Files.createDirectories(root.resolve("artifacts/releases"));
        Files.createDirectories(root.resolve("docs/feedback"));
        Files.writeString(root.resolve("pom.xml"), "<project/>", StandardCharsets.UTF_8);
        Files.writeString(root.resolve("release-tools/pom.xml"), "<project/>", StandardCharsets.UTF_8);
        Files.writeString(root.resolve("artifacts/releases/index.json"), "{}", StandardCharsets.UTF_8);
        Files.writeString(root.resolve("docs/code-quality.md"), DOCUMENT, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("docs/feedback/README.md"), "# Feedback · Chess Lab\n" + UNICODE + "\n", StandardCharsets.UTF_8);
        return root;
    }

    private List<String> command(Path root, List<String> changed) throws IOException {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        var args = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", executable).toString(),
                "-Xmx64m", "-XX:ActiveProcessorCount=1", "-Dfile.encoding=UTF-8",
                "-Dstdout.encoding=windows-1252", "-Dstderr.encoding=windows-1252", "-Djava.io.tmpdir=" + folder,
                "-cp", System.getProperty("java.class.path"), ReleaseRag.class.getName(), root.toString()));
        args.addAll(changed);
        return args;
    }

    private Execution java(Path root, List<String> changed) throws Exception { return execute(command(root, changed)); }

    private Execution execute(List<String> command) throws Exception {
        Path out = Files.createTempFile(folder, "stdout-", ".bin"), err = Files.createTempFile(folder, "stderr-", ".bin");
        var builder = new ProcessBuilder(command).directory(folder.toFile()).redirectOutput(out.toFile()).redirectError(err.toFile());
        for (String name : List.of("JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS", "_JAVA_OPTIONS")) builder.environment().remove(name);
        var process = builder.start();
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("RAG CLI process did not terminate: " + command);
        }
        return new Execution(process.exitValue(), Files.readAllBytes(out), Files.readAllBytes(err), List.copyOf(command));
    }

    private static void record(Checks check, String label, Execution result) {
        check.evidence(label, "command=" + result.command() + "\nexit=" + result.exit()
                + "\nstdout base64=" + Base64.getEncoder().encodeToString(result.out())
                + "\nstderr base64=" + Base64.getEncoder().encodeToString(result.err())
                + "\nstdout (display only)=" + new String(result.out(), StandardCharsets.UTF_8)
                + "\nstderr (display only)=" + new String(result.err(), StandardCharsets.UTF_8));
    }

    private static boolean validUtf8(byte[] bytes) {
        try { utf8(bytes); return true; } catch (CharacterCodingException invalid) { return false; }
    }

    private static String utf8(byte[] bytes) throws CharacterCodingException {
        return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String quote(String value) { return "'" + value.replace("'", "''") + "'"; }
    private record Execution(int exit, byte[] out, byte[] err, List<String> command) { }
}
