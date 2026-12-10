package ro.atf.chess.engine.tactics.material;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.puzzle.QuestCatalog;
import atf.testkit.AtfComponentTest;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class MaterialAlternativeAcceptanceTest {
    @Test void allMaterialCatalogRoutesStillCompleteCanonically(Checks check) {
        var catalog = new ArrayList<QuestCatalog.Quest>();
        catalog.addAll(QuestCatalog.loadTactics());
        catalog.addAll(QuestCatalog.loadTraining());
        catalog.addAll(QuestCatalog.loadIntermezzo());

        check.same("The independent material chapters contain 238 distinct problems", 238, catalog.size());
        for (var quest : catalog) {
            for (int stage = 0; stage < quest.playerMoves(); stage++) {
                var accepted = quest.assess(quest.playerMove(stage), stage);
                if (stage < quest.playerMoves() - 1) {
                    check.same(quest.id() + " continues after canonical move " + stage, true, accepted.continues());
                } else {
                    check.same(quest.id() + " solves after its canonical final move", true, accepted.solved());
                }
            }
        }
    }

    @Test void acceptsAStockfishConfirmedMaterialWinBeforeTheAuthoredContinuation(Checks check) {
        var quest = QuestCatalog.loadTactics().stream()
                .filter(item -> item.id().equals("tactic-011"))
                .findFirst().orElseThrow();

        var expected = quest.assess(ChessPosition.Move.fromUci("e2f3"), 0);
        var strongerAlternative = quest.assess(ChessPosition.Move.fromUci("c1c7"), 0);
        var nonWinningMove = quest.assess(ChessPosition.Move.fromUci("f1d1"), 0);

        check.same("The authored line continues to its recorded defense", true, expected.continues());
        check.same("A move securing the same material floor against every reply solves immediately", true,
                strongerAlternative.solved());
        check.same("The accepted alternative does not pretend the authored route continued", false,
                strongerAlternative.continues());
        check.same("The public solve predicate accepts the proven alternative", true,
                quest.solves(ChessPosition.Move.fromUci("c1c7")));
        var restored = quest.restoreFinish("0:c1c7");
        check.same("The solved alternative survives checkpoint restoration", true,
                restored.solves(ChessPosition.Move.fromUci("c1c7")));
        check.same("A quiet move below the proven material floor remains unsolved", false, nonWinningMove.solved());
        check.same("The quiet alternative is not counted by the public solve predicate", false,
                quest.solves(ChessPosition.Move.fromUci("f1d1")));
    }

}
