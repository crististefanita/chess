package ro.atf.chess.governance.structure;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.packages.PackageCohesionRules;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

/** Applies the shared J0 package policy to each Chess Java source set. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class PackageCohesionGovernanceTest {
    private static final int LIMIT = 8;
    private static final List<Owner> OWNERS = List.of(
            new Owner("chess-core", "src/main/java", false),
            new Owner("web", "src/main/java", false),
            new Owner("web", "tools", false),
            new Owner("android/app", "src/main/java", false),
            new Owner("android/app", "src/androidTest/java", true),
            new Owner("release-tools", "src/main/java", false),
            new Owner("atf-tests", "src/test/java", true));

    @TempDir Path fixture;

    @Test void declaredPackagesAndSourceDirectoriesStayCohesive(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        var result = inspect(root, OWNERS);
        check.evidence("Java files per module, source set and package", result.inventory().entrySet().stream()
                .map(entry -> entry.getKey() + " = " + entry.getValue().size())
                .collect(java.util.stream.Collectors.joining("\n")));
        check.evidence("J0 package violations", String.join("\n", result.findings()));
        check.same("Every Java declaration is in its package directory", List.of(), result.misplaced());
        check.same("Each package has up to eight Java files", List.of(), result.findings());
    }

    @Test void ninthFileFailsAndADeclarationCannotHideInAnotherFolder(Checks check) throws IOException {
        var owner = new Owner("module", "src/test/java", true);
        Path scope = fixture.resolve("module/src/test/java/example/study");
        Files.createDirectories(scope);
        for (int index = 0; index < LIMIT; index++) {
            Files.writeString(scope.resolve("Fixture" + index + ".java"),
                    "package example.study; final class Fixture" + index + " {}");
        }
        check.same("Eight files fit the shared budget", List.of(), inspect(fixture, List.of(owner)).findings());
        Path ninth = scope.resolve("StudyApproval.java");
        Files.writeString(ninth, "/* comment */ package example.study; final class StudyApproval {}");
        var over = inspect(fixture, List.of(owner)).findings();
        check.same("J0 reports the overflowing package and names the new file", true,
                over.size() == 1 && over.getFirst().contains("example.study = 9") && over.getFirst().contains("StudyApproval.java"));

        Path target = scope.resolve("approval/StudyApproval.java");
        Files.createDirectories(target.getParent());
        Files.move(ninth, target);
        var moved = inspect(fixture, List.of(owner));
        check.same("Moving a file leaves its declared package over budget", over, moved.findings());
        check.same("The moved file also reports the declaration mismatch", 1, moved.misplaced().size());

        Files.writeString(target, "package example.study.approval; final class StudyApproval {}");
        var repaired = inspect(fixture, List.of(owner));
        check.same("A matching package and directory resolves the structural violation", List.of(), repaired.misplaced());
        check.same("J0 accepts the new semantic scope", List.of(), repaired.findings());
    }

    @Test void aSharedPackageNameHasAnIndependentBudgetInEachSourceSet(Checks check) throws IOException {
        var owners = List.of(new Owner("module", "src/main/java", false), new Owner("module", "src/test/java", true));
        for (Owner owner : owners) {
            Path folder = fixture.resolve(owner.module()).resolve(owner.sources()).resolve("example/study");
            Files.createDirectories(folder);
            for (int index = 0; index < LIMIT; index++) {
                Files.writeString(folder.resolve("Fixture" + index + ".java"),
                        "package example.study; final class Fixture" + index + " {}");
            }
        }
        var result = inspect(fixture, owners);
        check.same("Each declared package has a separate source set inventory", 2, result.inventory().size());
        check.same("Eight production files and eight test files fit their own budgets", List.of(), result.findings());
    }

    private static Audit inspect(Path root, List<Owner> owners) throws IOException {
        var roots = new ArrayList<SourceRoot>();
        for (Owner owner : owners) {
            roots.add(SourceRoot.admit(root, root.resolve(owner.module()), owner.sources(), owner.test()));
        }
        var files = new ArrayList<Path>();
        for (SourceRoot source : roots) files.addAll(SourceInventory.requireFiles(root, List.of(source)));

        var inventory = new TreeMap<String, List<String>>();
        var misplaced = new ArrayList<String>();
        try (var context = JavaSourceContext.analyze(root, files)) {
            for (var unit : context.sources()) {
                Path absolute = root.resolve(unit.relativePath());
                var source = roots.stream().filter(candidate -> absolute.startsWith(candidate.directory())).findFirst().orElseThrow();
                String folder = source.directory().relativize(absolute.getParent()).toString().replace('\\', '.').replace('/', '.');
                String declared = unit.facts().packageName();
                if (!folder.equals(declared)) misplaced.add(unit.relativePath() + ": declared " + declared + ", expected " + folder);
                String scope = root.relativize(source.directory()).toString().replace('\\', '/') + ":" + declared;
                inventory.computeIfAbsent(scope, unused -> new ArrayList<>()).add(absolute.getFileName().toString());
            }
        }
        inventory.values().forEach(names -> names.sort(String::compareTo));
        return new Audit(inventory, List.copyOf(misplaced), findings(inventory));
    }

    private static List<String> findings(Map<String, List<String>> inventory) {
        return PackageCohesionRules.check(inventory, LIMIT, Map.of()).stream()
                .map(finding -> finding.kind() + " " + finding.scope() + " = " + finding.files().size()
                        + " [" + String.join(", ", finding.files()) + "]")
                .toList();
    }

    private record Owner(String module, String sources, boolean test) { }

    private record Audit(Map<String, List<String>> inventory, List<String> misplaced, List<String> findings) { }
}
