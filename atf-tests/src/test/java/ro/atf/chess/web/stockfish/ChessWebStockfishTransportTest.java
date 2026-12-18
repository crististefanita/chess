package ro.atf.chess.web.stockfish;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.web.evidence.parity.ChessWebParityPublication;
import atf.testkit.AtfComponentTest;
import ro.atf.chess.audit.node.NodeComponentRun;
import ro.atf.chess.audit.node.NodeTapReceipt;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/** Imports original Node assertion verdicts and values; TAP test counts alone cannot qualify a run. */
@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class ChessWebStockfishTransportTest {
    @TempDir Path output;
    static final List<String> SCRIPTS = List.of("web/tests/stockfish/stockfish-client.test.mjs", "web/tests/stockfish/stockfish-broker.test.mjs", "web/tests/stockfish/stockfish-analysis.test.mjs", "web/tests/stockfish/stockfish-presentation.test.mjs", "web/tests/stockfish/stockfish-journal.test.mjs");

    @Test void nativeNodeAssertionsAreAuditableInExtent(Checks c) throws Exception {
        Path root = ProjectRoot.locate(); String run = UUID.randomUUID().toString();
        var scripts = SCRIPTS;
        var inventory = new LinkedHashSet<String>();
        var pattern = Pattern.compile("(?m)^test\\('([^']+)'[,)]");
        for (String script : scripts) {
            var names = pattern.matcher(Files.readString(root.resolve(script)));
            while (names.find()) if (!inventory.add(names.group(1))) throw new IllegalArgumentException("Duplicate native case name");
        }
        c.same("The native transport inventory retains all 44 fixtures", 44, inventory.size());
        var invocation = new NodeComponentRun.Invocation(scripts, Map.of(), Duration.ofSeconds(60));
        var tap = NodeComponentRun.run(c, root, invocation, output.resolve("transport.tap"), run,
                "Native runner completes within its bounded timeout", "Original Node process exit");
        var rows = NodeTapReceipt.read(tap, run, inventory);
        c.same("Native assertion evidence is nonempty", true, !rows.isEmpty());
        for (var row : rows) c.observed(row.get("case").asText() + " · " + row.get("name").asText()
                + " · " + row.get("location").asText(), row.get("expected").asText(), row.get("actual").asText(), row.get("passed").booleanValue());
    }

    @Test
    @Tag("external-receipt")
    @EnabledIfSystemProperty(named = "chess.stockfish.bundle", matches = ".+")
    void compiledPortsRunTheRealShippedEngine(Checks c) throws Exception {
        String run = UUID.randomUUID().toString(); Path log = output.resolve("compiled-stockfish.tap");
        var invocation = new NodeComponentRun.Invocation(List.of("web/tests/stockfish/stockfish-integration.test.mjs"),
                Map.of("J7_STOCKFISH_BUNDLE", System.getProperty("chess.stockfish.bundle")), Duration.ofSeconds(210));
        var tap = NodeComponentRun.run(c, ProjectRoot.locate(), invocation, log, run,
                "Real compiled Web integration completes", "Real WASM runner exits successfully");
        for (var row : NodeTapReceipt.read(tap, run, Set.of("Compiled Web ports use the real pinned WASM for hints, openings and persisted review")))
            c.observed(row.get("case").asText() + " · " + row.get("name").asText() + " · " + row.get("location").asText(),
                    row.get("expected").asText(), row.get("actual").asText(), row.get("passed").booleanValue());
    }

    @Test void refusesForeignEmptyAndReplacedReceipts(Checks c) throws Exception {
        String row = "# ATF_ASSERT {\"schema\":1,\"runId\":\"run\",\"case\":\"fixture\",\"index\":1,\"name\":\"comparison\",\"location\":\"fixture.test.mjs:4\",\"expected\":\"a\\#b\",\"actual\":\"a\\#b\",\"passed\":true}";
        String good = "ok 1 - fixture\n" + row + "\n1..1\n";
        c.same("TAP hash escaping is decoded once", "a#b", NodeTapReceipt.read(good, "run", Set.of("fixture")).get(0).get("actual").asText());
        for (String bad : List.of("ok 1 - fixture", good.replace("\"run\"", "\"other\""), good.replace("\n1..1\n", "\n" + row + "\n1..1\n"),
                good.replace("\"index\":1", "\"index\":2"), good.replace("\"passed\":true", "\"passed\":\"true\"")))
            c.rejects("No zero-assertion or substituted green receipt", IllegalArgumentException.class, () -> NodeTapReceipt.read(bad, "run", Set.of("fixture")));
        var falseRow = NodeTapReceipt.read(good.replace("\"passed\":true", "\"passed\":false"), "run", Set.of("fixture")).get(0);
        c.same("A native failure is never recomputed from matching display strings", false, falseRow.get("passed").booleanValue());
    }

    @Test void manifestIncludesNestedVendorBytes(Checks c) throws Exception {
        Path runtime = output.resolve("runtime"); Files.createDirectories(runtime.resolve("stockfish"));
        Files.writeString(runtime.resolve("engine.mjs"), "engine\n");
        Path wasm = runtime.resolve("stockfish/engine.wasm"); Files.write(wasm, new byte[]{0, 97, 115, 109});
        String expected = "03b14f5e9e1ccd6ae0b2fe8c476c7e5da45f7ab1e4a4ba16a82a774862c3a2a5";
        c.same("The independently computed manifest includes the relative nested path and its complete bytes", expected,
                ChessWebParityPublication.runtimeDigest(runtime));
        Files.write(wasm, new byte[]{0, 97, 115, 109, 1});
        c.same("A substituted nested binary changes the runtime identity", false, expected.equals(ChessWebParityPublication.runtimeDigest(runtime)));
        Files.write(wasm, new byte[]{0, 97, 115, 109});
        c.same("Restoring the same bytes restores the same identity", expected, ChessWebParityPublication.runtimeDigest(runtime));
    }
}
