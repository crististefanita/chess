package ro.atf.chess.engine.tactics.frontier;

import atf.testkit.AtfComponentTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.board.BoardSquare;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Move;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class HistoricalForcingTailReplayTest {
    @Test void replaysTheOpenExchangeAtTheHistoricalTwelvePlyBoundary(Checks check) {
        var position = ChessPosition.fromFen("7k/3R4/3r4/3R4/rRrRRrRr/3r4/3R2K1/3r4 b - - 0 1");
        int exchangeSquare = BoardSquare.parse("d4");
        var prefix = List.of("d3d4", "d2d4", "d1d4", "e4d4", "c4d4", "b4d4",
                "a4d4", "d5d4", "f4d4", "g4d4", "d6d4", "d7d4");
        check.same("The historical prefix contains twelve plies", 12, prefix.size());
        for (String uci : prefix) {
            var move = Move.fromUci(uci);
            check.same(uci + " is a legal capture on the exchange square", true,
                    move.to() == exchangeSquare && position.legalCapturesAndPromotions().contains(move));
            position = position.play(move);
        }

        var lastCapture = Move.fromUci("h4d4");
        check.same("A thirteenth capture is still legal at the historical boundary", true,
                position.legalCapturesAndPromotions().contains(lastCapture));
        var completed = position.play(lastCapture);
        check.same("The thirteenth capture completes the exchange on d4", false,
                completed.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == exchangeSquare));
    }
}
