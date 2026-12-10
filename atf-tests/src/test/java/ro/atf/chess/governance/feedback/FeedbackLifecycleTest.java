package ro.atf.chess.governance.feedback;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Adapted from J0's documentation lifecycle contract, without importing framework test sources. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class FeedbackLifecycleTest {
    @Test void activeBacklogsContainNoCompletedStatusOrCheckedTask(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var violations = new ArrayList<String>();
        try (var files = Files.list(root.resolve("docs/feedback"))) {
            for (var file : files.filter(p -> p.toString().endsWith(".md")).toList()) {
                for (var issue : FeedbackLifecycle.inspect(Files.readString(file))) {
                    violations.add(root.relativize(file) + ":" + issue.line() + " " + issue.rule()
                            + ": keep the stable contract at its owner and the completed receipt with its original evidence");
                }
            }
        }
        check.same("Feedback retains active gaps; source and owner tests decide actual closure", List.of(), violations);
    }

    @Test void detectsClosedItemsInBothLanguagesWithTheirActualLine(Checks check) {
        for (String item : List.of("**Status: Resolved.**", "**Stare: Închis.**", "- [x] Deliver the report.",
                "HARD-08 is closed by its source correction.", "HARD-08 este închis prin verificarea sursei.")) {
            check.same("Completed item identifies its source line: " + item,
                    List.of(new FeedbackLifecycle.Violation(3, "DOC-FEEDBACK-CLOSED")),
                    FeedbackLifecycle.inspect("# Backlog\n\n" + item));
        }
    }

    @Test void preservesOpenFailuresPartialProofAndPriorityNumbers(Checks check) {
        check.same("Passing components do not close a still-unmet acceptance", List.of(), FeedbackLifecycle.inspect("""
                **Status: Open.** Components PASS, but independent transfer remains unmeasured.
                | P1 | Hard | 1,000/1,000 authored mates pass | Require free defenses and paired Elo. |
                - [ ] Preserve the failure at the final reply.
                **Priority: 98/100.** More work is required.
                """));
    }

    @Test void literalExamplesRespectFenceTypeAndLength(Checks check) {
        check.same("Nested examples cannot become backlog statuses", List.of(), FeedbackLifecycle.inspect("""
                ````markdown
                ```
                Status: Resolved
                ```
                ````
                ~~~yaml
                status: VERIFIED
                ~~~
                Inline example: `Status: Resolved`.
                """));
        check.same("An item after the closing fence is inspected", List.of(new FeedbackLifecycle.Violation(4, "DOC-FEEDBACK-CLOSED")),
                FeedbackLifecycle.inspect("~~~text\nStatus: Resolved\n~~~\n- [x] Remove stale receipt"));
    }
}
