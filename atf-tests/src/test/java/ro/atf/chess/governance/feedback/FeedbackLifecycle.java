package ro.atf.chess.governance.feedback;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Consumer-local backlog hygiene; it cannot decide whether a chess defect is actually fixed. */
final class FeedbackLifecycle {
    record Violation(int line, String rule) { }
    private static final Pattern FENCE = Pattern.compile("^\\s*(`{3,}|~{3,})(.*)$");
    private static final Pattern COMPLETED = Pattern.compile("^\\s*[-+*]\\s+\\[[xX]].*");
    private static final Pattern CLOSED = Pattern.compile(
            "(?iu)\\b(?:status|stare)\\s*:\\s*(?:done|closed|resolved|completed|verified|rezolvat[ăe]?|închis[ăe]?|încheiat[ăe]?|verificat[ăe]?)\\b");
    private static final Pattern ISSUE = Pattern.compile(
            "(?iu)\\b(?:HARD|WEB|REL|DOC)-\\d+\\s+(?:(?:is|este)\\s+)?(?:closed|resolved|închis|rezolvat)\\b");

    private FeedbackLifecycle() { }

    static List<Violation> inspect(String source) {
        var result = new ArrayList<Violation>();
        String marker = null;
        var lines = source.lines().toList();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            var fence = FENCE.matcher(line);
            if (marker != null) {
                if (fence.matches() && fence.group(1).charAt(0) == marker.charAt(0)
                        && fence.group(1).length() >= marker.length() && fence.group(2).isBlank()) marker = null;
                continue;
            }
            if (fence.matches()) { marker = fence.group(1); continue; }
            String prose = line.replace("**", "").replace("__", "").replaceAll("`[^`]*`", "");
            if (COMPLETED.matcher(prose).matches() || CLOSED.matcher(prose).find() || ISSUE.matcher(prose).find()) {
                result.add(new Violation(index + 1, "DOC-FEEDBACK-CLOSED"));
            }
        }
        return List.copyOf(result);
    }
}
