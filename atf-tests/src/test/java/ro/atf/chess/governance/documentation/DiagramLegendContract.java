package ro.atf.chess.governance.documentation;

import java.util.List;
import java.util.regex.Pattern;

/** Structure only: the author still reviews whether each bullet explains its actual diagram. */
final class DiagramLegendContract {
    private static final Pattern SUMMARY = Pattern.compile("<summary>(?:Legendă|Legend)(?=[\\s·—:<])[^<]*</summary>");
    private static final Pattern BULLET = Pattern.compile("^-\\s+\\S.*");

    private DiagramLegendContract() { }

    static void inspect(List<String> lines, int diagramEnd, List<String> failures) {
        int opening = nextContent(lines, diagramEnd + 1);
        int summary = nextContent(lines, opening + 1);
        if (opening >= lines.size() || !lines.get(opening).strip().equals("<details>")
                || summary >= lines.size() || !SUMMARY.matcher(lines.get(summary).strip()).matches()) {
            failures.add((diagramEnd + 1) + " diagram needs an adjacent collapsed legend");
            return;
        }
        boolean hasBullet = false;
        boolean continuation = false;
        for (int index = summary + 1; index < lines.size(); index++) {
            String line = lines.get(index);
            String content = line.strip();
            if (content.equals("</details>")) {
                if (!hasBullet) failures.add((summary + 1) + " legend needs explanatory bullets");
                return;
            }
            if (content.startsWith("<details") || content.startsWith("<summary") || content.startsWith("#")) {
                failures.add((index + 1) + " legend must close without nested sections");
                return;
            }
            if (content.isEmpty()) {
                continuation = false;
            } else if (BULLET.matcher(line).matches()) {
                hasBullet = true;
                continuation = true;
            } else if (!(continuation && line.startsWith("  ") && !content.startsWith("<")
                    && !content.startsWith("|") && !content.startsWith("```") && !content.startsWith("~~~"))) {
                failures.add((index + 1) + " legend explanation needs '- ' bullets");
                continuation = false;
            }
        }
        failures.add((opening + 1) + " legend must close without nested sections");
    }

    private static int nextContent(List<String> lines, int start) {
        while (start < lines.size() && lines.get(start).isBlank()) start++;
        return start;
    }
}
