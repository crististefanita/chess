package ro.atf.chess.governance.documentation;

import atf.governance.jvm.JavaSourceParser;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.util.TreePathScanner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Checks Java line anchors and resolves an explicit Class#method label to its declaration. */
final class JavaMethodAnchors {
    private static final String IDENTIFIER = "\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*";
    private static final Pattern NAMED_LINK = Pattern.compile("\\[\\h*(`?)(" + IDENTIFIER + "#" + IDENTIFIER
            + ")\\1\\h*\\]\\(\\h*(?:<([^>]+)>|([^\\s)]+))");
    private static final Pattern LINE_RANGE = Pattern.compile("L([1-9][0-9]*)(?:-L([1-9][0-9]*))?");

    private JavaMethodAnchors() { }

    static String problem(Path target, String fragment, String destination, String markdownLine) throws IOException {
        if (!target.toString().endsWith(".java") || !fragment.startsWith("L")) return null;
        var range = LINE_RANGE.matcher(fragment);
        if (!range.matches()) return "invalid Java line range in";
        String source = Files.readString(target);
        long lines = source.lines().count();
        int first;
        int last;
        try {
            first = Integer.parseInt(range.group(1));
            last = range.group(2) == null ? first : Integer.parseInt(range.group(2));
        } catch (NumberFormatException invalid) {
            return "Java line range outside source in";
        }
        if (last < first) return "invalid Java line range in";
        if (last > lines) return "Java line range outside source in";

        var namedLinks = NAMED_LINK.matcher(markdownLine);
        var expected = new LinkedHashSet<String>();
        while (namedLinks.find()) {
            String href = namedLinks.group(3) == null ? namedLinks.group(4) : namedLinks.group(3);
            if (destination.equals(href)) expected.add(namedLinks.group(2));
        }
        if (expected.isEmpty()) return null;
        Set<String> declarations = declarationsAt(source, first);
        for (String method : expected) {
            if (!declarations.contains(method)) {
                String found = declarations.isEmpty() ? "no method declaration" : String.join(", ", declarations);
                return "expected Java declaration " + method + " at L" + first + ", found " + found + " in";
            }
        }
        return null;
    }

    private static Set<String> declarationsAt(String source, int line) throws IOException {
        try (var parser = new JavaSourceParser()) {
            var unit = parser.parse(source);
            var positions = parser.positions();
            var declarations = new LinkedHashSet<String>();
            new TreePathScanner<Void, Void>() {
                @Override public Void visitMethod(MethodTree method, Void unused) {
                    long start = positions.getStartPosition(unit, method);
                    long end = method.getBody() == null ? positions.getEndPosition(unit, method) - 1
                            : positions.getStartPosition(unit, method.getBody());
                    if (method.getReturnType() != null && start >= 0 && end >= start
                            && unit.getLineMap().getLineNumber(start) <= line && line <= unit.getLineMap().getLineNumber(end)
                            && getCurrentPath().getParentPath().getLeaf() instanceof ClassTree owner) {
                        declarations.add(owner.getSimpleName() + "#" + method.getName());
                    }
                    return super.visitMethod(method, unused);
                }
            }.scan(unit, null);
            return declarations;
        } catch (JavaSourceParser.SyntaxException invalid) {
            return Set.of();
        }
    }
}
