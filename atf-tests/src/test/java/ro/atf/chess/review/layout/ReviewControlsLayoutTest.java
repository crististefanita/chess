package ro.atf.chess.review.layout;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import atf.testkit.AtfComponentTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class ReviewControlsLayoutTest {
    @Test void everyControlFitsWithoutHorizontalScrollAndKeepsItsTouchTarget(Checks c) {
        for (int width : List.of(224, 270, 288, 320, 360, 480, 720)) {
            var layout = ReviewControlsLayout.fit(width, 48, 6);
            for (int index = 0; index < 6; index++) {
                c.same(width + " control " + index + " remains fully visible", true,
                        layout.left(index) >= 0 && layout.left(index) + layout.cellWidth() <= width
                                && layout.top(index) + 48 <= layout.height());
                c.same(width + " control " + index + " keeps its touch width", 48, layout.cellWidth());
                for (int other = 0; other < index; other++) c.same(width + " controls do not overlap", false,
                        Math.abs(layout.left(index) - layout.left(other)) < 48 && Math.abs(layout.top(index) - layout.top(other)) < 48);
            }
            c.same(width + " uses one row when all six controls fit", width >= 288, layout.height() == 48);
        }
    }

    @Test void measuredLargeTextAndNarrowNavigationLeaveTheBoardSquareAndTheReportReachable(Checks c) {
        for (int width : List.of(270, 320, 360, 480, 728)) for (int height : List.of(340, 460, 688)) {
            var navigation = ReviewControlsLayout.fit(width, 48, 6);
            // The adapter supplies measured caption height; icons do not scale with text.
            for (int caption : List.of(24, 32)) {
                int controls = navigation.height() + caption;
                var fitted = GameReviewLayout.fit(width, height, controls, 288, 132, 248, 8);
                c.same(width + "x" + height + " measured text " + caption + " retains board and report", true,
                        fitted.boardSide() >= 0 && fitted.boardSide() <= width && fitted.boardSide() + controls <= height);
                c.same("A split panel can contain all six targets", true, !fitted.sideBySide() || fitted.panelWidth() >= 288);
            }
        }
    }

    @Test void unavailableExplanationRetainsItsSlotInsteadOfMovingTheOtherActions(Checks c) {
        var layout = ReviewControlsLayout.fit(320, 48, 6);
        c.same("Six stable action slots remain centered", List.of(16, 64, 112, 160, 208, 256),
                java.util.stream.IntStream.range(0, 6).map(layout::left).boxed().toList());
        c.rejects("Invalid geometry is rejected", IllegalArgumentException.class, () -> ReviewControlsLayout.fit(-1, 48, 6));
    }
}
