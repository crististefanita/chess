package ro.atf.chess.governance.documentation;

import ro.atf.chess.testsupport.ProjectRoot;
import atf.governance.markdown.MarkdownSource;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class DocumentationAutonomyTest {
    private static final Set<String> OWNERS = Set.of("chess", "atf_j0");
    private static final Pattern REPOSITORY_LINK = Pattern.compile(
            "(?i)(?:https?:)?//(?:(?:www\\.)?github\\.com/crististefanita/"
                    + "|raw\\.githubusercontent\\.com/crististefanita/"
                    + "|crististefanita\\.github\\.io/)([a-z0-9._-]+)");

    @Test void activeGuidesUseChessAndTheLibraryOwner(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        var violations = new ArrayList<String>();
        for (Path document : authoredGuides(root)) {
            for (String reference : unexpectedReferences(Files.readAllLines(document))) {
                violations.add(root.relativize(document) + ":" + reference);
            }
        }
        check.same("Active Chess guides have no references to other repositories in the ATF workspace",
                List.of(), violations);
    }

    @Test void acceptsLocalRoutesAndUpstreamOwners(Checks check) {
        check.same("Chess, the shared library owner and independent upstream documentation are allowed",
                List.of(), unexpectedReferences(List.of(
                        "[Local](testing/README.md)",
                        "[Chess](https://github.com/crististefanita/chess/blob/main/README.md)",
                        "[Libraries](https://github.com/crististefanita/atf_j0/blob/main/lib/README.md)",
                        "[Stockfish](https://github.com/official-stockfish/Stockfish)",
                        "https://crististefanita.github.io/chess/")));
    }

    @Test void rejectsPeerRepositoryLinksInMarkdownAndCommands(Checks check) {
        var references = unexpectedReferences(List.of(
                "[Peer](https://github.com/crististefanita/peer-project/blob/main/README.md)",
                "[guide]: https://raw.githubusercontent.com/crististefanita/another-project/main/README.md",
                "<https://crististefanita.github.io/external-project/>",
                "~~~sh",
                "curl https://github.com/crististefanita/unowned-tools/releases/latest",
                "~~~",
                "<!-- kept out of the published guide: https://github.com/crististefanita/peer-project -->"));
        check.same("Links, reference definitions and executable commands identify the offending repository and line",
                List.of("1 peer-project", "2 another-project", "3 external-project", "5 unowned-tools"),
                references);
    }

    private static List<Path> authoredGuides(Path root) throws IOException {
        try (var docs = Files.walk(root.resolve("docs"));
                var libraries = Files.list(root.resolve("lib"));
                var web = Files.list(root.resolve("web"));
                var modules = Files.list(root)) {
            var readmes = modules.filter(Files::isDirectory).map(module -> module.resolve("README.md"));
            var nestedReadmes = Stream.of("README.md", "android/app/README.md",
                    "android/app/src/main/assets/stockfish/README.md", "release-tools/.atf-signing/README.md",
                    "web/src/main/web/stockfish/README.md").map(root::resolve);
            return Stream.of(docs, libraries, web, readmes, nestedReadmes)
                    .flatMap(stream -> stream)
                    .filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().endsWith(".md"))
                    .distinct().sorted().toList();
        }
    }

    private static List<String> unexpectedReferences(List<String> lines) {
        var result = new ArrayList<String>();
        var reader = new MarkdownSource.Reader();
        for (int index = 0; index < lines.size(); index++) {
            var matcher = REPOSITORY_LINK.matcher(reader.visible(lines.get(index)));
            while (matcher.find()) {
                String repository = matcher.group(1).toLowerCase(Locale.ROOT).replaceFirst("\\.git$", "");
                if (!OWNERS.contains(repository)) result.add((index + 1) + " " + repository);
            }
        }
        return result;
    }
}
