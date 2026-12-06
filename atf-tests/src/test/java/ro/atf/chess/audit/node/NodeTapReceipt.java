package ro.atf.chess.audit.node;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reads the assertion evidence and matching case receipts from a native Node TAP run. */
public final class NodeTapReceipt {
    private static final String ASSERTION = "# ATF_ASSERT ";
    private static final ObjectMapper JSON = new ObjectMapper();

    private NodeTapReceipt() { }

    public static List<JsonNode> read(String tap, String run, Set<String> expectedCases) throws IOException {
        var rows = new ArrayList<JsonNode>();
        var counts = new HashMap<String, Integer>();
        var passed = new HashSet<String>();
        boolean complete = false;
        for (String line : tap.split("\\R")) {
            if (line.startsWith("not ok ") || line.startsWith("Bail out!")) {
                throw new IllegalArgumentException("The native TAP run reported failure or a bailout");
            }
            if (line.startsWith("ok ")) {
                String prefix = "ok " + (passed.size() + 1) + " - ";
                if (complete || !line.startsWith(prefix) || !passed.add(line.substring(prefix.length()))) {
                    throw new IllegalArgumentException("Unexpected or duplicate native TAP case verdict");
                }
            }
            if (line.startsWith("1..")) {
                if (complete || !line.equals("1.." + expectedCases.size()) || !passed.equals(expectedCases)) {
                    throw new IllegalArgumentException("Native TAP plan does not match the completed case inventory");
                }
                complete = true;
            }
            if (!line.startsWith(ASSERTION)) continue;
            if (complete) throw new IllegalArgumentException("Native assertion evidence follows the final TAP plan");

            var row = JSON.readTree(line.substring(ASSERTION.length()).replaceAll("\\\\([\\\\#])", "$1"));
            String name = row.path("case").asText();
            int next = counts.getOrDefault(name, 0) + 1;
            if (row.path("schema").asInt() != 1 || !run.equals(row.path("runId").asText()) || !expectedCases.contains(name)
                    || !row.path("index").isIntegralNumber() || row.path("index").asInt() != next
                    || !row.path("expected").isTextual() || !row.path("actual").isTextual() || !row.path("passed").isBoolean()
                    || !row.path("name").isTextual() || !row.path("location").isTextual() || row.path("location").asText().isBlank()) {
                throw new IllegalArgumentException("Foreign, missing or duplicate assertion evidence");
            }
            rows.add(row);
            counts.put(name, next);
        }
        if (!complete || !counts.keySet().equals(expectedCases)) {
            throw new IllegalArgumentException("A required native case has no assertion evidence or did not pass");
        }
        return List.copyOf(rows);
    }
}
