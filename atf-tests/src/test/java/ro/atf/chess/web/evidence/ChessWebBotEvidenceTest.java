package ro.atf.chess.web.evidence;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.position.ChessPosition.Side;
import ro.atf.chess.match.MatchSetup.Level;
import ro.atf.chess.match.MatchSetup.OpponentEngine;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class ChessWebBotEvidenceTest {
    @Test void jvmReferenceKeepsTheExactNativeCheckpoint(Checks check) throws IOException {
        var fixture = ChessMatch.start(new MatchSetup(Side.BLACK, Level.HARD, false, "Nika"), 1);
        var restored = ChessWebBotPublication.pendingNativeMatch(fixture.checkpoint());
        check.same("The reference retains the opponent name and opening choice", List.of("Nika", 1L),
                List.of(restored.setup().opponentName(), restored.openingChoice()));
        check.same("The reference commits exactly the JVM move from that checkpoint",
                fixture.play(fixture.chooseBotMove()).checkpoint(), restored.play(restored.chooseBotMove()).checkpoint());
        check.same("Old Native receipts still use their original checkpoint", "3|BLACK|HARD|0|",
                ChessWebBotPublication.pendingNativeMatch("3|BLACK|HARD|0|").checkpoint());

        var stockfish = ChessMatch.start(new MatchSetup(Side.BLACK, Level.HARD, false, "Nika", OpponentEngine.STOCKFISH_LITE));
        for (String invalid : List.of(stockfish.checkpoint(), "3|WHITE|HARD|0|", "3|BLACK|ADVANCED|0|",
                "3|BLACK|HARD|1|", "3|BLACK|HARD|0|e2e4")) {
            check.rejects("A different engine, setup or played move cannot qualify the pending Native Hard check",
                    IOException.class, () -> ChessWebBotPublication.pendingNativeMatch(invalid));
        }
    }

    @Test void seededOpeningsKeepThePublishedJvmSequence(Checks check) {
        check.same("First replies retain the historical JVM order for saved choices",
                List.of("g1f3", "e2e4", "d2d4", "g1f3", "e2e4", "d2d4", "e2e4", "d2d4", "e2e4"),
                openingSequence("6|BLACK|HARD|0|Mira|"));
        check.same("Replies to e4 retain the historical JVM order for saved choices",
                List.of("c7c6", "c7c5", "e7e5", "c7c5", "c7c6", "e7e5", "c7c5", "e7e5", "c7c6"),
                openingSequence("6|WHITE|HARD|0|Mira|e2e4"));
    }

    private static List<String> openingSequence(String game) {
        var replies = new ArrayList<String>();
        for (long choice : new long[]{1, 2, 3, 4, 5, 6, 7, 8, Long.MAX_VALUE}) {
            replies.add(ChessMatch.restore("5|" + choice + "|" + game).chooseBotMove().uci());
        }
        return replies;
    }
}
