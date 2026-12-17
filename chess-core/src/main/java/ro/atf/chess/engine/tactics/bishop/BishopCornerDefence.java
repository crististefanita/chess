package ro.atf.chess.engine.tactics.bishop;

import java.util.List;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Finds quiet bishop moves that prevent liquidation into a corner fortress. */
public final class BishopCornerDefence {
    private BishopCornerDefence() { }

    /** Covers the defender's pawn break before it can leave a wrong-colour rook pawn. */
    public static Move preventCornerExchange(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        if (position.isCheck() || incumbent.from() != position.kingSquare(side)
                || position.pieceAt(incumbent.to()) != null) return null;
        int bishop = loneBishop(position);
        if (bishop < 0 || countPawns(position, side) != 2 || countPawns(position, side.other()) != 2) return null;

        var afterKing = position.playGenerated(incumbent);
        for (int file : new int[] {0, 7}) {
            int corner = (side == Side.WHITE ? 56 : 0) + file;
            if (squareColour(bishop) == squareColour(corner) || distance(position.kingSquare(side.other()), corner) > 2) continue;
            var pawnBreak = cornerPawnBreak(position, file, side);
            if (pawnBreak == null || !afterKing.legalMoves().contains(pawnBreak)) continue;
            if (bishopCanTake(afterKing.playGenerated(pawnBreak), bishop, pawnBreak.to())) continue;

            Move defence = null;
            for (Move move : moves) {
                if (move.from() != bishop || position.pieceAt(move.to()) != null) continue;
                var defended = position.playGenerated(move);
                if (!defended.attacksFrom(move.to(), pawnBreak.to()) || canCapture(defended, move.to()) || !defended.legalMoves().contains(pawnBreak)
                        || !bishopCanTake(defended.playGenerated(pawnBreak), move.to(), pawnBreak.to())) continue;
                if (defence != null) return null;
                defence = move;
            }
            return defence;
        }
        return null;
    }

    private static Move cornerPawnBreak(ChessPosition position, int file, Side side) {
        int step = side == Side.WHITE ? 8 : -8;
        int adjacent = file == 0 ? 1 : -1;
        for (int rank = 2; rank <= 5; rank++) {
            int outside = rank * 8 + file;
            int blocked = outside + step;
            int support = outside - step + adjacent;
            int lever = blocked + adjacent;
            int defender = lever + step;
            if (pawnOn(position, outside, side) && pawnOn(position, support, side)
                    && pawnOn(position, blocked, side.other()) && pawnOn(position, defender, side.other())
                    && position.pieceAt(lever) == null) return new Move(defender, lever, null);
        }
        return null;
    }

    private static boolean bishopCanTake(ChessPosition position, int bishop, int square) {
        return position.legalCapturesAndPromotions().contains(new Move(bishop, square, null));
    }

    private static int squareColour(int square) {
        return (square % 8 + square / 8) & 1;
    }

    private static int countPawns(ChessPosition position, Side side) {
        int count = 0;
        for (int square = 8; square < 56; square++) {
            if (pawnOn(position, square, side)) count++;
        }
        return count;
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
