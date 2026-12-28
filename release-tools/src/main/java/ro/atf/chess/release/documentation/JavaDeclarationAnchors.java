package ro.atf.chess.release.documentation;

import atf.governance.jvm.JavaSourceParser;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.util.TreePathScanner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Checks a Java line range and resolves any named methods against source declarations. */
public final class JavaDeclarationAnchors {
    private static final Pattern LINE_RANGE = Pattern.compile("L([1-9][0-9]*)(?:-L([1-9][0-9]*))?");

    private JavaDeclarationAnchors() { }

    /** Returns the anchor diagnostic, or null when the range and declarations agree. */
    public static String problem(Path target, String fragment, Collection<String> expected) throws IOException {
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
