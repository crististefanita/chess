package ro.atf.chess.engine.tactics.queen;

import ro.atf.chess.calibration.rating.PairedElo;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.position.ChessPosition;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardPairedExchangeTest {
    @Test
    void portablePilotKeepsBothRegimesAndReconstructsThePairedEstimates(Checks check) throws IOException {
        JsonNode study;
        try (var in = NativeHardPairedExchangeTest.class.getResourceAsStream("/native-hard-paired-exchange.yaml")) {
            study = LearningGameAudit.mapper().readTree(Objects.requireNonNull(in));
        }
        var starts = study.required("starts");
        var ids = new HashSet<String>();
        var families = new HashSet<String>();
        var keys = new HashSet<ChessPosition.SearchKey>();
        check.same("The pilot covers 50 starts", 50, starts.size());
        for (var start : starts) {
            var id = start.required("id").asText();
            check.same("Unique frozen start " + id, true, ids.add(id));
            families.add(start.required("family").asText());
            var match = ChessMatch.restore("3|WHITE|HARD|0|" + start.required("moves").asText());
            check.same(id + " is a distinct, playable start", true,
                    match.result() == ChessMatch.Result.IN_PROGRESS && keys.add(match.position().searchKey()));
        }
        check.same("The pilot retains ten distinct opening families", 10, families.size());

        var reports = new ArrayList<String>();
        var modes = study.required("regimes");
        check.same("The study has two regimes", Set.of("fixed", "adaptive"),
                Set.copyOf(modes.properties().stream().map(java.util.Map.Entry::getKey).toList()));
        for (var mode : modes.properties()) {
            var arms = mode.getValue();
            int cap = mode.getKey().equals("fixed") ? 100_000 : 200_000;
            check.same(mode.getKey() + " remains tied to its frozen node limit", cap, arms.required("cap").asInt());
            List<PairedElo.Pair> atEnd = new ArrayList<>();
            var included = new HashSet<String>();
            for (var pair : arms.required("pairs")) {
                var id = pair.required("id").asText();
                check.same(mode.getKey() + " includes start " + id + " exactly once", true, ids.contains(id) && included.add(id));
                check.same("Both color legs are independently documented for " + id, Set.of("WHITE","BLACK"),
                        Set.copyOf(pair.required("legs").properties().stream().map(java.util.Map.Entry::getKey).toList()));
                var white = pair.required("legs").required("WHITE").asText();
                var black = pair.required("legs").required("BLACK").asText();
                check.same(id + " has two valid outcomes from the live perspective", true,
                        Set.of("W","D","L","U").contains(white) && Set.of("W","D","L","U").contains(black));
                var outcomes = List.of(white,black);
                atEnd.add(new PairedElo.Pair(count(outcomes,"W"),count(outcomes,"D"),count(outcomes,"L"),count(outcomes,"U")));
            }
            check.same(mode.getKey() + " has the complete frozen roster", ids, included);
            int samples=study.required("bootstrapSamples").asInt();
            long seed=study.required("bootstrapSeed").asLong();
            var sensitivity=PairedElo.estimate(atEnd,samples,seed);
            var expected=arms.required("report");
            check.same(mode.getKey() + " reconstructs the uncertainty with unfinished games", 
                    List.of(asRating(expected,"envelopeLo95"),asRating(expected,"envelopeHi95")),
                    List.of(sensitivity.eloLow95(),sensitivity.eloHigh95()));
            var estimate=PairedElo.estimateResolved(atEnd,samples,seed);
            if (estimate.isPresent()) {
                var measured=estimate.orElseThrow();
                check.same(mode.getKey() + " reconstructs the resolved ΔElo and its paired interval",
                        List.of(asRating(expected,"resolvedElo"),asRating(expected,"resolvedLo95"),asRating(expected,"resolvedHi95")),
                        List.of(measured.elo(),measured.eloLow95(),measured.eloHigh95()));
            } else {
                check.same(mode.getKey() + " preserves the unmeasured disposition", "NOT_MEASURED",
                        expected.required("resolvedElo").asText());
            }
            reports.add(mode.getKey()+" · "+expected);
        }
        check.evidence("Reconstructed two-regime pilot from versioned color outcomes",String.join("\n",reports));
    }

    private static int count(List<String> outcomes,String result) {
        return (int) outcomes.stream().filter(result::equals).count();
    }

    private static double asRating(JsonNode row,String field) {
        var node=row.required(field);
        return node.isNumber()?node.asDouble():Double.parseDouble(node.asText());
    }
}
