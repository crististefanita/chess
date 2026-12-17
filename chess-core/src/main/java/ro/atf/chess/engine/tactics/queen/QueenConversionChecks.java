package ro.atf.chess.engine.tactics.queen;

import java.util.Comparator;
import java.util.List;
import ro.atf.chess.engine.tactics.pawn.PawnRace;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Locates checks worth comparing when the current decision gives up a material asset. */
public final class QueenConversionChecks {
    private QueenConversionChecks() { }

    public static Move checksWithKingSupport(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        int king = position.kingSquare(side);
        var moving = position.pieceAt(incumbent.from());
        if (moving.kind() != Kind.QUEEN || position.pieceAt(incumbent.to()) != null
                || QueenCounterplay.distance(king, incumbent.from()) != 1 || QueenCounterplay.distance(king, incumbent.to()) <= 1
                || !position.playGenerated(incumbent).isCheck()) return null;

        int pawn = -1;
        int opponentQueen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || square == incumbent.from()) continue;
            if (piece.kind() == Kind.PAWN && piece.side() == side && pawn == -1
                    && square / 8 == (side == Side.WHITE ? 6 : 1)) pawn = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() != side && opponentQueen == -1) opponentQueen = square;
            else return null;
        }
        if (pawn == -1 || opponentQueen == -1) return null;

        Move candidate = null;
        for (Move move : moves) {
            if (move.from() != incumbent.from() || position.pieceAt(move.to()) != null
                    || QueenCounterplay.distance(king, move.to()) != 1) continue;
            var after = position.playGenerated(move);
            if (!after.isCheckedFrom(move.to()) || canCapture(after, pawn)) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }

    private static boolean canCapture(ChessPosition position, int square) {
        return position.legalMoves().stream().anyMatch(move -> move.to() == square);
    }

    /** A supported queen can disturb the blockade or guard the pawn without moving the king into check. */
    public static List<Move> queenMovesAgainstPromotionBlockade(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        int step = side == Side.WHITE ? 8 : -8;
        int king = position.kingSquare(side);
        if (incumbent.from() != king || incumbent.to() - king != step || position.isCheck()) return List.of();
        int pawn = incumbent.to() + step;
        if (pawn / 8 != (side == Side.WHITE ? 6 : 1)) return List.of();
        var passer = position.pieceAt(pawn);
        int promotion = pawn + step;
        var blocker = position.pieceAt(promotion);
        if (passer == null || passer.kind() != Kind.PAWN || passer.side() != side || blocker == null
                || blocker.kind() != Kind.QUEEN || blocker.side() == side) return List.of();

        int queen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || square == pawn || square == promotion) continue;
            if (queen == -1 && piece.kind() == Kind.QUEEN && piece.side() == side) queen = square;
            else return List.of();
        }
        if (queen < 0) return List.of();

        int checkingQueen = queen;
        return moves.stream().filter(move -> move.from() == checkingQueen && position.pieceAt(move.to()) == null
                        && QueenCounterplay.distance(king, move.to()) == 1)
                .filter(move -> {
                    var after = position.playGenerated(move);
                    if (canCapture(after, move.to())) return false;
                    if (move.to() == incumbent.to()) return after.attacksFrom(move.to(), pawn);
                    return after.isCheckedFrom(move.to()) && !canCapture(after, pawn);
                }).toList();
    }


    /** Finds the quiet queen move that protects both the threatened pawn and its promotion square. */
    public static Move quietPromotionGuard(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        int king = position.kingSquare(side);
        if (incumbent.from() != king || position.pieceAt(incumbent.to()) != null || position.isCheck()) return null;

        int pawn = -1;
        int queen = -1;
        int opposingQueen = -1;
        int rank = side == Side.WHITE ? 6 : 1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING) continue;
            if (piece.side() == side && piece.kind() == Kind.PAWN && pawn == -1 && square / 8 == rank) pawn = square;
            else if (piece.side() == side && piece.kind() == Kind.QUEEN && queen == -1) queen = square;
            else if (piece.side() != side && piece.kind() == Kind.QUEEN && opposingQueen == -1) opposingQueen = square;
            else return null;
        }
        if (pawn == -1 || queen == -1 || opposingQueen == -1) return null;
        int promotion = pawn + (side == Side.WHITE ? 8 : -8);
        if (position.pieceAt(promotion) != null || position.attacksFrom(queen, pawn)
                || !position.attacksFrom(opposingQueen, pawn) || QueenCounterplay.distance(king, pawn) == 1
                || !position.playGenerated(incumbent).isCheckedFrom(queen)) return null;

        Move guard = null;
        for (Move move : moves) {
            if (move.from() != queen || position.pieceAt(move.to()) != null) continue;
            var after = position.playGenerated(move);
            if (after.isCheck() || !after.attacksFrom(move.to(), pawn)
                    || !after.attacksFrom(move.to(), promotion) || canCapture(after, move.to())) continue;
            if (guard != null) return null;
            guard = move;
        }
        return guard;
    }

    public static boolean leavesQueenShelter(ChessPosition position, Move move) {
        Side side = position.turn();
        if (move.from() != position.kingSquare(side) || position.pieceAt(move.to()) != null) return false;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece != null && piece.side() == side && piece.kind() == Kind.QUEEN
                    && QueenCounterplay.distance(move.from(), square) == 1
                    && QueenCounterplay.distance(move.to(), square) > 1) return true;
        }
        return false;
    }

    public static Move retainsQueenShelter(ChessPosition position, List<Move> moves, Move incumbent) {
        Side side = position.turn();
        int king = position.kingSquare(side);
        if (incumbent.from() != king || position.pieceAt(incumbent.to()) != null) return null;
        int pawn = -1;
        int queen = -1;
        int checker = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING) continue;
            if (piece.kind() == Kind.PAWN && piece.side() == side && pawn == -1
                    && square / 8 == (side == Side.WHITE ? 6 : 1)) pawn = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() == side && queen == -1) queen = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() != side && checker == -1) checker = square;
            else return null;
        }
        if (pawn == -1 || queen == -1 || checker == -1 || !position.isCheckedFrom(checker)
                || position.attacksFrom(queen, pawn) || QueenCounterplay.distance(king, queen) != 1
                || QueenCounterplay.distance(incumbent.to(), queen) <= 1) return null;
        Move candidate = null;
        for (Move move : moves) {
            if (move.from() != king || position.pieceAt(move.to()) != null
                    || QueenCounterplay.distance(move.to(), queen) != 1) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }

    public static boolean queenGuardsAdvancedPasser(ChessPosition position) {
        Side side = position.turn();
        int pawn = -1;
        int queen = -1;
        int opposingQueen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING) continue;
            if (piece.kind() == Kind.PAWN && piece.side() == side && pawn == -1
                    && square / 8 == (side == Side.WHITE ? 6 : 1)) pawn = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() == side && queen == -1) queen = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() != side && opposingQueen == -1) opposingQueen = square;
            else return false;
        }
        return pawn != -1 && queen != -1 && opposingQueen != -1 && position.isCheckedFrom(opposingQueen)
                && position.attacksFrom(queen, pawn);
    }


    public static Move interposesForAdvancedPasser(ChessPosition position, List<Move> moves, Move incumbent, boolean breaksShelter) {
        if (position.pieceAt(incumbent.from()).kind() != Kind.KING || position.pieceAt(incumbent.to()) != null) return null;
        Side side = position.turn();
        int pawn = -1;
        int queen = -1;
        int checker = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING) continue;
            if (piece.kind() == Kind.PAWN && piece.side() == side && pawn == -1
                    && square / 8 == (side == Side.WHITE ? 6 : 1)) pawn = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() == side && queen == -1) queen = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() != side && checker == -1) checker = square;
            else return null;
        }
        if (pawn == -1 || queen == -1 || checker == -1 || !position.isCheckedFrom(checker)) return null;
        if (!breaksShelter && position.attacksFrom(queen, pawn)) return null;
        Move candidate = null;
        for (Move move : moves) {
            if (move.from() != queen || position.pieceAt(move.to()) != null
                    || QueenCounterplay.distance(move.to(), incumbent.from()) != 1) continue;
            if (!position.playGenerated(move).attacksFrom(move.to(), pawn)) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }


    public static Move checkingDefenseOfPasser(ChessPosition position, List<Move> moves, Move incumbent) {
        if (position.pieceAt(incumbent.from()).kind() != Kind.QUEEN || position.pieceAt(incumbent.to()) != null) return null;
        var after = position.playGenerated(incumbent);
        if (!after.isCheckedFrom(incumbent.to())) return null;
        int replies = after.legalMoves().size();

        int enemyQueen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || piece.kind() == Kind.PAWN) continue;
            if (piece.kind() != Kind.QUEEN) return null;
            if (piece.side() == position.turn()) {
                if (square != incumbent.from()) return null;
            } else {
                if (enemyQueen != -1) return null;
                enemyQueen = square;
            }
        }
        if (enemyQueen == -1) return null;

        Move candidate = null;
        for (int square = 8; square < 56; square++) {
            var pawn = position.pieceAt(square);
            if (pawn == null || pawn.side() != position.turn() || pawn.kind() != Kind.PAWN
                    || !PawnRace.isPassedPawn(position, square)) continue;
            int forward = square + (position.turn() == Side.WHITE ? 8 : -8);
            int defended = position.attacksFrom(enemyQueen, square) ? square : forward;
            if ((defended == forward && position.pieceAt(forward) != null)
                    || !position.attacksFrom(enemyQueen, defended) || !position.attacksFrom(incumbent.from(), defended)
                    || !after.attacksFrom(enemyQueen, defended) || after.attacksFrom(incumbent.to(), defended)) continue;
            for (Move move : moves) {
                if (move.from() != incumbent.from() || position.pieceAt(move.to()) != null) continue;
                var next = position.playGenerated(move);
                if (!next.isCheckedFrom(move.to()) || !next.attacksFrom(move.to(), defended)
                        || next.legalMoves().size() > replies) continue;
                if (candidate != null && !candidate.equals(move)) return null;
                candidate = move;
            }
        }
        return candidate;
    }

    public static Move protectedAdvanceAfterQueenRetreat(ChessPosition position, ChessPosition lastOwnTurn,
                                                        List<Move> moves, Move incumbent) {
        var queen = position.pieceAt(incumbent.from());
        if (queen.kind() != Kind.QUEEN || !queen.equals(lastOwnTurn.pieceAt(incumbent.to()))
                || position.pieceAt(incumbent.to()) != null) return null;
        int enemyQueens = 0;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || piece.kind() == Kind.PAWN) continue;
            if (piece.kind() != Kind.QUEEN) return null;
            if (piece.side() == position.turn()) {
                if (square != incumbent.from()) return null;
            } else if (++enemyQueens > 1) return null;
        }
        if (enemyQueens != 1) return null;

        Move candidate = null;
        int step = position.turn() == Side.WHITE ? 8 : -8;
        for (Move move : moves) {
            if (move.to() - move.from() != step || position.pieceAt(move.to()) != null
                    || position.pieceAt(move.from()).kind() != Kind.PAWN || !PawnRace.isPassedPawn(position, move.from())
                    || !position.playGenerated(move).attacksFrom(incumbent.from(), move.to())) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }

    public static Move preparesContestedPromotion(ChessPosition position, List<Move> moves, Move incumbent) {
        var pawn = position.pieceAt(incumbent.from());
        Side side = position.turn();
        int step = side == Side.WHITE ? 8 : -8;
        if (pawn.kind() != Kind.PAWN || incumbent.to() - incumbent.from() != step
                || incumbent.to() / 8 != (side == Side.WHITE ? 6 : 1)
                || position.pieceAt(incumbent.to()) != null) return null;

        int ownQueen = -1;
        int opposingQueen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || square == incumbent.from()) continue;
            if (piece.kind() != Kind.QUEEN) return null;
            if (piece.side() == side && ownQueen == -1) ownQueen = square;
            else if (piece.side() != side && opposingQueen == -1) opposingQueen = square;
            else return null;
        }
        int promotion = incumbent.to() + step;
        if (ownQueen == -1 || opposingQueen == -1) return null;
        int king = position.kingSquare(side);
        if (king == promotion) {
            if (!position.attacksFrom(opposingQueen, incumbent.from()) || position.attacksFrom(ownQueen, incumbent.from())) return null;
            return screensAttackedPasser(position, moves, ownQueen, opposingQueen, incumbent.from());
        }
        if (!position.attacksFrom(opposingQueen, promotion)) return null;
        if (QueenCounterplay.distance(king, ownQueen) == 1 && QueenCounterplay.distance(incumbent.from(), ownQueen) == 1
                && !position.attacksFrom(opposingQueen, ownQueen)) {
            var clearance = clearQueenFile(position, moves, ownQueen, opposingQueen, king);
            if (clearance != null) return clearance;
        }
        if (QueenCounterplay.distance(king, promotion) > 1) {
            Move guard = null;
            for (Move move : moves) {
                if (move.from() != king || move.to() == incumbent.to() || position.pieceAt(move.to()) != null
                        || QueenCounterplay.distance(move.to(), promotion) != 1
                        || QueenCounterplay.distance(move.to(), incumbent.to()) != 1) continue;
                if (guard != null) return null;
                guard = move;
            }
            if (guard != null) return guard;
        }
        return null;
    }

    private static Move screensAttackedPasser(ChessPosition position, List<Move> moves, int queen, int opposingQueen, int pawn) {
        int defendingKing = position.kingSquare(position.turn().other());
        int file = queen % 8;
        if (file <= Math.min(defendingKing % 8, pawn % 8) || file >= Math.max(defendingKing % 8, pawn % 8)) return null;
        Move candidate = null;
        for (Move move : moves) {
            if (move.from() != queen || move.to() % 8 != file || position.pieceAt(move.to()) != null
                    || QueenCounterplay.distance(move.to(), defendingKing) <= 1) continue;
            var next = position.playGenerated(move);
            if (!next.attacksFrom(move.to(), pawn) || next.attacksFrom(opposingQueen, move.to())) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }

    private static Move clearQueenFile(ChessPosition position, List<Move> moves, int queen, int opposingQueen, int king) {
        Move candidate = null;
        int shortest = 8;
        int away = Integer.signum(queen / 8 - king / 8);
        if (away == 0) return null;
        for (Move move : moves) {
            if (move.from() != queen || move.to() % 8 != queen % 8 || position.pieceAt(move.to()) != null
                    || Integer.signum(move.to() / 8 - queen / 8) != away
                    || position.playGenerated(move).attacksFrom(opposingQueen, move.to())) continue;
            int distance = Math.abs(move.to() / 8 - queen / 8);
            if (distance < shortest) {
                shortest = distance;
                candidate = move;
            }
        }
        return candidate;
    }

    public static Move checksWhileGuardingPromotion(ChessPosition position, List<Move> moves, Move incumbent) {
        if (position.pieceAt(incumbent.from()).kind() != Kind.KING || position.pieceAt(incumbent.to()) != null) return null;
        int promotion = -1;
        int queen = -1;
        int opposingQueen = -1;
        Side side = position.turn();
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING) continue;
            if (piece.kind() == Kind.PAWN && piece.side() == side && promotion == -1) {
                int rank = (side == Side.WHITE ? square : square ^ 56) / 8;
                if (rank < 5) return null;
                promotion = (side == Side.WHITE ? 56 : 0) + square % 8;
            } else if (piece.kind() == Kind.QUEEN && piece.side() == side && queen == -1) queen = square;
            else if (piece.kind() == Kind.QUEEN && piece.side() != side && opposingQueen == -1) opposingQueen = square;
            else return null;
        }
        if (promotion == -1 || queen == -1 || opposingQueen == -1
                || QueenCounterplay.distance(incumbent.from(), promotion) != 1
                || QueenCounterplay.distance(incumbent.to(), promotion) <= 1) return null;

        Move candidate = null;
        int defendingKing = position.kingSquare(side.other());
        for (Move move : moves) {
            if (move.from() != queen || position.pieceAt(move.to()) != null) continue;
            if (move.to() % 8 != defendingKing % 8 && move.to() / 8 != defendingKing / 8) continue;
            var checked = position.playGenerated(move);
            if (!checked.isCheckedFrom(move.to()) || checked.legalMoves().stream().anyMatch(reply -> reply.to() == move.to())) continue;
            if (candidate != null) return null;
            candidate = move;
        }
        return candidate;
    }

    /** Compare king escapes from a queen check with a passive queen block in a sparse ending. */
    public static List<Move> kingEvasionsFromQueenCheck(ChessPosition position, List<Move> moves, Move incumbent) {
        if (!position.isCheck() || position.pieceAt(incumbent.from()).kind() != Kind.QUEEN
                || position.pieceAt(incumbent.to()) != null) return List.of();
        var side = position.turn();
        int opposingQueen = -1;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING || piece.kind() == Kind.PAWN || square == incumbent.from()) continue;
            if (piece.kind() != Kind.QUEEN || piece.side() == side || opposingQueen >= 0) return List.of();
            opposingQueen = square;
        }
        if (opposingQueen < 0 || !position.isCheckedFrom(opposingQueen)) return List.of();
        int king = position.kingSquare(side);
        return moves.stream().filter(move -> move.from() == king)
                .sorted(Comparator.comparingInt(move -> QueenCounterplay.distance(move.to(), incumbent.from())))
                .toList();
    }
}
