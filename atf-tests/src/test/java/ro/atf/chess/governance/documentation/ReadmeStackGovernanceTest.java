package ro.atf.chess.governance.documentation;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Consumer facts, not a copy of J0's generic documentation scanner. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class ReadmeStackGovernanceTest {
    private static final Map<String, List<String>> AUTOMATION_DECLARATIONS = Map.of(
            "GitHub Actions / GitHub Pages", List.of(".github/workflows/chess-pages.yml", "web/publication.request"),
            "PowerShell", List.of("web/tools/Build-ChessWeb.ps1", "release-tools/scripts/ReleaseWorkspace.ps1"),
            "Git / GitHub Releases", List.of("docs/release/README.md", "release-tools/scripts/verify-authenticated-download.ps1"));

    @Test void rootStackAndOwnerMapAgreeWithTheActualBuildDeclarations(Checks c) throws IOException {
        var root = ProjectRoot.locate();
        c.same("Collapsed technology and ownership claims match their live declarations", List.of(),
                drift(Files.readString(root.resolve("README.md")), facts(root)));
    }

    @Test void guardRejectsStaleJavaSdkScopesAndReactorSize(Checks c) throws IOException {
        var root = ProjectRoot.locate();
        var facts = facts(root);
        String readme = Files.readString(root.resolve("README.md"));
        for (var example : Map.of(
                "Java target", readme.replace("Java " + facts.jvm(), "Java 11"),
                "Android API", readme.replace("API " + facts.minimum(), "API 99"),
                "Reactor size", readme.replace("**" + facts.modules().size() + "**", "**99**"),
                "Test dependency scope", readme.replace("`test`", "`compile`")).entrySet()) {
            c.same(example.getKey() + " cannot become an unsupported README claim", true, !drift(example.getValue(), facts).isEmpty());
        }
        String core = readme.lines().filter(line -> line.startsWith("| [chess-core](")).findFirst().orElseThrow();
        String[] columns = core.split("\\|", -1);
        columns[3] = " `Maven` " + columns[3];
        c.same("The shared source tree cannot masquerade as an additional Maven module", true,
                drift(readme.replace(core, String.join("|", columns)), facts).contains("reactor owner rows"));
    }

    @Test void guardRejectsMissingDisclosuresAndSubstitutedDeclarationLinks(Checks c) throws IOException {
        var root = ProjectRoot.locate();
        var facts = facts(root);
        String readme = Files.readString(root.resolve("README.md"));
        c.same("Technology detail requires its own named collapsed boundary", true,
                !drift(readme.replace("id=\"technology-stack\"", "id=\"missing-stack\""), facts).isEmpty());
        c.same("Owner detail requires its own named collapsed boundary", true,
                !drift(readme.replace("id=\"module-map\"", "id=\"missing-map\""), facts).isEmpty());
        c.same("TeaVM cannot cite an unrelated POM as its declaration", true,
                drift(readme.replace("(web/tools/teavm-dependencies.xml)", "(pom.xml)"), facts).contains("TeaVM declaration"));
        c.same("The renderer must cite the Reporting POM selected by this consumer", true,
                drift(readme.replace("(lib/atf-reporting-" + facts.reportingVersion() + ".pom)", "(pom.xml)"), facts)
                        .contains("Reporting renderer declaration"));
    }

    @Test void guardRejectsMissingAutomationAndSubstitutedPublicationOwners(Checks c) throws IOException {
        var root = ProjectRoot.locate();
        var facts = facts(root);
        String readme = Files.readString(root.resolve("README.md"));
        for (var technology : AUTOMATION_DECLARATIONS.entrySet()) {
            String omitted = readme.lines().filter(line -> !line.startsWith("| " + technology.getKey() + " |")).collect(java.util.stream.Collectors.joining("\n"));
            c.same(technology.getKey() + " remains in the technology inventory", true,
                    drift(omitted, facts).contains("technology inventory and Java targets"));
            for (String owner : technology.getValue()) {
                c.same(technology.getKey() + " cannot substitute its declaration " + owner, true,
                        drift(readme.replace("(" + owner + ")", "(pom.xml)"), facts)
                                .contains(technology.getKey() + " declaration " + owner));
            }
        }
    }

    private record Facts(String jvm, String portable, String webTarget, String minimum, String target,
                         Set<String> modules, String tests, String reportingVersion, String reporting,
                         Set<String> automationFiles) { }

    private static Facts facts(Path root) throws IOException {
        String pom = Files.readString(root.resolve("pom.xml"));
        String android = Files.readString(root.resolve("android/app/build.gradle"));
        String tests = Files.readString(root.resolve("atf-tests/pom.xml"));
        String reportingVersion = dependencyValue(tests, "atf-reporting", "version");
        var modules = new LinkedHashSet<String>();
        var matcher = Pattern.compile("<module>\\s*([^<]+?)\\s*</module>").matcher(pom);
        while (matcher.find()) modules.add(matcher.group(1));
        var automationFiles = new LinkedHashSet<String>();
        for (var paths : AUTOMATION_DECLARATIONS.values()) {
            for (String path : paths) if (Files.isRegularFile(root.resolve(path))) automationFiles.add(path);
        }
        return new Facts(value(pom, "<maven.compiler.release>([0-9]+)</maven.compiler.release>"),
                value(android, "sourceCompatibility JavaVersion.VERSION_([0-9]+)"),
                value(Files.readString(root.resolve("web/tools/Build-ChessWeb.ps1")), "javac --release ([0-9]+)"),
                value(android, "minSdk ([0-9]+)"), value(android, "targetSdk ([0-9]+)"), modules, tests,
                reportingVersion, Files.readString(root.resolve("lib/atf-reporting-" + reportingVersion + ".pom")), automationFiles);
    }

    private static List<String> drift(String readme, Facts facts) {
        var errors = new ArrayList<String>();
        String stack = disclosure(readme, "technology-stack");
        String owners = disclosure(readme, "module-map");
        if (stack.isBlank()) errors.add("collapsed technology stack");
        if (owners.isBlank()) errors.add("collapsed module map");
        var rows = rows(stack, 3);
        var expected = Set.of("Java " + facts.jvm() + " / Java " + facts.portable(), "Maven", "Gradle / Android SDK", "TeaVM",
                "Stockfish Lite", "HTML / CSS / JavaScript", "SnakeYAML / JSON", "ATF Reporting / Test Kit", "ExtentReports / Spark",
                "JUnit 5 / JUnit Platform", "Playwright for Java", "Node.js", "Markdown / Mermaid",
                "PowerShell", "Git / GitHub Releases", "GitHub Actions / GitHub Pages");
        if (!rows.keySet().equals(expected)) errors.add("technology inventory and Java targets");
        if (!facts.portable().equals(facts.webTarget())) errors.add("portable Web Java target");
        if (!row(rows, "Maven").contains("**" + facts.modules().size() + "**")) errors.add("reactor size");
        String sdk = row(rows, "Gradle / Android SDK");
        if (!sdk.contains("API " + facts.minimum()) || !sdk.contains("API " + facts.target())) errors.add("Android SDK levels");
        if (!row(rows, "TeaVM").contains("(web/tools/teavm-dependencies.xml)")) errors.add("TeaVM declaration");
        AUTOMATION_DECLARATIONS.forEach((technology, paths) -> {
            for (String path : paths) {
                if (!facts.automationFiles().contains(path) || !row(rows, technology).contains("(" + path + ")")) {
                    errors.add(technology + " declaration " + path);
                }
            }
        });
        for (String technology : List.of("ATF Reporting / Test Kit", "Playwright for Java")) {
            if (!row(rows, technology).contains("`test`") || !row(rows, technology).contains("(atf-tests/pom.xml)")) errors.add(technology + " scope");
        }
        for (String artifact : List.of("atf-reporting", "atf-test-kit", "playwright", "junit-jupiter")) {
            if (!dependencyValue(facts.tests(), artifact, "scope").equals("test")) errors.add(artifact + " declared scope");
        }
        String renderer = row(rows, "ExtentReports / Spark");
        if (!renderer.contains("(lib/atf-reporting-" + facts.reportingVersion() + ".pom)")) errors.add("Reporting renderer declaration");
        if (!renderer.contains("`test`")) errors.add("Reporting renderer scope");
        for (String artifact : List.of("extentreports", "freemarker", "jsoup")) {
            if (dependencyValue(facts.reporting(), artifact, "version").equals("missing")) errors.add(artifact + " renderer dependency");
        }
        var reactorOwners = new LinkedHashSet<String>();
        for (var cells : rows(owners, 4).values()) {
            if (!cells.get(1).contains("`Maven`")) continue;
            var label = Pattern.compile("\\[([^]]+)\\]").matcher(cells.get(3));
            if (label.find()) reactorOwners.add(label.group(1));
        }
        if (!reactorOwners.equals(facts.modules())) errors.add("reactor owner rows");
        return errors;
    }

    private static String disclosure(String text, String id) {
        int anchor = text.indexOf("<a id=\"" + id + "\"></a>");
        if (anchor < 0) return "";
        int open = text.indexOf("<details>", anchor);
        int close = open < 0 ? -1 : text.indexOf("</details>", open);
        if (close < 0) return "";
        String content = text.substring(open, close);
        return content.contains("<summary><strong>") ? content : "";
    }

    /** Values retain prose, declarations and the first-cell owner label for factual checks. */
    private static Map<String, List<String>> rows(String block, int width) {
        var rows = new LinkedHashMap<String, List<String>>();
        for (String line : block.lines().filter(text -> text.startsWith("| ")).skip(1).toList()) {
            var cells = Arrays.stream(line.substring(1, line.length() - 1).split("\\|", -1)).map(String::trim).toList();
            if (cells.size() != width || cells.getFirst().startsWith("---")) continue;
            var payload = new ArrayList<>(cells.subList(1, cells.size()));
            payload.add(cells.getFirst());
            rows.put(cells.getFirst(), payload);
        }
        return rows;
    }

    private static String row(Map<String, List<String>> rows, String name) { return String.join(" ", rows.getOrDefault(name, List.of())); }

    private static String value(String text, String regex) {
        var matcher = Pattern.compile(regex).matcher(text);
        return matcher.find() ? matcher.group(1) : "missing";
    }

    private static String dependencyValue(String pom, String artifact, String field) {
        var declarations = Pattern.compile("(?s)<dependency>(.*?)</dependency>").matcher(pom);
        while (declarations.find()) {
            String dependency = declarations.group(1);
            if (value(dependency, "<artifactId>([^<]+)</artifactId>").equals(artifact)) return value(dependency, "<" + field + ">([^<]+)</" + field + ">");
        }
        return "missing";
    }
}
