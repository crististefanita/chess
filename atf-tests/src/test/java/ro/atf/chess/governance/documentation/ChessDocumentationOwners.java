package ro.atf.chess.governance.documentation;

import atf.governance.sources.SourceInventory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** The maintained build modules and source areas that own local Chess documentation. */
public final class ChessDocumentationOwners {
    private static final Set<String> GENERATED = Set.of(".git", ".gradle", "target", "build", "node_modules");
    private static final List<String> SOURCE_OWNERS = List.of("android", "chess-core", "web");
    private static final Pattern GRADLE_INCLUDE = Pattern.compile("(?m)^\\h*include\\b\\h*(?:\\(([^)]*)\\)|([^\\r\\n]*))");
    private static final String GRADLE_SEGMENT = "[A-Za-z0-9_][A-Za-z0-9_.-]*";
    private static final Pattern GRADLE_MODULE = Pattern.compile(
            "(['\"]):?(" + GRADLE_SEGMENT + "(?::" + GRADLE_SEGMENT + ")*)\\1");

    private ChessDocumentationOwners() { }

    public static List<String> list(Path root) throws Exception {
        var owners = new TreeSet<>(SOURCE_OWNERS);
        owners.addAll(SourceInventory.reactorModules(root, SourceInventory.poms(root, GENERATED)));
        String settings = Files.readString(root.resolve("android/settings.gradle"))
                .replaceAll("(?s)/\\*.*?\\*/|//[^\\r\\n]*", "");
        GRADLE_INCLUDE.matcher(settings).results()
                .flatMap(row -> GRADLE_MODULE.matcher(row.group(1) == null ? row.group(2) : row.group(1)).results())
                .map(module -> "android/" + module.group(2).replace(':', '/'))
                .forEach(owners::add);
        return List.copyOf(owners);
    }
}
