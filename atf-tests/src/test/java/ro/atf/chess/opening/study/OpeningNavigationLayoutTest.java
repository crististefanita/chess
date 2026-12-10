package ro.atf.chess.opening.study;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class OpeningNavigationLayoutTest {
    @Test void longerStatusCannotMoveTheLessonBoard(Checks check) throws Exception {
        String css = Files.readString(ProjectRoot.locate().resolve("web/src/main/web/study-openings.css"));
        int start = css.indexOf(".opening-navigation > button:nth-child(2) {");
        String status = css.substring(start, css.indexOf("}", start));
        check.same("The lesson status reserves one fixed accessible navigation row", true,
                status.contains("block-size: 48px;") && status.contains("min-inline-size: 0;"));
        check.same("Longer localized instructions keep their text in the button without changing its height", true,
                status.contains("white-space: nowrap;") && status.contains("text-overflow: ellipsis;")
                        && status.contains("overflow: hidden;"));
    }
}
