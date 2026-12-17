package ro.atf.chess.puzzle;

import java.util.ArrayList;
import java.util.List;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Proves a short material continuation after all legal replies to a capture. */
final class QuestPayoffProof {
    private static final int MAX_SOLVER_MOVES = 2;
    private static final int MAX_VISITS = 2_000;

    private final Side solver;
    private final int floor;
    private int visits;

    private QuestPayoffProof(Side solver, int floor) {
        this.solver = solver;
        this.floor = floor;
    }

    static List<Move> afterCapture(ChessPosition position, Side solver, int floor) {
        try {
            return new QuestPayoffProof(solver, floor).coverReplies(position, MAX_SOLVER_MOVES);
        } catch (BudgetExhausted unfinished) {
            return null;
        }
    }

    private List<Move> coverReplies(ChessPosition position, int remaining) {
        boolean atFloor = QuestPayoff.balance(position, solver) >= floor;
        if (remaining == 0 && !atFloor) return null;
        var replies = position.legalMoves();
        if (replies.isEmpty()) return null;
        List<Move> witness = List.of();
        for (Move reply : replies) {
            visit();
            var next = position.playGenerated(reply);
            List<Move> continuation = atFloor && next.hasLegalMove() && QuestPayoff.balance(next, solver) >= floor
                    ? List.of() : remaining == 0 ? null : findFinish(next, remaining);
            if (continuation == null) return null;
            if (!continuation.isEmpty() && continuation.size() >= witness.size()) {
                witness = prepend(reply, continuation);
            }
        }
        return witness;
    }

    private List<Move> findFinish(ChessPosition position, int remaining) {
        var captures = position.legalCapturesAndPromotions();
        var moves = new ArrayList<>(captures);
        if (remaining > 1 || QuestPayoff.balance(position, solver) >= floor) {
            for (Move move : position.legalMoves()) {
                if (!captures.contains(move)) moves.add(move);
            }
        }
        for (Move move : moves) {
            visit();
            var after = position.playGenerated(move);
            var witness = coverReplies(after, remaining - 1);
            if (witness != null) return prepend(move, witness);
        }
        return null;
    }

    private static List<Move> prepend(Move move, List<Move> tail) {
        var line = new ArrayList<Move>(tail.size() + 1);
        line.add(move);
        line.addAll(tail);
        return List.copyOf(line);
    }

    private void visit() {
        if (++visits > MAX_VISITS) throw new BudgetExhausted();
    }

    private static final class BudgetExhausted extends RuntimeException {
        private BudgetExhausted() { super(null, null, false, false); }
    }
}
