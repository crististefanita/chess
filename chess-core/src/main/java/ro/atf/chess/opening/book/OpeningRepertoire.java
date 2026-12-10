package ro.atf.chess.opening.book;

import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.resources.ChessYaml;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.match.MatchSetup.Level;

/** Verified opening overrides and documented theory shared by live opponent profiles. */
public final class OpeningRepertoire {
    public static final OpeningRepertoire CURRENT = read(ChessYaml.resource("ai-repertoire.yaml"));

    private record Entry(ChessPosition position, Move reply, Set<Level> levels, boolean reviewOnly) { }

    private final List<Entry> entries;

    private OpeningRepertoire(List<Entry> entries) { this.entries = List.copyOf(entries); }

    public Move reply(ChessPosition position) {
        return reply(position, Level.HARD);
    }

    public Move reply(ChessPosition position, Level level) {
        return reply(position, level, false);
    }

    /** Live play follows documented theory; coaching still compares positions through search. */
    public Move playReply(ChessPosition position, Level level) {
        return playReply(position, level, 0);
    }

    Move playReply(ChessPosition position, Level level, long openingChoice) {
        return playReply(position, level, openingChoice, null);
    }

    /** Uses measured Stockfish roots only for a newly created, exact-history opening choice. */
    public Move playReply(ChessPosition position, Level level, long openingChoice, String prefix) {
        if (openingChoice < 0) throw new IllegalArgumentException("Negative opening choice");
        var verified = reply(position, level);
        if (verified != null) return verified;
        if (entries.stream().anyMatch(entry -> entry.reviewOnly() && entry.levels().contains(level)
                && entry.position().sameForRepetition(position))) return null;
        var measured = openingChoice > 0 && prefix != null ? OpeningReference.playingMoves(prefix, position) : List.<Move>of();
        if (!measured.isEmpty()) return variedMove(position, measured, openingChoice);
        var moves = OpeningTheory.CURRENT.playMoves(position);
        if (openingChoice > 0 && !moves.isEmpty()) return variedMove(position, moves, openingChoice);
        var paths = OpeningTheory.CURRENT.choices(position);
        return paths.isEmpty() ? null : paths.get(0).move();
    }

    /** Stable pseudo-random cycle: every authored move is used once, with no repeat at its boundary. */
    private static Move variedMove(ChessPosition position, List<Move> moves, long choice) {
        int size = moves.size();
        long ordinal = choice - 1;
        long cycle = ordinal / size;
        int offset = (int) (ordinal % size);
        var permutation = permutation(position, moves, cycle);
        if (cycle > 0 && size > 1 && permutation.get(0).equals(permutation(position, moves, cycle - 1).get(size - 1))) {
            Collections.swap(permutation, 0, 1);
        }
        return permutation.get(offset);
    }

    private static ArrayList<Move> permutation(ChessPosition position, List<Move> moves, long cycle) {
        var shuffled = new ArrayList<>(moves);
        long seed = ((long) openingHash(position.searchKey()) << 32) ^ cycle ^ 0x9E3779B97F4A7C15L;
        var random = new OpeningRandom(seed);
        for (int size = shuffled.size(); size > 1; size--) {
            Collections.swap(shuffled, size - 1, random.nextInt(size));
        }
        return shuffled;
    }

    /** Retains the original JVM record hash in the persisted opening sequence. */
    private static int openingHash(ChessPosition.SearchKey key) {
        int hash = Long.hashCode(key.first());
        hash = 31 * hash + Long.hashCode(key.second());
        hash = 31 * hash + Long.hashCode(key.third());
        hash = 31 * hash + Long.hashCode(key.fourth());
        hash = 31 * hash + key.turn();
        hash = 31 * hash + key.castleRights();
        return 31 * hash + key.enPassant();
    }

    /** Keeps the original JVM shuffle order for saved choices on every runtime. */
    private static final class OpeningRandom {
        private static final long MULTIPLIER = 0x5DEECE66DL;
        private static final long MASK = (1L << 48) - 1;
        private long seed;

        private OpeningRandom(long seed) { this.seed = (seed ^ MULTIPLIER) & MASK; }

        private int next31() {
            seed = (seed * MULTIPLIER + 11) & MASK;
            return (int) (seed >>> 17);
        }

        private int nextInt(int bound) {
            int bits = next31();
            if ((bound & (bound - 1)) == 0) return (int) ((bound * (long) bits) >>> 31);
            int index = bits % bound;
            while (bits - index + (bound - 1) < 0) {
                bits = next31();
                index = bits % bound;
            }
            return index;
        }
    }

    public Move reviewReply(ChessPosition position) {
        return reply(position, Level.HARD, true);
    }

    private Move reply(ChessPosition position, Level level, boolean review) {
        for (var entry : entries) {
            if (entry.levels().contains(level) && (review || !entry.reviewOnly()) && entry.position().sameForRepetition(position)) return entry.reply();
        }
        return null;
    }

    public static OpeningRepertoire read(Map<?, ?> root) {
        if (!root.keySet().equals(Set.of("schema", "positions")) || ChessYaml.number(root, "schema") != 1) {
            throw new IllegalArgumentException("Invalid AI opening repertoire schema");
        }
        var entries = new ArrayList<Entry>();
        var ids = new HashSet<String>();
        for (Object item : ChessYaml.list(root, "positions")) {
            if (!(item instanceof Map<?, ?> row) || !(row.keySet().equals(Set.of("id", "moves", "reply"))
                    || row.keySet().equals(Set.of("id", "moves", "reply", "review-only")) && Boolean.TRUE.equals(row.get("review-only"))
                    || row.keySet().equals(Set.of("id", "moves", "reply", "levels")))) {
                throw new IllegalArgumentException("Invalid AI opening repertoire entry");
            }
            String id = ChessYaml.string(row, "id");
            String[] prefix = ChessYaml.string(row, "moves").split(" ");
            if (!id.matches("[a-z]+(?:-[a-z]+)*") || !ids.add(id) || prefix.length < 4 || prefix.length > 16) {
                throw new IllegalArgumentException("Invalid AI opening identity " + id);
            }
            var position = ChessPosition.initial();
            for (String move : prefix) position = position.play(Move.fromUci(move));
            var board = position;
            Move reply = Move.fromUci(ChessYaml.string(row, "reply"));
            var after = board.play(reply);
            if (entries.stream().anyMatch(entry -> entry.position().sameForRepetition(board))) {
                throw new IllegalArgumentException("Duplicate AI opening position " + id);
            }
            if (!after.isCheckmate() && board.legalMoves().stream().map(board::playGenerated).anyMatch(ChessPosition::isCheckmate)) {
                throw new IllegalArgumentException("AI opening reply overlooks mate in one: " + id);
            }
            entries.add(new Entry(board, reply, levels(row), Boolean.TRUE.equals(row.get("review-only"))));
        }
        return new OpeningRepertoire(entries);
    }

    private static Set<Level> levels(Map<?, ?> row) {
        if (!row.containsKey("levels")) return Set.of(Level.HARD);
        var values = ChessYaml.list(row, "levels");
        var levels = new HashSet<Level>();
        for (Object value : values) {
            if (!(value instanceof String name) || !Set.of(Level.ADVANCED.name(), Level.HARD.name()).contains(name) || !levels.add(Level.valueOf(name))) {
                throw new IllegalArgumentException("Invalid or repeated AI opening level: " + value);
            }
        }
        if (levels.isEmpty()) throw new IllegalArgumentException("An AI opening entry requires at least one level");
        return Set.copyOf(levels);
    }
}
