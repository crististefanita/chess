package ro.atf.chess.web.evidence.parity;

import ro.atf.chess.match.MatchOpponentName;
import ro.atf.chess.analysis.MatchAnalysisParityTest;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.web.match.ChessWebRulesComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@Tag("web-parity")
@ExtendWith(ExtentAudit.class)
public class ChessWebParityPublication {
    private static final Pattern INDEX_MODULE = Pattern.compile("<script\\b(?=[^>]*\\btype=\"module\")[^>]*\\bsrc=\"([^\"]+)\"");
    private static final Pattern INDEX_STYLESHEET = Pattern.compile("<link\\b(?=[^>]*\\brel=\"stylesheet\")[^>]*\\bhref=\"([^\"]+)\"");
    private static final Pattern RUNTIME_ENTRY = Pattern.compile("runtime/[0-9a-f]{64}/game-review\\.mjs");
    private static final Pattern RUNTIME_ASSET = Pattern.compile("runtime/[0-9a-f]{64}/[a-z0-9_-]+\\.(?:mjs|css)");
    private static final long DEFAULT_WORKER_SECONDS = 180;
    private static final long NATIVE_COMPATIBILITY_SECONDS = 600;
    @TempDir Path evidence;

    @Test void workerAndJvmShareTheRulesAndData(Checks check) throws Exception {
        var configured = System.getProperty("chess.web.bundle", "");
        check.same("A compiled Web bundle was supplied explicitly", true, !configured.isBlank());
        var site = Path.of(configured).toAbsolutePath().normalize();
        var index = Files.readString(site.resolve("index.html"));
        var runtime = runtimePath(site, index);
        verifyRuntimeReferences(check, site, index, runtime);
        var worker = runtime.resolve("engine-worker.mjs");
        var engine = runtime.resolve("chess-engine.mjs");
        check.same("The same runtime includes the Worker entry and compiled TeaVM module", true,
                Files.isRegularFile(worker) && Files.isRegularFile(engine));
        check.same("Historical root worker and engine aliases remain a complete pair",
                Files.isRegularFile(site.resolve(worker.getFileName())),
                Files.isRegularFile(site.resolve(engine.getFileName())));
        check.same("The current entry uses its versioned broker and the broker resolves the Java worker beside it", true,
                Files.readString(runtime.resolve("game-review.mjs")).contains("from './stockfish-broker.mjs'")
                        && Files.readString(runtime.resolve("stockfish-broker.mjs")).contains("new URL('./engine-worker.mjs', import.meta.url)"));
        check.same("The versioned worker loads its engine from the same runtime", true,
                Files.readString(worker).contains("\"./chess-engine.mjs\""));
        check.same("The runtime directory identifies the complete asset manifest",
                runtime.getFileName().toString(), runtimeDigest(runtime));

        String bundleHash = sha256(Files.readAllBytes(engine));
        String workerHash = sha256(Files.readAllBytes(worker));
        var root = ProjectRoot.locate();
        var resources = ChessWebRulesComponentTest.resources(root);
        var inventory = String.join("\n", resources);
        var inventoryFile = Files.writeString(evidence.resolve("yaml-files.txt"), inventory);
        var jvm = ChessWebRulesComponentTest.rows(ChessWebParity.snapshot(inventory));
        var web = ChessWebRulesComponentTest.rows(runWorker(root, "web/tests/publication/run-parity-worker.mjs", worker, inventoryFile));

        check.same("Worker exercised every source YAML resource", resources, ChessWebRulesComponentTest.resourceRows(web));
        check.same("Worker executes precisely the same fixture cases as JVM", jvm.keySet(), web.keySet());
        ChessWebRulesComponentTest.verifyExpectations(check, web);
        for (var entry : jvm.entrySet()) verifyRow(check, entry, web.get(entry.getKey()));

        check.same("Compiled TeaVM module SHA-256 stayed fixed throughout the run",
                bundleHash, sha256(Files.readAllBytes(engine)));
        check.same("Worker entry SHA-256 stayed fixed throughout the run",
                workerHash, sha256(Files.readAllBytes(worker)));
    }

