package ro.atf.chess.engine.tactics.rook;

import java.util.List;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Nominates ways to preserve an active rook and bishop before an equal-depth comparison. */
public final class RookBishopActivity {
    private RookBishopActivity() { }

    public static Move candidate(ChessPosition position, List<Move> moves, Move incumbent) {
        if (position.isCheck() || position.pieceAt(incumbent.to()) != null) return null;
        return switch (position.pieceAt(incumbent.from()).kind()) {
            case ROOK -> shorterRookRetreat(position, moves, incumbent);
            case BISHOP -> {
                var battery = discoveredCheckBattery(position, moves, incumbent);
                yield battery == null ? protectedFlankPush(position, moves, incumbent) : battery;
            }
            default -> null;
        };
    }

    private static Move shorterRookRetreat(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        int file = incumbent.from() % 8;
        int king = position.kingSquare(side.other());
        if (incumbent.to() % 8 != file || distance(king, incumbent.from()) != 1) return null;
        int bishop = -1;
        var retreated = position.playGenerated(incumbent);
        for (int square = file; square < 64; square += 8) {
            var piece = position.pieceAt(square);
            if (piece != null && piece.kind() == Kind.BISHOP && piece.side() == side && distance(king, square) == 1
                    && retreated.attacksFrom(incumbent.to(), square)) {
                bishop = square;
                break;
            }
        }
        if (bishop < 0) return null;
        int step = Integer.signum(incumbent.to() - incumbent.from()) * 8;
        for (int square = incumbent.from() + step; square != incumbent.to(); square += step) {
            if (position.pieceAt(square) != null) return null;
            var move = new Move(incumbent.from(), square, null);
            if (!moves.contains(move)) continue;
            var after = position.playGenerated(move);
            if (after.attacksFrom(square, bishop) && !canBeCaptured(after, square)) return move;
        }
        return null;
    }

    private static Move discoveredCheckBattery(ChessPosition position, List<Move> moves, Move incumbent) {
        int bishop = incumbent.from();
        int king = position.kingSquare(position.turn().other());
        int step;
        if (king / 8 == bishop / 8) step = Integer.signum(king - bishop);
        else if (king % 8 == bishop % 8) step = Integer.signum(king - bishop) * 8;
        else return null;
        if (distance(king, bishop) < 2) return null;
        for (int square = bishop + step; square != king; square += step) {
            if (position.pieceAt(square) != null) return null;
        }
        int behind = bishop - step;
        if (behind < 0 || behind >= 64 || distance(bishop, behind) != 1 || position.pieceAt(behind) != null) return null;
        Move battery = null;
        for (Move move : moves) {
            if (move.to() != behind || position.pieceAt(move.from()).kind() != Kind.ROOK
                    || canBeCaptured(position.playGenerated(move), behind)) continue;
            if (battery != null) return null;
            battery = move;
        }
        return battery;
    }

    private static Move protectedFlankPush(ChessPosition position, List<Move> moves, Move incumbent) {
        if (!canBeChasedByPawn(position, incumbent)) return null;
        Side side = position.turn();
        int step = side == Side.WHITE ? 8 : -8;
        Move push = null;
        for (int file : new int[] {0, 7}) {
            int neighbor = file == 0 ? 1 : -1;
            for (int rank = 2; rank <= 5; rank++) {
                int square = rank * 8 + file;
                int partner = square + neighbor;
                if (!pawn(position, square, side) || !pawn(position, partner, side)
                        || !position.attacksFrom(incumbent.from(), partner)) continue;
                var advance = new Move(square, square + step, null);
                if (!moves.contains(advance) || position.pieceAt(advance.to()) != null
                        || canBeCaptured(position.playGenerated(advance), advance.to())) continue;
                if (push != null) return null;
                push = advance;
            }
        }
        return push;
    }

    private static boolean canBeChasedByPawn(ChessPosition position, Move incumbent) {
        var exposed = position.playGenerated(incumbent);
        Side attacker = exposed.turn();
        int advance = attacker == Side.WHITE ? 8 : -8;
        for (Move reply : exposed.legalMoves()) {
            if (reply.to() - reply.from() != advance || !pawn(exposed, reply.from(), attacker)
                    || exposed.pieceAt(reply.to()) != null) continue;
            var challenged = exposed.playGenerated(reply);
            if (!challenged.attacksFrom(reply.to(), incumbent.to())) continue;
            int adjacentRank = reply.from() / 8;
            for (int file = Math.max(0, reply.to() % 8 - 1); file <= Math.min(7, reply.to() % 8 + 1); file++) {
                int guard = adjacentRank * 8 + file;
                if (pawn(challenged, guard, attacker) && challenged.attacksFrom(guard, reply.to())) return true;
            }
        }
        return false;
    }

    private static boolean pawn(ChessPosition position, int square, Side side) {
        var piece = position.pieceAt(square);
        return piece != null && piece.kind() == Kind.PAWN && piece.side() == side;
    }

    private static boolean canBeCaptured(ChessPosition position, int square) {
        return position.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == square);
    }

    private static int distance(int first, int second) {
        return Math.max(Math.abs(first % 8 - second % 8), Math.abs(first / 8 - second / 8));
    }
}
