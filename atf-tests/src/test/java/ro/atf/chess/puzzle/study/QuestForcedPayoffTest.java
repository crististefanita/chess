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
    @Test void creditsAProofAfterTheEarlyCaptureAndReplaysWhatWasPlayed(Checks check) {
        var quest = QuestCatalog.loadTactics().stream().filter(row -> row.id().equals("tactic-011")).findFirst().orElseThrow();
        var capture = Move.fromUci("d4e6");
        var result = quest.assess(capture);
        check.same("The root capture earns the full reviewed payoff in a short proof", List.of(true, false),
                List.of(result.solved(), result.continues()));
        check.same("A quiet move without the proved gain leaves the exercise open", false, quest.assess(Move.fromUci("f1d1")).solved());
        var replay = quest.restoreFinish(new QuestStep(0).finishCheckpoint(capture));
        check.same("The saved capture remains the actual finish", capture, replay.finishingMove());
        var explained = QuestPayoff.forExplanation(replay);
        check.same("The explanation includes the defensive reply and the recovery", 3, explained.plies());
        check.same("The witness reaches the original material objective", true, explained.last().materialChange() >= quest.materialChange());
    }

    @Test void takesTheSameRookEarlyWhenTheOpponentCannotReduceThePayoff(Checks check) {
        var quest = QuestCatalog.loadIntermezzo().stream().filter(row -> row.id().equals("intermezzo-007")).findFirst().orElseThrow();
        int stage = 2;
        var capture = Move.fromUci("f1f6");
        var recapture = Move.fromUci("g7f6");
        check.same("The earlier choice takes the rook from the reference finish", quest.finishingMove(), capture);
        var result = quest.assess(capture, stage);
        check.same("The early capture completes the exercise", true, result.solved());
        check.same("The pawn recapture leaves the same balance as on the published line",
                QuestPayoff.balance(quest.solvedPosition().play(recapture), quest.position().turn()),
                QuestPayoff.balance(result.position().play(recapture), quest.position().turn()));
        check.same("The reference move still schedules its normal defense", true, quest.assess(quest.playerMove(stage), stage).continues());
    }

    @Test void creditsAQuietFinishOnlyWhenTheMaterialSurvivesEveryReply(Checks check) {
        var quest = QuestCatalog.loadTactics().stream().filter(row -> row.id().equals("tactic-084")).findFirst().orElseThrow();
        int stage = quest.playerMoves() - 1;
        var move = Move.fromUci("e7e2");
        var side = quest.position().turn();
        var reference = quest.solvedPosition();
        int floor = reference.legalMoves().stream().mapToInt(reply -> QuestPayoff.balance(reference.play(reply), side)).min().orElseThrow();

        var result = quest.assess(move, stage);
        check.same("The quiet rook move earns the same guaranteed gain", true, result.solved());
        check.same("All immediate replies preserve the reference material floor", true,
                result.position().legalMoves().stream().allMatch(reply -> QuestPayoff.balance(result.position().play(reply), side) >= floor));
        check.same("The checkpoint reopens at the quiet finish", move,
                quest.restoreFinish(new QuestStep(stage * 2).finishCheckpoint(move)).finishingMove());
    }

    @Test void acceptsEarlyFinalsThatSecureTheReferencePayoff(Checks check) {
        assertEarlyFinish(check, "tactic-049", 2, "c5c4");
        assertEarlyFinish(check, "tactic-059", 2, "c6c8");
        assertEarlyFinish(check, "tactic-065", 1, "d6c5");
        assertEarlyFinish(check, "tactic-088", 2, "b7a6");
    }

    @Test void leavesTheExerciseOpenWhenAnEarlyCaptureCannotSecureTheReferencePayoff(Checks check) {
        check.same("A pawn check alone leaves the queen combination unresolved", false,
                tactic("tactic-097").assess(Move.fromUci("b2d4"), 2).solved());
        check.same("Capturing the bishop with the rook leaves the full payoff unresolved", false,
                tactic("tactic-051").assess(Move.fromUci("h3h4"), 2).solved());
    }

    private static void assertEarlyFinish(Checks check, String id, int stage, String uci) {
        var quest = tactic(id);
        var move = Move.fromUci(uci);
        var side = quest.position().turn();
        var finish = quest.solvedPosition();
        int floor = finish.legalMoves().stream().mapToInt(reply -> QuestPayoff.balance(finish.play(reply), side)).min().orElseThrow();

        var result = quest.assess(move, stage);
        check.same(id + " earns the guaranteed payoff before the final stage", true, result.solved());
        check.same(id + " can still continue the reference line", true, quest.assess(quest.playerMove(stage), stage).continues());
        var restored = quest.restoreFinish(new QuestStep(stage * 2).finishCheckpoint(move));
        check.same(id + " keeps the played move and board on reopen", List.of(move, result.position().searchKey()),
                List.of(restored.finishingMove(), restored.solvedPosition().searchKey()));
        var witness = QuestPayoff.forExplanation(restored).last().position();
        check.same(id + " replays to the guaranteed material", true, QuestPayoff.balance(witness, side) >= floor);
    }

    private static QuestCatalog.Quest tactic(String id) {
        return QuestCatalog.loadTactics().stream().filter(quest -> quest.id().equals(id)).findFirst().orElseThrow();
    }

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
