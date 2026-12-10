package ro.atf.chess.android.evidence;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.android.evidence.stockfish.AndroidStockfishSanityEvidence;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class AndroidOpponentEvidenceTest {
    @Test void acceptsBothUnscoredNativeDecisionsAndRejectsSubstitution(Checks c) throws Exception {
        var valid = fixture();
        c.same("Synthetic importer fixture contains eight original comparisons, not an emulator execution", 8,
                AndroidOpponentEvidence.verify(valid).size());
        for (String fault : new String[]{"missing case", "foreign context", "invented depth", "modified raw", "failed native row"}) {
            ObjectNode bad = valid.deepCopy(); var item = (ObjectNode) bad.path("opponents").get(0);
            switch (fault) {
                case "missing case" -> bad.withArray("opponents").remove(1);
                case "foreign context" -> ((ObjectNode) item.path("original").path("decision")).put("contextKey", "wrong");
                case "invented depth" -> ((ObjectNode) item.path("original").path("decision")).put("depth", 16);
                case "modified raw" -> ((ObjectNode) item.path("original")).put("rawUCITranscript", "bestmove a1a2");
                case "failed native row" -> ((ObjectNode) item.path("checks").get(0)).put("passed", false);
                default -> throw new AssertionError(fault);
            }
            c.rejects("Reject " + fault, IllegalArgumentException.class, () -> AndroidOpponentEvidence.verify(bad));
        }
        byte[] bundled = Files.readAllBytes(ProjectRoot.locate().resolve("android/app/src/androidTest/assets/stockfish-opponent-stops.json"));
        try (var in = getClass().getResourceAsStream("/stockfish-opponent-stops.json")) {
            c.same("Android and component checkpoints share exact fixture bytes", true, java.util.Arrays.equals(in.readAllBytes(), bundled));
        }
    }

    private static ObjectNode fixture() throws Exception {
        var json = AndroidStockfishSanityEvidence.JSON; var smoke = json.createObjectNode().put("startedAtMillis", 1);
        var provider = new ExternalEngineAnalysis.Provider("stockfish-19.0.1-android-lite-x86_64", "19.0.1", "a".repeat(64),
                AndroidStockfishSanityEvidence.SOURCE, "{\"threads\":1,\"hashMb\":32,\"nodes\":200000,\"limitStrength\":false}");
        smoke.putArray("observations").addObject().set("batch", json.readTree(provider.json()));
        var opponents = smoke.putArray("opponents");
        try (var in = AndroidOpponentEvidenceTest.class.getResourceAsStream("/stockfish-opponent-stops.json")) {
            for (var entry : json.readTree(in).path("cases")) {
                var match = ChessMatch.restore(entry.path("checkpoint").asText());
                var context = ExternalEngineAnalysis.context(match, match.ply()); String move = entry.path("bestmove").asText();
                var item = opponents.addObject().put("id", entry.path("id").asText()).put("checkpoint", match.checkpoint()).put("move", move);
                String raw = "> position startpos moves " + String.join(" ", context.moves()) + "\n> go nodes 200000\n< bestmove " + move;
                var original = item.putObject("original").put("scope", "ACTUAL_ANDROID_STOCKFISH_DECISION_OR_FAILURE")
                        .put("phase", "opponent-decision").put("createdAtMillis", 2).put("rawUCITranscript", raw)
                        .put("transcriptSha256", AndroidStockfishSanityEvidence.sha(raw.getBytes(StandardCharsets.UTF_8)));
                original.set("context", json.readTree(context.json()));
                original.set("decision", json.readTree(new ExternalEngineAnalysis.Opponent(context, provider, move).json()));
                var checks = item.putArray("checks");
                for (String name : new String[]{"legal actual bestmove", "complete position context", "unscored typed decision", "actual UCI search and selected move"})
                    checks.addObject().put("name", name).put("expected", true).put("actual", true).put("passed", true);
            }
        }
        return smoke;
    }
}
