package ro.atf.chess.engine.tactics.queen;

import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.engine.stockfish.StudyFen;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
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
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardRecaptureTransferTest {
    @Test
    void realGameStartsKeepTwoLegalCapturesAndTheirColorPairs(Checks check) throws IOException {
        var proof = read();
        var games = new HashSet<String>();
        var pairs = new HashMap<String, Set<String>>();
        for (var item : proof.required("positions")) {
            if (!eligible(item)) continue;
            var id = item.required("id").asText();
            var history = history(item);
            var origin = initial(item);
            var match = ChessMatch.fromPosition(ChessPosition.fromFen(origin),
                    new MatchSetup(ChessPosition.Side.WHITE, MatchSetup.Level.HARD, false));
            for (var move : history) match = match.play(move);
            var board = match.position();
            var color = board.turn() == ChessPosition.Side.WHITE ? "w" : "b";
            check.same(id + " retains a position in progress", ChessMatch.Result.IN_PROGRESS, match.result());
            check.same(id + " reproduces its exact FEN", item.required("fen").asText(), StudyFen.replay(origin, history));
            check.same(id + " retains the recorded mover", item.required("color").asText(), color);
            check.same(id + " activates the actual Native root predicate", true,
                    TacticalAnalysis.hasContestedAdvancedPawn(board, board.legalMoves()));
            for (var witness : item.required("witness")) {
                var pawn = Move.fromUci(witness.required("pawn").asText());
                var queen = Move.fromUci(witness.required("queen").asText());
                check.same("The pawn and queen reach the same legal opposing-pawn target", true,
                        pawn.to() == queen.to() && board.legalMoves().containsAll(List.of(pawn, queen))
                                && board.pieceAt(pawn.from()).kind() == ChessPosition.Kind.PAWN
                                && board.pieceAt(queen.from()).kind() == ChessPosition.Kind.QUEEN
                                && board.pieceAt(pawn.to()).kind() == ChessPosition.Kind.PAWN);
            }
            games.add(item.required("source").required("gameSha256").asText());
            pairs.computeIfAbsent(item.required("family").asText(), key -> new HashSet<>()).add(color);
        }
        check.same("Sixteen source games define sixteen independent families", 16, games.size());
        check.same("Both colors of each source game stay in the same family", 16L,
                pairs.values().stream().filter(colors -> colors.equals(Set.of("w", "b"))).count());
    }

    @Test
    void compareTheGuardInsideEachBudgetAndRetainTheRookControls(Checks check) throws IOException {
        var proof = read();
        var evidence = new ArrayList<String>();
        for (String mode : List.of("fixed", "adaptive")) {
            int cap = mode.equals("fixed") ? 100_000 : 200_000;
            int activations = 0;
            int changed = 0;
            int improvements = 0;
            int controls = 0;
            int largeLosses = 0;
            for (var item : proof.required("positions")) {
                String id = item.required("id").asText();
                var cell = item.required("budgets").required(mode);
                var live = cell.required("live");
                var parent = cell.required("parent");
                var advanced = cell.required("advanced");
                check.same(id + " " + mode + " preserves Advanced choice and accounting", advanced.required("parent"), advanced.required("live"));
                check.same(id + " stays inside the same " + mode + " allowance", true,
                        live.required("nodes").asInt() <= cap && parent.required("nodes").asInt() <= cap);
                if (!eligible(item)) {
                    controls++;
                    check.same(id + " retains the entire rook decision at " + mode, parent, live);
                    check.same(id + " leaves the guard inactive in the rook control", 0, cell.required("frontierSelections").asInt());
                    continue;
                }
                if (cell.required("frontierSelections").asInt() > 0) activations++;
                var liveMove = live.required("move").asText();
                var parentMove = parent.required("move").asText();
                if (!liveMove.equals(parentMove)) changed++;
                var differences = new ArrayList<Double>();
                var depths = new ArrayList<Integer>();
                for (var oracle : item.required("oracle")) {
                    int h = oracle.required("h").asInt();
                    depths.add(h);
                    var roots = oracle.required("roots");
                    double gain = expected(roots.required(liveMove), h) - expected(roots.required(parentMove), h);
                    differences.add(gain);
                }
                check.same(id + " has cold exact forced scores at both horizons", List.of(17, 19), depths);
                if (differences.stream().allMatch(gain -> gain > 0)) improvements++;
                int loss = proof.required("gate").required("largeLossPermille").asInt();
                if (differences.stream().allMatch(gain -> gain <= -loss)) largeLosses++;
            }
            check.same(mode + " keeps the 14 frozen rook controls", 14, controls);
            check.same(mode + " selects recaptures in 30 observed positions", 30, activations);
            check.same(mode + " measures no changed published roots", 0, changed);
            check.same(mode + " measures no confirmed advantage from the guard", 0, improvements);
            check.same(mode + " measures no confirmed large loss from the guard", 0, largeLosses);
            evidence.add(mode + " " + proof.required("coverage").required(mode));
        }
        check.same("The positional gate reports the strength-transfer disposition", "TRANSFER_UNCONFIRMED", proof.required("verdict").asText());
        check.evidence("Fixed and adaptive guard evidence", String.join("\n", evidence));
    }

    @Test
    void theAdaptiveBudgetEffectAndTheChangedSublineStaySeparate(Checks check) throws IOException {
        var proof = read();
        var budget = proof.required("budgetChanges");
        check.same("Five starts change root when the budget changes", 5, budget.size());
        check.same("The severe adaptive loss occurs in both colors of one source game", 2L,
                items(budget).filter(row -> items(row.required("delta")).allMatch(v -> v.asDouble() <= -150)).count());
        var notes = new ArrayList<String>();
        for (var item : proof.required("diagnostic")) {
            if (item.has("nativeReplies")) verifyNativeReplyOrder(item, check, notes);
            var depths = new ArrayList<Integer>();
            for (var phase : item.required("phases")) {
                int h = phase.required("h").asInt();
                depths.add(h);
                var roots = phase.required("roots");
                for (var root : roots.properties()) {
                    var receipt = root.getValue();
                    var request = (ObjectNode) receipt.required("query").deepCopy();
                    request.set("history", item.required("history"));
                    request.put("root", root.getKey()).put("depth", h);
                    String explicit = item.path("initialFen").asText(null);
                    if (explicit == null) request.remove("initialFen");
                    else request.put("initialFen", explicit);
                    StockfishStudyAudit.validate(request,proof.required("identity"),receipt);
                }
                var early = item.has("fixed") ? item.required("fixed") : item.required("liveReply");
                var late = item.has("adaptive") ? item.required("adaptive") : item.required("parentReply");
                double first = roots.required(early.asText()).required("expectedPermille").asDouble();
                double second = roots.required(late.asText()).required("expectedPermille").asDouble();
                check.same(item.required("id").asText() + " gives the cold comparison a clear first root", true, first - second >= 150);
                notes.add(item.required("id").asText() + " · H" + h + " · " + early.asText() + " " + first + "‰ · " + late.asText() + " " + second + "‰");
            }
            check.same("The raw diagnostic includes H17 and H19", List.of(17, 19), depths);
        }
        check.evidence("Separate budget and reply diagnostics, with raw UCI", String.join("\n", notes));
    }

    private static void verifyNativeReplyOrder(JsonNode item, Checks check, List<String> notes) {
        var nativeReplies = item.required("nativeReplies");
        String quiet = nativeReplies.required("quiet").asText();
        String capture = nativeReplies.required("capture").asText();
        String root = item.required("adaptive").asText();
        check.same("The Native reply trace uses the published adaptive horizon", 5, nativeReplies.required("depth").asInt());
        for (var phase : item.required("phases")) {
            check.same("Stockfish sees the same quiet refutation at each horizon", quiet,
                    phase.required("roots").required(root).required("pv").get(1).asText());
        }
        for (var mode : nativeReplies.required("replies").properties()) {
            var quietReply = mode.getValue().required(quiet);
            var captureReply = mode.getValue().required(capture);
            check.same("Native evaluated the quiet move with an upper bound", "UPPER", quietReply.required("bound").asText());
            check.same("Native evaluated the capture exactly", "EXACT", captureReply.required("bound").asText());
            int quietScore = quietReply.required("score").asInt();
            int captureScore = captureReply.required("score").asInt();
            check.same("The upper bound puts the quiet reply below the capture", true, quietScore < captureScore);
            notes.add(item.required("id").asText() + " · " + mode.getKey() + " Native H5 · "
                    + quiet + " ≤ " + quietScore + " cp · " + capture + " = " + captureScore + " cp");
        }
    }

    private static double expected(JsonNode receipt, int depth) {
        var wdl = items(receipt.required("wdl")).map(JsonNode::asInt).toList();
        if (wdl.size() != 3 || wdl.stream().mapToInt(Integer::intValue).sum() != 1000
                || receipt.required("depth").asInt() != depth || !receipt.required("bound").asText().equals("EXACT")) {
            throw new IllegalArgumentException("Invalid cold WDL receipt");
        }
        double score = wdl.get(0) + wdl.get(1) / 2.0;
        if (score != receipt.required("expectedPermille").asDouble()) throw new IllegalArgumentException("Incorrect expected score");
        return score;
    }

    private static boolean eligible(JsonNode row) { return row.required("partition").asText().equals("eligible"); }

    private static List<Move> history(JsonNode row) {
        return items(row.required("history")).map(node -> Move.fromUci(node.asText())).toList();
    }

    private static String initial(JsonNode row) {
        return row.path("initialFen").asText("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }

    private static java.util.stream.Stream<JsonNode> items(JsonNode array) {
        return StreamSupport.stream(array.spliterator(), false);
    }

    private static JsonNode read() throws IOException {
        try (var in = NativeHardRecaptureTransferTest.class.getResourceAsStream("/native-hard-recapture-transfer.yaml")) {
            return LearningGameAudit.mapper().readTree(Objects.requireNonNull(in));
        }
    }
}
