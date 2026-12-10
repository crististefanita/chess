package ro.atf.chess.web.evidence;

import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.review.GameReviewCodec;
import ro.atf.chess.review.GameReviewExplanation;
import ro.atf.chess.review.GameReviewTimeline;
import ro.atf.chess.web.stockfish.WebStockfishReviewReference;
import static ro.atf.chess.web.evidence.WebEvidencePublication.configuredPath;
import static ro.atf.chess.web.evidence.WebEvidencePublication.same;

import atf.reporting.contract.AtfAssertion;
import atf.reporting.model.ReportField;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.TextNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import ro.atf.chess.web.evidence.WebEvidencePublication.Contract;
import ro.atf.chess.web.evidence.WebEvidencePublication.Frame;
import ro.atf.chess.web.evidence.WebEvidencePublication.Scenario;
import ro.atf.chess.web.stockfish.WebStockfishReviewReference.Request;

@Tag("web-evidence")
public class ChessWebGamePublication {
    private static final String INITIAL = "1|";
    private static final String ACTIVE = INITIAL + "f2f3 e7e5 g2g4";
    private static final String COMPLETED = ACTIVE + " d8h4";
    private static final String SCOPE = "active-game-review";
    private static final Scenario GAME = new Scenario("ChessWebGamePublication",
            "Play, reload and analyze a newly recorded browser game", SCOPE, "web-active-game.html",
            "Verify the active game and freshly generated analysis", List.of(
                    new Frame("active-after-ply3.png", "Active game after g4"),
                    new Frame("active-reloaded.png", "Cold reload restores the active game"),
                    new Frame("fresh-review.png", "Review generated from the newly played game"),
                    new Frame("fresh-review-why.png", "Why g4 permits the queen's mating reply")));
    private static final List<String> OBSERVATIONS = List.of("new-match", "first-move", "recorded-line", "reloaded-active",
            "continued-move", "analysis-archive", "analysis-opened", "analysis-why", "history-restored",
            "analysis-canceled", "unfinished-analysis");

    @Test void publishBrowserActiveGame() throws Exception {
        var receiptFile = configuredPath("chess.web.game.receipt");
        var bundle = configuredPath("chess.web.bundle");
        WebEvidencePublication.publish(receiptFile, bundle, GAME,
                receipt -> {
                    var reference = WebStockfishReviewReference.recalculate(bundle, receiptFile.getParent(),
                            new Request(ACTIVE, false), new Request(COMPLETED, false));
                    var initial = receipt.path("initialCheckpoint").asText();
                    var resumed = receipt.path("resumedCheckpoint").asText();
                    var completed = receipt.path("recordedCheckpoint").asText();
                    var checks = new LinkedHashMap<String, JsonNode>();
                    for (String id : OBSERVATIONS) checks.put(id, BooleanNode.TRUE);
                    checks.put("first-move", TextNode.valueOf("f2f3"));
                    checks.put("continued-move", TextNode.valueOf("d8h4"));
                    var inputs = new ArrayList<>(List.of(
                            same("Evidence belongs to the active-game flow", SCOPE, receipt.path("scope").asText()),
                            same("A new game begins with an empty move checkpoint", INITIAL, initial),
                            same("Reload restores the recorded active moves in order", ACTIVE, resumed),
                            same("Generated analysis uses the exact completed game", COMPLETED, completed)));
                    verifyUnfinished(receipt.path("unfinishedReview").asText(), reference, inputs);
                    verifyCompleted(receipt.path("generatedReview").asText(), reference, inputs);
                    return new Contract(List.of(new ReportField("Initial checkpoint", initial),
                            new ReportField("Resumed checkpoint", resumed), new ReportField("Analyzed checkpoint", completed)), inputs, checks);
                });
    }

    private static void verifyUnfinished(String encoded, WebStockfishReviewReference reference, List<AtfAssertion> checks) {
        String title = "The browser-generated unfinished analysis decodes against three plies and has no rating";
        var expected = List.of(3, true, true);
        var match = ChessMatch.restore(ACTIVE);
        try {
            var review = GameReviewCodec.decodeLine(match, encoded, GameReviewCodec.checkpointDigest(match));
            checks.add(same(title, expected, List.of(review.turns().size(), review.white().rating().isEmpty(),
                    review.black().rating().isEmpty())));
            reference.verify("Unfinished game", match, false, review, checks);
        } catch (IllegalArgumentException invalid) {
            checks.add(same(title, expected, invalid.getMessage()));
        }
    }

    private static void verifyCompleted(String encoded, WebStockfishReviewReference reference, List<AtfAssertion> checks) {
        String title = "The browser-generated archive decodes against all four plies and proves the mating reply";
        var expected = List.of(4, GameReviewExplanation.Reason.ALLOWS_MATE, "d8h4");
        var match = ChessMatch.restore(COMPLETED);
        try {
            var review = GameReviewCodec.decode(match, encoded);
            var timeline = new GameReviewTimeline(match, review);
            timeline.seek(3);
            var observed = timeline.explanation().orElseThrow();
            String mate = observed.evidence().map(evidence -> evidence.move().uci()).orElse("missing");
            checks.add(same(title, expected, List.of(review.turns().size(), observed.reason(), mate)));
            reference.verify("Completed game", match, false, review, checks);
        } catch (IllegalArgumentException invalid) {
            checks.add(same(title, expected, invalid.getMessage()));
        }
    }

}
