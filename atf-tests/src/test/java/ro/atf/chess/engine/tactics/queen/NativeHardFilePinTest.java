package ro.atf.chess.engine.tactics.queen;

import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.position.ChessPosition;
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
import ro.atf.chess.position.ChessPosition.Move;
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
            check.same(id + " actually changes a frontier value during the probe", true,
                    on.path("consequential").asInt() > 0);
            var perDepth = compareFixedDecisions(check, sample, cap);
            check.same(id + " has no WDL regression at either horizon", true,
                    perDepth.stream().allMatch(gain -> gain >= 0));
            if (perDepth.stream().allMatch(gain -> gain > 0)) sidesWithGain.add(sample.path("color").asText());
            report.add(id + " · " + off.path("move").asText() + " → " + on.path("move").asText()
                    + " · ΔWDL " + perDepth + "‰ · " + on.path("extraNodes").asInt() + " nodes");
        }
        check.same("The related position branches reproduce a positive gain in both colors", Set.of("w", "b"), sidesWithGain);
        check.evidence("Fixed-allowance transfer · ablated / active · H17 and H19", String.join("\n", report));
    }

    @Test void qualifiesAnIndependentFilePinFamilyWithoutWdlRegressions(Checks check) throws IOException {
        var study = read("/native-hard-independent-file-pins.yaml");
        var confirmation = study.path("confirmation");
        check.same("The confirmation retains its original additional-node ceiling", 100_000, study.path("cap").asInt());
        var improved = new TreeSet<String>();
        var inspected = new TreeSet<String>();
        var report = new ArrayList<String>();
        for (var sample : confirmation.path("cases")) {
            String id = sample.path("id").asText();
            check.same(id + " appears once in the frozen confirmation", true, inspected.add(id));
            check.same(id + " comes from the independently constructed rook-file family",
                    "d-file-rook", sample.path("family").asText());
            var gains = compareFixedDecisions(check, sample, study.path("cap").asInt());
            check.same(id + " has zero oracle regressions at both horizons", true,
                    gains.stream().allMatch(gain -> gain >= 0));
            if (gains.stream().allMatch(gain -> gain > 0)) improved.add(id);
            report.add(id + " · " + sample.path("off").path("move").asText() + " → "
                    + sample.path("on").path("move").asText() + " · ΔWDL " + gains + "‰");
        }
        check.same("Every frozen confirmation position contributes a result",
                confirmation.path("frozen").asInt(), inspected.size());
        check.same("One mirrored pair improves at both oracle horizons", true, improved.stream()
                .filter(id -> id.endsWith("-white"))
                .anyMatch(id -> improved.contains(id.replace("-white", "-black"))));
        check.evidence("Independent file pin · fixed allowance · H17 and H19", String.join("\n", report));
    }

    @Test void preservesTheMixedOracleWitnessFromTheWiderScan(Checks check) throws IOException {
        var study = read("/native-hard-independent-file-pins.yaml");
        var exploration = study.path("exploration");
        var report = new ArrayList<String>();
        int mixed = 0;
        for (var sample : exploration.path("cases")) {
            var gains = compareFixedDecisions(check, sample, study.path("cap").asInt());
            if (gains.stream().anyMatch(gain -> gain < 0)) {
                check.same("The wider scan keeps the distinct queen-file witness",
                        "d-file-queen", sample.path("family").asText());
                check.same("The queen-file witness changes sign between the two oracles", true,
                        gains.getFirst() > 0 && gains.getLast() < 0);
                mixed++;
            }
            report.add(sample.path("id").asText() + " · ΔWDL " + gains + "‰");
        }
        check.same("The exploratory scan retains every changed decision",
                exploration.path("changed").asInt(), report.size());
        check.same("The mixed verdict is retained beside the qualified family", 1, mixed);
        check.evidence("Exploratory changed decisions · H17 and H19", String.join("\n", report));
    }

    private static List<Double> compareFixedDecisions(Checks check, JsonNode sample, int allowance) {
        String id = sample.path("id").asText();
        String fen = sample.path("fen").asText();
        var position = ChessPosition.fromFen(fen);
        var history = strings(sample.path("history"));
        var off = sample.path("off");
        var on = sample.path("on");
        String beforeMove = off.path("move").asText();
        String afterMove = on.path("move").asText();
        check.same(id + " uses its declared color", position.turn() == ChessPosition.Side.WHITE ? "w" : "b",
                sample.path("color").asText());
        var legal = position.legalMoves().stream().map(Move::uci).toList();
        check.same(id + " compares legal roots", true, legal.containsAll(List.of(beforeMove, afterMove)));
        check.same(id + " compares within the same additional-node ceiling", true,
                off.path("extraNodes").asInt() <= allowance && on.path("extraNodes").asInt() <= allowance);
        check.same(id + " preserves Advanced move, depth and work",
                sample.path("advancedBefore"), sample.path("advancedAfter"));

        var gains = new ArrayList<Double>();
        var horizons = new ArrayList<Integer>();
        for (var phase : sample.path("comparisons")) {
            int depth = phase.path("depth").asInt();
            horizons.add(depth);
            var identity = sample.path("identity");
            var free = phase.path("free");
            var previous = phase.path("before");
            var current = phase.has("after") ? phase.path("after") : previous;
            validate(free, identity, fen, history, depth, null);
            validate(previous, identity, fen, history, depth, beforeMove);
            validate(current, identity, fen, history, depth, afterMove);
            double gain = current.path("expectedPermille").asDouble() - previous.path("expectedPermille").asDouble();
            check.same(id + " reproduces its exact WDL difference at H" + depth, phase.path("delta").asDouble(), gain);
            gains.add(gain);
        }
        check.same(id + " uses both fixed oracle horizons", HORIZONS, horizons);
        if (!beforeMove.equals(afterMove)) {
            check.same(id + " records a scored frontier activation", true, on.path("consequential").asInt() > 0);
        }
        return List.copyOf(gains);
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
