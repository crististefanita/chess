package ro.atf.chess.engine.tactics.pawn;

import java.util.List;
import ro.atf.chess.analysis.MatchPositionEvaluation;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Piece;
import ro.atf.chess.position.ChessPosition.Side;

/** Conservative empty-file pawn-race geometry; it does not certify a game result. */
public final class PawnRace {
    private PawnRace() { }

    public static boolean kingBlocksPassedPawn(ChessPosition position, int square, Piece pawn) {
        int front = square + direction(pawn.side());
        if (front < 0 || front >= 64) return false;
        var blocker = position.pieceAt(front);
        return blocker != null && blocker.side() != pawn.side() && blocker.kind() == Kind.KING
                && passedPawn(position, square, pawn);
    }

    static boolean outsidePawnAdvance(ChessPosition position, Move move) {
        var pawn = position.pieceAt(move.from());
        if (pawn == null || pawn.kind() != Kind.PAWN || pawn.side() != position.turn()
                || MatchPositionEvaluation.phase(position) != 0 || position.pieceAt(move.to()) != null
                || move.to() - move.from() != direction(pawn.side())) return false;
        for (int square = 0; square < 64; square++) {
            var blocked = position.pieceAt(square);
            if (blocked != null && blocked.kind() == Kind.PAWN && blocked.side() != pawn.side()
                    && kingBlocksPassedPawn(position, square, blocked)
                    && uncatchableOutsidePasser(position, square, blocked, move.from())) return true;
        }
        return false;
    }

    public static boolean uncatchableOutsidePasser(ChessPosition position, int blockedSquare, Piece blockedPawn) {
        return uncatchableOutsidePasser(position, blockedSquare, blockedPawn, -1);
    }

