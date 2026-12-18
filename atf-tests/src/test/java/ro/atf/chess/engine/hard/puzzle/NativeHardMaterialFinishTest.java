package ro.atf.chess.engine.hard.puzzle;

import atf.testkit.AtfComponentTest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.engine.tactics.queen.QueenConversionChecks;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.puzzle.QuestCatalog;
import ro.atf.chess.puzzle.QuestPayoff;
import ro.atf.chess.puzzle.QuestStep;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardMaterialFinishTest {
    @Test void verifiesTheForcingQueenForkAndTheSupportedRookThreat(Checks check) {
        assertTacticalDecision(check, "tactic-076", "g7g5", "e7b4", 6);
        assertTacticalDecision(check, "tactic-046", "e1e7", "e1f1", 5);
    }

    @Test void verifiesTheQueenForkAcrossAPawnChange(Checks check) {
        var board = ChessPosition.fromFen("r3kbnr/ppp1qpp1/2n4p/1B1pP3/5B2/4PQ2/PPP2PPP/RN2K2R b KQkq - 0 7");
        assertTacticalDecision(check, "pawn on h6", board, "g7g5", "e7b4", 6);
    }

    @Test void verifiesTheSupportedRookThreatAcrossAPawnChange(Checks check) {
        var board = ChessPosition.fromFen("2kr3r/1pp2p2/p2p3p/3P1bpB/2P2q2/PP6/6PP/R2QR2K w - - 0 19");
        assertTacticalDecision(check, "pawn on a3", board, "e1e7", "e1f1", 5);
    }

    @Test void completesTheRookDeflectionInsteadOfRepeatingQueenChecks(Checks check) {
        var quest = QuestCatalog.loadTactics().stream().filter(row -> row.id().equals("tactic-051")).findFirst().orElseThrow();
        var start = quest.position();
        var game = ChessMatch.fromPosition(start, new MatchSetup(start.turn().other(), MatchSetup.Level.HARD, false));
        var active = quest;
        for (int stage = 0; stage < active.playerMoves(); stage++) {
            var decision = game.analyzeBot(MatchSetup.Level.HARD);
            HardQuestAudit.validate(game, decision);
            var move = decision.decision().move();
            var attempt = active.assess(move, stage);
            if (attempt.route() != null) active = quest.onRoute(attempt.route());
            if (stage == 5) {
                check.same("Hard chooses the rook capture", Move.fromUci("h4e4"), move);
                check.same("The calibrated pawn recapture opens the line to the queen", Move.fromUci("f5e4"), attempt.defense());
            }
            if (attempt.solved()) {
                check.same("The alternate finish captures the queen", List.of(7, Move.fromUci("h5e5")), List.of(stage + 1, move));
                check.same("The complete replay earns the reference material", true,
                        QuestPayoff.forExplanation(active).last().materialChange() >= quest.materialChange());
                return;
            }
            check.same("The alternate route continues legally", true, attempt.continues());
            game = game.play(move).play(attempt.defense());
        }
        check.same("Hard must complete the deflection", true, false);
    }

    @Test void findsTheSameDeflectionOnASeparatePosition(Checks check) {
        var board = ChessPosition.fromFen("3rnrk1/1b3pp1/4pb2/p3q3/1p1N4/P2B2R1/1PPQN2P/1K4R1 w - - 0 24");
        var game = ChessMatch.fromPosition(board, new MatchSetup(board.turn().other(), MatchSetup.Level.HARD, false));
        for (var uci : "d2h6 b7e4 g3h3 f6h4 h3h4 f7f5 h6h8 g8f7 h8h5 f7g8".split(" ")) game = game.play(Move.fromUci(uci));
        var decision = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, decision);
        check.same("The same material deflection works with a pawn on a3", Move.fromUci("h4e4"), decision.decision().move());
    }

    @Test void verifiesTheSupportedRookInvasionThroughTheQueenCapture(Checks check) {
        var quest = QuestCatalog.loadTactics().stream().filter(row -> row.id().equals("tactic-097")).findFirst().orElseThrow();
        var game = rookInvasionPosition(quest.position(), "f5b1 f2f1 b1b2 e3e2");
        var pawnCheck = Move.fromUci("b2d4");
        check.same("The pawn check is legal and leaves the exercise open", false, quest.assess(pawnCheck, 2).solved());
        var invasion = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, invasion);
        var move = invasion.decision().move();
        check.same("Hard compares both choices at the seven-ply horizon", List.of(Move.fromUci("c8c2"), 7),
                List.of(move, invasion.decision().depth()));
        var continuation = quest.assess(move, 2);
        check.same("The rook entry reaches the catalog's king defense", Move.fromUci("g1f2"), continuation.defense());

        game = game.play(move).play(continuation.defense());
        var capture = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, capture);
        check.same("Hard captures the queen with the same rook", Move.fromUci("c2e2"), capture.decision().move());
        check.same("The queen capture completes the exercise", true, quest.assess(capture.decision().move(), 3).solved());
    }

    @Test void findsTheSupportedRookEntryOnSeparatePositionsForBothColors(Checks check) {
        var black = ChessPosition.fromFen("2r2rk1/1p2R3/p4p2/3p1q2/3P2P1/4QP1p/PP3R1P/6K1 b - - 0 30");
        assertRookInvasion(check, black, "f5b1 f2f1 b1b2 e3e2", "c8c2");
        var white = ChessPosition.fromFen("6k1/pp3r1p/4qp1P/3p2p1/3P1Q2/5P2/PP2r3/2R2RK1 w - - 0 30");
        assertRookInvasion(check, white, "f4b8 f7f8 b8b7 e6e7", "c1c7");
    }

    @Test void convertsTheRookInvasionAgainstTheCalibratedDefenses(Checks check) {
        assertConversionAfterQueenCapture(check, """
                e7e2 f2g3 f1e1 e2e7 e1e6 e7d7 d7d8 d8e8 g3h3 e6e1
                f3f4 e8b8 b8f8 h3g3 g4g5 e1d1 g3f2 f2e2 e2d2 d1f1
                f1d1 d2c2 d1d3 h2h4 c2d2 a2a3 d2c1 d3d8 d8d2 c1c2
                d2d1 d1d2 d2d1 d1a1 c2d3 d3c4 c4b4 b4b3 b3c2 c2d2
                """, Map.of(2, "d4c4", 6, "f8f7", 33, "a2a1q", 34, "e5a1", 40, "b5d3"));
    }

    @Test void pressuresThePasserBeforeTheRooksCanRepeatChecks(Checks check) {
        assertConversionAfterQueenCapture(check, """
                e7e2 f2g3 f1e1 e2e7 g3h3 g4g5 h3g2 g5g6 e7b7 e1e7
                g2f2 f3f4 e7h7 h7g7 b7g7 f2e3 h2h4 e3d4 d4c3 h4h5
                h5h6 c3d3 d3d4 h6h7 d4c5 h7h8q c5d4 d4e3 e3f3
                """, Map.of(6, "b4f4", 11, "g5g6", 15, "g8g7", 29, "d8d3"));
    }

    private static void assertConversionAfterQueenCapture(Checks check, String replies, Map<Integer, String> checkpoints) {
        var quest = QuestCatalog.loadTactics().stream().filter(row -> row.id().equals("tactic-097")).findFirst().orElseThrow();
        var game = rookInvasionPosition(quest.position(), "f5b1 f2f1 b1b2 e3e2 c8c2 g1f2 c2e2");
        var defenses = replies.strip().split("\\s+");
        for (int turn = 1; turn <= defenses.length; turn++) {
            game = game.play(Move.fromUci(defenses[turn - 1]));
            var decision = game.analyzeBot(MatchSetup.Level.HARD);
            if (checkpoints.containsKey(turn)) {
                HardQuestAudit.validate(game, decision);
                check.same("Hard executes the verified conversion at turn " + turn,
                        Move.fromUci(checkpoints.get(turn)), decision.decision().move());
            }
            game = game.play(decision.decision().move());
        }
        check.same("Hard reaches checkmate after the queen capture", ChessMatch.Result.BLACK_WINS, game.result());
        check.same("The last move is mate on the board", true, game.position().isCheckmate());
    }

    @Test void verifiesPasserPressureInBothColorsAndKeepsTheDirectPawnCapture(Checks check) {
        var black = ChessPosition.fromFen("5rk1/1p2R3/p7/3p1pP1/1q6/5P1K/P6P/4R3 b - - 0 39");
        assertTacticalDecision(check, "pressure on the passed pawn with a pawn on a6", black, "b4a3", "b4f4", 6);
        var white = ChessPosition.fromFen("4r3/p6p/5p1k/1Q6/3P1Pp1/P7/1P2r3/5RK1 w - - 0 39");
        assertTacticalDecision(check, "pressure on the passed pawn with colors reversed", white, "b5a6", "b5f5", 6);

        var covered = ChessPosition.fromFen("5rk1/pp2R3/7p/3p1pP1/1q6/5P1K/P6P/4R3 b - - 0 39");
        var retreat = Move.fromUci("b4a3");
        check.same("A pawn that can be captured directly needs no queen probe", null,
                QueenConversionChecks.pressuresPasserNearKing(covered, covered.legalMoves(), retreat));
        assertTacticalDecision(check, "the h-pawn can capture directly", covered, "b4a3", "h6g5", 5);
    }

    @Test void transfersTheRookDefenseAndGuardedPromotion(Checks check) {
        var battery = ChessPosition.fromFen("5rk1/1p1R4/p3Rp2/3p4/6P1/2q2PKp/P6P/8 b - - 9 39");
        assertTacticalDecision(check, "rook entry with a pawn on a6", battery, "c3c2", "f8f7", 6);

        var mirrored = ChessPosition.fromFen("3rQ3/P1k5/8/5P2/8/8/P3K3/8 w - - 1 64");
        var game = rookInvasionPosition(mirrored, "e8e7 d8d7 e7e4 d7d8");
        var promotion = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, promotion);
        check.same("White also promotes instead of repeating the queen check", Move.fromUci("a7a8q"), promotion.decision().move());
    }

    @Test void rejectsAnOfferedPromotionWhenTheQueenCannotRecapture(Checks check) {
        var board = ChessPosition.fromFen("8/p3k3/8/8/5qp1/8/p1K5/3R4 b - - 0 66");
        var moves = board.legalMoves();
        var promotion = Move.fromUci("a2a1q");
        var rookCapture = Move.fromUci("d1a1");
        var checkMove = Move.fromUci("f4f2");
        check.same("The checking choice and the offered promotion are both legal", true,
                moves.containsAll(List.of(checkMove, promotion)));
        check.same("The last rook can take the promoted piece", true, board.playGenerated(promotion).legalMoves().contains(rookCapture));
        check.same("A rook capture with no queen recapture refutes the promotion", null,
                QueenConversionChecks.guardedPromotionAgainstRook(board, moves, checkMove));
    }

    private static void assertRookInvasion(Checks check, ChessPosition start, String prefix, String expected) {
        var game = rookInvasionPosition(start, prefix);
        var decision = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, decision);
        check.same("The queen-supported rook finds the entry for " + start.turn(), Move.fromUci(expected), decision.decision().move());
    }

    private static ChessMatch rookInvasionPosition(ChessPosition start, String prefix) {
        var game = ChessMatch.fromPosition(start, new MatchSetup(start.turn().other(), MatchSetup.Level.HARD, false));
        for (String token : prefix.split(" ")) game = game.play(Move.fromUci(token));
        return game;
    }

    private static void assertTacticalDecision(Checks check, String id, String previous, String expected, int depth) {
        var quest = QuestCatalog.loadTactics().stream().filter(row -> row.id().equals(id)).findFirst().orElseThrow();
        assertTacticalDecision(check, id, quest.position(), previous, expected, depth);
    }

    private static void assertTacticalDecision(Checks check, String id, ChessPosition board, String previous, String expected, int depth) {
        check.same(id + " retains the old choice as a legal control", true, board.legalMoves().contains(Move.fromUci(previous)));
        var game = ChessMatch.fromPosition(board, new MatchSetup(board.turn().other(), MatchSetup.Level.HARD, false));
        var decision = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, decision);
        check.same(id + " selects the tactical threat at its verified depth", List.of(Move.fromUci(expected), depth),
                List.of(decision.decision().move(), decision.decision().depth()));
    }

    @Test void completesTheVerifiedKingEscapeContinuationWithNativeDecisions(Checks check) {
        var training = QuestCatalog.loadTraining().stream()
                .filter(row -> row.id().equals("training-060")).findFirst().orElseThrow();
        var active = training;
        var start = training.position();
        var game = ChessMatch.fromPosition(start, new MatchSetup(start.turn().other(), MatchSetup.Level.HARD, false));
        for (int stage = 0; stage < active.playerMoves(); stage++) {
            var decision = game.analyzeBot(MatchSetup.Level.HARD);
            HardQuestAudit.validate(game, decision);
            var move = decision.decision().move();
            var attempt = active.assess(move, stage);
            check.same("Hard's move should be accepted at step " + (stage + 1), true, attempt.continues() || attempt.solved());
            if (attempt.route() != null) active = training.onRoute(attempt.route());
            if (attempt.solved()) {
                check.same("The alternate route completes only at its material payoff", List.of(17, Move.fromUci("h2h3")),
                        List.of(stage + 1, move));
                var explanation = QuestPayoff.forExplanation(active);
                check.same("The queen recapture restores the material floor in the replay", Move.fromUci("b3e3"),
                        explanation.last().move());
                check.same("The replay reaches the published material gain", true,
                        explanation.last().materialChange() >= training.materialChange());
                return;
            }
            game = game.play(move).play(attempt.defense());
            check.same("The reply reaches the active route position", attempt.position().searchKey(), game.position().searchKey());
        }
        check.same("The final native move must earn the material payoff", true, false);
    }

    @Test void verifiesKingEvasionsAgainstTheQueenBlockInBothColors(Checks check) {
        var training = QuestCatalog.loadTraining().stream()
                .filter(row -> row.id().equals("training-060")).findFirst().orElseThrow();
        var black = training.positionAt(5);
        var white = ChessPosition.fromFen("4Q3/1q3Kp1/7p/7P/2k5/4P3/6P1/8 w - - 0 1");
        assertQueenEscape(check, black, "e1e2", "f2f1");
        assertQueenEscape(check, white, "e8e7", "f7f8");
    }

    private static void assertQueenEscape(Checks check, ChessPosition position, String block, String escape) {
        check.same("The attacked king can legally interpose its queen", true,
                position.isCheck() && position.legalMoves().contains(Move.fromUci(block)));
        var setup = new MatchSetup(position.turn().other(), MatchSetup.Level.HARD, false);
        var game = ChessMatch.fromPosition(position, setup);
        var decision = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, decision);
        check.same("Hard keeps its queen active by moving the king", Move.fromUci(escape), decision.decision().move());
        check.same("The comparison completes six plies", 6, decision.decision().depth());
    }

    @Test void rechecksTacticalPressureInPositionsWithSeveralPieces(Checks check) {
        assertTrainingKey(check, "training-076", 0);
        assertTrainingKey(check, "training-080", 4);
    }

    private static void assertTrainingKey(Checks check, String id, int stage) {
        var training = QuestCatalog.loadTraining().stream().filter(row -> row.id().equals(id)).findFirst().orElseThrow();
        var position = training.position();
        var setup = new MatchSetup(position.turn().other(), MatchSetup.Level.HARD, false);
        var game = ChessMatch.fromPosition(position, setup);
        for (Move move : training.line().subList(0, stage * 2)) game = game.play(move);
        var decision = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, decision);
        check.same(id + " retains the verified tactical move", training.playerMove(stage), decision.decision().move());
        check.same(id + " completes the six-ply comparison", true, decision.decision().depth() >= 6);
    }

    @Test void capturesTheFullPayoffOneMoveEarlyAndRestoresTheActualFinish(Checks check) {
        var quest = QuestCatalog.loadTraining().stream()
                .filter(row -> row.id().equals("training-059")).findFirst().orElseThrow();
        var start = quest.position();
        var setup = new MatchSetup(start.turn().other(), MatchSetup.Level.HARD, false);
        var game = ChessMatch.fromPosition(start, setup);
        var key = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, key);
        check.same("Hard finds the fork", quest.solution(), key.decision().move());
        game = game.play(key.decision().move()).play(quest.defenseAfter(0));
        var actual = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, actual);
        var capture = actual.decision().move();
        check.same("Hard takes the bishop", Move.fromUci("a5b5"), capture);

        var finish = quest.assess(capture, 1);
        check.same("The capture finishes without scheduling another defence", List.of(true, false),
                List.of(finish.solved(), finish.continues()));
        var side = start.turn();
        int floor = QuestPayoff.balance(quest.solvedPosition(), side);
        for (Move reply : finish.position().legalMoves()) {
            check.same("The full material payoff survives " + reply.uci(), true,
                    QuestPayoff.balance(finish.position().play(reply), side) >= floor);
        }
        var saved = new QuestStep(2).finishCheckpoint(capture);
        var replay = quest.restoreFinish(saved);
        check.same("The reopened study keeps the actual finish",
                List.of(capture, 2), List.of(replay.finishingMove(), replay.playerMoves()));
        check.same("A quiet queen move leaves the task open", false, quest.assess(Move.fromUci("a5a4"), 1).solved());
        check.same("The authored route is still playable", true, quest.assess(quest.playerMove(1), 1).continues());
    }
}
