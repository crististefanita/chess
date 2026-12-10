package ro.atf.chess.engine.hard.evidence;

import ro.atf.chess.android.evidence.replay.NativeOpeningReceipt;
import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.coaching.opening.KingsIndianWitnessTest;
import ro.atf.chess.engine.hard.HardMaster;
import ro.atf.chess.engine.hard.league.HardDefeatWitnessTest;
import ro.atf.chess.engine.hard.league.HardLeagueAudit;
import ro.atf.chess.engine.hard.learning.HardLearningWitnesses;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.hard.puzzle.HardQuestAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.review.learning.LearningReviewAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardDiagnosticTest {
    private static final String REGISTER = "docs/testing/native-diagnostics.md";
    private static final Pattern LOCAL_PATH = Pattern.compile("(?i)(?:\\b[A-Z]:[\\\\/]|\\bfile:/{1,3})");
    private static final double LARGE_LOSS = 150;
    private static final List<Integer> DEPTHS = List.of(17, 19);

    @Test void diagnosticCasesCarryReplayableHistoriesAndFixedHorizons(Checks check) throws Exception {
        var cases = positions();
        check.same("The diagnostic inventory has portable inputs", true, !cases.isEmpty());
        for (var entry : cases.entrySet()) {
            var witness = entry.getValue();
            check.same(entry.getKey() + " has the recorded move among the legal roots", true,
                    witness.game().position().legalMoves().contains(ChessPosition.Move.fromUci(witness.original())));
            check.same(entry.getKey() + " provides both oracle horizons", DEPTHS,
                    witness.horizons().stream().map(horizon -> horizon.free().path("actualDepth").asInt()).toList());
        }
        String guide = Files.readString(ProjectRoot.locate().resolve(REGISTER));
        check.same("The procedure has no per-case register", List.of(),
                cases.keySet().stream().filter(guide::contains).toList());
        check.same("The procedure has no absolute filesystem evidence references", false, LOCAL_PATH.matcher(guide).find());
    }

    @Test void unknownAndMixedTeacherCoverageCannotQualifyAChoice(Checks check) {
        check.same("An unseen move remains unmeasured", Outcome.UNMEASURED, classify(null, 0.0));
        check.same("One horizon alone cannot establish a recurring loss", Outcome.MIXED, classify(150.0, 149.5));
        check.same("The independent loss floor includes equality", Outcome.LARGE_LOSS, classify(150.0, 150.0));
        check.same("Both scores must stay below the floor", Outcome.BELOW_FLOOR, classify(149.5, 0.0));
    }

    @Test void checkingQueenMustBeLegallyCapturableByEitherKing(Checks check) {
        check.same("White can take the checking queen", true, TacticalAnalysis.kingCanCaptureCheckingQueen(
                ChessPosition.fromFen("7k/8/8/8/8/8/5q2/4K3 w - - 0 1")));
        check.same("Black can take the checking queen", true, TacticalAnalysis.kingCanCaptureCheckingQueen(
                ChessPosition.fromFen("4k3/5Q2/8/8/8/8/8/7K b - - 0 1")));
        check.same("A pawn protection makes the king capture illegal", false, TacticalAnalysis.kingCanCaptureCheckingQueen(
                ChessPosition.fromFen("7k/8/8/8/8/6p1/5q2/4K3 w - - 0 1")));
        check.same("A distant checking queen does not trigger the frontier reply", false, TacticalAnalysis.kingCanCaptureCheckingQueen(
                ChessPosition.fromFen("7k/8/8/8/8/8/8/q3K3 w - - 0 1")));
    }

    @Test void alekhineReceiptRequiresTheExactPositionAndBothQualityOracles(Checks check) throws Exception {
        var witness = HardDefeatWitnessTest.load().stream().filter(row -> row.id().equals("alekhine-hard-black"))
                .findFirst().orElseThrow();
        var frontier = witness.game().position();
        for (String uci : List.of("c5f2", "e4f2", "d8f6", "g1e2", "f6f2")) {
            frontier = frontier.play(ChessPosition.Move.fromUci(uci));
        }
        check.same("White can recapture the queen on the original H5 horizon", true,
                frontier.legalMoves().contains(ChessPosition.Move.fromUci("e1f2")));
        check.same("The original H5 horizon invokes the frontier comparison", true,
                TacticalAnalysis.kingCanCaptureCheckingQueen(frontier));
        for (int depth : DEPTHS) {
            var proof = NativeOpeningReceipt.alekhine(witness, depth);
            check.same("Castling has calibrated WDL at H" + depth, 0.0, proof.loss("e8g8"));
            check.same("Retreating the bishop has calibrated WDL at H" + depth, 0.0, proof.loss("c5e7"));
            check.same("The bishop sacrifice loses at H" + depth, true, proof.loss("c5f2") >= LARGE_LOSS);
            check.same("No score is borrowed for an unseen move at H" + depth, null, proof.loss("c5b6"));
        }
        try (var stream = NativeHardDiagnosticTest.class.getResourceAsStream("/native-hard-alekhine-oracle.yaml")) {
            var forged = LearningGameAudit.mapper().readTree(Objects.requireNonNull(stream));
            ((com.fasterxml.jackson.databind.node.ObjectNode) forged.path("receipts").get(0))
                    .put("fen", "7k/8/8/8/8/8/8/4K3 w - - 0 1");
            check.rejects("A foreign position cannot certify a candidate", IllegalArgumentException.class,
                    () -> NativeOpeningReceipt.match(witness, 17, forged));
        }
    }

    @Test @Tag("benchmark")
    void measuresCurrentHardOnTheExactPortablePositions(Checks check) throws Exception {
        check.same("The live Native opponent uses the measured LEGACY selector", false, HardMaster.usesA());
        var results = new ArrayList<String>();
        for (var entry : positions().entrySet()) {
            var witness = entry.getValue();
            ChessMatch game = witness.game();
            String checkpoint = game.checkpoint();
            var search = game.analyzeBot(MatchSetup.Level.HARD);
            HardQuestAudit.validate(game, search);
            var choice = search.decision();
            var move = choice.move().uci();
            check.same(entry.getKey() + " remains at the pre-move checkpoint", checkpoint, game.checkpoint());
            check.same(entry.getKey() + " uses the actual legacy work accounting",
                    ChessMatch.NodeAccounting.LEGACY_EXTRA, choice.accounting());
            var h17 = witness.horizons().get(0);
            var h19 = witness.horizons().get(1);
            Double loss17 = h17.loss(move);
            Double loss19 = h19.loss(move);
            String line = String.join("\t", entry.getKey(), witness.original(), move,
                    Integer.toString(choice.depth()), Integer.toString(choice.extraNodes()),
                    h17.bestMove(), h19.bestMove(), display(loss17), display(loss19), classify(loss17, loss19).name());
            results.add(line);
            System.out.println("NATIVE_HARD_DIAGNOSTIC\t" + line);
        }
        check.evidence("Native Hard position replay · ID, archived/current UCI, depth, extra nodes, oracle UCI, WDL loss and verdict",
                String.join("\n", results));
    }

    private static Map<String, Position> positions() throws Exception {
        var result = new TreeMap<String, Position>();
        for (var witness : HardDefeatWitnessTest.load()) add(result, witness);
        for (var witness : HardLearningWitnesses.load()) add(result, witness);
        try (var input = NativeHardDiagnosticTest.class.getResourceAsStream("/hard-continuation-witnesses.yaml")) {
            for (var row : LearningGameAudit.mapper().readTree(Objects.requireNonNull(input)).path("cases")) {
                add(result, HardLearningWitnesses.read(row));
            }
        }
        var indian = KingsIndianWitnessTest.fixture();
        var rows = new TreeMap<String, JsonNode>();
        for (var item : indian.path("raw")) {
            var row = item.path("body");
            rows.put(row.path("key").asText(), row);
        }
        var game = KingsIndianWitnessTest.match(indian);
        var horizons = DEPTHS.stream().map(depth -> {
            var free = rows.get(indian.path("free").path(depth.toString()).asText());
            var forced = rows.get(indian.path("forced").path(depth.toString()).asText());
            var history = game.moveHistory().stream().map(ChessPosition.Move::uci).toList();
            var recorded = new ArrayList<String>();
            free.path("query").path("history").forEach(move -> recorded.add(move.asText()));
            if (!history.equals(recorded) || !free.path("query").path("initialFen").equals(indian.path("initialFen"))) {
                throw new IllegalArgumentException("The King's Indian receipt is for a different position");
            }
            return new Horizon(free, List.of(forced));
        }).toList();
        put(result, "kings-indian-bd7", new Position(game, indian.path("played").asText(), horizons));
        return java.util.Collections.unmodifiableMap(result);
    }

    private static void add(Map<String, Position> result, HardLearningWitnesses.Witness witness) {
        var horizons = DEPTHS.stream().map(depth -> {
            var refreshed = NativeOpeningReceipt.alekhine(witness, depth);
            if (refreshed != null) return new Horizon(refreshed.free(), refreshed.forced(), true);
            var forced = new ArrayList<JsonNode>();
            forced.add(witness.row("forced", depth));
            for (var envelope : witness.input().path("qualifiedAlternative").path("raw")) {
                var row = envelope.path("body");
                if (row.path("query").path("depth").asInt() != depth) continue;
                if (!envelope.path("digest").asText().equals(
                        HardLeagueAudit.digest(HardLeagueAudit.canonical(row).getBytes(StandardCharsets.UTF_8)))) {
                    throw new IllegalArgumentException("Altered alternative teacher receipt");
                }
                forced.add(row);
            }
            return new Horizon(witness.row("free", depth), forced);
        }).toList();
        put(result, witness.id(), new Position(witness.game(), witness.originalMove(), horizons));
    }

    private static void put(Map<String, Position> result, String id, Position position) {
        if (result.putIfAbsent(id, position) != null) throw new IllegalArgumentException("Duplicate diagnostic position " + id);
    }

    private static String display(Double value) { return value == null ? "-" : value.toString(); }

    private static Outcome classify(Double h17, Double h19) {
        if (h17 == null || h19 == null) return Outcome.UNMEASURED;
        boolean large17 = h17 >= LARGE_LOSS;
        boolean large19 = h19 >= LARGE_LOSS;
        if (large17 != large19) return Outcome.MIXED;
        return large17 ? Outcome.LARGE_LOSS : Outcome.BELOW_FLOOR;
    }

    private enum Outcome { UNMEASURED, MIXED, LARGE_LOSS, BELOW_FLOOR }

    private record Position(ChessMatch game, String original, List<Horizon> horizons) { }

    private record Horizon(JsonNode free, List<JsonNode> forced, boolean sameRun) {
        private Horizon(JsonNode free, List<JsonNode> forced) { this(free, forced, false); }

        private Horizon {
            StockfishStudyAudit.validate(free.path("query"), free.path("identity"), free);
            for (var root : forced) {
                StockfishStudyAudit.validate(root.path("query"), root.path("identity"), root);
                oracleLoss(free, root, sameRun);
            }
            forced = List.copyOf(forced);
        }

        private static double oracleLoss(JsonNode free, JsonNode forced, boolean sameRun) {
            return sameRun ? StockfishStudyAudit.loss(free, forced) : LearningReviewAudit.oracleLoss(free, forced);
        }

        String bestMove() { return free.path("bestmove").asText(); }

        Double loss(String move) {
            for (var root : forced) {
                if (root.path("query").path("root").asText().equals(move)) return oracleLoss(free, root, sameRun);
            }
            return move.equals(bestMove()) ? 0.0 : null;
        }
    }
}
