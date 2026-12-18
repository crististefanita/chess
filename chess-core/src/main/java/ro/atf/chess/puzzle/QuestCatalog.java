package ro.atf.chess.puzzle;

import ro.atf.chess.engine.analysis.MatchMaterial;
import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.puzzle.study.QuestDifficulty;
import ro.atf.chess.puzzle.study.QuestDiversity;
import ro.atf.chess.resources.ChessYaml;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;

/** Curated problems. The catalog oracle is used for acceptance; the position decides success. */
public final class QuestCatalog {
    private static final int MATE_IN_TWO_COUNT = 300;
    private static final int MATE_IN_THREE_COUNT = 200;
    private static final Set<String> MATERIAL_FIELDS = Set.of("id", "fen", "solution", "difficulty", "payoff-line", "lesson", "continuations");
    public enum Objective { MATE, MATERIAL }
    public enum MatePattern { DIRECT, DISCOVERED, CASTLING, EN_PASSANT, PROMOTION }
    public enum Lesson {
        FORK, DEFLECTION, PIN, INTERMEZZO, CLEARANCE, DISCOVERY, PROMOTION, REMOVE_DEFENDER,
        DEFENSE, QUIET_THREAT, XRAY, SKEWER, SACRIFICE, TRAPPED_PIECE
    }

    public record Guidance(ChessPosition.Piece piece, Move move, MatePattern pattern) { }

    public record Attempt(ChessPosition position, ChessPosition.Outcome outcome, Move defense, boolean continues,
                          boolean solved, TacticalAnalysis.Result replyAnalysis, String route) {
        public Attempt(ChessPosition position, ChessPosition.Outcome outcome, Move defense, boolean continues,
                       boolean solved, TacticalAnalysis.Result replyAnalysis) {
            this(position, outcome, defense, continues, solved, replyAnalysis, null);
        }
    }

    public record Continuation(String id, int stage, Quest quest) { }

