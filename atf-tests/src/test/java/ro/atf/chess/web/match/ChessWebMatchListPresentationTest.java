package ro.atf.chess.web.match;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.web.evidence.match.ChessWebMatchListPlaywrightE2e;
import atf.testkit.AtfComponentTest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class ChessWebMatchListPresentationTest {
    @TempDir Path output;

    @Test void loopbackSiteServesWasmAsBinary(Checks check) throws Exception {
        byte[] wasm = {0, 97, 115, 109, 1, 0, 0, 0};
        Files.write(output.resolve("engine.wasm"), wasm);
        try (var site = ChessWebMatchListPlaywrightE2e.SiteServer.start(output); var client = HttpClient.newHttpClient()) {
            var asset = URI.create(site.url()).resolve("engine.wasm");
            var response = client.send(HttpRequest.newBuilder(asset).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
            check.same("The loopback host serves the WASM asset", 200, response.statusCode());
            check.same("WebAssembly streaming receives the exact MIME type", "application/wasm",
                    response.headers().firstValue("Content-Type").orElse(""));
            check.same("The loopback host preserves the WASM bytes", true, java.util.Arrays.equals(wasm, response.body()));
        }
    }

    @Test void opponentLabelsAreCompleteBeforeEitherMenuRenders(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        var log = output.resolve("match-list-row.tap");
        var process = new ProcessBuilder(System.getProperty("chess.web.node", "node"), "--test", "--test-reporter=tap",
                root.resolve("web/tests/match/state/match-list-row.test.mjs").toString())
                .directory(root.toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        boolean completed = process.waitFor(30, TimeUnit.SECONDS);
        if (!completed) process.destroyForcibly();
        String transcript = Files.readString(log);
        check.same("Browser-independent list labels finish", true, completed);
        check.same("Every AI level and both languages pass", 0, completed ? process.exitValue() : -1);
        check.same("A malformed AI level cannot silently leave stale rows", true,
                transcript.contains("A malformed saved AI level fails explicitly"));
    }
}
