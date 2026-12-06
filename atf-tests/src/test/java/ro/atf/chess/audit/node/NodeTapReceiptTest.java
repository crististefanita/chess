package ro.atf.chess.audit.node;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class NodeTapReceiptTest {
    private static final String CASE = "test move";
    private static final String PASS = "ok 1 - " + CASE + "\n";
    private static final String PLAN = "1..1\n";
    private static final String RUN = "reference-run";
    private static final String ASSERT = """
            # ATF_ASSERT {"schema":1,"runId":"reference-run","case":"test move","index":1,"name":"original",
            "location":"probe.test.mjs:4","expected":"a\\#b","actual":"a\\#b","passed":true}
            """.replace(",\n", ",");

    @Test void preservesOrderedRawVerdictsAndNoInputBehavior(Checks check) throws IOException {
        String second = ASSERT.replace("\"index\":1", "\"index\":2").replace("\"passed\":true", "\"passed\":false");
        var rows = NodeTapReceipt.read("TAP version 13\n" + PASS + ASSERT + second + PLAN, RUN, Set.of(CASE));
        check.same("Original assertion order is retained", List.of(1, 2),
                rows.stream().map(row -> row.path("index").asInt()).toList());
        check.same("A native failure remains false with identical displayed values", List.of(true, false),
                rows.stream().map(row -> row.path("passed").asBoolean()).toList());
        check.same("TAP escaping is decoded exactly once", List.of("a#b", "a#b"),
                rows.stream().map(row -> row.path("actual").asText()).toList());
        List<JsonNode> empty = NodeTapReceipt.read("TAP version 13\n1..0\n", RUN, Set.of());
        check.same("An undeclared empty inventory remains empty", List.of(), empty);
        check.rejects("A planned case needs original assertions", IllegalArgumentException.class,
                () -> NodeTapReceipt.read(PASS + PLAN, RUN, Set.of(CASE)));
    }

    @Test void rejectsIndependentReceiptIdentityAndFieldDrift(Checks check) {
        var changes = Map.ofEntries(
                Map.entry("\"schema\":1", "\"schema\":2"),
                Map.entry("\"runId\":\"reference-run\"", "\"runId\":\"other\""),
                Map.entry("\"case\":\"test move\"", "\"case\":\"another\""),
                Map.entry("\"index\":1", "\"index\":\"1\""),
                Map.entry("\"index\":1,", "\"index\":2,"),
                Map.entry("\"expected\":\"a\\#b\"", "\"expected\":1"),
                Map.entry("\"actual\":\"a\\#b\"", "\"actual\":true"),
                Map.entry("\"passed\":true", "\"passed\":\"true\""),
                Map.entry("\"name\":\"original\"", "\"name\":null"),
                Map.entry("\"location\":\"probe.test.mjs:4\"", "\"location\":[]"),
                Map.entry("\"location\":\"probe.test.mjs:4\",", "\"location\":\" \","));
        for (var entry : new java.util.TreeMap<>(changes).entrySet()) {
            String selector = entry.getKey();
            String changed = ASSERT.replace(selector, entry.getValue());
            check.same("Fixture changes exactly the intended field " + selector, true, !changed.equals(ASSERT));
            check.rejects("Wrong original Node field detected " + selector, IllegalArgumentException.class,
                    () -> NodeTapReceipt.read(PASS + changed + PLAN, RUN, Set.of(CASE)));
        }
    }

    @Test void rejectsIncompleteOrContradictoryTapVerdicts(Checks check) {
        var completeCases = Set.of(CASE);
        for (var entry : new java.util.TreeMap<>(Map.of(
                "Missing plan", PASS + ASSERT,
                "Fewer completed cases than the plan", PASS + ASSERT + "1..2\n",
                "Repeated case status", PASS + PASS + ASSERT + PLAN,
                "Conflicting case status", PASS + "not " + PASS + ASSERT + PLAN,
                "Unexpected case number", "ok 2 - " + CASE + "\n" + ASSERT + PLAN,
                "Bailout after a successful case", PASS + ASSERT + PLAN + "Bail out! stopped\n",
                "Repeated plan", PASS + ASSERT + PLAN + PLAN)).entrySet()) {
            check.rejects(entry.getKey() + " cannot qualify a native run", IllegalArgumentException.class,
                    () -> NodeTapReceipt.read(entry.getValue(), RUN, completeCases));
        }
    }

    @Test void requiresBothNativeCaseAndAssertionInventory(Checks check) {
        check.rejects("Good assertion rows cannot stand in for the native TAP case", IllegalArgumentException.class,
                () -> NodeTapReceipt.read("not " + PASS + ASSERT + PLAN, RUN, Set.of(CASE)));
        check.rejects("Unexpected passed case invalidates otherwise complete evidence", IllegalArgumentException.class,
                () -> NodeTapReceipt.read(PASS + "ok 2 - extra case\n" + ASSERT + "1..2\n", RUN, Set.of(CASE)));
        check.rejects("Two assertion rows cannot reuse an index", IllegalArgumentException.class,
                () -> NodeTapReceipt.read(PASS + ASSERT + ASSERT + PLAN, RUN, Set.of(CASE)));
    }
}