    public record Quest(String id, String fen, String theme, ChessPosition position, List<Move> line,
                        Objective objective, Lesson lesson, List<Move> payoffWitness, List<Continuation> continuations) {
        public Quest {
            line = List.copyOf(line);
            payoffWitness = List.copyOf(payoffWitness);
            continuations = List.copyOf(continuations);
        }

        public Quest(String id, String fen, String theme, ChessPosition position, List<Move> line,
                     Objective objective, Lesson lesson, List<Move> payoffWitness) {
            this(id, fen, theme, position, line, objective, lesson, payoffWitness, List.of());
        }

        public Quest(String id, String fen, String theme, ChessPosition position, List<Move> line,
                     Objective objective, Lesson lesson) {
            this(id, fen, theme, position, line, objective, lesson, List.of());
        }

        public Quest(String id, String fen, String theme, ChessPosition position, List<Move> line, Objective objective) {
            this(id, fen, theme, position, line, objective, null);
        }

        public Quest(String id, String fen, String theme, ChessPosition position, List<Move> line) {
            this(id, fen, theme, position, line, Objective.MATE);
        }

        public Quest(String id, String fen, Move solution, String theme, ChessPosition position) {
            this(id, fen, theme, position, List.of(solution));
        }

        public Move solution() { return playerMove(0); }

        public int playerMoves() { return (line.size() + 1) / 2; }
        public int mateLength() { return playerMoves(); }

        public Move playerMove(int stage) { return line.get(stage * 2); }

        public Move defenseAfter(int stage) { return line.get(stage * 2 + 1); }

        public ChessPosition positionAt(int stage) {
            var board = position;
            for (int index = 0; index < stage * 2; index++) board = board.play(line.get(index));
            return board;
        }

        public boolean solves(Move attempt) {
            var after = position.play(attempt);
            return objective == Objective.MATERIAL
                    ? solution().equals(attempt) || continuation(0, attempt) != null || materialFinish(0, attempt, after) != null
                    : after.isCheckmate();
        }

        public Attempt assess(Move move) { return assess(move, 0); }

        public Attempt assess(Move move, int stage) {
            if (stage < playerMoves() - 1 && playerMove(stage).equals(move)) {
                return new Attempt(positionAt(stage + 1), ChessPosition.Outcome.PLAYING, defenseAfter(stage), true, false, null);
            }
            var route = continuation(stage, move);
            if (route != null) {
                var next = route.quest();
                return new Attempt(next.positionAt(stage + 1), ChessPosition.Outcome.PLAYING,
                        next.defenseAfter(stage), true, false, null, route.id());
            }
            var after = positionAt(stage).play(move);
            if (objective == Objective.MATERIAL) {
                // Accept a different move only when it already secures the catalogued material floor
                // against every legal reply. This prevents rejecting a sound, stronger engine line.
                boolean solved = materialFinish(stage, move, after) != null;
                return new Attempt(after, after.outcome(), null, false, solved, null);
            }
            if (!after.isCheck()) return new Attempt(after, after.outcome(), null, false, false, null);
            var replies = after.legalMoves();
            if (replies.isEmpty()) return new Attempt(after, ChessPosition.Outcome.CHECKMATE, null, false, true, null);
            var analysis = TacticalAnalysis.checkingReplies(after, replies);
            return new Attempt(after, ChessPosition.Outcome.CHECK, analysis.best().get(0).move(), false, false, analysis);
        }

        private Continuation continuation(int stage, Move move) {
            for (var option : continuations) {
                if (option.stage() == stage && option.quest().playerMove(stage).equals(move)) return option;
            }
            return null;
        }

        public Quest onRoute(String route) {
            for (var option : continuations) {
                if (option.id().equals(route)) return option.quest();
            }
            return this;
        }

        public Move finishingMove() { return playerMove(playerMoves() - 1); }
        public Move matingMove() { return finishingMove(); }

        /** Replays an accepted finish, with the reference line as the legacy fallback. */
        public Quest restoreFinish(String checkpoint) {
            if (checkpoint == null) return this;
            int separator = checkpoint.indexOf(':');
            if (separator < 1) return this;
            try {
                int stage = Integer.parseInt(checkpoint.substring(0, separator));
                if (stage < 0 || stage >= playerMoves()) return this;
                Move move = Move.fromUci(checkpoint.substring(separator + 1));
                if (stage == playerMoves() - 1 && move.equals(finishingMove())) return this;
                var after = positionAt(stage).play(move);
                var witness = objective == Objective.MATE ? (after.isCheckmate() ? List.<Move>of() : null)
                        : materialFinish(stage, move, after);
                if (witness == null) return this;
                var completedLine = new ArrayList<>(line.subList(0, stage * 2));
                completedLine.add(move);
                return new Quest(id, fen, theme, position, completedLine, objective, null, witness);
            } catch (IllegalArgumentException invalid) {
                return this;
            }
        }

        private boolean preservesPayoff(ChessPosition after) {
            if (line.size() == 1) return false;
            var side = position.turn();
            int floor = QuestPayoff.balance(solvedPosition(), side);
            Integer secured = materialFloor(after, side);
            return floor > QuestPayoff.balance(position, side) && secured != null && secured >= floor;
        }

        private boolean acceptsMaterialFinish(int stage, Move move, ChessPosition after) {
            if (stage == playerMoves() - 1 && playerMove(stage).equals(move)) return true;
            var before = positionAt(stage);
            int immediateGain = QuestPayoff.balance(after, before.turn())
                    - QuestPayoff.balance(before, before.turn());
            if (stage < playerMoves() - 1) {
                boolean canFinishEarly = stage == 0
                        || move.promotion() == null && MatchMaterial.victim(before, move) != null;
                int targetGain = materialChange();
                if (!canFinishEarly || targetGain <= 0 || immediateGain < targetGain) return false;
            }
            return preservesPayoff(after);
        }

        private List<Move> materialFinish(int stage, Move move, ChessPosition after) {
            int finalStage = playerMoves() - 1;
            // A material shortcut cannot skip the promotions this lesson teaches.
            if (stage < finalStage && lesson == Lesson.PROMOTION
                    && line.subList(stage * 2, line.size()).stream().anyMatch(step -> step.promotion() != null)) return null;
            if (acceptsMaterialFinish(stage, move, after)) return List.of();
            var before = positionAt(stage);
            var equivalent = equivalentMaterialFinish(stage, move, before, after);
            if (equivalent != null) return equivalent;
            if (materialChange() <= 0 || move.promotion() != null) return null;
            boolean capture = MatchMaterial.victim(before, move) != null;
            if (stage == 0 && finalStage == 0) return null;
            var side = before.turn();
            if (capture || stage == finalStage && after.isCheck() && after.legalMoves().size() <= 2) {
                int moves = capture && stage == finalStage ? 2 : 1;
                var proof = QuestPayoffProof.afterMove(after, side, QuestPayoff.balance(solvedPosition(), side), moves);
                if (proof != null) return proof;
            }
            if (stage == 0 || stage == finalStage || !capture && !addressesMaterialThreat(before, move, after)) return null;
            Integer floor = materialFloor(solvedPosition(), side);
            if (floor == null || floor <= QuestPayoff.balance(position, side) || QuestPayoff.balance(after, side) < floor) return null;
            return QuestPayoffProof.afterEarlyFinish(after, side, floor);
        }

        private static boolean addressesMaterialThreat(ChessPosition before, Move move, ChessPosition after) {
            if (before.isCheck()) return true;
            var mover = before.pieceAt(move.from());
            if (mover.kind() == Kind.KING || mover.kind() == Kind.PAWN) return false;
            for (int square = 0; square < 64; square++) {
                var enemy = before.pieceAt(square);
                if (enemy == null || enemy.side() == mover.side()) continue;
                if (before.attacksFrom(square, move.from())) return true;
                if (enemy.kind() != Kind.KING && after.attacksFrom(move.to(), square)
                        && !before.attacksFrom(move.from(), square)) return true;
            }
            return false;
        }

        private List<Move> equivalentMaterialFinish(int stage, Move move, ChessPosition before, ChessPosition after) {
            int finalStage = playerMoves() - 1;
            var reference = finishingMove();
            boolean earlyCapture = stage < finalStage && move.equals(reference) && move.promotion() == null;
            boolean exchangedPromotion = stage == finalStage && move.promotion() != null && reference.promotion() != null
                    && move.from() == reference.from() && move.to() == reference.to();
            boolean quietFinish = stage == finalStage && finalStage > 0 && move.promotion() == null && reference.promotion() == null
                    && MatchMaterial.victim(before, move) == null && MatchMaterial.victim(before, reference) == null;
            if (!earlyCapture && !exchangedPromotion && !quietFinish) return null;

            var side = before.turn();
            var referenceBefore = positionAt(finalStage);
            if (earlyCapture) {
                var victim = MatchMaterial.victim(before, move);
                if (victim == null || !victim.equals(MatchMaterial.victim(referenceBefore, reference))) return null;
            }
            var referenceAfter = referenceBefore.play(reference);
            Integer expectedFloor = materialFloor(referenceAfter, side);
            Integer alternateFloor = materialFloor(after, side);
            if (expectedFloor == null || alternateFloor == null || expectedFloor <= QuestPayoff.balance(position, side)) return null;
            if (earlyCapture && alternateFloor < expectedFloor && QuestPayoff.balance(after, side) >= expectedFloor) {
                return QuestPayoffProof.afterMove(after, side, expectedFloor, 2);
            }
            if (alternateFloor < expectedFloor) return null;
            if (earlyCapture || quietFinish) return List.of();

            // The alternate promotion must leave the same position after each critical recapture.
            boolean exchanged = false;
            var referenceReplies = referenceAfter.legalMoves();
            for (Move reply : after.legalMoves()) {
                var defended = after.playGenerated(reply);
                if (QuestPayoff.balance(defended, side) > alternateFloor) continue;
                if (reply.to() != move.to() || !referenceReplies.contains(reply)
                        || !referenceAfter.playGenerated(reply).sameForRepetition(defended)) return null;
                exchanged = true;
            }
            return exchanged ? List.of() : null;
        }

        private static Integer materialFloor(ChessPosition board, ChessPosition.Side side) {
            var replies = board.legalMoves();
            if (replies.isEmpty()) return null;
            int floor = QuestPayoff.balance(board, side);
            for (Move reply : replies) {
                var next = board.playGenerated(reply);
                if (terminal(next.outcome())) return null;
                floor = Math.min(floor, QuestPayoff.balance(next, side));
            }
            return floor;
        }

        private static boolean terminal(ChessPosition.Outcome outcome) {
            return outcome == ChessPosition.Outcome.CHECKMATE || outcome == ChessPosition.Outcome.STALEMATE;
        }

        public ChessPosition solvedPosition() { return positionAt(playerMoves() - 1).play(finishingMove()); }

        public int materialChange() {
            var side = position.turn();
            return QuestPayoff.balance(solvedPosition(), side) - QuestPayoff.balance(position, side);
        }

        public ChessPosition.MateExplanation explanation() { return solvedPosition().explainMate(); }

        public Guidance guidance() {
            return new Guidance(position.pieceAt(solution().from()), solution(), matingPattern());
        }

        public MatePattern matingPattern() {
            Move move = matingMove();
            var before = positionAt(mateLength() - 1);
            Kind kind = before.pieceAt(move.from()).kind();
            if (move.promotion() != null) return MatePattern.PROMOTION;
            if (kind == Kind.KING && Math.abs(move.from() - move.to()) == 2) return MatePattern.CASTLING;
            if (kind == Kind.PAWN && move.from() % 8 != move.to() % 8 && before.pieceAt(move.to()) == null) return MatePattern.EN_PASSANT;
            return before.play(move).isCheckedFrom(move.to()) ? MatePattern.DIRECT : MatePattern.DISCOVERED;
        }
    }

