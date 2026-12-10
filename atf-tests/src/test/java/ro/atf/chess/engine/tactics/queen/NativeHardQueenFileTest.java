package ro.atf.chess.engine.tactics.queen;

import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.position.ChessPosition;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardQueenFileTest {
    private static final String STUDY = "/native-hard-queen-file-cache.yaml";
    private static final List<Integer> HORIZONS = List.of(17, 19);
    private static final int COMPLETE_WINDOW = 100_001;

    @Test void exactRecapturesShareTheCapacityAndUseTheCaptureSquareInTheKey(Checks check) throws Exception {
        var input = queenCapture();
        var probe = new FrontierProbe(input.after(), 24, 2);
        int start = probe.remaining();
        var first = probe.evaluate(input.target());
        int beforeOther = probe.remaining();
        check.same("The first frontier lookup pays for the actual recapture", true, start - beforeOther > 1);
        check.same("A completed full-window recapture is exact", true, first.exact());
        check.same("The nominal line omits the extra frontier move", List.of(), first.moves());

        int other = input.after().legalCapturesAndPromotions().stream().mapToInt(Move::to)
                .filter(square -> square != input.target()).findFirst().orElseThrow();
        probe.evaluate(other);
        int beforeHit = probe.remaining();
        check.same("A different target on the same board requires its own calculation", true, beforeOther - beforeHit > 1);
        check.same("A repeated exact target returns the same score and horizon", first, probe.evaluate(input.target()));
        check.same("A hit still pays for one visit", 1, beforeHit - probe.remaining());

        check.same("A plain leaf on the same board uses its ordinary score", false, first.equals(probe.evaluate(-1)));
        check.same("Both recapture keys draw from the original capacity", 2, probe.entries());
    }

    @Test void aRecaptureInterruptedBeforeItsReplyCannotPopulateTheExactCache(Checks check) throws Exception {
        var input = queenCapture();
        var probe = new FrontierProbe(input.after(), 1, 2);
        Throwable stop = null;
        try {
            probe.evaluate(input.target());
        } catch (InvocationTargetException exhausted) {
            stop = exhausted.getCause();
        }
        check.same("The proof stopped at the node allowance", nested("BudgetExhausted"),
                stop == null ? null : stop.getClass());
        check.same("The incomplete proof writes no exact value", 0, probe.entries());
    }

    @Test void theCacheRetainsTheFrozenQueenAndRookDecisionsAtTheSameAllowance(Checks check) throws IOException {
        var study = read(STUDY);
        var visited = new TreeSet<String>();
        var colors = new TreeSet<String>();
        var report = new ArrayList<String>();
        int rookControls = 0;
        int hits = 0;
        for (var item : study.path("decisions")) {
            String id = item.path("id").asText();
            var before = item.path("live");
            var after = item.path("candidate");
            check.same("Each frozen decision is unique", true, visited.add(id));
            for (String field : List.of("move", "depth", "score", "pv")) {
                check.same(id + " retains Native " + field, before.path(field), after.path(field));
            }
            check.same(id + " respects the fixed allowance", true,
                    before.path("extraNodes").asInt() <= study.path("cap").asInt()
                            && after.path("extraNodes").asInt() <= study.path("cap").asInt());
            check.same(id + " retains the Advanced decision and accounting",
                    item.path("advancedBefore"), item.path("advancedAfter"));
            hits += after.path("cacheHits").asInt();
            if (item.path("partition").asText().equals("rook-control")) rookControls++;
            else if (!item.path("partition").asText().equals("diagnostic")) colors.add(item.path("color").asText());
            report.add(id + " · " + after.path("move").asText() + " · H" + after.path("depth").asInt()
                    + " · " + after.path("cacheHits").asInt() + " exact frontier hits");
        }
        check.same("The complete fixed-budget matrix is present", 32, visited.size());
        check.same("All established rook controls retain their choices", 14, rookControls);
        check.same("The fresh queen cases span both sides", new TreeSet<>(List.of("w", "b")), colors);
        check.same("The fixed probe reused completed frontier proofs", true, hits > 0);
        check.evidence("Fixed-budget Native parity", String.join("\n", report));
    }

    @Test void fixedOracleDepthsKeepCompletionAndMoveQualityDistinct(Checks check) throws IOException {
        var study = read(STUDY);
        var identity = study.path("identity");
        var witness = study.path("witness");
        check.same("The active and ablated searches agree on the traced common-horizon roots",
                witness.path("active"), witness.path("ablated"));
        check.same("The active search completes a greater horizon", true,
                witness.path("activeDepth").asInt() > witness.path("ablatedDepth").asInt());
        for (var root : witness.path("active")) {
            check.same("Each observed root belongs to the common horizon",
                    witness.path("activeDepth").asInt(), root.path("depth").asInt());
        }

        int fresh = 0;
        int rejected = 0;
        var report = new ArrayList<String>();
        for (var item : study.path("oracle")) {
            String id = item.path("id").asText();
            String fen = item.path("fen").asText();
            String live = item.path("values").path("live").path("move").asText();
            var horizons = new ArrayList<Integer>();
            var isolated = new ArrayList<Double>();
            var window = new ArrayList<Double>();
            for (var comparison : item.path("comparisons")) {
                int depth = comparison.path("depth").asInt();
                horizons.add(depth);
                validate(comparison.path("free"), identity, fen, depth, null);
                var forced = comparison.path("forced");
                var roots = forced.fields();
                while (roots.hasNext()) {
                    var root = roots.next();
                    validate(root.getValue(), identity, fen, depth, root.getKey());
                }
                check.same(id + " provides the live root for H" + depth, true, forced.has(live));
                var deltas = comparison.path("delta").fields();
                while (deltas.hasNext()) {
                    var value = deltas.next();
                    var move = item.path("values").path(value.getKey()).path("move").asText();
                    check.same(id + " reproduces the forced WDL difference for " + value.getKey(),
                            value.getValue().asDouble(), forced.path(move).path("expectedPermille").asDouble()
                                    - forced.path(live).path("expectedPermille").asDouble());
                }
                if (comparison.path("delta").has("queen-off")) isolated.add(comparison.path("delta").path("queen-off").asDouble());
                window.add(comparison.path("delta").path("window").asDouble());
            }
            check.same(id + " includes both cold horizons", HORIZONS, horizons);
            if (id.equals(witness.path("id").asText())) {
                check.same("The archived depth tradeoff stays mixed", true,
                        isolated.getFirst() < 0 && isolated.getLast() > 0);
            }
            if (!item.path("partition").asText().equals("diagnostic")) {
                fresh++;
                if (window.stream().allMatch(gain -> gain < 0)) rejected++;
            }
            report.add(id + " · narrow-window ΔWDL " + window + "‰");
        }
        check.same("Every fresh queen position was independently graded", 16, fresh);
        check.same("The rejected narrow-window experiment has fresh losses", true, rejected > 0);
        check.evidence("Root scores at a common completed horizon", witness.path("active").toPrettyString());
        check.evidence("Cold oracle comparisons in both colors", String.join("\n", report));
    }

    private record Capture(ChessPosition after, int target) { }

    private static Capture queenCapture() throws IOException {
        for (var row : read("/native-hard-file-pins.yaml").path("cases")) {
            if (row.path("id").asText().equals("queen-file-white")) {
                var move = Move.fromUci(row.path("capture").asText());
                return new Capture(ChessPosition.fromFen(row.path("fen").asText()).play(move), move.to());
            }
        }
        throw new IOException("Missing queen-file capture fixture");
    }

    private static JsonNode read(String resource) throws IOException {
        try (var input = NativeHardQueenFileTest.class.getResourceAsStream(resource)) {
            return LearningGameAudit.mapper().readTree(Objects.requireNonNull(input));
        }
    }

    private static void validate(JsonNode receipt, JsonNode identity, String fen, int depth, String root) {
        var expected = (com.fasterxml.jackson.databind.node.ObjectNode) receipt.path("query").deepCopy();
        expected.put("initialFen", fen).putArray("history");
        expected.put("depth", depth);
        if (root == null) expected.putNull("root");
        else expected.put("root", root);
        StockfishStudyAudit.validate(expected, identity, receipt);
    }

    private static Class<?> nested(String name) {
        return Arrays.stream(TacticalAnalysis.class.getDeclaredClasses())
                .filter(type -> type.getSimpleName().equals(name)).findFirst().orElseThrow();
    }

    private record FrontierValue(int score, boolean exact, List<?> moves) { }

    private static final class FrontierProbe {
        private final ChessPosition position;
        private final Object budget;
        private final Object objective;
        private final Method searchChild;
        private final Field remaining;
        private final Field transpositions;

        FrontierProbe(ChessPosition position, int visits, int entries) throws Exception {
            this.position = position;
            var budgetType = nested("SearchBudget");
            var constructor = budgetType.getDeclaredConstructor(int.class, int.class, int.class);
            constructor.setAccessible(true);
            budget = constructor.newInstance(visits, 0, entries);
            var objectiveType = nested("Objective");
            objective = Arrays.stream(objectiveType.getEnumConstants())
                    .filter(value -> value.toString().equals("POSITION")).findFirst().orElseThrow();
            searchChild = TacticalAnalysis.class.getDeclaredMethod("searchChild", ChessPosition.class, int.class,
                    int.class, int.class, int.class, budgetType, objectiveType, int.class);
            searchChild.setAccessible(true);
            remaining = budgetType.getDeclaredField("remaining");
            remaining.setAccessible(true);
            transpositions = budgetType.getDeclaredField("transpositions");
            transpositions.setAccessible(true);
        }

        FrontierValue evaluate(int target) throws Exception {
            var line = searchChild.invoke(null, position, 0, 1, -COMPLETE_WINDOW, COMPLETE_WINDOW, budget, objective, target);
            return new FrontierValue((int) property(line, "score"), (boolean) property(line, "exact"), (List<?>) property(line, "moves"));
        }

        int remaining() throws IllegalAccessException { return remaining.getInt(budget); }

        int entries() throws IllegalAccessException { return ((Map<?, ?>) transpositions.get(budget)).size(); }

        private static Object property(Object line, String property) throws Exception {
            var getter = line.getClass().getDeclaredMethod(property);
            getter.setAccessible(true);
            return getter.invoke(line);
        }
    }
}
