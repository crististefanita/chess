package ro.atf.chess.android.evidence.review;

import ro.atf.chess.android.evidence.stockfish.AndroidStockfishSanityEvidence;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.match.ChessMatch;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import atf.reporting.model.diagnostic.ReportPhaseDiagnostic.Kind;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import javax.imageio.ImageIO;

/** Offline import of original two-process native evidence. Never part of component-suite qualification. */
public final class AndroidReviewParityPublication {
    static final List<String> COLLECT = List.of("COLLECT_SOURCE", "COLLECT_PID", "COLLECT_INTERRUPTED", "COLLECT_NO_FINAL", "COLLECT_TWO_PAIRS");
    static final List<String> RESUME = List.of("RESUME_NEW_PROCESS", "RESUME_SOURCE", "RESUME_PREFIX", "RESUME_ONLY_SUFFIX",
            "AGGREGATE_SAME", "AGGREGATE_NO_SEARCH", "ARCHIVE_ROUNDTRIP", "UI_BACK_HEADER", "UI_SQUARE_BOARD",
            "UI_TARGET_1", "UI_TARGET_2", "UI_TARGET_3", "UI_TARGET_4", "UI_TARGET_5", "UI_HISTORY_PREVIOUS", "UI_HISTORY_NEXT",
            "UI_GRAPH_AND_REPORT", "UI_ACTUAL_FRAME");
    private static final ObjectMapper JSON = new ObjectMapper();
    private AndroidReviewParityPublication() { }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Expected native evidence directory and a fresh Extent path");
        Path root = Path.of(args[0]).toRealPath(), report = Path.of(args[1]).toAbsolutePath();
        require(!Files.exists(report), "Extent output must be fresh"); Files.createDirectories(report.getParent());
        Exception rejected = null;
        var settings = AtfReportConfigurationLoader.load().reportingSettings();
        try (var session = new ExtentReportSession(report, new ReportingSettings(settings.assertionMaxDisplayCharacters(), ReportingSettings.DISABLE_BODY_DISPLAY_LIMIT));
             var scenario = session.startScenario("ReviewParityProbe", "Resume and navigate the APK Stockfish Game Review", List.of("e2e", "android", "stockfish", "process-restart"));
             var phase = scenario.startPhase("TEST BODY")) {
            try {
                var manifest = JSON.readTree(root.resolve("native-exit.json").toFile());
                require(manifest.path("exitCode").isInt() && manifest.path("exitCode").intValue() == 0, "Native orchestrator did not close successfully");
                String run = manifest.path("runId").asText(); require(run.matches("[a-f0-9]{32}"), "Missing native run ID");
                require(manifest.path("sourceCommit").asText().matches("[a-f0-9]{40}"), "Missing source revision");
                for (String key : List.of("apk", "collect", "resume", "collect-log", "resume-log", "screenshot")) {
                    var entry = manifest.path("files").path(key); Path input = root.resolve(entry.path("path").asText()).normalize().toRealPath();
                    require(input.startsWith(root) && AndroidStockfishSanityEvidence.sha(input).equals(entry.path("sha256").asText()), "Substituted native input " + key);
                }
                var collect = JSON.readTree(file(root, manifest, "collect").toFile()); var resume = JSON.readTree(file(root, manifest, "resume").toFile());
                verifyPhase(collect, "stockfish-review-collect", run, Files.readString(file(root, manifest, "collect-log")));
                verifyPhase(resume, "stockfish-review-resume", run, Files.readString(file(root, manifest, "resume-log")));
                require(collect.path("pid").asInt() > 0 && collect.path("pid").asInt() != resume.path("pid").asInt(), "The native process did not restart");
                var match = ChessMatch.restore(resume.path("checkpoint").asText());
                require(collect.path("checkpoint").asText().equals(match.checkpoint()), "Native phases used different histories");
                var review = ExternalEngineAnalysis.review(match, resume.path("review").toString());
                var keys = new HashSet<String>();
                for (var stage : List.of(collect, resume)) {
                    require(stage.path("journals").size() == 4, "Each phase must contain exactly two free/played pairs");
                    for (var row : stage.path("journals")) {
                        var source = row.path("context"); var measured = ChessMatch.restore(source.path("checkpoint").asText());
                        int ply = source.path("ply").asInt(); String purpose = row.path("phase").asText();
                        require(match.checkpoint().equals(measured.checkpoint()) && ply >= 0 && ply < 4, "Foreign native UCI history");
                        require(purpose.equals("free") || purpose.equals("played:" + match.moveAt(ply + 1).uci()), "Foreign native UCI purpose");
                        require(keys.add(ply + ":" + purpose), "Repeated native observation");
                        String raw = row.path("rawUCITranscript").asText();
                        require(AndroidStockfishSanityEvidence.sha(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8)).equals(row.path("transcriptSha256").asText()), "Changed native transcript");
                        AndroidStockfishSanityEvidence.verifyCommands(raw, ExternalEngineAnalysis.context(match, ply), purpose.equals("free") ? null : match.moveAt(ply + 1).uci(), row.path("bestmove").asText());
                        var turn = review.turns().get(ply); var batch = purpose.equals("free") ? turn.free() : turn.played();
                        require(batch.provider().providerID().startsWith("stockfish-19.0.1-android-lite-"), "The actual packaged Lite provider is missing");
                        for (var line : batch.lines()) require(AndroidStockfishSanityEvidence.rawContains(raw, line), "Final review lost its original common-depth evidence");
                    }
                }
                require(keys.size() == 8, "Missing reviewed UCI pair");
                var image = ImageIO.read(file(root, manifest, "screenshot").toFile());
                require(image != null && image.getWidth() > 0 && image.getHeight() > 0, "Actual screenshot is absent");
                phase.observation(new ReportObservation("Native execution identity", List.of(
                        new ReportField("Run", run), new ReportField("Source commit", manifest.path("sourceCommit").asText()),
                        new ReportField("Scope", "Actual sanity APK, packaged Stockfish, real process restart and review UI; not a signed-release or pixel-parity qualification"),
                        new ReportField("Font scale", resume.path("fontScale").asText()), new ReportField("Original assertions", "23")), List.of(), List.of()));
                phase.observation(new ReportObservation("Original native exit and byte identities", List.of(),
                        List.of(new ReportObservation.Body("Original manifest", manifest.toPrettyString(), ReportObservation.Format.TEXT)), List.of()));
                for (var stage : List.of(collect, resume)) {
                    try (var action = phase.startRequest(stage == collect ? "GIVEN two comparisons are committed before interruption" : "WHEN a new process resumes and navigates the complete review", "ANDROID", "Original native expected/actual/verdict");
                         var validation = action.startValidation("Replayed original native assertions; not re-executed")) {
                        if (stage == resume) validation.screenshot("Actual APK Game Review", Base64.getEncoder().encodeToString(Files.readAllBytes(file(root, manifest, "screenshot"))));
                        validation.assertions(rows(stage, stage == collect ? COLLECT : RESUME)); validation.complete(AtfReportStatus.PASS); action.complete(AtfReportStatus.PASS);
                    }
                    phase.observation(new ReportObservation(stage.path("phase").asText() + " original evidence", List.of(),
                            List.of(new ReportObservation.Body("Original native receipt and UCI", stage.toPrettyString(), ReportObservation.Format.TEXT)), List.of()));
                }
                phase.complete(AtfReportStatus.PASS); scenario.complete(AtfReportStatus.PASS);
            } catch (Exception failure) {
                rejected = failure; phase.diagnostic(Kind.JUNIT_FAILURE, failure.toString());
                try (var validation = phase.startAssertionStep("Native evidence integrity")) {
                    validation.assertions(List.of(new AtfAssertion("Complete original native evidence", "Bound APK, restart, 23 original assertions, UCI and screenshot", failure.toString(), false)));
                    validation.complete(AtfReportStatus.FAIL);
                }
                phase.complete(AtfReportStatus.FAIL); scenario.complete(AtfReportStatus.FAIL);
            }
        }
        if (rejected != null) throw rejected;
    }

    static List<AtfAssertion> rows(JsonNode stage, List<String> names) {
        require(stage.path("assertions").isArray() && stage.path("assertions").size() == names.size(), "Missing native assertions");
        var rows = new ArrayList<AtfAssertion>(); int index = 0;
        for (var row : stage.path("assertions")) {
            require(names.get(index++).equals(row.path("name").asText()) && row.path("expected").isBoolean() && row.path("expected").booleanValue()
                    && row.path("actual").isBoolean() && row.path("passed").isBoolean() && row.path("passed").booleanValue() == row.path("actual").booleanValue(), "Substituted native assertion");
            require(row.path("passed").booleanValue(), "Failed native assertion " + row.path("name").asText());
            rows.add(new AtfAssertion(row.path("name").asText(), row.path("expected").asText(), row.path("actual").asText(), row.path("passed").booleanValue()));
        }
        return rows;
    }
    private static void verifyPhase(JsonNode phase, String name, String run, String log) {
        require(name.equals(phase.path("phase").asText()) && run.equals(phase.path("runId").asText()) && "PASS".equals(phase.path("result").asText()), "Incomplete native phase");
        rows(phase, name.endsWith("collect") ? COLLECT : RESUME);
        for (String marker : List.of("phase=" + name, "runId=" + run, "pid=" + phase.path("pid").asInt(), "result=PASS"))
            require(log.contains("INSTRUMENTATION_RESULT: " + marker + "\n") || log.contains("INSTRUMENTATION_RESULT: " + marker + "\r\n"), "Missing native exit marker " + marker);
        require(log.contains("INSTRUMENTATION_CODE: -1"), "Native instrumentation did not finish successfully");
    }
    private static Path file(Path root, JsonNode manifest, String key) { return root.resolve(manifest.path("files").path(key).path("path").asText()); }
    private static void require(boolean valid, String reason) { if (!valid) throw new IllegalArgumentException(reason); }
}
