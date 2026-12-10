package ro.atf.chess.engine.tactics.frontier;

import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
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
class NativeDutchFrontierTest {
    private static final String STUDY = "/native-hard-dutch-frontier.yaml";
    private static final List<Integer> HORIZONS = List.of(17, 19);

    @Test
    void theOraclesBindBothDefencesToTheExactHistory(Checks check) throws IOException {
        var study = read();
        var identity = study.required("identity");
        var report = new ArrayList<String>();
        var colors = new HashSet<String>();
        for (var item : study.required("cases")) {
            String id = item.required("id").asText();
            String fen = item.required("fen").asText();
            var position = ChessPosition.fromFen(fen);
            colors.add(position.turn().name());
            for (var episode : item.required("episodes")) {
                var episodeIdentity = episode.path("identity").isObject() ? episode.get("identity") : identity;
                var history = episode.required("history");
                var depths = new ArrayList<Integer>();
                for (var phase : episode.required("phases")) {
                    int depth = phase.required("h").asInt();
                    depths.add(depth);
                    validate(episodeIdentity, phase.required("free"), history, fen, depth, null);
                    var forced = phase.required("roots");
                    for (var root : forced.properties()) {
                        validate(episodeIdentity, root.getValue(), history, fen, depth, root.getKey());
                    }
                    String expected = episode.required("expected").asText();
                    String weaker = episode.path("weaker").asText(null);
                    double score = forced.required(expected).required("expectedPermille").asDouble();
                    if (weaker != null) {
                        double difference = score - forced.required(weaker).required("expectedPermille").asDouble();
                        check.same(id + " · " + episode.path("id").asText() + " · H" + depth + " supports the better legal move",
                                true, difference >= 150);
                    }
                    if ("reply".equals(episode.path("id").asText())) {
                        check.same(id + " · H" + depth + " discovers the decisive check in the free search", expected,
                                phase.required("free").required("bestmove").asText());
                    }
                    report.add(id + " · " + episode.path("id").asText() + " · H" + depth + " · " + expected + " · " + score + "‰");
                }
                check.same("The oracle episode reached both required cold horizons", HORIZONS, depths);
            }
        }
        check.same("The witness preserves both mover colors", Set.of("WHITE", "BLACK"), colors);
        check.evidence("Stockfish free and forced receipts at matching horizons", String.join("\n", report));
    }

    @Test
    void bothBudgetsCompareTheSameNativeRootsAtTheCompletedHorizon(Checks check) throws IOException {
        for (var item : read().required("cases")) {
            String id = item.required("id").asText();
            String sound = item.required("sound").asText();
            String weak = item.required("weak").asText();
            var fixed = item.required("fixed");
            var adaptive = item.required("adaptive");
            var horizon = item.required("h5");
            var original = horizon.required("live");
            var candidate = horizon.required("candidate");
            for (String root : List.of(sound, weak)) {
                check.same(id + " · the original H5 root score is exact", true, original.required(root).required("exact").asBoolean());
                check.same(id + " · the verified H5 root score is exact", true, candidate.required(root).required("exact").asBoolean());
            }
            check.same(id + " · the extra horizon reverses the live comparison", true, score(original, weak) > score(original, sound));
            check.same(id + " · one legal recapture preserves the sound root at H5", true, score(candidate, sound) > score(candidate, weak));
            check.same(id + " · fixed control publishes the sound root", sound, fixed.required("live").required("move").asText());
            check.same(id + " · adaptive control publishes the weaker root", weak, adaptive.required("live").required("move").asText());
            check.same(id + " · fixed and adaptive search differ by one completed horizon", 1,
                    adaptive.required("live").required("depth").asInt() - fixed.required("live").required("depth").asInt());
            check.evidence(id + " · Same-horizon scores and fixed/adaptive accounting",
                    "H5 live " + original + "\nH5 recapture " + candidate + "\nFixed " + fixed + "\nAdaptive " + adaptive);
        }
    }

