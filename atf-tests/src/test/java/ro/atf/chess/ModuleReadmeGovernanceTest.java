package ro.atf.chess;

import atf.governance.documentation.DocumentationGovernance;
import atf.governance.documentation.DocumentationProfile;
import atf.governance.markdown.MarkdownSource;
import atf.governance.sources.SourceInventory;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class ModuleReadmeGovernanceTest {
    private static final Set<String> GENERATED = Set.of(".git", ".gradle", "target", "build", "node_modules");
    private static final List<String> SOURCE_OWNERS = List.of("android", "chess-core", "web");
    private static final Pattern GRADLE_INCLUDE = Pattern.compile("(?m)^\\h*include\\b\\h*(?:\\(([^)]*)\\)|([^\\r\\n]*))");
    private static final String GRADLE_SEGMENT = "[A-Za-z0-9_][A-Za-z0-9_.-]*";
    private static final Pattern GRADLE_MODULE = Pattern.compile(
            "(['\"]):?(" + GRADLE_SEGMENT + "(?::" + GRADLE_SEGMENT + ")*)\\1");

    @TempDir Path fixture;

    @Test void maintainsLocalGuidesForEveryBuildModuleAndSharedSourceOwner(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        var owners = owners(root);
        String rootReadme = Files.readString(root.resolve("README.md"));
        boolean romanian = rootReadme.lines().anyMatch("## Jocul"::equals);
        check.evidence("Maintained build modules and source owners", owners.toString());
        check.same("Every maintained owner has a readable module README with valid links", List.of(),
                problems(root, owners, romanian));
        check.same("The root README links directly to the maintained owner guides", List.of(), owners.stream()
                .filter(owner -> !rootReadme.contains("](" + owner + "/README.md)")).toList());
    }

    @Test void discoversAddedNestedModulesAndIgnoresBuildOutput(Checks check) throws Exception {
        write("pom.xml", "<project><modules><module>engine-addon</module></modules></project>");
        write("engine-addon/pom.xml", "<project><modules><module>submodule</module></modules></project>");
        write("engine-addon/submodule/pom.xml", "<project/>");
        write("target/generated/pom.xml", "<project/>");
        write("android/settings.gradle", """
                include ':app' // ':commented'
                include(
                    ':test:probe'
                )
                // include ':unused'
                """);
        check.same("Nested reactor modules and literal Gradle includes get local guide paths",
                List.of("android", "android/app", "android/test/probe", "chess-core", "engine-addon",
                        "engine-addon/submodule", "web"), owners(fixture));
    }

    @Test void rejectsMissingWrongCaseEmptyAndPointerOnlyGuides(Checks check) throws IOException {
        write("wrong-case/readme.md", "# Owner\n\n## Overview\n\nThis module owns its fixture.\n");
        write("empty/README.md", "\n");
        write("pointer/README.md", "# Owner\n\n## Overview\n\n[Source](src)\n");
        Files.createDirectory(fixture.resolve("pointer/src"));
        write("code-only/README.md", "# Owner\n\n## Overview\n\n~~~text\nThis example does not document the owner.\n~~~\n");
        var failures = problems(fixture, List.of("missing", "wrong-case", "empty", "pointer", "code-only"), false);
        check.same("Missing and incorrectly cased README paths are reported individually", true,
                failures.contains("missing/README.md: missing") && failures.contains("wrong-case/README.md: missing"));
        check.same("Empty, link-only and code-only introductions require owner prose", true,
                failures.contains("empty/README.md: missing owner introduction")
                        && failures.contains("pointer/README.md: missing owner introduction")
                        && failures.contains("code-only/README.md: missing owner introduction"));
    }

    @Test void usesTheEditionHeadingAndChecksLinksLocally(Checks check) throws IOException {
        write("module/README.md", "# Modul\n\n## Pe scurt\n\nModulul deține regulile din acest exemplu. [Surse](src)\n");
        var selected = List.of("module");
        var failures = problems(fixture, selected, true);
        check.same("A broken source link remains a module-level violation", true,
                failures.stream().anyMatch(failure -> failure.startsWith("module/README.md: DOC-README-LINK")));
        Files.createDirectory(fixture.resolve("module/src"));
        check.same("The localized guide passes once its real source exists", List.of(), problems(fixture, selected, true));
        check.same("The other edition requires its own introduction", true,
                problems(fixture, selected, false).contains("module/README.md: missing owner introduction"));
    }

    private static List<String> owners(Path root) throws Exception {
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

    private static List<String> problems(Path root, List<String> owners, boolean romanian) throws IOException {
        String heading = romanian ? "Pe scurt" : "Overview";
        var profile = new DocumentationProfile(romanian ? "ro" : "en", List.of(heading), true, false);
        var failures = new ArrayList<String>();
        for (String owner : owners) {
            String label = owner.replace('\\', '/') + "/README.md";
            Path file = root.resolve(label);
            if (!hasLocalReadme(file)) {
                failures.add(label + ": missing");
                continue;
            }
            String text = Files.readString(file);
            var visible = MarkdownSource.parse(text).visibleLines();
            boolean introduction = visible.stream().map(String::strip)
                    .dropWhile(line -> !line.equals("## " + heading)).skip(1)
                    .takeWhile(line -> !line.startsWith("#"))
                    .anyMatch(line -> !line.isEmpty() && Character.isLetter(line.codePointAt(0)));
            if (!introduction) failures.add(label + ": missing owner introduction");
            DocumentationGovernance.validate(root, file, text.lines().toList(), profile,
                    DocumentationGovernance.Rule.STRUCTURE, DocumentationGovernance.Rule.LINKS)
                    .forEach(violation -> failures.add(label + ": " + violation.code() + " at "
                            + violation.line() + " — " + violation.finding()));
        }
        return List.copyOf(failures);
    }

    private static boolean hasLocalReadme(Path readme) throws IOException {
        if (!Files.isRegularFile(readme, LinkOption.NOFOLLOW_LINKS)) return false;
        try (var siblings = Files.list(readme.getParent())) {
            return siblings.anyMatch(path -> path.getFileName().toString().equals("README.md"));
        }
    }

    private void write(String path, String content) throws IOException {
        Path file = fixture.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
