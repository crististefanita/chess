package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.ChessPosition.Move;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardFilePinTest {
    private static final String FIXTURE = "/native-hard-file-pins.yaml";
    private static final List<Integer> HORIZONS = List.of(17, 19);

    @Test void verifiesFilePinsAndBothSidesOfTheBoundary(Checks check) throws IOException {
        var fixture = read();
        var sides = new TreeSet<String>();
        for (var sample : fixture.path("cases")) {
            String id = sample.path("id").asText();
            var before = ChessPosition.fromFen(sample.path("fen").asText());
            var capture = Move.fromUci(sample.path("capture").asText());
            var after = before.play(capture);
            sides.add(before.turn().name());
            check.same(id + " uses its declared color", sample.path("side").asText(), before.turn().name());
            check.same(id + " selects the capture square only inside the file-pin policy",
                    sample.path("pin").asBoolean() ? capture.to() : -1,
                    TacticalAnalysis.filePinRecaptureSquare(before, capture, after));
            check.same(id + " handles check in the ordinary search", sample.path("check").asBoolean(), after.isCheck());

            var actual = after.legalCapturesAndPromotions().stream().filter(move -> move.to() == capture.to())
                    .map(Move::uci).sorted().toList();
            check.same(id + " enumerates the legal recaptures on the target square",
                    strings(sample.path("legalRecaptures")), actual);
            if (sample.has("illegalRecapture")) {
                check.same(id + " excludes a pawn that would expose its king", false,
                        actual.contains(sample.path("illegalRecapture").asText()));
            }
            if (sample.has("knight") && sample.has("recapture")) {
                var settled = after.play(Move.fromUci(sample.path("recapture").asText()));
                check.same(id + " permits the knight to leave only after the pin is absent",
                        !sample.path("pin").asBoolean(),
                        settled.legalMoves().contains(Move.fromUci(sample.path("knight").asText())));
            }
        }
        check.same("The file-pin cases cover both moving colors", Set.of("WHITE", "BLACK"), sides);
    }

    @Test void validatesTheColdOraclesForLegalRecapturesAndCounterexamples(Checks check) throws IOException {
        var fixture = read();
        for (var sample : fixture.path("cases")) {
            String id = sample.path("id").asText();
            String fen = sample.path("afterCapture").asText();
            var played = ChessPosition.fromFen(sample.path("fen").asText()).play(Move.fromUci(sample.path("capture").asText()));
            var legal = played.legalMoves().stream().map(Move::uci).toList();
            var checked = new ArrayList<Integer>();
            for (var phase : sample.path("phases")) {
                int depth = phase.path("depth").asInt();
                checked.add(depth);
                var free = phase.path("free");
                validate(free, fixture.path("identity"), fen, depth, null);
                check.same(id + " free oracle uses a legal reply at H" + depth, true,
                        legal.contains(free.path("bestmove").asText()));
                if (sample.has("recapture")) {
                    String move = sample.path("recapture").asText();
                    var reply = phase.path("reply");
                    validate(reply, fixture.path("identity"), fen, depth, move);
                    check.evidence(id + " exact H" + depth + " comparison",
                            free.path("bestmove").asText() + " / " + move + " · WDL loss "
                                    + StockfishStudyAudit.loss(free, reply) + "‰");
                } else {
                    check.same(id + " leaves the illegal reply ungraded", true, phase.path("reply").isNull());
                }
            }
            check.same(id + " uses both independent fixed horizons", HORIZONS, checked);
        }
    }

    @Test void comparesDecisionsAtTheFrozenAllowanceWithoutAnOracleLoss(Checks check) throws IOException {
        var study = read("/native-hard-file-pin-transfer.yaml");
        int cap = study.path("cap").asInt();
        var sidesWithGain = new TreeSet<String>();
        var report = new ArrayList<String>();
        for (var sample : study.path("cases")) {
            String id = sample.path("id").asText();
            var position = ChessPosition.fromFen(sample.path("fen").asText());
            var moves = strings(sample.path("line"));
            var recaptureTargets = strings(sample.path("replies"));
            for (String move : moves) position = position.play(Move.fromUci(move));
            var legal = position.legalCapturesAndPromotions().stream().map(Move::uci).toList();
            check.same(id + " preserves the alternative line's legal recaptures", true,
                    !recaptureTargets.isEmpty() && legal.containsAll(recaptureTargets));

            var off = sample.path("off");
            var on = sample.path("on");
            check.same(id + " keeps both decisions within the common allowance", true,
                    off.path("extraNodes").asInt() <= cap && on.path("extraNodes").asInt() <= cap);
            check.same(id + " actually changes a frontier value during the probe", true,
                    on.path("consequential").asInt() > 0);
            check.same(id + " keeps Advanced identical", sample.path("advancedBefore"), sample.path("advancedAfter"));

            var perDepth = new ArrayList<Double>();
            var horizons = new ArrayList<Integer>();
            String fen = sample.path("fen").asText();
            var history = strings(sample.path("history"));
            for (var phase : sample.path("comparisons")) {
                int depth = phase.path("depth").asInt();
                horizons.add(depth);
                var identity = sample.path("identity");
                var free = phase.path("free");
                var previous = phase.path("before");
                var current = phase.has("after") ? phase.path("after") : previous;
                validate(free, identity, fen, history, depth, null);
                validate(previous, identity, fen, history, depth, off.path("move").asText());
                validate(current, identity, fen, history, depth, on.path("move").asText());
                double gain = current.path("expectedPermille").asDouble() - previous.path("expectedPermille").asDouble();
                check.same(id + " preserves original WDL at H" + depth, phase.path("delta").asDouble(), gain);
                check.same(id + " has no WDL regression at H" + depth, true, gain >= 0);
                perDepth.add(gain);
            }
            check.same(id + " uses both fixed comparison horizons", HORIZONS, horizons);
            if (perDepth.stream().allMatch(gain -> gain > 0)) sidesWithGain.add(sample.path("color").asText());
            report.add(id + " · " + off.path("move").asText() + " → " + on.path("move").asText()
                    + " · ΔWDL " + perDepth + "‰ · " + on.path("extraNodes").asInt() + " nodes");
        }
        check.same("The related position branches reproduce a positive gain in both colors", Set.of("w", "b"), sidesWithGain);
        check.evidence("Fixed-allowance transfer · ablated / active · H17 and H19", String.join("\n", report));
    }

    private static JsonNode read() throws IOException {
        return read(FIXTURE);
    }

    private static JsonNode read(String fixturePath) throws IOException {
        try (var input = NativeHardFilePinTest.class.getResourceAsStream(fixturePath)) {
            var fixture = LearningGameAudit.mapper().readTree(Objects.requireNonNull(input));
            if (fixture.path("schema").asInt() != 1) throw new IOException("Unknown Native file-pin evidence schema");
            return fixture;
        }
    }

    private static List<String> strings(JsonNode array) {
        var items = new ArrayList<String>();
        array.forEach(value -> items.add(value.asText()));
        return List.copyOf(items);
    }

    private static void validate(JsonNode receipt, JsonNode identity, String fen, int depth, String root) {
        validate(receipt, identity, fen, List.of(), depth, root);
    }

    private static void validate(JsonNode receipt, JsonNode identity, String fen, List<String> history,
                                 int depth, String root) {
        var query = (com.fasterxml.jackson.databind.node.ObjectNode) receipt.path("query").deepCopy();
        if (history.isEmpty()) query.put("initialFen", fen);
        else query.remove("initialFen");
        var moves = query.putArray("history");
        history.forEach(moves::add);
        query.put("depth", depth);
        if (root == null) query.putNull("root");
        else query.put("root", root);
        StockfishStudyAudit.validate(query, identity, receipt);
    }
}