    @Test void packagedWorkerResolvesAndSavesTheSharedColorChoices(Checks check) throws Exception {
        var configured = System.getProperty("chess.web.bundle", "");
        check.same("The packaged worker is supplied for the color case", true, !configured.isBlank());
        var root = ProjectRoot.locate();
        var fixture = root.resolve("atf-tests/src/test/resources/match-color-choices.json");
        var worker = packagedWorker(configured);
        var rows = ChessWebRulesComponentTest.rows(runWorker(root, "web/tests/match/state/match-color-worker.mjs", worker, fixture).strip());
        var cases = new ObjectMapper().readTree(fixture.toFile());
        for (var color : cases) {
            String id = color.get("id").asText();
            String expected = String.join("/", color.get("side").asText(), color.get("level").asText(),
                    color.get("blackBelow").asText(), color.get("awaitingBot").asText(), color.get("draws").asText());
            check.same(id + " resolves color, level, orientation, opening turn and draw count across reload", expected, rows.get(id));
        }
        check.same("A restored Black game applies one opening reply and rejects replay at the old revision",
                "APPLIED/1/BLACK/STALE/1/2", rows.get("random-black-single-reply"));
        check.same("An unsupported color is rejected without changing the saved game",
                "TypeError: Invalid chess worker request", rows.get("invalid-choice"));
        check.same("The packaged worker reports every shared case and both negative or replay observations",
                cases.size() + 2, rows.size());
    }

    @Test void packagedWorkerProjectsRecordedApkCaptureFrames(Checks check) throws Exception {
        var configured = System.getProperty("chess.web.bundle", "");
        check.same("The packaged worker is supplied for captured-piece parity", true, !configured.isBlank());
        var root = ProjectRoot.locate();
        var fixture = root.resolve("atf-tests/src/test/resources/match-capture-rows.json");
        var rows = ChessWebRulesComponentTest.rows(runWorker(root, "web/tests/match/presentation/match-captures-worker.mjs",
                packagedWorker(configured), fixture).strip());
        var frames = new ObjectMapper().readTree(fixture.toFile()).path("frames");
        check.same("The worker reported the named AI seat, every historical capture frame, flip and restore",
                frames.size() + 3, rows.size());
        check.same("The Web worker uses one saved identity from the shared roster",
                true, MatchOpponentName.choices().contains(rows.get("opponent-name")));
        for (var frame : frames) {
            String key = frame.path("ply").asText();
            var expected = new ObjectMapper().createObjectNode();
            expected.set("top", frame.path("top"));
            expected.set("bottom", frame.path("bottom"));
            check.same("The Web worker matches APK captures at ply " + key,
                    expected, new ObjectMapper().readTree(rows.get(key)));
        }
        var last = frames.get(frames.size() - 1);
        var flipped = new ObjectMapper().createObjectNode();
        flipped.set("top", last.path("bottom"));
        flipped.set("bottom", last.path("top"));
        check.same("Web flip exchanges rows without changing ownership", flipped,
                new ObjectMapper().readTree(rows.get("flipped")));
        check.same("Web reload preserves the selected capture frame", flipped,
                new ObjectMapper().readTree(rows.get("restored")));
    }

