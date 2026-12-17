package ro.atf.chess.engine.tactics.rook;

import java.util.List;
import ro.atf.chess.engine.tactics.bishop.BishopPawnBlockade;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Nominates a rook trade that leaves the bishop able to stop the opposing wing. */
public final class DefendedRookExchange {
    private DefendedRookExchange() { }

    public record Offer(Move advance, Move capture, Move recapture, Move blockade) {
        public boolean reachesBlockade(List<Move> moves) {
            return moves.size() >= 5 && advance.equals(moves.get(0)) && capture.equals(moves.get(1))
                    && recapture.equals(moves.get(2)) && blockade.equals(moves.get(4));
        }
    }

    public static Offer candidate(ChessPosition position, List<Move> legal, Move incumbent) {
        if (position.isCheck() || !position.playGenerated(incumbent).isCheck()) return null;

        Side side = position.turn();
        int bishop = -1;
        int opposingRook = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || piece.kind() == Kind.PAWN || square == incumbent.from()) continue;
            if (piece.side() == side && piece.kind() == Kind.BISHOP && bishop < 0) bishop = square;
            else if (piece.side() != side && piece.kind() == Kind.ROOK && opposingRook < 0) opposingRook = square;
            else return null;
        }
        if (bishop < 0 || opposingRook < 0) return null;

        Offer offer = null;
        for (Move move : legal) {
            if (move.from() != incumbent.from() || position.pieceAt(move.to()) != null || move.equals(incumbent)) continue;
            var offered = position.playGenerated(move);
            var capture = new Move(opposingRook, move.to(), null);
            if (!offered.legalCapturesAndPromotions().contains(capture)) continue;
            var captured = offered.playGenerated(capture);
            var recapture = new Move(bishop, move.to(), null);
            if (!captured.legalCapturesAndPromotions().contains(recapture)) continue;
            var exchanged = captured.playGenerated(recapture);
            var blockade = BishopPawnBlockade.reachableBlockade(exchanged, recapture.to());
            if (blockade == null || !hasOppositePair(exchanged, blockade.to() % 8, side)) continue;
            if (offer != null) return null;
            offer = new Offer(move, capture, recapture, blockade);
        }
        return offer;
    }

    private static boolean hasOppositePair(ChessPosition position, int blockadeFile, Side side) {
        int outside = blockadeFile < 4 ? 7 : 0;
        int nextFile = outside == 0 ? 1 : 6;
        for (int rank = 2; rank <= 5; rank++) {
            if (!pawn(position, 8 * rank + outside, side)) continue;
            for (int adjacentRank = rank - 1; adjacentRank <= rank + 1; adjacentRank++) {
                if (pawn(position, 8 * adjacentRank + nextFile, side)) return true;
            }
        }
        return false;
    }

    private static boolean pawn(ChessPosition position, int square, Side side) {
        var piece = position.pieceAt(square);
        return piece != null && piece.kind() == Kind.PAWN && piece.side() == side;
    }
}
