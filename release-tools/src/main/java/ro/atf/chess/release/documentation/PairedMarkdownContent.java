package ro.atf.chess.release.documentation;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Verifies marked executable examples and prose without needing a Git fixture. */
final class PairedMarkdownContent {
    static final String SHARED = "<!-- chess-pair: example -->";
    static final String TRANSLATED = "<!-- chess-pair: translated -->";
    private static final Pattern CODE_SPAN = Pattern.compile("(`+).*?\\1");

    record Sample(String kind, int line, String content) { }

    private PairedMarkdownContent() { }

    static List<Sample> samples(String path, String source, List<MarkdownOutline.Block> blocks) throws IOException {
        var lines = source.lines().toList();
        var result = new ArrayList<Sample>();
        for (int index = 0; index < blocks.size(); index++) {
            var marker = blocks.get(index);
            if (marker.kind().equals(SHARED)) {
                if (index + 2 >= blocks.size()) throw invalid(path, marker);
                var fence = blocks.get(index + 1);
                var close = blocks.get(index + 2);
                if (!fence.kind().startsWith("fence ") || fence.kind().length() == "fence ".length()
                        || fence.line() != marker.line() + 1
                        || !close.kind().equals("end fence") || close.line() <= fence.line() + 1) {
                    throw invalid(path, marker);
                }
                String code = String.join("\n", lines.subList(fence.line(), close.line() - 1));
                if (code.isBlank()) throw invalid(path, marker);
                result.add(new Sample(SHARED, fence.line() + 1, code));
            } else if (marker.kind().equals(TRANSLATED)) {
                int start = marker.line();
                int end = start;
                int nextBlock = index + 1 < blocks.size() ? blocks.get(index + 1).line() - 1 : lines.size();
                while (end < nextBlock && !lines.get(end).isBlank()) end++;
                if (end == start || (end == nextBlock && nextBlock < lines.size())) throw invalid(path, marker);
                String normalized = prose(String.join(" ", lines.subList(start, end)));
                if (normalized.isEmpty()) throw invalid(path, marker);
                result.add(new Sample(TRANSLATED, start + 1, normalized));
            }
        }
        return List.copyOf(result);
    }

    static void verify(String path, List<Sample> en, List<Sample> ro) throws IOException {
        if (en.size() != ro.size()) throw new IOException("Paired Markdown markers differ in " + path);
        for (int index = 0; index < en.size(); index++) {
            var left = en.get(index);
            var right = ro.get(index);
            String location = path + " at EN:" + left.line() + " / RO:" + right.line();
            if (!left.kind().equals(right.kind())) throw new IOException("Paired Markdown markers differ in " + location);
            if (left.kind().equals(SHARED) && !left.content().equals(right.content())) {
                throw new IOException("Shared executable example differs in " + location);
            }
            if (left.kind().equals(TRANSLATED) && left.content().equals(right.content())) {
                throw new IOException("Translated paragraph repeats the same prose in " + location);
            }
        }
    }

    private static String prose(String source) {
        String text = CODE_SPAN.matcher(source).replaceAll(" ").replaceAll("\\]\\([^)]*\\)", " ");
        return Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{M}]+", " ").strip();
    }

    private static IOException invalid(String path, MarkdownOutline.Block marker) {
        return new IOException(path + ":" + marker.line() + " has an empty or misplaced " + marker.kind());
    }
}
