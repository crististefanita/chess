package ro.atf.chess.engine.tactics.bishop;

import java.util.List;
import ro.atf.chess.engine.tactics.pawn.PawnRace;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Finds a bishop blockade of doubled pawns before the defending king joins the race. */
public final class BishopPawnBlockade {
    private BishopPawnBlockade() { }

    public static Move betweenDoubledPawns(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        if (position.isCheck() || incumbent.from() != position.kingSquare(side)
                || position.pieceAt(incumbent.to()) != null) return null;

        int bishop = loneBishop(position);
        if (bishop < 0) return null;

        Side opponent = side.other();
        Move blockade = null;
        for (Move move : moves) {
            int target = move.to();
            if (move.from() != bishop || !isBlockadeSquare(position, target, opponent)
                    || canCapture(position.playGenerated(move), target)) continue;
            if (blockade != null) return null;
            blockade = move;
        }
        return blockade;
    }

    /** Finds the blockade geometry after a trade, before the opponent spends the next tempo. */
    public static Move reachableBlockade(ChessPosition position, int bishop) {
        Side opponent = position.pieceAt(bishop).side().other();
        Move blockade = null;
        for (int target = 24; target < 40; target++) {
            if (!isBlockadeSquare(position, target, opponent) || !position.attacksFrom(bishop, target)) continue;
            if (blockade != null) return null;
            blockade = new Move(bishop, target, null);
        }
        return blockade;
    }

    private static boolean isBlockadeSquare(ChessPosition position, int target, Side opponent) {
        int file = target % 8;
        int rank = target / 8;
        int step = opponent == Side.WHITE ? 8 : -8;
        if ((file > 1 && file < 6) || (rank != 3 && rank != 4) || position.pieceAt(target) != null
                || !pawnOn(position, target - step, opponent) || !pawnOn(position, target + step, opponent)) return false;
        int front = target + step;
        if (opponent == Side.WHITE ? front / 8 < 4 : front / 8 > 3) return false;
        return file > 0 && pawnOn(position, front - 1, opponent)
                || file < 7 && pawnOn(position, front + 1, opponent);
    }

    /** Keeps the bishop when sacrificing it would let the capturing pawn become passed. */
    public static Move kingOppositionInsteadOfSacrifice(ChessPosition position, List<Move> moves, Move incumbent) {
        if (position.isCheck() || incumbent.from() != loneBishop(position) || position.pieceAt(incumbent.to()) != null) return null;
        var offered = position.playGenerated(incumbent);
        boolean releasesPasser = offered.legalCapturesAndPromotions().stream().anyMatch(reply ->
                reply.to() == incumbent.to() && offered.pieceAt(reply.from()).kind() == Kind.PAWN
                        && reply.promotion() == null && PawnRace.isPassedPawn(offered.playGenerated(reply), reply.to()));
        if (!releasesPasser) return null;

        Side side = position.turn();
        int king = position.kingSquare(side);
        int opponent = position.kingSquare(side.other());
        Move opposition = null;
        for (Move move : moves) {
            if (move.from() != king || position.pieceAt(move.to()) != null
                    || !directOpposition(move.to(), opponent) || !approachesAdvancedPawn(position, move, side)) continue;
            if (opposition != null) return null;
            opposition = move;
        }
        return opposition;
    }

    private static boolean directOpposition(int first, int second) {
        int files = Math.abs(first % 8 - second % 8);
        int ranks = Math.abs(first / 8 - second / 8);
        return (files == 0 && ranks == 2) || (files == 2 && ranks == 0);
    }

    private static boolean approachesAdvancedPawn(ChessPosition position, Move king, Side side) {
        for (int square = 8; square < 56; square++) {
            if (!pawnOn(position, square, side)) continue;
            int relativeRank = side == Side.WHITE ? square / 8 : 7 - square / 8;
            if (relativeRank >= 4 && distance(king.to(), square) < distance(king.from(), square)) return true;
        }
        return false;
    }

    private static int distance(int first, int second) {
        return Math.max(Math.abs(first % 8 - second % 8), Math.abs(first / 8 - second / 8));
    }

    private static int loneBishop(ChessPosition position) {
        Side side = position.turn();
        int bishop = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || piece.kind() == Kind.PAWN) continue;
            if (bishop >= 0 || piece.side() != side || piece.kind() != Kind.BISHOP) return -1;
            bishop = square;
        }
        return bishop;
    }

    private static boolean pawnOn(ChessPosition position, int square, Side side) {
        var piece = position.pieceAt(square);
        return piece != null && piece.kind() == Kind.PAWN && piece.side() == side;
    }

    private static boolean canCapture(ChessPosition position, int square) {
        return position.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == square);
    }
}