    @Test void packagedWorkerPreservesTheMatchWhenFlipping(Checks check) throws Exception {
        var configured = System.getProperty("chess.web.bundle", "");
        check.same("The bundled worker is supplied for the board orientation cases", true, !configured.isBlank());
        var root = ProjectRoot.locate();
        var worker = packagedWorker(configured);
        var fixture = root.resolve("atf-tests/src/test/resources/match-flip-cases.json");
        var rows = ChessWebRulesComponentTest.rows(runWorker(root, "web/tests/match/state/match-flip-worker.mjs", worker, fixture).strip());
        var cases = new ObjectMapper().readTree(fixture.toFile());
        for (var example : cases) {
            String id = example.get("id").asText();
            String expected = String.join("/", "APPLIED", example.get("flippedBlackBelow").asText(), example.get("viewPly").asText(),
                    example.get("sideToMove").asText(), "STALE", example.get("reopenedBlackBelow").asText());
            check.same(id + " flips at the same position, rejects stale commands and restores the expected orientation", expected, rows.get(id));
            if (example.hasNonNull("continuationCheckpoint")) {
                String fork = String.join("/", "APPLIED", example.get("continuationCheckpoint").asText(),
                        example.get("flippedBlackBelow").asText(), example.get("reopenedBlackBelow").asText());
                check.same("A new game inherits the preview's orientation and the archived source retains its original board",
                        fork, rows.get("archive-continuation"));
            }
        }
        check.same("The old bot revision cannot publish a reply after flipping", "STALE/4/true", rows.get("old-bot-revision"));
        check.same("The worker rejects malformed revision input", "TypeError: Invalid chess worker request", rows.get("invalid-revision"));
        check.same("A flip without a selected board is unavailable", "UNAVAILABLE", rows.get("missing-board"));
        check.same("The packaged worker reports every orientation, archive fork and rejection case", cases.size() + 4, rows.size());
    }

    @Test void packagedWorkerKeepsAiIdentityThroughManualControl(Checks check) throws Exception {
        String configured = System.getProperty("chess.web.bundle", "");
        check.same("The packaged worker is supplied for the manual automation cases", true, !configured.isBlank());
        Path root = ProjectRoot.locate();
        Path worker = packagedWorker(configured);
        Path fixture = root.resolve("atf-tests/src/test/resources/match-automation-cases.json");
        var rows = ChessWebRulesComponentTest.rows(runWorker(root, "web/tests/match/state/match-automation-worker.mjs", worker, fixture).strip());
        var cases = new ObjectMapper().readTree(fixture.toFile());
        for (var example : cases) {
            String id = example.get("id").asText();
            String assisted = example.get("manualUsed").asText();
            check.same(id + " rejects stale replies and toggle commands without overwriting the saved game",
                    "APPLIED/STALE/STALE/UNAVAILABLE/UNAVAILABLE", rows.get(id + ":guards"));
            check.same(id + " reopens the same AI slot and keeps its manual-use status after re-enabling",
                    "AI/false/false/AI/true/" + assisted + "/UNAVAILABLE", rows.get(id + ":restore"));
            String archive = String.join("/", "AI", example.get("expectedFinalCheckpoint").asText(), "BLACK_WINS",
                    assisted, example.get("rated").asText(), "UNAVAILABLE", "d8h4", "STALE");
            check.same(id + " records one legal reply and preserves the correct archive rating", archive, rows.get(id + ":archive"));
            if (example.hasNonNull("continuationCheckpoint")) {
                check.same(id + " can resume the AI in a new slot and keeps the original archive and assistance history",
                        "AI/true/true/false/true/" + example.get("continuationCheckpoint").asText(), rows.get("assisted-archive-continuation"));
            }
        }
        check.same("Cached review of an assisted AI game displays no Elo but can resume an automatic, unrated fork",
                "OPENED/REVIEW_MANUAL/true/null/null/APPLIED/true/false", rows.get("assisted-cached-review"));
        check.same("Local and archived games disallow the switch and the worker rejects non-boolean input",
                "UNAVAILABLE/UNAVAILABLE/TypeError: Invalid chess worker request", rows.get("unavailable"));
        check.same("The packaged worker reports every automation observation", 3 * cases.size() + 3, rows.size());
    }