    private static boolean uncatchableOutsidePasser(ChessPosition position, int blockedSquare,
                                                   Piece blockedPawn, int requiredPawn) {
        int defendingKing = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece != null && piece.side() == blockedPawn.side() && piece.kind() == Kind.KING) {
                defendingKing = square;
                break;
            }
        }
        for (int square = 0; square < 64; square++) {
            if (requiredPawn >= 0 && square != requiredPawn) continue;
            var pawn = position.pieceAt(square);
            if (pawn == null || pawn.kind() != Kind.PAWN || pawn.side() == blockedPawn.side()
                    || Math.abs(square % 8 - blockedSquare % 8) < 2
                    || !passedPawn(position, square, pawn) || !clearAdvance(position, square, pawn.side())) continue;
            int promotion = (pawn.side() == Side.WHITE ? 56 : 0) + square % 8;
            int pawnMoves = Math.abs(promotion / 8 - square / 8);
            int kingMoves = pawnMoves + (position.turn() == blockedPawn.side() ? 1 : 0);
            int distance = Math.max(Math.abs(defendingKing % 8 - promotion % 8),
                    Math.abs(defendingKing / 8 - promotion / 8));
            // Include capture on the promotion square after the defender's initial tempo.
            // Ignoring an initial double push makes this bound conservative.
            if (distance > kingMoves) return true;
        }
        return false;
    }

    public static boolean opensPassedPawnFile(ChessPosition after, int captureSquare, Side side) {
        int square = captureSquare - direction(side);
        if (square / 8 != (side == Side.WHITE ? 5 : 2)) return false;
        var pawn = after.pieceAt(square);
        return pawn != null && pawn.side() == side && pawn.kind() == Kind.PAWN && passedPawn(after, square, pawn);
    }

    /** A bonus for a passed pawn close to promotion whose next square is clear. */
    public static int nearPromotionPressure(ChessPosition position, int pawnValue) {
        int pressure = 0;
        for (int square = 8; square < 56; square++) {
            var pawn = position.pieceAt(square);
            if (pawn == null || pawn.kind() != Kind.PAWN) continue;
            int relativeRank = pawn.side() == Side.WHITE ? square / 8 : 7 - square / 8;
            if (relativeRank < 5 || position.pieceAt(square + direction(pawn.side())) != null
                    || !passedPawn(position, square, pawn)) continue;
            int credit = relativeRank == 6 ? pawnValue : 35 * pawnValue / 100;
            pressure += pawn.side() == position.turn() ? credit : -credit;
        }
        return pressure;
    }

    public static boolean isPassedPawn(ChessPosition position, int square) {
        var pawn = position.pieceAt(square);
        return pawn != null && pawn.kind() == Kind.PAWN && passedPawn(position, square, pawn);
    }

    /** A rook and knight can trade time on one wing for a passer on the other. */
    public static boolean opposedFlanks(ChessPosition position) {
        Side side = position.turn();
        int rook = -1;
        int opponentRook = -1;
        int knight = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || piece.kind() == Kind.PAWN) continue;
            if (piece.kind() == Kind.ROOK && piece.side() == side && rook < 0) rook = square;
            else if (piece.kind() == Kind.ROOK && piece.side() != side && opponentRook < 0) opponentRook = square;
            else if (piece.kind() == Kind.KNIGHT && piece.side() == side && knight < 0) knight = square;
            else return false;
        }
        if (rook < 0 || opponentRook < 0 || knight < 0) return false;

        for (int square = 8; square < 56; square++) {
            var pawn = position.pieceAt(square);
            if (pawn == null || pawn.kind() != Kind.PAWN || pawn.side() == side || !outerFile(square)
                    || relativeRank(square, pawn.side()) < 3 || !passedPawn(position, square, pawn)) continue;
            if (hasCounterplay(position, square, side, rook, opponentRook, knight)) return true;
        }
        return false;
    }

    private static boolean hasCounterplay(ChessPosition position, int opponentPasser, Side side, int rook, int opponentRook, int knight) {
        for (int square = 8; square < 56; square++) {
            var pawn = position.pieceAt(square);
            if (pawn == null || pawn.kind() != Kind.PAWN || pawn.side() != side || !outerFile(square)
                    || Math.abs(square % 8 - opponentPasser % 8) < 4) continue;
            if (passedPawn(position, square, pawn)) return true;
            // A rook defending the knight can keep its placement while the outside pawns trade.
            if (position.attacksFrom(rook, knight) && position.attacksFrom(opponentRook, knight)
                    && opensOutsideFile(position, square, side)) return true;
        }
        return false;
    }

    private static boolean opensOutsideFile(ChessPosition position, int square, Side side) {
        if (relativeRank(square, side) != 2 || square % 8 != 0 && square % 8 != 7) return false;
        int step = direction(side);
        int target = square + step;
        int neighbor = target + (target % 8 == 0 ? 1 : -1);
        if (position.pieceAt(target) != null || !pawnOn(position, neighbor, side)
                || !pawnOn(position, neighbor + step, side.other())) return false;
        var push = new Move(square, target, null);
        if (!position.legalMoves().contains(push)) return false;
        var offered = position.playGenerated(push);
        var take = new Move(neighbor + step, target, null);
        if (!offered.legalCapturesAndPromotions().contains(take)) return false;
        var accepted = offered.playGenerated(take);
        var advance = new Move(neighbor, neighbor + step, null);
        return accepted.legalMoves().contains(advance)
                && isPassedPawn(accepted.playGenerated(advance), advance.to());
    }

    /** Keep the knight in position to stop the connected passers while advancing on the other flank. */
    public static Move counterplayWithKnightBlockade(ChessPosition position, List<Move> moves) {
        Side enemy = position.turn().other();
        int promotionRank = enemy == Side.WHITE ? 56 : 0;
        int step = direction(enemy);
        for (int file : new int[] {0, 7}) {
            int adjacent = file == 0 ? 1 : 6;
            int outside = promotionRank + file;
            int inside = promotionRank + adjacent;
            int outsidePawn = advancedPasser(position, outside, step, enemy, 5);
            if (outsidePawn < 0) continue;
            for (int front = inside - step; relativeRank(front, enemy) >= 4; front -= step) {
                if (!pawnOn(position, front, enemy) || !isPassedPawn(position, front)) continue;
                int next = front + step;
                var existing = position.pieceAt(next);
                if (existing != null && existing.kind() == Kind.KNIGHT && existing.side() == position.turn()
                        && position.attacksFrom(next, outside)) {
                    var advance = advanceBehindRook(position, moves, front % 8);
                    if (advance != null) return advance;
                    var escort = supportBlockedPasser(position, moves, front % 8, file);
                    if (escort != null) return escort;
                }
                var defense = knightBetweenPassers(position, moves, next, inside, outsidePawn + step, outside);
                if (defense != null) return defense;
            }
        }
        return null;
    }

    private static Move advanceBehindRook(ChessPosition position, List<Move> moves, int opposingFile) {
        Side side = position.turn();
        int step = direction(side);
        for (Move move : moves) {
            if (move.to() - move.from() != step || position.pieceAt(move.to()) != null || !pawnOn(position, move.from(), side)
                    || Math.abs(move.from() % 8 - opposingFile) < 4 || !isPassedPawn(position, move.from())) continue;
            if (rookBehind(position, move.from(), side) >= 0) return move;
        }
        return null;
    }

    private static Move supportBlockedPasser(ChessPosition position, List<Move> moves, int opposingFile, int edgeFile) {
        Side side = position.turn();
        int step = direction(side);
        int king = position.kingSquare(side);
        int penultimateRank = side == Side.WHITE ? 48 : 8;
        for (int file = 0; file < 8; file++) {
            if (Math.abs(file - opposingFile) < 4 || Math.abs(file - king % 8) != 1) continue;
            int passer = penultimateRank + file;
            var blocker = position.pieceAt(passer + step);
            int rows = Math.abs(king / 8 - passer / 8);
            if (!pawnOn(position, passer, side) || !isPassedPawn(position, passer)
                    || blocker == null || blocker.kind() != Kind.ROOK || blocker.side() == side
                    || rows < 2 || rows > 3 || (king - passer) * step >= 0) continue;
            int rook = rookBehind(position, passer, side);
            if (rook < 0) return rookSupportFromBehind(position, moves, passer, step);
            if (Math.abs(rook / 8 - passer / 8) > rows) return null;
            // A safe check can first drive the opposing king away from its pawn's file.
            if (position.kingSquare(side.other()) % 8 == edgeFile && safeRookCheckOnFile(position, moves, edgeFile)) return null;
            var approach = new Move(king, king + step, null);
            if (moves.contains(approach)) return approach;
        }
        return null;
    }

    private static boolean safeRookCheckOnFile(ChessPosition position, List<Move> moves, int file) {
        for (Move move : moves) {
            if (move.to() % 8 != file || position.pieceAt(move.from()).kind() != Kind.ROOK) continue;
            var after = position.playGenerated(move);
            if (after.isCheck() && after.legalCapturesAndPromotions().stream().noneMatch(reply -> reply.to() == move.to())) return true;
        }
        return false;
    }

    private static int rookBehind(ChessPosition position, int passer, Side side) {
        int step = direction(side);
        for (int square = passer - step; square >= 0 && square < 64; square -= step) {
            var piece = position.pieceAt(square);
            if (piece != null) return piece.kind() == Kind.ROOK && piece.side() == side ? square : -1;
        }
        return -1;
    }

    private static int advancedPasser(ChessPosition position, int promotion, int step, Side side, int minimumRank) {
        for (int square = promotion - step; relativeRank(square, side) >= minimumRank; square -= step) {
            if (pawnOn(position, square, side) && isPassedPawn(position, square)) return square;
        }
        return -1;
    }

    private static Move knightBetweenPassers(ChessPosition position, List<Move> moves, int next, int inside,
                                              int outsideNext, int outside) {
        Move staging = null;
        for (Move move : moves) {
            if (position.pieceAt(move.from()).kind() != Kind.KNIGHT || !rookThreatens(position, move.from())) continue;
            var after = position.playGenerated(move);
            boolean blockades = move.to() == next && after.attacksFrom(move.to(), outside);
            boolean prepares = after.attacksFrom(move.to(), next)
                    && (after.attacksFrom(move.to(), inside) || after.attacksFrom(move.to(), outsideNext));
            if ((!blockades && !prepares)
                    || after.legalCapturesAndPromotions().stream().anyMatch(reply -> reply.to() == move.to())) continue;
            if (blockades) return move;
            staging = move;
        }
        return staging;
    }

    private static boolean rookThreatens(ChessPosition position, int knight) {
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece != null && piece.kind() == Kind.ROOK && piece.side() != position.turn()
                    && position.attacksFrom(square, knight)) return true;
        }
        return false;
    }

    /** The next step of the outside-pawn plan, before its search comparison. */
    public static Move flankCounterplay(ChessPosition position, List<Move> moves) {
        Side side = position.turn();
        int step = direction(side);
        int king = position.kingSquare(side);
        for (Move move : moves) {
            if (move.to() - move.from() == step && pawnOn(position, move.from(), side)
                    && opensOutsideFile(position, move.from(), side)) return move;
        }
        for (int file : new int[] {0, 7}) {
            for (int rank = 3; rank <= 4; rank++) {
                int outside = rank * 8 + file;
                if (!pawnOn(position, outside, side.other()) || !isPassedPawn(position, outside)) continue;
                int neighbor = outside + (file == 0 ? 1 : -1);
                for (int passed = neighbor; passed >= 8 && passed < 56; passed += step) {
                    if (!pawnOn(position, passed, side) || !isPassedPawn(position, passed)) continue;
                    int guard = outside - 2 * step;
                    var blockade = new Move(king, guard, null);
                    if (king % 8 != file && moves.contains(blockade)) return blockade;
                    if (king % 8 == file && (king == guard || king == outside - step)) {
                        var progress = reinforceOrAdvance(position, moves, passed, step);
                        if (progress != null) return progress;
                    }
                }
            }
        }
        return null;
    }

    /** Keeps a connected flank pawn which the opposing rook could take after an unrelated capture. */
    public static Move saveAttackedFlankPawn(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        var capture = position.pieceAt(incumbent.to());
        if (position.isCheck() || position.pieceAt(incumbent.from()).kind() != Kind.ROOK
                || capture == null || capture.kind() != Kind.PAWN) return null;
        var afterCapture = position.playGenerated(incumbent);
        int vulnerable = -1;
        for (Move reply : afterCapture.legalCapturesAndPromotions()) {
            int target = reply.to();
            if (afterCapture.pieceAt(reply.from()).kind() != Kind.ROOK || !pawnOn(afterCapture, target, side)
                    || !outerFile(target) || Math.abs(target % 8 - incumbent.to() % 8) < 2
                    || !connectedPawn(position, target, side)) continue;
            if (vulnerable != -1 && vulnerable != target) return null;
            vulnerable = target;
        }
        if (vulnerable == -1) return null;

        var advance = new Move(vulnerable, vulnerable + direction(side), null);
        Move guard = null;
        for (Move move : moves) {
            var piece = position.pieceAt(move.from());
            if (piece.kind() != Kind.BISHOP || position.pieceAt(move.to()) != null) continue;
            var defended = position.playGenerated(move);
            if (!defended.attacksFrom(move.to(), vulnerable) || canBeCaptured(defended, move.to())) continue;
            if (guard != null) return null;
            guard = move;
        }
        // Keep the pawn on its square when the bishop can protect it without conceding material.
        if (guard != null) return guard;
        return moves.contains(advance) && !canBeCaptured(position.playGenerated(advance), advance.to()) ? advance : null;
    }

    private static boolean connectedPawn(ChessPosition position, int square, Side side) {
        int file = square % 8;
        int rank = square / 8;
        for (int neighbor = Math.max(0, file - 1); neighbor <= Math.min(7, file + 1); neighbor++) {
            if (neighbor == file) continue;
            for (int row = Math.max(1, rank - 1); row <= Math.min(6, rank + 1); row++) {
                if (pawnOn(position, row * 8 + neighbor, side)) return true;
            }
        }
        return false;
    }

    private static boolean canBeCaptured(ChessPosition position, int square) {
        return position.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == square);
    }

    public static boolean opensOutsideFile(ChessPosition position, Move push) {
        return push.to() - push.from() == direction(position.turn()) && pawnOn(position, push.from(), position.turn())
                && opensOutsideFile(position, push.from(), position.turn());
    }

    private static Move reinforceOrAdvance(ChessPosition position, List<Move> moves, int passer, int step) {
        var advance = new Move(passer, passer + step, null);
        if (!moves.contains(advance)) return null;
        var advanced = position.playGenerated(advance);
        for (Move reply : advanced.legalCapturesAndPromotions()) {
            if (reply.to() != advance.to() || advanced.pieceAt(reply.from()).kind() != Kind.ROOK) continue;
            var taken = advanced.playGenerated(reply);
            if (taken.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == advance.to())) continue;
            return rookSupportFromBehind(position, moves, passer, step);
        }
        return advance;
    }

    private static Move rookSupportFromBehind(ChessPosition position, List<Move> moves, int passer, int step) {
        for (Move move : moves) {
            if (position.pieceAt(move.from()).kind() != Kind.ROOK || move.to() % 8 != passer % 8
                    || (move.to() - passer) * step >= 0) continue;
            if (position.playGenerated(move).attacksFrom(move.to(), passer)) return move;
        }
        return null;
    }

    public static int racingPressure(ChessPosition position, int pawnValue) {
        int score = 0;
        for (int square = 8; square < 56; square++) {
            var pawn = position.pieceAt(square);
            if (pawn == null || pawn.kind() != Kind.PAWN) continue;
            Side side = pawn.side();
            int rank = relativeRank(square, side);
            if (rank < 3 || !passedPawn(position, square, pawn)) continue;
            int next = square + direction(side);
            int king = position.kingSquare(side.other());
            int steps = rank - 2;
            int credit = pawnValue * steps * steps / 6;
            if (position.pieceAt(next) != null
                    || Math.max(Math.abs(king % 8 - next % 8), Math.abs(king / 8 - next / 8)) <= 1) credit /= 4;
            score += side == position.turn() ? credit : -credit;
        }
        return score;
    }

    private static boolean pawnOn(ChessPosition position, int square, Side side) {
        var pawn = position.pieceAt(square);
        return pawn != null && pawn.kind() == Kind.PAWN && pawn.side() == side;
    }

    private static boolean outerFile(int square) { return square % 8 <= 1 || square % 8 >= 6; }

    private static int relativeRank(int square, Side side) { return side == Side.WHITE ? square / 8 : 7 - square / 8; }

    private static boolean passedPawn(ChessPosition position, int square, Piece pawn) {
        int step = direction(pawn.side());
        for (int ahead = square + step; ahead >= 0 && ahead < 64; ahead += step) {
            for (int file = Math.max(0, square % 8 - 1); file <= Math.min(7, square % 8 + 1); file++) {
                var other = position.pieceAt(ahead / 8 * 8 + file);
                if (other != null && other.side() != pawn.side() && other.kind() == Kind.PAWN) return false;
            }
        }
        return true;
    }

    private static boolean clearAdvance(ChessPosition position, int square, Side side) {
        int step = direction(side);
        for (int ahead = square + step; ahead >= 0 && ahead < 64; ahead += step)
            if (position.pieceAt(ahead) != null) return false;
        return true;
    }

    private static int direction(Side side) { return side == Side.WHITE ? 8 : -8; }
}
