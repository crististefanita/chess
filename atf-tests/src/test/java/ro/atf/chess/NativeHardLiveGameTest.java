package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.ChessPosition.Move;
import ro.atf.chess.ChessPosition.Side;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardLiveGameTest {
    private static final String FIXTURE = "/native-hard-live-petroff.yaml";
    private static final List<Integer> HORIZONS = List.of(17, 19);
    private static final double LOSS_FLOOR = 150;

    @Test void replaysTheNewGamesToTheirActualResults(Checks check) throws IOException {
        var study = read();
        check.same("The frozen source identifies a Git commit", true, study.path("identity").path("source").asText().matches("[a-f0-9]{40}"));
        check.same("The diagnostic anchor is recorded separately from Native Hard",
                List.of(1500, 6000, 220), List.of(study.path("anchorEloOption").asInt(),
                        study.path("anchorNodes").asInt(), study.path("cap").asInt()));
        var games = games(study);
        check.same("The same opening is played with both Hard colors", Set.of("WHITE", "BLACK"), games.keySet());
        var opening = moves(study.path("opening").path("moves"));
        for (var entry : games.entrySet()) {
            var recorded = entry.getValue();
            var history = moves(recorded.path("moves"));
            var game = replay(entry.getKey(), history);
            check.same(entry.getKey() + " uses the frozen start", opening, history.subList(0, opening.size()));
            check.same(entry.getKey() + " replays every recorded move", history.size(), game.ply());
            check.same(entry.getKey() + " keeps the original outcome", recorded.path("result").asText(), game.result().name());
            check.same(entry.getKey() + " has a result or reached the declared cap", true,
                    game.result() != ChessMatch.Result.IN_PROGRESS || game.ply() == study.path("cap").asInt());
        }
    }

    @Test void bindsNewLossesToTheGameAndBothColdOracleHorizons(Checks check) throws IOException {
        var study = read();
        var games = games(study);
        var identity = study.path("identity");
        var cases = study.path("cases");
        check.same("Three fresh decisions have both original phases", 3, cases.size());
        for (var sample : cases) {
            var side = sample.path("side").asText();
            int ply = sample.path("ply").asInt();
            var label = side + " ply " + ply;
            var game = moves(games.get(side).path("moves"));
            var prefix = moves(sample.path("history"));
            var played = sample.path("played").asText();
            check.same(label + " uses the new game's exact prefix", game.subList(0, ply), prefix);
            check.same(label + " compares the actual move played", game.get(ply), played);
            check.same(label + " evaluates the Native side to move", side, replay(side, prefix).position().turn().name());

            var nativeLine = moves(sample.path("nativeLine").path("moves"));
            check.same(label + " records the selected root's original principal line", played, nativeLine.getFirst());
            var board = replay(side, prefix).position();
            for (String move : nativeLine) board = board.play(Move.fromUci(move));
            check.evidence(label + " original Native line",
                    String.join(" ", nativeLine) + " scored " + sample.path("nativeLine").path("scoreCp").asInt() + " cp");
            var comparisons = sample.path("comparisons");
            var observed = new ArrayList<Integer>();
            for (var comparison : comparisons) {
                int depth = comparison.path("depth").asInt();
                observed.add(depth);
                var free = comparison.path("free");
                var forced = comparison.path("played");
                validate(free, identity, prefix, depth, null);
                validate(forced, identity, prefix, depth, played);
                double loss = StockfishStudyAudit.loss(free, forced);
                check.same(label + " loss matches the original WDL at H" + depth, comparison.path("loss").asDouble(), loss);
                check.same(label + " exceeds the diagnostic floor at H" + depth, true, loss >= LOSS_FLOOR);
            }
            check.same(label + " requires both fixed horizons", HORIZONS, observed);
        }
    }

    @Test void theOpenFilePinsTheKnightUntilTheKingLeavesIt(Checks check) throws IOException {
        var study = read();
        JsonNode sample = null;
        for (var candidate : study.path("cases")) {
            if (candidate.path("id").asText().equals("petroff-open-e-file")) sample = candidate;
        }
        var original = replay("WHITE", moves(Objects.requireNonNull(sample).path("history")));
        var pinned = original.play(Move.fromUci(sample.path("played").asText())).play(Move.fromUci("f8e8"));
        var escape = Move.fromUci("e4c5");
        check.same("The rook pins the knight to the king on the open e-file", false,
                pinned.position().legalMoves().contains(escape));
        var released = pinned.play(Move.fromUci("e1d1")).play(Move.fromUci("b8d7"));
        check.same("The same knight move is legal once the king leaves the e-file", true,
                released.position().legalMoves().contains(escape));
    }

    @Test void rejectsAnOracleFromAnotherPrefix(Checks check) throws IOException {
        var study = read();
        var sample = study.path("cases").get(0);
        var comparison = sample.path("comparisons").get(0);
        var receipt = comparison.path("played").deepCopy();
        ((ObjectNode) receipt.path("query")).putArray("history").add("d2d4");
        check.rejects("A foreign history cannot qualify the original decision", IllegalArgumentException.class,
                () -> validate(receipt, study.path("identity"), moves(sample.path("history")),
                        comparison.path("depth").asInt(), sample.path("played").asText()));
    }

    @Test @Tag("benchmark")
    void observesTheCurrentNativeChoicesOnThePortablePositions(Checks check) throws IOException {
        for (var sample : read().path("cases")) {
            var game = replay(sample.path("side").asText(), moves(sample.path("history")));
            var actual = game.analyzeBot(MatchSetup.Level.HARD);
            HardQuestAudit.validate(game, actual);
            var choice = actual.decision();
            var label = sample.path("side").asText() + " ply " + game.ply();
            check.same(label + " returns a legal reply", true, game.position().legalMoves().contains(choice.move()));
            check.evidence(label + " current Native choice",
                    choice.move().uci() + " at depth " + choice.depth() + " with " + choice.extraNodes() + " extra nodes");
        }
    }

    private static JsonNode read() throws IOException {
        try (var resource = NativeHardLiveGameTest.class.getResourceAsStream(FIXTURE)) {
            var study = LearningGameAudit.mapper().readTree(Objects.requireNonNull(resource));
            if (study.path("schema").asInt() != 1) throw new IOException("Unknown fresh game evidence schema");
            return study;
        }
    }

    private static TreeMap<String, JsonNode> games(JsonNode study) {
        var index = new TreeMap<String, JsonNode>();
        for (var game : study.path("games")) {
            if (index.put(game.path("side").asText(), game) != null) {
                throw new IllegalArgumentException("Duplicate Native side");
            }
        }
        return index;
    }

    private static ChessMatch replay(String role, List<String> moves) {
        var game = ChessMatch.start(new MatchSetup(Side.valueOf(role).other(), MatchSetup.Level.HARD, false), 0);
        for (String move : moves) game = game.play(Move.fromUci(move));
        return game;
    }

    private static List<String> moves(JsonNode array) {
        var moves = new ArrayList<String>();
        array.forEach(move -> moves.add(move.asText()));
        return List.copyOf(moves);
    }

    private static void validate(JsonNode receipt, JsonNode identity, List<String> prefix, int depth, String root) {
        var query = (ObjectNode) receipt.path("query").deepCopy();
        var history = query.putArray("history");
        prefix.forEach(history::add);
        query.put("depth", depth);
        if (root == null) query.putNull("root");
        else query.put("root", root);
        StockfishStudyAudit.validate(query, identity, receipt);
    }
}