    /** Optional retired-provider search benchmark. Mandatory Native numeric cases run in MatchAnalysisParityTest;
     * production Web coaching is qualified with real Stockfish in ChessWebStockfishTransportTest. */
    @Test
    @EnabledIfSystemProperty(named = "chess.web.nativeCompatibility", matches = "true")
    void packagedWorkerProjectsInlineMatchAnalysis(Checks check) throws Exception {
        String configured = System.getProperty("chess.web.bundle", "");
        check.same("The packaged worker is supplied for inline match analysis", true, !configured.isBlank());
        Path root = ProjectRoot.locate();
        Path worker = packagedWorker(configured);
        Path fixture = root.resolve("atf-tests/src/test/resources/match-analysis-cases.json");
        var cases = MatchAnalysisParityTest.fixture();
        var observations = new StringBuilder();
        String script = "web/tests/match/analysis/match-analysis-worker.mjs";
        for (var example : cases) {
            observations.append(runWorker(root, script, worker, fixture, NATIVE_COMPATIBILITY_SECONDS, example.id()).strip()).append('\n');
            if (example.historyReplay() != null) {
                observations.append(runWorker(root, script, worker, fixture, NATIVE_COMPATIBILITY_SECONDS, example.id(), "restored").strip()).append('\n');
            }
        }
        var rows = ChessWebRulesComponentTest.rows(observations.toString().strip());
        int revisionChecks = 0;
        int manualChecks = 0;
        int historyChecks = 0;
        for (var example : cases) {
            String id = example.id();
            check.same(id + " preserves the opt-in and checkpoint in the same AI match",
                    "AI/" + example.enabled() + "/" + example.namedCheckpoint() + "/" + example.result(), rows.get(id + ":saved"));
            var match = ChessMatch.restore(example.namedCheckpoint());
            var nativeFrame = MatchAnalysisParityTest.frame(match, example.displayedPly());
            check.same(id + " matches the native evaluation, hint and replay of the displayed position",
                    nativeFrame.audit(), rows.get(id + ":frame"));
            if (example.compareManualBoard()) {
                check.same(id + " keeps the same White evaluation and engine recommendation on the manual board",
                        nativeFrame.audit(), rows.get(id + ":manual"));
                manualChecks++;
            }
            if (example.historyReplay() != null) {
                check.same("Historical Next and Previous restore the authored branch and its starting board",
                        example.recommendation() + "/" + example.historyReplay().reply() + "/" + example.recommendation() + "/0",
                        rows.get(id + ":replay"));
                var liveFrame = MatchAnalysisParityTest.frame(match, match.ply());
                check.same("Reopening the same slot restores the latest move without rewriting its checkpoint",
                        match.ply() + "/" + example.namedCheckpoint(), rows.get(id + ":resume"));
                check.same("The reopened meter and hint use the live position and reject an old replay command",
                        "STALE/" + liveFrame.centipawns() + "/" + liveFrame.whiteShare() + "/" + liveFrame.recommendation(),
                        rows.get(id + ":resume-frame"));
                historyChecks += 3;
            }
            check.same(id + " leaves the durable ledger untouched across evaluation and replay", "true", rows.get(id + ":read-only"));
            if (example.recommendation() != null) {
                check.same(id + " rejects stale commands and a different position stamped with the same revision",
                        "STALE/STALE/APPLIED", rows.get(id + ":revision"));
                revisionChecks++;
            }
        }
        check.same("An obsolete replay cannot reappear after navigating from history to the terminal frame",
                "FINISHED/STALE/null", rows.get("advanced-to-terminal"));
        check.same("Unopened analysis is unavailable and malformed setup or frame inputs are rejected",
                "UNAVAILABLE/TypeError: Invalid chess worker request/TypeError: Invalid chess worker request/true",
                rows.get("input-guards"));
        check.same("The packaged worker reports every inline and manual analysis observation",
                3 * cases.length + revisionChecks + manualChecks + historyChecks + 2, rows.size());
    }

    private static Path packagedWorker(String configured) throws IOException {
        var site = Path.of(configured).toAbsolutePath().normalize();
        return runtimePath(site, Files.readString(site.resolve("index.html"))).resolve("engine-worker.mjs");
    }

