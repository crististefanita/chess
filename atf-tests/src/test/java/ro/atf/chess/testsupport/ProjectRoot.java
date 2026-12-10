package ro.atf.chess.testsupport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class ProjectRoot {
    private ProjectRoot() { }

    public static Path locate() {
        for (Path folder = Path.of("").toAbsolutePath(); folder != null; folder = folder.getParent()) {
            if (Files.isRegularFile(folder.resolve("android/app/build.gradle"))
                    && Files.isRegularFile(folder.resolve("atf-tests/pom.xml"))) return folder;
        }
        throw new IllegalStateException("Run the tests from the J7 checkout or its test module");
    }

    public static Optional<String> jvmTestClass(Path root, String simpleName) throws IOException {
        Path sources = root.resolve("atf-tests/src/test/java");
        try (var files = Files.find(sources, Integer.MAX_VALUE, (file, facts) ->
                facts.isRegularFile() && file.getFileName().toString().equals(simpleName + ".java"))) {
            var matches = files.limit(2).toList();
            if (matches.size() > 1) throw new IOException("Ambiguous JVM test: " + simpleName);
            return matches.stream().findFirst().map(sources::relativize)
                    .map(path -> path.toString().replace('\\', '.').replace('/', '.'))
                    .map(path -> path.substring(0, path.length() - ".java".length()));
        }
    }
}