    @Test
    void theLiveAdaptivePathKeepsTheSoundMoveInBothColors(Checks check) throws IOException {
        for (var item : read().required("cases")) {
            String id = item.required("id").asText();
            var board = ChessPosition.fromFen(item.required("fen").asText());
            var match = ChessMatch.fromPosition(board, new MatchSetup(ChessPosition.Side.WHITE, MatchSetup.Level.HARD, false));
            var selected = match.analyzeBot(MatchSetup.Level.HARD).decision();
            check.same(id + " · the adaptive opponent selects the Stockfish-supported root",
                    item.required("sound").asText(), selected.move().uci());
            check.same(id + " · the verified exchange stays at the nominal horizon", 5, selected.depth());
            check.same(id + " · the total extra work stays inside the adaptive allowance", true, selected.extraNodes() <= 200_000);
            var expected = item.required("advanced");
            var advanced = match.analyzeBot(MatchSetup.Level.ADVANCED).decision();
            check.same(id + " · Advanced move, horizon and accounting retain the frozen reference",
                    List.of(expected.required("move").asText(), expected.required("depth").asText(), expected.required("extraNodes").asText()),
                    List.of(advanced.move().uci(), Integer.toString(advanced.depth()), Integer.toString(advanced.extraNodes())));
        }
    }

    @Test
    void onlyALegalRecaptureCanExtendTheExchange(Checks check) {
        var before = ChessPosition.fromFen("r5k1/8/8/8/2b5/3N4/4P3/4K3 b - - 0 1");
        var pinned = ChessPosition.fromFen("4r1k1/8/8/8/2b5/3N4/4P3/4K3 b - - 0 1");
        var take = ChessPosition.Move.fromUci("c4d3");
        check.same("A pawn can challenge the exchange on the same square", take.to(),
                TacticalAnalysis.advancedPawnExchangeRecaptureSquare(before, take, before.play(take)));
        check.same("A pawn pinned to its king supplies no recapture extension", -1,
                TacticalAnalysis.advancedPawnExchangeRecaptureSquare(pinned, take, pinned.play(take)));
    }

    @Test
    void theRootNeedsTwoLegalWaysToCaptureTheSameAdvancedPawn(Checks check) throws IOException {
        var study = read();
        for (var item : study.required("cases")) {
            var board = ChessPosition.fromFen(item.required("fen").asText());
            check.same(item.required("id").asText() + " · a pawn and a queen can capture the same opposing pawn",
                    true, TacticalAnalysis.hasContestedAdvancedPawn(board, board.legalMoves()));
        }
        for (var item : study.required("rejectedBroadScope")) {
            String id = item.required("id").asText();
            String fen = item.required("fen").asText();
            var board = ChessPosition.fromFen(fen);
            check.same(id + " · a single way to capture the advanced pawn must preserve the baseline",
                    false, TacticalAnalysis.hasContestedAdvancedPawn(board, board.legalMoves()));
            var match = ChessMatch.fromPosition(board, new MatchSetup(ChessPosition.Side.WHITE, MatchSetup.Level.HARD, false));
            check.same(id + " · the adaptive opponent keeps the stronger previous move", item.required("better").asText(),
                    match.analyzeBot(MatchSetup.Level.HARD).decision().move().uci());
            for (var phase : item.required("phases")) {
                int depth = phase.required("h").asInt();
                var roots = phase.required("roots");
                for (var root : roots.properties()) {
                    validate(item.required("identity"), root.getValue(), item.required("history"), fen, depth, root.getKey());
                }
                check.same(id + " · H" + depth + " rejects the broader capture choice", true,
                        roots.required(item.required("better").asText()).required("expectedPermille").asDouble()
                                > roots.required(item.required("weaker").asText()).required("expectedPermille").asDouble());
            }
        }
    }

    private static int score(JsonNode horizon, String move) {
        return horizon.required(move).required("score").asInt();
    }

    private static JsonNode read() throws IOException {
        try (var input = NativeDutchFrontierTest.class.getResourceAsStream(STUDY)) {
            return LearningGameAudit.mapper().readTree(Objects.requireNonNull(input));
        }
    }

    private static void validate(JsonNode identity, JsonNode receipt, JsonNode history, String fen, int depth, String root) {
        var request = (ObjectNode) receipt.required("query").deepCopy();
        request.set("history", history);
        request.put("initialFen", fen).put("depth", depth).put("root", root);
        StockfishStudyAudit.validate(request, identity, receipt);
    }
}
