package ro.atf.chess.puzzle.study;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.engine.hard.puzzle.HardQuestAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.puzzle.QuestCatalog;
import ro.atf.chess.puzzle.QuestPayoff;
import ro.atf.chess.puzzle.QuestStep;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class QuestForcedPayoffTest {
    @Test void replaysTheForcedPayoffSeparatelyFromTheSavedCapture(Checks check) {
        var quest = QuestCatalog.loadTraining().stream()
                .filter(row -> row.id().equals("training-052")).findFirst().orElseThrow();
        var start = quest.position();
        var setup = new MatchSetup(start.turn().other(), MatchSetup.Level.HARD, false);
        var game = ChessMatch.fromPosition(start, setup);
        int stage = quest.playerMoves() - 1;
        for (Move move : quest.line().subList(0, stage * 2)) game = game.play(move);
        var decision = game.analyzeBot(MatchSetup.Level.HARD);
        HardQuestAudit.validate(game, decision);
        var capture = decision.decision().move();
        check.same("Hard finds the alternate pawn capture", Move.fromUci("e3d4"), capture);
        var verdict = quest.assess(capture, stage);
        check.same("Hard's capture secures the payoff against every legal reply", true, verdict.solved());
        check.same("A quiet retreat leaves the puzzle open", false, quest.assess(Move.fromUci("e3b3"), stage).solved());

        var saved = new QuestStep(stage * 2).finishCheckpoint(capture);
        var restored = quest.restoreFinish(saved);
        check.same("The saved position ends at the move Hard played", verdict.position().searchKey(),
                restored.solvedPosition().searchKey());
        check.same("The saved move remains the actual capture", capture, restored.finishingMove());
        var explanation = QuestPayoff.forExplanation(restored);
        check.same("The replay shows two further exchanges", 4, explanation.plies() - restored.line().size());
        check.same("The replay reaches the required material gain", true,
                explanation.last().materialChange() >= quest.materialChange());
    }
}
