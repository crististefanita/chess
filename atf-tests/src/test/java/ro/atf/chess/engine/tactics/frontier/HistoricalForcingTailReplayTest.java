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
    private static final int EXCHANGE_SQUARE = BoardSquare.parse("d4");
    private static final List<String> TWELVE_CAPTURES = List.of(
            "d3d4", "d2d4", "d1d4", "e4d4", "c4d4", "b4d4", "a4d4", "d5d4", "f4d4", "g4d4", "d6d4", "d7d4");

    @Test void replaysTheOpenExchangeAtTheHistoricalTwelvePlyBoundary(Checks check) {
        var position = replay(OPEN_EXCHANGE_FEN, check);
        var lastCapture = Move.fromUci("h4d4");
        check.same("The historical open exchange reaches a position out of check", false, position.isCheck());
        check.same("Only the thirteenth capture continues the exchange on d4", List.of(lastCapture),
                recapturesOnD4(position));
        var completed = position.play(lastCapture);
        check.same("The thirteenth capture completes the exchange on d4", List.of(),
                recapturesOnD4(completed));
    }

    @Test void replaysTheOpenCheckAtTheHistoricalTwelvePlyBoundary(Checks check) {
        var position = replay("7k/3Q4/3r4/3R4/rRrRRrR1/3r4/3R2K1/3r4 b - - 0 1", check);
        check.same("The twelfth ply gives check", true, position.isCheck());
        check.same("Both king evasions remain legal after the twelfth ply", List.of("h8g8", "h8h7"),
                position.legalMoves().stream().map(Move::uci).sorted().toList());
    }

    @Test void replaysMateAtTheHistoricalTwelvePlyBoundary(Checks check) {
        var position = replay("7k/3Q4/3r4/3R1B2/rRrRRrR1/3r4/3R3K/3r2R1 b - - 0 1", check);
        check.same("The twelfth ply gives check", true, position.isCheck());
        check.same("The checked side has no legal reply after twelve plies", List.of(), position.legalMoves());
    }

    @Test void replaysStalemateAtTheHistoricalTwelvePlyBoundary(Checks check) {
        var position = replay("7k/3R4/3r4/3R1B2/rRrRRrR1/3r4/3R3K/3r2R1 b - - 0 1", check);
        check.same("The twelfth ply leaves the side to move out of check", false, position.isCheck());
        check.same("The side to move has no legal reply after twelve plies", List.of(), position.legalMoves());
    }

    @Test void replaysTheClosedExchangeAtTheHistoricalTwelvePlyBoundary(Checks check) {
        var position = replay("7k/3R4/3r4/3R4/rRrRRrR1/3r4/3R2K1/3r4 b - - 0 1", check);
        check.same("The side to move is out of check after twelve captures", false, position.isCheck());
        check.same("All three king moves are legal after the closed exchange", List.of("h8g7", "h8g8", "h8h7"),
                position.legalMoves().stream().map(Move::uci).sorted().toList());
        check.same("No legal capture on d4 continues the exchange", List.of(),
                recapturesOnD4(position));
    }

    @Test void replaysTheOpenExchangeAtElevenHistoricalPlies(Checks check) {
        var position = replay(OPEN_EXCHANGE_FEN, TWELVE_CAPTURES.subList(0, 11), check);
        var next = Move.fromUci("d7d4");
        check.same("The eleventh capture leaves the king out of check", false, position.isCheck());
        check.same("The exchange still has one legal recapture on d4", List.of(next),
                recapturesOnD4(position));
        var atLimit = position.play(next);
        check.same("The twelfth capture leaves the king out of check", false, atLimit.isCheck());
        check.same("The exchange is still open at twelve with h4d4 as the only recapture", List.of(Move.fromUci("h4d4")),
                recapturesOnD4(atLimit));
    }

    private static List<Move> recapturesOnD4(ChessPosition position) {
        return position.legalCapturesAndPromotions().stream().filter(move -> move.to() == EXCHANGE_SQUARE).toList();
    }

    private static final String OPEN_EXCHANGE_FEN = "7k/3R4/3r4/3R4/rRrRRrRr/3r4/3R2K1/3r4 b - - 0 1";

    private static ChessPosition replay(String fen, Checks check) {
        check.same("The historical prefix contains twelve plies", 12, TWELVE_CAPTURES.size());
        return replay(fen, TWELVE_CAPTURES, check);
    }

    private static ChessPosition replay(String fen, List<String> captures, Checks check) {
        var position = ChessPosition.fromFen(fen);
        for (String uci : captures) {
            var move = Move.fromUci(uci);
            check.same(uci + " is a legal capture on the exchange square", true,
                    move.to() == EXCHANGE_SQUARE && position.legalCapturesAndPromotions().contains(move));
            position = position.play(move);
        }
        return position;
    }
}
