package ro.atf.chess.release.rag;

import ro.atf.chess.testsupport.ProjectRoot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.audit.node.NodeComponentRun;
import ro.atf.chess.audit.node.NodeTapReceipt;
import ro.atf.chess.release.rag.ReleaseRag;

/** Opt-in audit of the actual graph on its locked external Node runtime. */
@Tag("advisory-evidence")
@EnabledIfSystemProperty(named = "chess.langgraph.dir", matches = ".+")
@ExtendWith(ExtentAudit.class)
public class RagLangGraphPilotAudit {
    @TempDir Path output;

    @Test void importsOriginalAssertionsFromTheAdvisoryGraph(Checks checks) throws Exception {
        Path root = ProjectRoot.locate();
        var route = ReleaseRag.inspect(root, List.of("release-tools/langgraph/pilot.mjs"));
        checks.same("The edition routes the pilot to its advisory owner", List.of("release-tools/langgraph/pilot.mjs"), route.covered());
        checks.same("The advisory citation names the optional audit", true,
                route.citations().stream().anyMatch(citation -> citation.check().contains("RagLangGraphPilotAudit")));
        Path source = root.resolve("release-tools/langgraph");
        Path runtime = Path.of(System.getProperty("chess.langgraph.dir")).toRealPath();
        checks.same("The opt-in runtime stays outside the reviewed checkout", false, runtime.startsWith(root.toRealPath()));
        for (String file : List.of("pilot.mjs", "pilot.test.mjs", "package.json", "package-lock.json")) {
            checks.same("The staged " + file + " has the reviewed bytes", -1L, Files.mismatch(source.resolve(file), runtime.resolve(file)));
        }
        var names = Pattern.compile("(?m)^test\\('([^']+)'").matcher(Files.readString(source.resolve("pilot.test.mjs")));
        var inventory = new LinkedHashSet<String>();
        while (names.find()) checks.same("The pilot case name is unique: " + names.group(1), true, inventory.add(names.group(1)));
        String run = UUID.randomUUID().toString();
        var invocation = new NodeComponentRun.Invocation(List.of(runtime.resolve("pilot.test.mjs").toString()),
                Map.of("CHESS_ASSERTIONS_MODULE", root.resolve("web/tests/support/atf-node.mjs").toString()), Duration.ofSeconds(60));
        String tap = NodeComponentRun.run(checks, root, invocation, output.resolve("pilot.tap"), run,
                "The advisory graph finishes offline", "Original Node process exit");
        for (var row : NodeTapReceipt.read(tap, run, inventory)) {
            checks.observed(row.get("case").asText() + " · " + row.get("name").asText(),
                    row.get("expected").asText(), row.get("actual").asText(), row.get("passed").booleanValue());
        }
    }
}
