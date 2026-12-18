package ro.atf.chess.puzzle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Proves a short material continuation against every legal reply. */
final class QuestPayoffProof {
    private static final int MAX_VISITS = 2_000;
    private static final int EARLY_FINISH_MOVES = 3;

    private final Side solver;
    private final int floor;
    private final Map<FinishKey, Optional<List<Move>>> finishes;
    private int visits;

    private QuestPayoffProof(Side solver, int floor, boolean settleMaterial) {
        this.solver = solver;
        this.floor = floor;
        this.finishes = settleMaterial ? new HashMap<>() : null;
    }

    static List<Move> afterMove(ChessPosition position, Side solver, int floor, int moves) {
        return new QuestPayoffProof(solver, floor, false).prove(position, moves);
    }

    static List<Move> afterEarlyFinish(ChessPosition position, Side solver, int floor) {
        return new QuestPayoffProof(solver, floor, true).prove(position, EARLY_FINISH_MOVES);
    }

    private List<Move> prove(ChessPosition position, int moves) {
        try {
            return coverReplies(position, moves);
        } catch (BudgetExhausted unfinished) {
            return null;
        }
    }

    private List<Move> coverReplies(ChessPosition position, int remaining) {
        boolean atFloor = QuestPayoff.balance(position, solver) >= floor;
        if (remaining == 0 && !atFloor) return null;
        var replies = position.legalMoves();
        if (replies.isEmpty()) return null;
        if (finishes != null && remaining < EARLY_FINISH_MOVES) {
            var captures = position.legalCapturesAndPromotions();
            replies = new ArrayList<>(replies);
            replies.sort(Comparator.comparingInt(reply -> captures.contains(reply) ? 0 : 1));
        }
        List<Move> witness = List.of();
        for (Move reply : replies) {
            visit();
            var next = position.playGenerated(reply);
            List<Move> continuation = atFloor && next.hasLegalMove() && QuestPayoff.balance(next, solver) >= floor
                    ? List.of() : remaining == 0 ? null : shortestFinish(next, remaining);
            if (continuation == null) return null;
            if (!continuation.isEmpty() && continuation.size() >= witness.size()) {
                witness = prepend(reply, continuation);
            }
        }
        return witness;
    }

    private List<Move> shortestFinish(ChessPosition position, int remaining) {
        if (finishes == null) return findFinish(position, remaining);
        var key = position.searchKey();
        for (int moves = 1; moves <= remaining; moves++) {
            var attempt = new FinishKey(key, moves);
            var result = finishes.get(attempt);
            if (result == null) {
                result = Optional.ofNullable(findFinish(position, moves));
                finishes.put(attempt, result);
            }
            if (result.isPresent()) return result.get();
        }
        return null;
    }

    private List<Move> findFinish(ChessPosition position, int remaining) {
        var captures = position.legalCapturesAndPromotions();
        var moves = new ArrayList<>(captures);
        if (finishes != null) {
            moves.sort(Comparator.comparingInt((Move move) -> QuestPayoff.balance(position.playGenerated(move), solver)).reversed());
        }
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

    private record FinishKey(ChessPosition.SearchKey position, int remaining) { }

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
