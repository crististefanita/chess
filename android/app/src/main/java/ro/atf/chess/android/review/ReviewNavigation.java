package ro.atf.chess.android.review;

import android.content.Context;
import android.view.ViewGroup;
import ro.atf.chess.review.layout.ReviewControlsLayout;

/** Native measurement adapter for the portable review navigation policy. */
final class ReviewNavigation extends ViewGroup {
    private ReviewControlsLayout placement;
    ReviewNavigation(Context context) { super(context); }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int target = Math.round(48 * getResources().getDisplayMetrics().density);
        placement = ReviewControlsLayout.fit(width, target, getChildCount());
        for (int i = 0; i < getChildCount(); i++) getChildAt(i).measure(
                MeasureSpec.makeMeasureSpec(placement.cellWidth(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(target, MeasureSpec.EXACTLY));
        setMeasuredDimension(width, placement.height());
    }
    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        for (int i = 0; i < getChildCount(); i++) {
            int x = placement.left(i), y = placement.top(i);
            getChildAt(i).layout(x, y, x + placement.cellWidth(), y + placement.target());
        }
    }
}