    private QuestCatalog() { }

    public static List<Quest> load() {
        var remaining = new HashMap<String, Quest>();
        for (Quest quest : loadPositions()) remaining.put(quest.id(), quest);
        var ordered = new ArrayList<Quest>();
        for (var entry : loadOrder()) {
            Quest quest = remaining.remove(entry.id());
            if (quest == null) throw new IllegalArgumentException("Unknown or repeated quest in order: " + entry.id());
            ordered.add(quest);
        }
        if (!remaining.isEmpty()) throw new IllegalArgumentException("Incomplete quest order");
        return Collections.unmodifiableList(ordered);
    }

    public static List<Quest> loadMateInTwo() {
        return loadMultiMove("mate-in-two.yaml", "MATE_IN_TWO", 2, MATE_IN_TWO_COUNT);
    }

    public static List<Quest> loadMateInThree() {
        return loadMultiMove("mate-in-three.yaml", "MATE_IN_THREE", 3, MATE_IN_THREE_COUNT);
    }

    public static List<Quest> loadTactics() {
        return readMaterial(ChessYaml.resource("tactics.yaml"), "tactic");
    }

    public static List<Quest> loadTraining() {
        return readMaterial(ChessYaml.resource("training.yaml"), "training");
    }

    public static List<Quest> loadIntermezzo() {
        return readMaterial(ChessYaml.resource("intermezzo.yaml"), "intermezzo");
    }

