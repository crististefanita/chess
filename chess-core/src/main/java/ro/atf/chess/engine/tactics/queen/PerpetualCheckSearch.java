package ro.atf.chess.engine.tactics.queen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.SearchKey;
import ro.atf.chess.position.ChessPosition.Side;

/** Proves a strategy of continuing to check until a repeat or mate. */
public final class PerpetualCheckSearch {
    private record Reply(ChessPosition position, int priority, int order) { }

    private final Side checkingSide;
    private final int orientation;
    private final Runnable visit;
    private final Set<SearchKey> path = new HashSet<>();
    private final Map<SearchKey, List<Reply>> replies = new HashMap<>();

    private PerpetualCheckSearch(ChessPosition checked, Runnable visit) {
        checkingSide = checked.turn().other();
        int king = checked.kingSquare(checked.turn());
        orientation = (checkingSide == Side.WHITE ? 0 : 56) | (king % 8 < 4 ? 7 : 0);
        this.visit = visit;
    }

    public static boolean canForce(ChessPosition checked, int remainingPlies, Runnable visit) {
        return checked.isCheck() && new PerpetualCheckSearch(checked, visit).proves(checked, remainingPlies);
    }

    private boolean proves(ChessPosition position, int remainingPlies) {
        visit.run();
        var key = position.searchKey();
        // A loop inside this proof can be replayed. Each defending branch remains legal and covered.
        if (!path.add(key)) return true;
        try {
            boolean checking = position.turn() == checkingSide;
            var options = replies.computeIfAbsent(key, ignored -> orderedReplies(position, checking));
            if (options.isEmpty()) return !checking;
            if (remainingPlies == 0) return false;
            for (var option : options) {
                if (proves(option.position(), remainingPlies - 1) == checking) return checking;
            }
            return !checking;
        } finally {
            path.remove(key);
        }
    }

    private List<Reply> orderedReplies(ChessPosition position, boolean checking) {
        var options = new ArrayList<Reply>();
        for (var move : position.legalMoves()) {
            var next = position.playGenerated(move);
            if (checking && !next.isCheck()) continue;
            var victim = position.pieceAt(move.to());
            int priority = victim == null ? 0 : (victim.kind().ordinal() + 1) * 32;
            if (checking) {
                // Try checks with fewer evasions first. The proof still visits all necessary evasions.
                priority -= 48 * next.legalMoves().size();
            } else {
                if (next.isCheck()) priority += 64;
                if (position.pieceAt(move.from()).kind() == Kind.KING) {
                    int file = move.to() % 8;
                    int rank = move.to() / 8;
                    priority += Math.min(file, 7 - file) + Math.min(rank, 7 - rank);
                }
            }
            // Equivalent positions spend the same budget when only their orientation changes.
            int order = (move.from() ^ orientation) * 64 + (move.to() ^ orientation);
            options.add(new Reply(next, priority, order));
        }
        options.sort(Comparator.comparingInt(Reply::priority).reversed().thenComparingInt(Reply::order));
        return options;
    }
}