    private static Path runtimePath(Path site, String index) throws IOException {
        var entries = indexReferences(INDEX_MODULE, index).stream()
                .filter(path -> RUNTIME_ENTRY.matcher(path).matches()).toList();
        if (entries.size() != 1) throw new IOException("index.html must name one content-addressed game-review.mjs entry: " + entries);
        return site.resolve(entries.getFirst()).getParent();
    }

    private static List<String> indexReferences(Pattern pattern, String index) {
        return pattern.matcher(index).results().map(match -> match.group(1)).toList();
    }

    private static void verifyRuntimeReferences(Checks check, Path site, String index, Path runtime) {
        var styles = indexReferences(INDEX_STYLESHEET, index);
        check.same("The index names its packaged stylesheets", true, !styles.isEmpty());
        var invalid = Stream.concat(indexReferences(INDEX_MODULE, index).stream(), styles.stream())
                .filter(reference -> !RUNTIME_ASSET.matcher(reference).matches() || !site.resolve(reference).getParent().equals(runtime)
                        || !Files.isRegularFile(site.resolve(reference)))
                .toList();
        check.same("Every index module and stylesheet exists in the same content-addressed runtime", List.of(), invalid);
    }

    public static String runtimeDigest(Path runtime) throws IOException, NoSuchAlgorithmException {
        var manifest = new StringBuilder();
        try (var entries = Files.walk(runtime)) {
            var files = entries.filter(Files::isRegularFile).sorted(Comparator.comparing(path -> runtime.relativize(path).toString().replace('\\', '/'))).toList();
            for (Path file : files) {
                manifest.append(sha256(Files.readAllBytes(file))).append("  ").append(runtime.relativize(file).toString().replace('\\', '/')).append('\n');
            }
        }
        return sha256(manifest.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String runWorker(Path root, String script, Path worker, Path input, String... selection) throws IOException, InterruptedException {
        return runWorker(root, script, worker, input, DEFAULT_WORKER_SECONDS, selection);
    }

    private String runWorker(Path root, String script, Path worker, Path input, long timeoutSeconds, String... selection)
            throws IOException, InterruptedException {
        var stdout = evidence.resolve("worker-result.txt");
        var stderr = evidence.resolve("worker-error.txt");
        var command = new ArrayList<>(List.of(System.getProperty("chess.web.node", "node"),
                root.resolve(script).toString(), worker.toString(), input.toString()));
        command.addAll(List.of(selection));
        String scope = selection.length == 0 ? script : script + " " + String.join(" ", selection);
        var process = new ProcessBuilder(command).redirectOutput(stdout.toFile()).redirectError(stderr.toFile()).start();
        try {
            // Native search compatibility is not a latency benchmark. Keep its CPU/node
            // policy unchanged and bound the whole subprocess separately from UCI timers.
            if (!process.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
                throw new IOException("Timed out after " + timeoutSeconds + " seconds waiting for the TeaVM worker: " + scope);
            }
            if (process.exitValue() != 0) {
                throw new IOException("TeaVM worker " + scope + " exited " + process.exitValue() + ": " + Files.readString(stderr).strip());
            }
            return Files.readString(stdout, StandardCharsets.UTF_8);
        } finally {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
                process.waitFor(10, TimeUnit.SECONDS);
            }
        }
    }

    private static void verifyRow(Checks check, Map.Entry<String, String> jvm, String web) throws NoSuchAlgorithmException {
        String key = jvm.getKey();
        String expected = jvm.getValue();
        if (expected.length() < 220) {
            check.same("JVM and generated Web worker match " + key, expected, web);
            return;
        }
        // Compare complete data first. Compact digests make the Extent table readable.
        String reference = fingerprint(expected);
        String actual = fingerprint(web);
        if (!Objects.equals(expected, web)) actual += " [content differs]";
        check.same("JVM and generated Web worker match " + key, reference, actual);
    }

    private static String fingerprint(String value) throws NoSuchAlgorithmException {
        if (value == null) return "(missing)";
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        return bytes.length + " bytes, SHA-256 " + sha256(bytes);
    }

    private static String sha256(byte[] bytes) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
