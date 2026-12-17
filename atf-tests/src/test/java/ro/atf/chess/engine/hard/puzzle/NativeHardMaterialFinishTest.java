package ro.atf.chess.engine.hard.puzzle;

import atf.testkit.AtfComponentTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.puzzle.QuestCatalog;
import ro.atf.chess.puzzle.QuestPayoff;
import ro.atf.chess.puzzle.QuestStep;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardMaterialFinishTest {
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
