package ro.atf.chess.review.layout;

/** Fixed touch targets, centered rows and stable slots even when an action is unavailable. */
public record ReviewControlsLayout(int width, int target, int count, int columns) {
    public static ReviewControlsLayout fit(int width, int target, int count) {
        if (width < 0 || target < 1 || count < 1) throw new IllegalArgumentException("Invalid review controls bounds");
        return new ReviewControlsLayout(width, target, count, Math.min(count, Math.max(1, width / target)));
    }
    public int height() { return ((count + columns - 1) / columns) * target; }
    public int cellWidth() { return Math.min(width, target); }
    public int left(int index) {
        int row = index / columns;
        int size = Math.min(columns, count - row * columns);
        return (width - size * cellWidth()) / 2 + index % columns * cellWidth();
    }
    public int top(int index) { return index / columns * target; }
}
