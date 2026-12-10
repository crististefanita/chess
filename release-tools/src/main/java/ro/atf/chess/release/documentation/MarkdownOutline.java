package ro.atf.chess.release.documentation;

import atf.governance.markdown.MarkdownSource;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.documentation.links.MarkdownAnchorIndex;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Language-independent outline of the Markdown features used by the tracked guides. */
public record MarkdownOutline(List<Block> blocks, List<String> headings, Map<String, Integer> anchors, List<Link> links,
                       List<PairedMarkdownContent.Sample> samples) {
    private static final Pattern HEADING = Pattern.compile("^ {0,3}(#{1,6})\\h+(.+)$");
    private static final Pattern LIST = Pattern.compile("^(\\h*)([-+*]|[0-9]{1,9}[.)])\\h+.*$");
    private static final Pattern TABLE_DIVIDER = Pattern.compile("\\|(?:\\h*:?-{3,}:?\\h*\\|)+");
    private static final Pattern OTHER_BLOCK = Pattern.compile("^<(?:/?details|/?summary)(?:\\h|>)");

    record Block(String kind, int line) { }
    public record Link(String href, int line) { }

    public static MarkdownOutline read(String path, String source) throws IOException {
        var scanner = new Scanner();
        var parsed = MarkdownSource.parse(source);
        for (var block : parsed.blocks()) {
            if (!block.closed()) throw new IOException(path + ":" + block.start() + " has an unclosed Markdown fence");
            scanner.blocks.add(new Block("fence " + block.language(), block.start()));
            scanner.blocks.add(new Block("end fence", block.end()));
        }
        String[] physical = source.replace("\r\n", "\n").split("\n", -1);
        for (var line : parsed.lines()) {
            String raw = physical[line.number() - 1].strip();
            boolean localMarker = (raw.equals(PairedMarkdownContent.SHARED) || raw.equals(PairedMarkdownContent.TRANSLATED))
                    && parsed.blocks().stream().noneMatch(block -> block.start() <= line.number() && line.number() <= block.end());
            scanner.block(localMarker ? raw : line.text(), line.number());
        }
        scanner.blocks.sort(java.util.Comparator.comparingInt(Block::line));
        for (var target : MarkdownLinkSyntax.extract(parsed.visibleLines(), MarkdownLinkSyntax.Mode.REFERENCES, true, false).targets()) {
            scanner.links.add(new Link(target.destination(), target.line()));
        }
        scanner.links.sort(java.util.Comparator.comparingInt(Link::line));
        return new MarkdownOutline(List.copyOf(scanner.blocks), List.copyOf(scanner.headings),
                Map.copyOf(scanner.anchors), List.copyOf(scanner.links), PairedMarkdownContent.samples(path, source, scanner.blocks));
    }

    private static final class Scanner {
        private final List<Block> blocks = new ArrayList<>();
        private final List<String> headings = new ArrayList<>();
        private final Map<String, Integer> anchors = new LinkedHashMap<>();
        private final List<Link> links = new ArrayList<>();

        private void block(String line, int number) {
            var heading = HEADING.matcher(line);
            if (heading.matches()) {
                var marker = heading.group(1);
                var title = heading.group(2).strip().replaceFirst("\\h+#+$", "");
                blocks.add(new Block("heading " + marker, number));
                headings.add(marker + " " + title);
                var stems = MarkdownAnchorIndex.anchors(List.of(marker + " " + title));
                if (stems.size() != 1) throw new IllegalArgumentException("Expected one canonical heading anchor");
                var stem = stems.iterator().next();
                var anchor = stem;
                for (int occurrence = 1; anchors.containsKey(anchor); occurrence++) anchor = stem + "-" + occurrence;
                anchors.put(anchor, headings.size());
                return;
            }
            var list = LIST.matcher(line);
            if (list.matches()) {
                String marker = list.group(2);
                blocks.add(new Block("list " + list.group(1).length() + " " + (marker.length() == 1 ? "bullet" : marker), number));
                return;
            }
            var content = line.strip();
            if (content.equals(PairedMarkdownContent.SHARED) || content.equals(PairedMarkdownContent.TRANSLATED)) {
                blocks.add(new Block(content, number));
                return;
            }
            if (content.startsWith("|") && content.endsWith("|")) {
                var separator = TABLE_DIVIDER.matcher(content).matches();
                var columns = MarkdownSource.tableCells(content).size();
                blocks.add(new Block((separator ? "table separator " : "table row ") + columns, number));
                return;
            }
            var html = OTHER_BLOCK.matcher(content);
            if (html.find()) blocks.add(new Block(html.group().substring(1).replace(">", "").strip(), number));
            else if (content.equals("---")) blocks.add(new Block("thematic break", number));
        }

    }
}
