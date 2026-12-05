package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class TestMatrixGovernanceTest {
    private static final String GUIDE = "atf-tests/test-matrix.md";
    private static final Pattern TABLE = Pattern.compile(
            "(?s)<!-- chess-test-matrix -->(.*?)<!-- /chess-test-matrix -->");
    private static final Pattern OWNER_LINK = Pattern.compile("\\[[^\\]]+\\]\\(([^)]+)\\)");
    private static final Pattern JUNIT = Pattern.compile("[A-Za-z]\\w*(?:#[A-Za-z]\\w*)?");
    private static final String EMPTY = "—";
    private static final String NODE_UNIT = "node --test --test-name-pattern \"Line cursors distinguish\" "
            + "web/tests/navigation/line-navigation.test.mjs";
    private static final String WORKSPACE_CHECK =
            "pwsh -File release-tools/scripts/tests/MavenRepositoryArguments.Tests.ps1 -WorkRoot $workRoot";
    private static final String ANDROID_PROBE = "./scripts/run-android-sanity.ps1 -AnalysisOnly";

    private enum Level { UNIT, COMPONENT, INTEGRATION, E2E }

    private record Row(Map<Level, String> selectors, String ownerGuide) { }

    private static final Map<String, Map<Level, String>> CONTRACTS = Map.of(
            "android", Map.of(),
            "android/app", Map.of(Level.COMPONENT, "AndroidStockfishCoachingTest", Level.E2E, ANDROID_PROBE),
            "atf-tests", Map.of(Level.COMPONENT, "ChessComponentSuite",
                    Level.INTEGRATION, "AndroidSanityPublication#publishBoardSanity"),
            "chess-core", Map.of(Level.COMPONENT, "ChessMatchTest#historyPreservesCastlingAndEnPassant"),
            "release-tools", Map.of(Level.COMPONENT, "RagPlanPreparationTest", Level.INTEGRATION, WORKSPACE_CHECK),
            "web", Map.of(Level.UNIT, NODE_UNIT, Level.COMPONENT, "ChessWebShellTest",
                    Level.INTEGRATION, "ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis",
                    Level.E2E, "ChessWebStockfishPlaywrightE2e#realStockfishHintReviewAndReloadRemainUsable"));

    @Test void documentedLevelsSelectTheirRealOwnerAndExecutor(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        var rows = matrix(Files.readString(root.resolve(GUIDE)));
        check.same("Every reactor, Gradle and maintained source owner has one matrix row",
                Set.copyOf(ChessDocumentationOwners.list(root)), rows.keySet());
        check.same("Each level keeps the exact selector and owner", CONTRACTS,
                rows.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().selectors())));

        var missing = new ArrayList<String>();
        for (var entry : rows.entrySet()) {
            Path expected = root.resolve(entry.getKey()).resolve("README.md");
            Path actual = root.resolve(GUIDE).getParent().resolve(entry.getValue().ownerGuide()).normalize();
            check.same(entry.getKey() + " links directly to the maintained owner guide", expected, actual);
            for (String selector : entry.getValue().selectors().values()) {
                if (!exists(root, selector)) missing.add(entry.getKey() + " → " + selector);
            }
        }
        check.evidence("Documented selections by level", rows.toString());
        check.same("Every selector resolves in JUnit, Node, PowerShell or Android instrumentation", List.of(), missing);
    }

    @Test void rejectsMissingOwnersWrongLevelsAndUnresolvedSelectors(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        String source = Files.readString(root.resolve(GUIDE));
        var rows = matrix(source);
        String withoutWeb = source.replaceAll("(?m)^\\| " + Pattern.quote(span("web")) + " \\|[^\\r\\n]*\\R", "");
        check.same("Removing the Web row drops a real maintained owner", false, matrix(withoutWeb).containsKey("web"));
        String componentAndE2e = span("AndroidStockfishCoachingTest") + " | " + EMPTY + " | " + span(ANDROID_PROBE);
        String populatedWrongLevel = source.replace(componentAndE2e,
                span(ANDROID_PROBE) + " | " + EMPTY + " | " + span("AndroidStockfishCoachingTest"));
        check.same("An Android component cannot be presented as native E2E", false,
                CONTRACTS.get("android/app").equals(matrix(populatedWrongLevel).get("android/app").selectors()));
        check.rejects("A second matrix cannot invent competing selectors", IllegalArgumentException.class,
                () -> matrix(source + source));
        check.same("A real class with a misspelled method is an unresolved selector", false,
                exists(root, "ChessMatchTest#historyPreservesCastlingAndEnPassants"));
        check.same("An unknown Android phase is an unresolved selector", false,
                exists(root, "./scripts/run-android-sanity.ps1 -MissingPhase"));
        check.same("The parsed matrix has explicit E2E only at rendered owners", Set.of("android/app", "web"),
                rows.entrySet().stream().filter(entry -> entry.getValue().selectors().containsKey(Level.E2E))
                        .map(Map.Entry::getKey).collect(Collectors.toSet()));
    }

    private static Map<String, Row> matrix(String source) {
        var matcher = TABLE.matcher(source);
        if (!matcher.find()) throw new IllegalArgumentException("Missing executable test matrix");
        var lines = matcher.group(1).lines().filter(line -> line.startsWith("|")).toList();
        if (matcher.find() || lines.size() < 3) throw new IllegalArgumentException("Expected one populated test matrix");
        var rows = new TreeMap<String, Row>();
        for (String line : lines.subList(2, lines.size())) {
            String[] cells = line.split("\\|", -1);
            if (cells.length != 8) throw new IllegalArgumentException("Invalid matrix row: " + line);
            String owner = code(cells[1].strip());
            var selectors = new EnumMap<Level, String>(Level.class);
            for (Level level : Level.values()) {
                String text = cells[2 + level.ordinal()].strip();
                if (!text.equals(EMPTY)) selectors.put(level, code(text));
            }
            var ownerLink = OWNER_LINK.matcher(cells[6].strip());
            if (!ownerLink.matches()) throw new IllegalArgumentException("Missing owner guide: " + owner);
            if (rows.putIfAbsent(owner, new Row(Map.copyOf(selectors), ownerLink.group(1))) != null) {
                throw new IllegalArgumentException("Duplicate matrix owner: " + owner);
            }
        }
        return Map.copyOf(rows);
    }

    private static String span(String value) { return '`' + value + '`'; }

    private static String code(String value) {
        if (value.length() < 3 || value.charAt(0) != '`' || value.charAt(value.length() - 1) != '`') {
            throw new IllegalArgumentException("Expected a code selector: " + value);
        }
        return value.substring(1, value.length() - 1);
    }

    private static boolean exists(Path root, String selector) throws IOException {
        String[] parts = selector.split("#", 2);
        if (JUNIT.matcher(selector).matches()) {
            String packageName = parts[0].equals("RagPlanPreparationTest") ? "ro.atf.chess.release." :
                    parts[0].endsWith("Suite") ? "ro.atf.chess.suites." : "ro.atf.chess.";
            var plan = LauncherFactory.create().discover(LauncherDiscoveryRequestBuilder.request()
                    .selectors(selectClass(packageName + parts[0])).build());
            return plan.getRoots().stream().flatMap(rootNode -> plan.getDescendants(rootNode).stream())
                    .flatMap(node -> node.getSource().stream()).filter(MethodSource.class::isInstance)
                    .map(MethodSource.class::cast).anyMatch(method -> parts.length == 1 || method.getMethodName().equals(parts[1]));
        }
        return switch (selector) {
            case NODE_UNIT -> Files.readString(root.resolve("web/tests/navigation/line-navigation.test.mjs"))
                    .contains("test('Line cursors distinguish");
            case WORKSPACE_CHECK -> Files.readString(root.resolve("release-tools/scripts/tests/MavenRepositoryArguments.Tests.ps1"))
                    .contains("[string]$WorkRoot");
            case ANDROID_PROBE -> Files.readString(root.resolve("scripts/run-android-sanity.ps1")).contains("[switch]$AnalysisOnly")
                    && Files.readString(root.resolve("android/app/build.gradle"))
                    .contains("testInstrumentationRunner 'ro.atf.chess.android.BoardSanity'")
                    && Files.isRegularFile(root.resolve("android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java"));
            default -> false;
        };
    }
}
