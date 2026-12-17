package ro.atf.chess.engine.hard.puzzle;

import atf.testkit.AtfComponentTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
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
