package ro.atf.chess.android.evidence.review;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class AndroidReviewParityEvidenceTest {
    @Test void missingOrRewrittenNativeAssertionsCannotBecomeAPass(Checks c) throws Exception {
        String nativeProbe = java.nio.file.Files.readString(ProjectRoot.locate().resolve("android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java"));
        c.same("The native review probe uses the actual shared Back control", true,
                nativeProbe.contains("var close = reviewNode(R.id.game_review_return, 4500);")
                        && nativeProbe.contains("activity.getString(R.string.chrome_back_source).contentEquals(close.getContentDescription())"));
        c.same("Compact hints and meter use the original verified Stockfish batch", true,
                nativeProbe.contains("var hint = observedStockfishHint(activity, saved, 1);")
                        && nativeProbe.contains("var evaluation = observedStockfishHint(activity, saved, ply).evaluation(position);")
                        && nativeProbe.contains("Substituted or incomplete hint UCI")
                        && nativeProbe.contains("ExternalEngineAnalysis.batch(match, ply, row.getJSONObject(\"batch\").toString())"));
        c.same("The external replay asserts its observed root score and provider instead of a Native leaf delta", true,
                nativeProbe.contains("rootScore.contentEquals(score.getText())")
                        && nativeProbe.contains("observed.provider().version(), observed.depth()).contentEquals(summary.getText())")
                        && !nativeProbe.contains("String.valueOf(score.getText()).contains(\"Δ\")"));
        c.same("A cache reuse is reconciled against its exact published batch, never the newest unrelated search", true,
                nativeProbe.contains("if (!claimed.equals(batch)) continue;")
                        && nativeProbe.contains("The published Stockfish batch has no matching original UCI journal")
                        && !nativeProbe.contains("row.getLong(\"createdAtMillis\") > latest"));
        var json = new ObjectMapper(); var stage = json.createObjectNode(); var rows = stage.putArray("assertions");
        for (String name : AndroidReviewParityPublication.COLLECT) rows.addObject().put("name", name).put("expected", true).put("actual", true).put("passed", true);
        c.same("All original rows are retained in order", 5, AndroidReviewParityPublication.rows(stage, AndroidReviewParityPublication.COLLECT).size());
        for (String field : List.of("expected", "actual", "passed", "name")) {
            var bad = stage.deepCopy(); ((ObjectNode) bad.path("assertions").get(0)).remove(field);
            c.rejects("A missing native " + field + " cannot imply PASS", IllegalArgumentException.class,
                    () -> AndroidReviewParityPublication.rows(bad, AndroidReviewParityPublication.COLLECT));
        }
        var missing = stage.deepCopy(); missing.putArray("assertions");
        c.rejects("An empty assertion receipt cannot qualify the run", IllegalArgumentException.class,
                () -> AndroidReviewParityPublication.rows(missing, AndroidReviewParityPublication.COLLECT));
        var failed = stage.deepCopy(); ((ObjectNode) failed.path("assertions").get(1)).put("actual", false).put("passed", false);
        c.rejects("Original native failure stays a failure", IllegalArgumentException.class,
                () -> AndroidReviewParityPublication.rows(failed, AndroidReviewParityPublication.COLLECT));
    }
}
