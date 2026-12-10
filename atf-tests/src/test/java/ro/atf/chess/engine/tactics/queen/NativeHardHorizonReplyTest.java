package ro.atf.chess.engine.tactics.queen;

import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.engine.stockfish.StudyFen;
import ro.atf.chess.position.ChessPosition;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardHorizonReplyTest {
    @Test void exactH5LinesReplayBothRepliesAndTheirNominalLeaves(Checks c) throws IOException {
        var proof = proof();
        var families = new HashMap<String, Set<String>>();
        var evidence = new ArrayList<String>();
        int decisive = 0;
        int leaves = 0;
        for (var row : proof.required("rows")) {
            if (!row.has("branch")) continue;
            String id = row.required("id").asText();
            families.computeIfAbsent(row.required("family").asText(), ignored -> new HashSet<>()).add(row.required("color").asText());
            var history = strings(row.required("history"));
            String initial = row.path("initialFen").asText("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
            var quiet = row.required("branch").required("quiet");
            var capture = row.required("branch").required("capture");
            for (var reply : List.of(quiet, capture)) {
                var moves = strings(reply.required("history"));
                c.same(id + " preserves the same legal prefix", history, moves.subList(0, history.size()));
                c.same(id + " preserves the same root", row.required("replies").required("root").asText(), moves.get(history.size()));
                c.same(id + " forces the named reply", reply.required("move").asText(), moves.get(history.size() + 1));
                String fen = StudyFen.replay(initial, moves.stream().map(ChessPosition.Move::fromUci).toList());
                c.same(id + " replays its exact H5 leaf", reply.required("leafFen").asText(), fen);
                c.same(id + " stops at the common nominal horizon", 5, moves.size() - history.size());
                c.same(id + " backs up the defender-relative static score", reply.required("staticScore").asInt(), reply.required("score").asInt());
                c.same(id + " binds the defender perspective at the leaf", true, reply.required("defenderToMove").asBoolean());
                leaves++;
            }
            double d17 = expected(quiet.required("oracle").get(0)) - expected(capture.required("oracle").get(0));
            double d19 = expected(quiet.required("oracle").get(1)) - expected(capture.required("oracle").get(1));
            if (Math.abs(d17) >= 150 && Math.abs(d19) >= 150 && Math.signum(d17) == Math.signum(d19)) {
                decisive++;
                c.same(id + " agrees on the reply order at both Stockfish horizons", (int) Math.signum(d17),
                        Integer.signum(quiet.required("score").asInt() - capture.required("score").asInt()));
            }
            evidence.add(id + " · reply Δ E at H17/H19 " + d17 + " / " + d19 + "‰ · native H5 Δ "
                    + row.required("nativeDifference").asInt() + " cp");
        }
        c.same("Eight independent families are replayed in both colors", 8L,
                families.values().stream().filter(colors -> colors.equals(Set.of("b", "w"))).count());
        c.same("All 32 forensic leaves are in the fixture", 32, leaves);
        c.same("Eight decisive reply orders agree", 8, decisive);
        c.evidence("Position-level reply comparison at a common H5", String.join("\n", evidence));
    }

    @Test void fullBudgetComparisonRejectsTheGuardRegressionAndPreservesRooks(Checks c) throws IOException {
        var proof = proof();
        int rooks = 0;
        int losses = 0;
        for (var row : proof.required("rows")) {
            boolean rook = row.required("partition").asText().equals("rook-control");
            if (rook) rooks++;
            for (String mode : List.of("fixed", "adaptive")) {
                var result = row.required("budgets").required(mode);
                var live = result.required("live");
                var parent = result.required("parent");
                int cap = mode.equals("fixed") ? 100_000 : 200_000;
                c.same("Native respects the shared " + mode + " allowance", true,
                        live.required("nodes").asInt() <= cap && parent.required("nodes").asInt() <= cap);
                c.same("Advanced accounting is retained in the " + mode + " matrix", result.required("advancedReference"), result.required("advanced"));
                if (rook) c.same("Rook control preserves the complete result at " + mode, parent, live);
                else if (row.required("guard").required(mode).get(0).asDouble() <= -150
                        && row.required("guard").required(mode).get(1).asDouble() <= -150) losses++;
            }
        }
        c.same("All 14 full rook decisions are retained", 14, rooks);
        c.same("The guarded decision regresses in both colors at both budgets", 4, losses);
        c.same("The positional gate blocks the Elo duel", "REJECTED_REGRESSION", proof.required("verdict").asText());
        c.evidence("Frozen position gate and verdict", proof.required("summary").toString());
    }

    @Test void adverseRootChangesKeepTheOriginalStockfishPhases(Checks c) throws IOException {
        var proof = proof();
        int exact = 0;
        for (var item : proof.required("witness")) {
            var id = item.required("id").asText();
            JsonNode row = null;
            for (var candidate : proof.required("rows")) {
                if (id.equals(candidate.required("id").asText())) row = candidate;
            }
            if (row == null) throw new IllegalStateException("Missing root context " + id);
            var fixed = row.required("budgets").required("fixed");
            for (var phase : item.required("phases")) {
                int depth = phase.required("h").asInt();
                for (String side : List.of("live", "parent")) {
                    String move = fixed.required(side).required("move").asText();
                    var receipt = (ObjectNode) phase.required("roots").required(move).deepCopy();
                    receipt.put("fen", row.required("fen").asText()).set("identity", proof.required("identity"));
                    var expected = (ObjectNode) receipt.required("query").deepCopy();
                    expected.set("history", row.required("history"));
                    expected.put("root", move).put("depth", depth);
                    StockfishStudyAudit.validate(expected, proof.required("identity"), receipt);
                    exact++;
                }
            }
        }
        c.same("Both colors, both roots and H17/H19 are backed by exact cold UCI", 8, exact);
    }

    private static double expected(JsonNode row) {
        var wdl = row.required("wdl");
        if (wdl.get(0).asInt() + wdl.get(1).asInt() + wdl.get(2).asInt() != 1000) {
            throw new IllegalArgumentException("Invalid WDL");
        }
        return wdl.get(0).asInt() + wdl.get(1).asInt() / 2.0;
    }

    private static List<String> strings(JsonNode nodes) {
        var values = new ArrayList<String>();
        for (var node : nodes) values.add(node.asText());
        return values;
    }

    private static JsonNode proof() throws IOException {
        try (var in = NativeHardHorizonReplyTest.class.getResourceAsStream("/native-hard-h5-replies.yaml")) {
            return LearningGameAudit.mapper().readTree(Objects.requireNonNull(in));
        }
    }
}
