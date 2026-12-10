package ro.atf.chess.web.evidence;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class WebPublicationRequestTest {
    @TempDir Path folder;

    @Test void actualTrackedRequestPassesTheProductionNodeParser(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        var result = parse(root.resolve("web/publication.request"));
        check.evidence("Actual production publication parser", result.output());
        check.same("The tracked publication request is accepted before push", 0, result.exit());
        check.same("The parser emits exactly the two identified Git inputs", true,
                result.output().matches("site_commit=[0-9a-f]{40}\\nmanifest_sha256=[0-9a-f]{64}\\n"));
    }

    @Test void lineEndingsPassButExtraRowsAndWrongIdentitiesFail(Checks check) throws Exception {
        String original = "SITE_COMMIT=" + "1".repeat(40) + "\nMANIFEST_SHA256=" + "2".repeat(64) + "\n";
        for (String accepted : List.of(original, original.replace("\n", "\r\n"), original.stripTrailing())) {
            check.same("Exactly two identified lines are portable across LF/CRLF", 0, parse(write(accepted)).exit());
        }
        for (String rejected : List.of(original + "\n", original + "SITE_COMMIT=" + "3".repeat(40) + "\n",
                original.replace("MANIFEST_SHA256=", "MANIFEST_SHA256=x"), original.replace("SITE_COMMIT=", "SITE_COMMIT=G"))) {
            var result = parse(write(rejected));
            check.same("Extra rows, duplicates and malformed identities cannot trigger publication", true, result.exit() != 0);
            check.same("The production parser retains its actionable diagnostic", true,
                    result.output().contains("exactly one site commit and manifest SHA-256"));
        }
    }

    private Path write(String text) throws Exception {
        return Files.writeString(Files.createTempFile(folder, "request-", ".txt"), text, StandardCharsets.UTF_8);
    }

    private Result parse(Path input) throws Exception {
        var output = Files.createTempFile(folder, "node-", ".txt");
        var parser = ProjectRoot.locate().resolve("web/scripts/validate-publication-request.mjs");
        var process = new ProcessBuilder("node", parser.toString(), input.toString())
                .redirectErrorStream(true).redirectOutput(output.toFile()).start();
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IllegalStateException("The publication parser did not finish");
        }
        return new Result(process.exitValue(), Files.readString(output, StandardCharsets.UTF_8));
    }

    private record Result(int exit, String output) { }
}