    public static List<Quest> readMaterial(Map<?, ?> root, String chapter) {
        if (ChessYaml.number(root, "schema") != 2 || !"WIN_MATERIAL".equals(ChessYaml.string(root, "objective"))) {
            throw new IllegalArgumentException("Invalid tactics catalog schema or objective");
        }
        var quests = new ArrayList<Quest>();
        var ids = new HashSet<String>();
        var positions = new HashSet<String>();
        var difficulty = new HashMap<String, Integer>();
        var ranks = new HashSet<Integer>();
        for (Object item : ChessYaml.list(root, "quests")) {
            if (!(item instanceof Map<?, ?> row) || !row.keySet().stream().allMatch(MATERIAL_FIELDS::contains)) {
                throw new IllegalArgumentException("Invalid tactics quest row");
            }
            String id = ChessYaml.string(row, "id");
            requireAvailableId(id);
            String fen = ChessYaml.string(row, "fen");
            int rank = ChessYaml.number(row, "difficulty");
            if (rank < 1 || !ranks.add(rank)) throw new IllegalArgumentException("Invalid or duplicate tactics difficulty at " + id);
            if (!id.matches(chapter + "-[0-9]{3}") || !ids.add(id) || !positions.add(fen.replaceFirst(" [0-9]+ [0-9]+$", ""))) {
                throw new IllegalArgumentException("Invalid or duplicate tactics quest " + id);
            }
            var solution = Move.fromUci(ChessYaml.string(row, "solution"));
            var line = readPayoffLine(row, solution, id);
            var lesson = row.containsKey("lesson") ? Lesson.valueOf(ChessYaml.string(row, "lesson")) : null;
            var quest = new Quest(id, fen, "MATERIAL", ChessPosition.fromFen(fen), line, Objective.MATERIAL, lesson);
            if (quest.solvedPosition().isCheckmate()) throw new IllegalArgumentException("Unexpected mate in " + id);
            quests.add(row.containsKey("continuations") ? withContinuations(quest, ChessYaml.list(row, "continuations")) : quest);
            difficulty.put(id, rank);
        }
        if (quests.isEmpty()) throw new IllegalArgumentException("Empty tactics catalog");
        quests.sort(Comparator.comparingInt(quest -> difficulty.get(quest.id())));
        return Collections.unmodifiableList(quests);
    }

