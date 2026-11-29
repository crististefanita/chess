package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class AndroidReviewParityEvidenceTest {
    @Test void missingOrRewrittenNativeAssertionsCannotBecomeAPass(Checks c) {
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
