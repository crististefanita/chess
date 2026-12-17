package ro.atf.chess.engine.hard.puzzle;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.calibration.FourProfileMeasurement;
import ro.atf.chess.engine.hard.HardAdaptivePolicy;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.position.ChessPosition.Move;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class NativeHardBishopCornerDefenceTest {
    private static final String FIXTURES = "/hard-lessons/bishop-corner-defence.jsonl";

    @Test void preparesACaptureBeforeTheDefenderCanLiquidate(Checks check) throws IOException {
        var row = fixture("h5-fortress-prevention");
        var game = restore(row);
        var bishop = chooses(game, row, check);
        var breakMove = Move.fromUci("b2b3");
        var afterBreak = game.play(bishop).play(breakMove).position();
        check.same("The bishop can capture the pawn before it trades the outside pawn", true,
                afterBreak.legalCapturesAndPromotions().contains(new Move(bishop.to(), breakMove.to(), null)));
        check.same("The outside pawn supports the bishop capture", true,
                afterBreak.attacksFrom(Move.fromUci("a4b3").from(), breakMove.to()));
    }

    @Test void protectsTheLeverWithReflectedFilesAndReversedColors(Checks check) throws IOException {
        for (String id : List.of("fortress-files", "fortress-colours", "fortress-both")) {
            var row = fixture(id);
            chooses(restore(row), row, check);
        }
    }

    @Test void keepsOrdinaryPlayWhenTheCornerPatternDoesNotApply(Checks check) throws IOException {
        for (String id : List.of("promotion-colour-bishop", "defender-far-from-corner")) {
            var row = fixture(id);
            chooses(restore(row), row, check);
        }
    }

    private static Move chooses(ChessMatch match, JsonNode row, Checks check) {
        var decision = match.botDecision(MatchSetup.Level.HARD);
        check.same(row.path("id").asText(), Move.fromUci(row.path("expected").asText()), decision.move());
        check.same("Hard stays inside its existing node allowance", true,
                decision.extraNodes() <= HardAdaptivePolicy.CURRENT.maxNodes());
        return decision.move();
    }

    private static ChessMatch restore(JsonNode row) {
        var start = ChessPosition.fromFen(row.path("fen").asText());
        var match = ChessMatch.fromPosition(start, new MatchSetup(start.turn().other(), MatchSetup.Level.HARD, false));
        for (String token : row.path("prefix").asText().split(" ")) {
            if (!token.isEmpty()) match = match.play(Move.fromUci(token));
        }
        return match;
    }

    private static JsonNode fixture(String id) throws IOException {
        try (var stream = NativeHardBishopCornerDefenceTest.class.getResourceAsStream(FIXTURES)) {
            if (stream == null) throw new IOException("Missing bishop corner defence fixtures");
            for (String line : new String(stream.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                var row = FourProfileMeasurement.JSON.readTree(line);
                if (id.equals(row.path("id").asText())) return row;
            }
        }
        throw new IOException("Missing bishop corner defence fixture " + id);
    }
}