    private static Quest withContinuations(Quest quest, List<?> rows) {
        var routes = new ArrayList<Continuation>();
        var ids = new HashSet<String>();
        var entries = new HashSet<String>();
        var side = quest.position().turn();
        int floor = QuestPayoff.balance(quest.solvedPosition(), side);
        for (Object item : rows) {
            if (!(item instanceof Map<?, ?> row) || !row.keySet().equals(Set.of("id", "from-stage", "moves"))) {
                throw new IllegalArgumentException("Invalid continuation in " + quest.id());
            }
            String id = ChessYaml.string(row, "id");
            int stage = ChessYaml.number(row, "from-stage") - 1;
            var moves = ChessYaml.string(row, "moves").trim().split("\\s+");
            if (!id.matches("[a-z][a-z0-9-]*") || !ids.add(id) || stage < 0 || stage >= quest.playerMoves()
                    || moves.length < 3 || moves.length % 2 == 0 || quest.playerMove(stage).uci().equals(moves[0])
                    || !entries.add(stage + ":" + moves[0])) {
                throw new IllegalArgumentException("Invalid or repeated continuation " + id + " in " + quest.id());
            }
            var line = new ArrayList<>(quest.line().subList(0, stage * 2));
            var board = quest.positionAt(stage);
            for (String token : moves) {
                var move = Move.fromUci(token);
                board = board.play(move);
                line.add(move);
            }
            var witness = QuestPayoffProof.afterMove(board, side, floor, 1);
            if (quest.materialChange() <= 0 || QuestPayoff.balance(board, side) < floor || witness == null) {
                throw new IllegalArgumentException("Continuation does not secure the material payoff in " + quest.id());
            }
            var alternate = new Quest(quest.id(), quest.fen(), quest.theme(), quest.position(), line,
                    quest.objective(), quest.lesson(), witness);
            routes.add(new Continuation(id, stage, alternate));
        }
        return new Quest(quest.id(), quest.fen(), quest.theme(), quest.position(), quest.line(), quest.objective(),
                quest.lesson(), quest.payoffWitness(), routes);
    }

    private static List<Move> readPayoffLine(Map<?, ?> row, Move solution, String id) {
        if (!row.containsKey("payoff-line")) return List.of(solution);
        var moves = ChessYaml.string(row, "payoff-line").trim().split("\\s+");
        if (moves.length < 3 || moves.length % 2 == 0 || !solution.uci().equals(moves[0])) {
            throw new IllegalArgumentException("Invalid payoff line in " + id);
        }
        var line = new ArrayList<Move>(moves.length);
        for (String move : moves) line.add(Move.fromUci(move));
        return line;
    }

    private static List<Quest> loadMultiMove(String file, String objective, int length, int expectedCount) {
        var root = ChessYaml.resource(file);
        if (ChessYaml.number(root, "schema") != 1 || !objective.equals(ChessYaml.string(root, "objective"))) {
            throw new IllegalArgumentException("Invalid catalog schema or objective in " + file);
        }
        var result = new ArrayList<Quest>();
        var ids = new HashSet<String>();
        var positions = new HashSet<String>();
        int previousRating = 0;
        for (Object item : ChessYaml.list(root, "quests")) {
            if (!(item instanceof Map<?, ?> row) || row.size() != 4) throw new IllegalArgumentException("Invalid row in " + file);
            String id = ChessYaml.string(row, "id");
            requireAvailableId(id);
            String fen = ChessYaml.string(row, "fen");
            int rating = ChessYaml.number(row, "rating");
            var moves = ChessYaml.list(row, "line");
            if (!id.matches("mate" + length + "-[A-Za-z0-9]{5}") || !ids.add(id) || !positions.add(fen.replaceFirst(" [0-9]+ [0-9]+$", ""))
                    || rating < previousRating || moves.size() != length * 2 - 1 || moves.stream().anyMatch(move -> !(move instanceof String))) {
                throw new IllegalArgumentException("Invalid or duplicate quest " + id);
            }
            var line = new ArrayList<Move>(moves.size());
            for (Object move : moves) line.add(Move.fromUci((String) move));
            var quest = new Quest(id, fen, "TACTIC", ChessPosition.fromFen(fen), line);
            if (!quest.solvedPosition().isCheckmate()) throw new IllegalArgumentException("Invalid reference mate " + id);
            result.add(quest);
            previousRating = rating;
        }
        if (result.size() != expectedCount) throw new IllegalArgumentException("Expected exactly " + expectedCount + " quests in " + file);
        return Collections.unmodifiableList(result);
    }

