package ro.atf.chess.engine.tactics.frontier;

import ro.atf.chess.engine.analysis.MatchAiPolicy;
import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.hard.HardAdaptivePolicy;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeFrontierWitnessTest {
    private static final String STUDY = "/native-hard-root-order.yaml";
    private static final List<Integer> HORIZONS = List.of(17, 19);
    private static final Pattern LOCAL_EVIDENCE = Pattern.compile("(?i)\\b[A-Z]:[\\\\/]|retired-studies\\.json|\\.studii[\\\\/]");

    @Test void orderFinishesMoreRootComparisonsWithoutDroppingTheRookControls(Checks check) throws IOException {
        var study = read();
        int cap = study.path("cap").asInt();
        var ids = new HashSet<String>();
        var report = new ArrayList<String>();
        int rook = 0, independent = 0, before = 0, after = 0, completeBefore = 0, completeAfter = 0;
        var colors = new HashSet<String>();
        for (var item : study.path("decisions")) {
            String id = item.path("id").asText();
            check.same("Every frozen decision has a distinct ID", true, ids.add(id));
            var live = item.path("live");
            var candidate = item.path("candidate");
            check.same(id + " retains a common H5 root domain", live.path("total"), candidate.path("total"));
            check.same(id + " shares the fixed allowance", true,
                    live.path("extraNodes").asInt() <= cap && candidate.path("extraNodes").asInt() <= cap);
            check.same(id + " compares at most the legal root domain", true,
                    candidate.path("closed").asInt() <= candidate.path("total").asInt());
            if ("rook-control".equals(item.path("partition").asText())) {
                rook++;
                for (String field : List.of("move", "depth", "score", "pv")) {
                    check.same(id + " retains the rook " + field, live.path(field), candidate.path(field));
                }
            }
            if ("new-pin-pressure".equals(item.path("partition").asText())) {
                independent++;
                colors.add(item.path("color").asText());
                before += live.path("closed").asInt();
                after += candidate.path("closed").asInt();
                if (complete(live)) completeBefore++;
                if (complete(candidate)) completeAfter++;
            }
            report.add(id + " · H5 " + live.path("closed").asInt() + " → " + candidate.path("closed").asInt()
                    + " / " + candidate.path("total").asInt() + " · visits " + candidate.path("extraNodes").asInt());
        }
        check.same("The new opening families include both mover colors", Set.of("w", "b"), colors);
        check.same("The independent opening lot is complete", 22, independent);
        check.same("Every established rook decision is retained", 14, rook);
        check.same("The measured root coverage increases at H5", List.of(736, 812), List.of(before, after));
        check.same("More independent decisions finish all H5 comparisons", List.of(14, 22),
                List.of(completeBefore, completeAfter));
        check.evidence("Fixed-budget root comparisons", String.join("\n", report));
    }

    @Test void cappedNativeSearchReproducesTheTransferInBothColors(Checks check) throws Exception {
        var study = read();
        int cap = study.path("cap").asInt();
        var witnesses = Set.of("pressure-d-queen-active-rooks-white", "pressure-d-queen-active-rooks-black",
                "pressure-d-rook-queen-offset-white", "pressure-d-rook-queen-offset-black",
                "pressure-e-queen-e-file-white", "pressure-e-queen-e-file-black", "pressure-f-queen-f-file-white");
        var replayed = new HashSet<String>();
        for (var item : study.path("decisions")) {
            String id = item.path("id").asText();
            if (!witnesses.contains(id)) continue;
            var board = ChessPosition.fromFen(item.path("fen").asText());
            var expected = item.path("candidate");
            var actual = fixedSearch(board, cap);
            var first = actual.result().best().stream()
                    .filter(line -> line.move().uci().equals(expected.path("move").asText())).findFirst().orElseThrow();
            check.same(id + " retains the recorded game choice among the tied best roots",
                    expected.path("move").asText(), first.move().uci());
            check.same(id + " returns the accepted horizon", expected.path("depth").asInt(), actual.depth());
            check.same(id + " reproduces the completed score and continuation",
                    List.of(expected.path("score").asInt(), moves(expected.path("pv"))),
                    List.of(first.score(), first.line().stream().map(Move::uci).toList()));
            check.same(id + " stays inside the shared cap", true, actual.extraNodes() <= cap);
            var setup = new MatchSetup(ChessPosition.Side.WHITE, MatchSetup.Level.HARD, false);
            var advanced = ChessMatch.fromPosition(board, setup).analyzeBot(MatchSetup.Level.ADVANCED).decision();
            var advancedExpected = item.path("advanced");
            check.same(id + " leaves Advanced and its accounting unchanged",
                    List.of(advancedExpected.path("move").asText(), advancedExpected.path("depth").asInt(),
                            advancedExpected.path("extraNodes").asInt()),
                    List.of(advanced.move().uci(), advanced.depth(), advanced.extraNodes()));
            replayed.add(id);
        }
        check.same("The executable probes include the rejected one-level ordering counterexample", witnesses, replayed);
        var outside = study.path("scopeControl");
        var expected = outside.path("live");
        var setup = new MatchSetup(ChessPosition.Side.WHITE, MatchSetup.Level.HARD, false);
        var match = ChessMatch.fromPosition(ChessPosition.fromFen(outside.path("fen").asText()), setup);
        var kept = match.analyzeBot(MatchSetup.Level.HARD).decision();
        check.same("The adaptive decision outside the file-pin scope keeps its original move, horizon and work",
                List.of(expected.path("move").asText(), expected.path("depth").asInt(), expected.path("extraNodes").asInt()),
                List.of(kept.move().uci(), kept.depth(), kept.extraNodes()));
    }

    @Test void coldOracleRetainsBothHorizonsAndTheDecisiveQuietDefense(Checks check) throws IOException {
        var study = read();
        var identity = study.path("identity");
        double lossFloor = study.required("largeLossPermille").asDouble();
        var audited = new HashSet<String>();
        var observation = new ArrayList<String>();
        for (var item : study.path("oracle")) {
            var horizons = new ArrayList<Integer>();
            var fen = item.path("fen").asText(null);
            var history = item.path("history");
            for (var phase : item.path("phases")) {
                int depth = phase.path("h").asInt();
                horizons.add(depth);
                validate(identity, phase.path("free"), history, fen, depth, null);
                for (var field : phase.path("roots").properties()) {
                    validate(identity, field.getValue(), history, fen, depth, field.getKey());
                }
                double first = expectedScore(phase, item.path("first").asText());
                double other = expectedScore(phase, item.path("other").asText());
                String id = item.path("id").asText();
                observation.add(id + " · H" + depth + " · " + (first - other) + "‰");
                if ("outside-domain".equals(item.path("reason").asText())) {
                    check.same("Unrestricted reply reuse has a large WDL loss at H" + depth, true, first - other >= lossFloor);
                }
                check.same(id + " passes the expected-score comparison at H" + depth, true,
                        item.path("reason").asText().isEmpty() ? first - other > -lossFloor : first > other);
            }
            check.same("A position has both completed expected-score comparisons", HORIZONS, horizons);
            check.same("Each graded position is distinct", true, audited.add(item.path("id").asText()));
        }
        check.same("The fresh positions, changed roots and two archived positions all have the original oracle output",
                39, audited.size());
        check.evidence("Original Stockfish 19 expected scores", String.join("\n", observation));
    }

    @Test
    @Tag("governance")
    void theGuidesKeepEvidencePortableAndLeaveIndividualCasesWithTests(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var witness = read();
        for (String file : List.of("docs/board/ai-quality.md", "docs/testing/engine/hard-hint-study.md")) {
            var text = Files.readString(root.resolve(file));
            check.same(file + " uses portable evidence links", List.of(),
                    LOCAL_EVIDENCE.matcher(text).results().map(MatchResult::group).toList());
            for (var item : witness.path("oracle")) {
                if (item.path("reason").asText().isEmpty() || item.path("history").isEmpty()) continue;
                check.same(file + " leaves the recorded history in the fixture", false,
                        text.contains(String.join(" ", moves(item.path("history")))));
            }
        }
        check.same("A drive-path or retired inventory is detected even in prose", true,
                LOCAL_EVIDENCE.matcher("Evidence was moved to Z:\\studies\\old.json").find()
                        && LOCAL_EVIDENCE.matcher("See retired-studies.json").find());
    }


    private static List<String> moves(JsonNode array) {
        var result = new ArrayList<String>();
        array.forEach(value -> result.add(value.asText()));
        return result;
    }
    private static JsonNode read() throws IOException {
        try (var input = NativeFrontierWitnessTest.class.getResourceAsStream(STUDY)) {
            return LearningGameAudit.mapper().readTree(Objects.requireNonNull(input));
        }
    }

    private static boolean complete(JsonNode result) {
        return result.path("total").asInt() > 0 && result.path("closed").equals(result.path("total"));
    }

    private static double expectedScore(JsonNode phase, String move) {
        return phase.path("roots").required(move).required("expectedPermille").asDouble();
    }

    private static void validate(JsonNode identity, JsonNode receipt, JsonNode history, String fen, int depth, String root) {
        var query = (ObjectNode) receipt.path("query").deepCopy();
        query.set("history", history);
        if (fen == null) query.remove("initialFen");
        else query.put("initialFen", fen);
        query.put("depth", depth).put("root", root);
        StockfishStudyAudit.validate(query, identity, receipt);
    }

    private static TacticalAnalysis.SearchReport fixedSearch(ChessPosition position, int cap) throws Exception {
        var policy = HardAdaptivePolicy.CURRENT;
        var fixed = new HardAdaptivePolicy(true, cap, cap, policy.maxPlies(), policy.minimumPlies(),
                policy.cacheObservations(), policy.coldCachePerMille());
        Class<?> rootType = nested("RootSearch");
        var rootConstructor = rootType.getDeclaredConstructor(ChessPosition.class, Set.class);
        rootConstructor.setAccessible(true);
        var root = rootConstructor.newInstance(position, Set.of());
        Class<?> objective = nested("Objective");
        var positionObjective = Arrays.stream(objective.getEnumConstants()).filter(value -> value.toString().equals("POSITION"))
                .findFirst().orElseThrow();
        var analyze = TacticalAnalysis.class.getDeclaredMethod("analyze", rootType, int.class, List.class, objective);
        analyze.setAccessible(true);
        var base = analyze.invoke(null, root, MatchAiPolicy.BASE_PLIES, position.legalMoves(), positionObjective);
        var matchSearch = TacticalAnalysis.class.getDeclaredMethod("matchSearch", rootType, MatchAiPolicy.Search.class,
                int.class, int.class, boolean.class, boolean.class, TacticalAnalysis.Result.class, HardAdaptivePolicy.class);
        matchSearch.setAccessible(true);
        // Keep the live allocation for transpositions. The fixed controller owns only the visit limit.
        return (TacticalAnalysis.SearchReport) matchSearch.invoke(null, root, policy.search(), 0, 0, true, true, base, fixed);
    }

    private static Class<?> nested(String name) {
        return Arrays.stream(TacticalAnalysis.class.getDeclaredClasses()).filter(type -> type.getSimpleName().equals(name))
                .findFirst().orElseThrow();
    }
}
