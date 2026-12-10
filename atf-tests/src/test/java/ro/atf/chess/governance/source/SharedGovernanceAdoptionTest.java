package ro.atf.chess.governance.source;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.ownership.LegacyImplementationRules;
import atf.governance.ownership.LegacyImplementationRules.Facade;
import atf.governance.ownership.LegacyImplementationRules.Profile;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class SharedGovernanceAdoptionTest {
    private static final String TESTS = "atf-tests/src/test/java";
    private static final String TOOLS = "release-tools/src/main/java";

    @Test void admittedSourcesKeepSharedImplementationOwnership(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        var roots = List.of(
                SourceRoot.admit(root, root.resolve("atf-tests"), "src/test/java", true),
                SourceRoot.admit(root, root.resolve("release-tools"), "src/main/java", false));
        var files = SourceInventory.requireFiles(root, roots);
        check.same("The common ownership gate admits a nonempty source inventory", true, !files.isEmpty());
        for (Facade facade : profile().facades()) {
            check.same("Restore the required adapter source: " + facade.file(), true, files.contains(root.resolve(facade.file())));
        }
        try (var context = JavaSourceContext.analyze(root, files)) {
            check.same("All admitted files use one compiler task", 1, context.taskCount());
            check.same("Restore shared calls instead of a copied parser; findings include the repair hint",
                    List.of(), LegacyImplementationRules.inspect(context, profile()));
        }
    }

    @Test void declaredFacadeMustExecuteItsRealSharedDelegate(Checks check) throws Exception {
        Path path = Path.of(TESTS, "ro/atf/chess/governance/xml/ChessXmlDocuments.java");
        String current = Files.readString(ProjectRoot.locate().resolve(path));
        var good = JavaSourceFacts.parse(current);
        check.same("The actual XML adapter executes the common parser", List.of(),
                LegacyImplementationRules.inspect(path, current, good, profile()));
        String changed = current.replace("XmlDocuments.parse(file, XmlDocuments.DtdPolicy.REJECT)", "null")
                .replace("XmlDocuments.parse(text, XmlDocuments.DtdPolicy.REJECT)", "null");
        check.same("A declared facade without its required call cannot pass by path or import", true,
                LegacyImplementationRules.inspect(path, changed, JavaSourceFacts.parse(changed), profile()).stream()
                        .anyMatch(finding -> finding.code().equals("GOV-LEGACY-FACADE")));
        check.same("Restoring the actual delegate repairs the same facade", List.of(),
                LegacyImplementationRules.inspect(path, current, JavaSourceFacts.parse(current), profile()));
    }

    @Test void relocatedSharedNamespaceCannotBecomeLocalPolicy(Checks check) throws Exception {
        Path path = Path.of(TESTS, "ro/atf/chess/PolicyProbe.java");
        String shadow = "package atf.governance.shadow; class PolicyProbe {}";
        check.same("Changing the package cannot grant consumer ownership of the common implementation", true,
                LegacyImplementationRules.inspect(path, shadow, JavaSourceFacts.parse(shadow), profile()).stream()
                        .anyMatch(finding -> finding.code().equals("GOV-SHADOW")));
        String repaired = "package ro.atf.chess; class PolicyProbe {}";
        check.same("A targeted local policy has its own identity and no copied engine", List.of(),
                LegacyImplementationRules.inspect(path, repaired, JavaSourceFacts.parse(repaired), profile()));
    }

    private static Profile profile() {
        var facades = new ArrayList<Facade>();
        facades.add(facade(TESTS, "ro.atf.chess.governance.xml.ChessXmlDocuments", "atf.governance.xml.XmlDocuments"));
        facades.add(facade(TESTS, "ro.atf.chess.governance.documentation.diagram.MarkdownVisualContract",
                "atf.governance.markdown.MarkdownSource", "atf.governance.markdown.MermaidGraph",
                "atf.governance.markdown.MarkdownChecks", "atf.governance.documentation.profiled.DiagramSupportRules"));
        facades.add(facade(TESTS, "ro.atf.chess.governance.documentation.diagram.DiagramLegendContract",
                "atf.governance.documentation.diagram.LegendBodyRules"));
        facades.add(facade(TOOLS, "ro.atf.chess.release.documentation.MarkdownOutline",
                "atf.governance.markdown.MarkdownSource", "atf.governance.documentation.links.MarkdownLinkSyntax",
                "atf.governance.documentation.links.MarkdownAnchorIndex"));
        for (String name : List.of("GovernancePreflight", "ComponentQualification")) {
            facades.add(facade(TOOLS, "ro.atf.chess.release.qualification." + name,
                    "atf.governance.reports.NativeXmlReports"));
        }
        facades.add(facade(TOOLS, "ro.atf.chess.release.TestChangeReceipt",
                "atf.governance.reports.NativeXmlReports"));
        facades.add(facade(TESTS, "ro.atf.chess.governance.structure.PackageCohesionGovernanceTest",
                "atf.governance.packages.PackageCohesionRules"));
        return Profile.consumer(facades);
    }

    private static Facade facade(String sourceRoot, String owner, String... targets) {
        return new Facade(Path.of(sourceRoot, owner.replace('.', '/') + ".java"), owner, Set.of(targets));
    }
}

