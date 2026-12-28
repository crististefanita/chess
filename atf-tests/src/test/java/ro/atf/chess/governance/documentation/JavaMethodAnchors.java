package ro.atf.chess.governance.documentation;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.regex.Pattern;
import ro.atf.chess.release.documentation.JavaDeclarationAnchors;

/** Resolves named Markdown links before checking their Java source declaration. */
final class JavaMethodAnchors {
    private static final String IDENTIFIER = "\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*";
    private static final Pattern NAMED_LINK = Pattern.compile("\\[\\h*(`?)(" + IDENTIFIER + "#" + IDENTIFIER
            + ")\\1\\h*\\]\\(\\h*(?:<([^>]+)>|([^\\s)]+))");

    private JavaMethodAnchors() { }

    static String problem(Path target, String fragment, String destination, String markdownLine) throws IOException {
        if (!target.toString().endsWith(".java") || !fragment.startsWith("L")) return null;
        var namedLinks = NAMED_LINK.matcher(markdownLine);
        var expected = new LinkedHashSet<String>();
        while (namedLinks.find()) {
            String href = namedLinks.group(3) == null ? namedLinks.group(4) : namedLinks.group(3);
            if (destination.equals(href)) expected.add(namedLinks.group(2));
        }
        return JavaDeclarationAnchors.problem(target, fragment, expected);
    }
}
