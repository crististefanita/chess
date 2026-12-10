package ro.atf.chess.android.evidence;

import ro.atf.chess.android.evidence.stockfish.AndroidStockfishSanityEvidence;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.match.ChessMatch;
import atf.reporting.contract.AtfAssertion;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Adds opponent evidence to the unchanged, hash-bound 37-assertion coaching receipt. */
public final class AndroidOpponentEvidence {
    private AndroidOpponentEvidence() { }

    public static List<AtfAssertion> verify(JsonNode smoke) throws Exception {
        var json = AndroidStockfishSanityEvidence.JSON;
        JsonNode fixture;
        try (var in = AndroidOpponentEvidence.class.getResourceAsStream("/stockfish-opponent-stops.json")) {
            fixture = json.readTree(in).path("cases");
        }
        var opponents = smoke.path("opponents");
        require(opponents.isArray() && opponents.size() == fixture.size(), "Both original stopped positions are required");
        var rows = new ArrayList<AtfAssertion>();
        for (int i = 0; i < fixture.size(); i++) {
            var expected = fixture.get(i); var item = opponents.get(i);
            require(expected.path("id").equals(item.path("id")), "Substituted case ID");
            var match = ChessMatch.restore(expected.path("checkpoint").asText());
            require(match.checkpoint().equals(item.path("checkpoint").asText()), "Substituted stopped position");
            var context = ExternalEngineAnalysis.context(match, match.ply());
            var original = item.path("original");
            require("ACTUAL_ANDROID_STOCKFISH_DECISION_OR_FAILURE".equals(original.path("scope").asText())
                    && "opponent-decision".equals(original.path("phase").asText())
                    && original.path("createdAtMillis").asLong() >= smoke.path("startedAtMillis").asLong(), "Foreign decision journal");
            require(json.readTree(context.json()).equals(original.path("context")), "Foreign complete position context");
            var decision = ExternalEngineAnalysis.opponent(match, original.path("decision").toString());
            require(decision.bestmove().equals(item.path("move").asText()), "Displayed move differs from original decision");
            var provider = smoke.path("observations").get(0).path("batch");
            require(decision.provider().providerID().equals(provider.path("providerID").asText())
                    && decision.provider().buildSha256().equals(provider.path("buildSha256").asText()), "Foreign packaged engine");
            String raw = original.path("rawUCITranscript").asText();
            require(AndroidStockfishSanityEvidence.sha(raw.getBytes(StandardCharsets.UTF_8))
                    .equals(original.path("transcriptSha256").asText()), "Changed original UCI transcript");
            require(raw.contains("position startpos moves " + String.join(" ", context.moves()))
                    && raw.contains("go nodes 200000") && raw.contains("bestmove " + decision.bestmove()), "UCI position, budget or selected move differs");
            var checks = item.path("checks"); require(checks.isArray() && checks.size() == 4, "Missing native opponent assertions");
            var names = List.of("legal actual bestmove", "complete position context", "unscored typed decision", "actual UCI search and selected move");
            for (int n = 0; n < 4; n++) {
                var check = checks.get(n);
                require(names.get(n).equals(check.path("name").asText()) && check.path("passed").isBoolean()
                        && check.path("passed").booleanValue() && check.path("expected").equals(check.path("actual")), "Original native assertion failed or substituted");
                rows.add(new AtfAssertion(expected.path("id").asText() + ": " + names.get(n),
                        check.path("expected").toString(), check.path("actual").toString(), true));
            }
        }
        return List.copyOf(rows);
    }

    private static void require(boolean passed, String message) { if (!passed) throw new IllegalArgumentException(message); }
}
