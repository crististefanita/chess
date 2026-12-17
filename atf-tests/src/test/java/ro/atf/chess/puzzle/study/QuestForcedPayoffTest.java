package ro.atf.chess.puzzle.study;

import atf.testkit.AtfComponentTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import ro.atf.chess.resources.ChessYaml;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class QuestForcedPayoffTest {
    @Test void refusesAReviewLineThatStopsBeforeThePublishedMaterialGain(Checks check) {
        var training = ChessYaml.resource("training.yaml");
        var original = ChessYaml.list(training, "quests").stream().filter(Map.class::isInstance)
                .map(item -> (Map<?, ?>) item).filter(row -> "training-060".equals(row.get("id")))
                .findFirst().orElseThrow();
        var continuation = (Map<?, ?>) ChessYaml.list(original, "continuations").getFirst();
        String moves = ChessYaml.string(continuation, "moves").trim();
        String premature = moves.substring(0, moves.lastIndexOf(' ')) + " h2h1";
        var invalid = Map.of("id", "unchecked-finish", "from-stage", 6, "moves", premature);
        var changed = new HashMap<Object, Object>(original);
        changed.put("continuations", List.of(invalid));
        check.rejects("The alternate finish must secure the original gain even after the opponent replies",
                IllegalArgumentException.class,
                () -> QuestCatalog.readMaterial(Map.of("schema", 2, "objective", "WIN_MATERIAL", "quests", List.of(changed)), "training"));
    }

    @Test void replaysTheForcedPayoffSeparatelyFromTheSavedCapture(Checks check) {
        var quest = training("training-052");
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

    @Test void keepsTheUnderpromotionWhenTheCriticalRecaptureTransposes(Checks check) {
        var quest = training("training-081");
        int stage = quest.playerMoves() - 1;
        var before = quest.positionAt(stage);
        var chosen = Move.fromUci("f2e1b");
        var recapture = Move.fromUci("a1e1");
        var authored = before.play(quest.finishingMove());
        var actual = before.play(chosen);
        check.same("The nominal value of the two promotions differs", true,
                QuestPayoff.balance(authored, before.turn()) > QuestPayoff.balance(actual, before.turn()));
        check.same("The critical recapture produces the same legal position", authored.play(recapture).searchKey(),
                actual.play(recapture).searchKey());
        check.same("The bishop promotion secures the same material", true, quest.assess(chosen, stage).solved());
        check.same("Restoring the puzzle keeps the bishop promotion", chosen,
                quest.restoreFinish(new QuestStep(stage * 2).finishCheckpoint(chosen)).finishingMove());
    }

    @Test void acceptsTheSameQueenCaptureOneMoveEarlier(Checks check) {
        var quest = training("training-084");
        int stage = quest.playerMoves() - 2;
        var capture = Move.fromUci("b3c4");
        var recapture = Move.fromUci("b5c4");
        var before = quest.positionAt(stage);
        var authored = quest.solvedPosition().play(recapture);
        var verdict = quest.assess(capture, stage);
        check.same("The early queen capture matches the catalog's secured gain",
                QuestPayoff.balance(authored, before.turn()), QuestPayoff.balance(verdict.position().play(recapture), before.turn()));
        check.same("The early queen capture completes the puzzle", true, verdict.solved());
        check.same("The saved puzzle finishes at the early capture", verdict.position().searchKey(),
                quest.restoreFinish(new QuestStep(stage * 2).finishCheckpoint(capture)).solvedPosition().searchKey());
        check.same("The catalog check still continues the published line", true,
                quest.assess(quest.playerMove(stage), stage).continues());
    }

    private static QuestCatalog.Quest training(String id) {
        return QuestCatalog.loadTraining().stream().filter(row -> row.id().equals(id)).findFirst().orElseThrow();
    }
}
