package ro.atf.chess.engine.hard.search;

import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeUnpinnedOrderingTest {
    private static final String STUDY = "/native-hard-unpinned-order.yaml";
    private static final Pattern VERSION_HEADING = Pattern.compile("(?m)^#{2,6}\\s+[^\\r\\n]*\\b\\d+\\.\\d+\\.\\d+\\b[^\\r\\n]*");

    @Test void bothAllowancesPreserveRookControlsAndAdvancedAccounting(Checks check) throws IOException {
        var study = read();
        var ids = new HashSet<String>();
        var report = new ArrayList<String>();
        var slots = new HashMap<String, Set<String>>();
        String accepted = study.required("selected").asText();
        int rook = 0;
        for (var item : study.required("positions")) {
            String id = item.required("id").asText();
            check.same("Every frozen position is distinct", true, ids.add(id));
            String role = item.required("partition").asText();
            if ("rook-control".equals(role)) rook++;
            if ("fresh".equals(role)) {
                var board = ChessPosition.fromFen(item.required("fen").asText());
                String color = board.turn() == ChessPosition.Side.WHITE ? "w" : "b";
                check.same("The FEN retains its frozen mover color", item.required("color").asText(), color);
                slots.computeIfAbsent(item.required("family").asText(), ignored -> new HashSet<>()).add(color);
            }
            for (var budget : item.required("budgets").properties()) {
                var modes = budget.getValue();
                var current = modes.required("live");
                var selected = modes.required(accepted);
                var hard = selected.required("hard");
                int limit = budget.getKey().equals("fixed") ? 100_000 : 200_000;
                for (var arm : modes.properties()) {
                    check.same(id + " stays within the " + budget.getKey() + " allowance under " + arm.getKey(),
                            true, arm.getValue().required("hard").required("nodes").asInt() <= limit);
                    check.same(id + " preserves Advanced move and work under " + arm.getKey(),
                            current.required("advanced"), arm.getValue().required("advanced"));
                }
                if ("rook-control".equals(role)) {
                    var before = current.required("hard");
                    check.same(id + " retains the accepted rook root", before.required("move"), hard.required("move"));
                    check.same(id + " retains the completed rook horizon", true,
                            hard.required("depth").asInt() >= before.required("depth").asInt());
                }
            }
        }
        check.same("The historical rook control set remains complete", 14, rook);
        check.same("The holdout contains ten new families", 10, slots.size());
        for (var entry : slots.entrySet()) check.same(entry.getKey() + " includes both colors", Set.of("w", "b"), entry.getValue());
        for (var arm : study.required("summary").properties()) {
            report.add(arm.getKey() + " · " + arm.getValue());
        }
        check.evidence("Fixed and adaptive root coverage", String.join("\n", report));
    }

    @Test void coldOracleChecksTheExactMovesAcrossBothHorizons(Checks check) throws IOException {
        var study = read();
        var identity = study.required("identity");
        var grades = new HashMap<String, JsonNode>();
        var report = new ArrayList<String>();
        for (var entry : study.required("oracle")) {
            String id = entry.required("id").asText();
            check.same("A position has one original oracle record", null, grades.put(id, entry));
            var fen = entry.path("fen").asText(null);
            var history = entry.required("history");
            var horizons = new ArrayList<Integer>();
            for (var phase : entry.required("phases")) {
                int depth = phase.required("h").asInt();
                horizons.add(depth);
                validate(identity, phase.required("free"), history, fen, depth, null);
                for (var alternative : phase.required("roots").properties()) {
                    validate(identity, alternative.getValue(), history, fen, depth, alternative.getKey());
                }
            }
            check.same(id + " has both cold horizons", List.of(17, 19), horizons);
        }
        for (var item : study.required("positions")) {
            if (!"fresh".equals(item.required("partition").asText())) continue;
            String id = item.required("id").asText();
            var oracle = Objects.requireNonNull(grades.get(id)).required("phases");
            var modesByBudget = item.required("budgets");
            if ("dutch".equals(item.required("family").asText())) {
                String fixed = modesByBudget.required("fixed").required("live").required("hard").required("move").asText();
                String adaptive = modesByBudget.required("adaptive").required("live").required("hard").required("move").asText();
                for (var phase : oracle) {
                    var roots = phase.required("roots");
                    double loss = roots.required(fixed).required("expectedPermille").asDouble()
                            - roots.required(adaptive).required("expectedPermille").asDouble();
                    check.same(id + " reproduces the observed adaptive loss at H" + phase.required("h").asInt(),
                            true, loss >= 150);
                }
            }

            for (var budget : item.required("budgets").properties()) {
                var modes = budget.getValue();
                String live = modes.required("live").required("hard").required("move").asText();
                for (var candidate : modes.properties()) {
                    String move = candidate.getValue().required("hard").required("move").asText();
                    var deltas = new ArrayList<Double>();
                    for (var phase : oracle) {
                        var roots = phase.required("roots");
                        deltas.add(roots.required(move).required("expectedPermille").asDouble()
                                - roots.required(live).required("expectedPermille").asDouble());
                    }
                    report.add(id + " · " + budget.getKey() + " · " + candidate.getKey() + " · Δ " + deltas + "‰");
                }
            }
        }
        check.evidence("Fixed Stockfish 19 horizons and WDL differences", String.join("\n", report));
    }

    @Test
    @Tag("governance")
    void theCalibrationGuideLeavesEditionHistoryWithTheEvidenceOwner(Checks check) throws IOException {
        var guide = Files.readString(ProjectRoot.locate().resolve("docs/board/ai-quality.md"));
        check.same("The algorithm guide has no edition-specific match headings", List.of(),
                VERSION_HEADING.matcher(guide).results().map(MatchResult::group).toList());
        check.same("The reference rating still has an executable input", true, guide.contains("ai-anchor-observations.yaml"));
        check.same("The guide points to the runnable paired protocol", true, guide.contains("../testing/hard-ab-elo.md#"));
        check.same("A dated edition heading would be detected", true, VERSION_HEADING.matcher("### Retest 0.7.0").find());
    }

    private static JsonNode read() throws IOException {
        try (var input = NativeUnpinnedOrderingTest.class.getResourceAsStream(STUDY)) {
            return LearningGameAudit.mapper().readTree(Objects.requireNonNull(input));
        }
    }

    private static void validate(JsonNode identity, JsonNode receipt, JsonNode history, String fen, int depth, String root) {
        var request = (ObjectNode) receipt.required("query").deepCopy();
        request.set("history", history);
        if (fen == null) request.remove("initialFen");
        else request.put("initialFen", fen);
        request.put("depth", depth).put("root", root);
        StockfishStudyAudit.validate(request, identity, receipt);
    }
}
