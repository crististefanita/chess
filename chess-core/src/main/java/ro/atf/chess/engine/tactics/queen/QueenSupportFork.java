package ro.atf.chess.engine.tactics.queen;

import java.util.List;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;

/** Recognizes forcing forks and threats supported by a queen. */
public final class QueenSupportFork {
    private QueenSupportFork() { }

    public static Move attacksWhileSupportingQueen(ChessPosition position, List<Move> moves, Move incumbent) {
        var knight = position.pieceAt(incumbent.from());
        if (knight.kind() != Kind.KNIGHT || position.pieceAt(incumbent.to()) != null) return null;
        var after = position.playGenerated(incumbent);
        if (after.isCheck()) return null;
        int queen = ownQueen(position);
        if (queen == -1 || after.attacksFrom(incumbent.to(), queen) || !rookCanAttackQueen(after, incumbent.to(), queen)) return null;

        Move developed = null;
        for (Move move : moves) {
            if (move.from() != incumbent.from()) continue;
            var victim = position.pieceAt(move.to());
            if (victim == null || victim.kind() != Kind.PAWN) continue;
            var alternative = position.playGenerated(move);
            if (alternative.isCheck() || !alternative.attacksFrom(move.to(), queen)) continue;
            if (developed != null) return null;
            developed = move;
        }
        return developed;
    }

    private static int ownQueen(ChessPosition position) {
        int queen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.side() != position.turn() || piece.kind() != Kind.QUEEN) continue;
            if (queen != -1) return -1;
            queen = square;
        }
        return queen;
    }

    private static boolean rookCanAttackQueen(ChessPosition position, int knight, int queen) {
        for (Move reply : position.legalMoves()) {
            if (position.pieceAt(reply.from()).kind() != Kind.ROOK || !position.attacksFrom(knight, reply.from())) continue;
            if (reply.to() != queen && position.playGenerated(reply).attacksFrom(reply.to(), queen)) return true;
        }
        return false;
    }

    public static Move checkingQueenFork(ChessPosition position, List<Move> moves) {
        Move candidate = null;
        for (Move move : moves) {
            if (position.pieceAt(move.from()).kind() != Kind.QUEEN || position.pieceAt(move.to()) != null) continue;
            var after = position.playGenerated(move);
            if (!after.isCheckedFrom(move.to()) || !forksMinor(after, move.to())) continue;
            var replies = after.legalMoves();
            if (replies.isEmpty() || replies.stream().anyMatch(reply -> reply.to() == move.to())) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }

    private static boolean forksMinor(ChessPosition after, int queen) {
        for (int square = 0; square < 64; square++) {
            var target = after.pieceAt(square);
            if (target != null && target.side() == after.turn()
                    && (target.kind() == Kind.BISHOP || target.kind() == Kind.KNIGHT)
                    && after.attacksFrom(queen, square)) return true;
        }
        return false;
    }

    public static Move supportedRookAttack(ChessPosition position, List<Move> moves) {
        int queen = ownQueen(position);
        if (queen < 0) return null;
        int opposingQueen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.side() == position.turn() || piece.kind() != Kind.QUEEN) continue;
            if (opposingQueen >= 0) return null;
            opposingQueen = square;
        }
        if (opposingQueen < 0) return null;
        Move candidate = null;
        for (Move move : moves) {
            if (position.pieceAt(move.from()).kind() != Kind.ROOK || position.pieceAt(move.to()) != null
                    || position.attacksFrom(move.from(), opposingQueen)) continue;
            var after = position.playGenerated(move);
            if (after.isCheck() || !after.attacksFrom(move.to(), opposingQueen) || !after.attacksFrom(queen, move.to())
                    || after.legalCapturesAndPromotions().stream().anyMatch(reply -> reply.to() == move.to()
                            && after.pieceAt(reply.from()).kind() != Kind.QUEEN)) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }
}
