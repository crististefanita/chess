package ro.atf.chess.release.rag;

import ro.atf.chess.release.GitTestChanges;
import static ro.atf.chess.release.PromotionDocument.require;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Resolves the catalog's directly indexable checks against the reviewed Git tree. */
record RagPlanChecks(List<String> suites, List<String> separateChecks) {
    private static final String SOURCES = "atf-tests/src/test/java/";
    static final String JVM_CLASS = "ro\\.atf\\.chess(?:\\.[a-z][a-z0-9_]*)*\\.[A-Z][A-Za-z0-9_]*";

    RagPlanChecks {
        suites = List.copyOf(suites);
        separateChecks = List.copyOf(separateChecks);
    }

    static RagPlanChecks select(Path checkout, String commit, List<String> checks) throws IOException {
        var checksByOwner = resolve(checkout, commit, checks);
        require(!checksByOwner.suites().isEmpty(), "RAG diff has no directly indexable JVM checks; review path guidance");
        return checksByOwner;
    }

    static RagPlanChecks resolve(Path checkout, String commit, List<String> checks) throws IOException {
        var tracked = GitTestChanges.fields(GitTestChanges.command(checkout,
                "ls-tree", "-r", "--name-only", "-z", commit, "--", SOURCES));
        var suites = new ArrayList<String>();
        var separate = new ArrayList<String>();
        for (String check : checks) {
            if (!check.matches("[A-Z][A-Za-z0-9_]*Test") || check.endsWith("BenchmarkTest")) {
                separate.add(check);
                continue;
            }
            var matches = tracked.stream().filter(path -> path.endsWith("/" + check + ".java")).limit(2).toList();
            require(!matches.isEmpty(), "Missing JVM verification source: " + check);
            require(matches.size() == 1, "Ambiguous RAG verification source: " + check);
            String path = matches.getFirst();
            String suite = path.substring(SOURCES.length(), path.length() - ".java".length()).replace('/', '.');
            require(suite.matches(JVM_CLASS) && Files.isRegularFile(checkout.resolve(path), LinkOption.NOFOLLOW_LINKS),
                    "Invalid JVM verification source: " + path);
            suites.add(suite);
        }
        return new RagPlanChecks(suites, separate);
    }
}