    static List<QuestDifficulty.Rank> loadOrder() {
        var root = ChessYaml.resource("quest-order.yaml");
        if (ChessYaml.number(root, "schema") != 1) throw new IllegalArgumentException("Invalid quest order schema");
        var ranks = new ArrayList<QuestDifficulty.Rank>();
        int previousScore = -1;
        for (Object item : ChessYaml.list(root, "order")) {
            if (!(item instanceof List<?> row) || row.size() != 2 || !(row.get(0) instanceof String id)
                    || !(row.get(1) instanceof Integer score) || score <= previousScore) {
                throw new IllegalArgumentException("Quest order must have strictly increasing scores: " + item);
            }
            ranks.add(new QuestDifficulty.Rank(id, score));
            previousScore = score;
        }
        return Collections.unmodifiableList(ranks);
    }

    public static List<Quest> loadPositions() {
        var root = ChessYaml.resource("quests.yaml");
        if (ChessYaml.number(root, "schema") != 1 || !"MATE_IN_ONE".equals(ChessYaml.string(root, "objective"))) {
            throw new IllegalArgumentException("Invalid quest catalog schema or objective");
        }
        var result = new ArrayList<Quest>();
        var ids = new HashSet<String>();
        for (Object item : ChessYaml.list(root, "quests")) {
            if (!(item instanceof Map<?, ?> row) || row.size() != 4) throw new IllegalArgumentException("Invalid quest row");
            String id = ChessYaml.string(row, "id");
            requireAvailableId(id);
            String fen = ChessYaml.string(row, "fen");
            String theme = ChessYaml.string(row, "theme");
            if (!id.matches("mate-[0-9]{3,}") || !ids.add(id) || !theme.matches("TACTIC|EN_PASSANT|CASTLING|PROMOTION")) {
                throw new IllegalArgumentException("Invalid or duplicate quest " + id);
            }
            var quest = new Quest(id, fen, Move.fromUci(ChessYaml.string(row, "solution")), theme, ChessPosition.fromFen(fen));
            requireReferenceMate(quest);
            result.add(quest);
        }
        QuestDiversity.requireDistinct(result);
        return Collections.unmodifiableList(result);
    }

    static void requireReferenceMate(Quest quest) {
        String label = quest.id() + " " + quest.solution().uci();
        ChessPosition after;
        try {
            after = quest.solvedPosition();
        } catch (IllegalArgumentException illegalMove) {
            throw new IllegalArgumentException("Illegal reference mate " + label, illegalMove);
        }
        if (!after.isCheckmate()) throw new IllegalArgumentException("Invalid reference mate " + label);
        MatePattern pattern = quest.matingPattern();
        String actualTheme = switch (pattern) {
            case DIRECT, DISCOVERED -> "TACTIC";
            default -> pattern.name();
        };
        if (!actualTheme.equals(quest.theme())) {
            throw new IllegalArgumentException("Wrong theme for " + label + ": expected " + actualTheme);
        }
    }

    static void requireAvailableId(String id) {
        if (Retired.IDS.contains(id)) throw new IllegalArgumentException("Retired quest ID cannot be reused: " + id);
    }

    private static final class Retired {
        private static final Set<String> IDS = load();

        private static Set<String> load() {
            var root = ChessYaml.resource("quest-retired.yaml");
            if (!root.keySet().equals(Set.of("schema", "ids")) || ChessYaml.number(root, "schema") != 1) {
                throw new IllegalArgumentException("Invalid retired quest schema");
            }
            var ids = new HashSet<String>();
            for (Object item : ChessYaml.list(root, "ids")) {
                if (!(item instanceof String id) || !id.matches("mate-[0-9]{3,}|mate[23]-[A-Za-z0-9]{5}|tactic-[0-9]{3}")
                        || !ids.add(id)) throw new IllegalArgumentException("Invalid or repeated retired quest ID: " + item);
            }
            return Collections.unmodifiableSet(ids);
        }
    }
}
