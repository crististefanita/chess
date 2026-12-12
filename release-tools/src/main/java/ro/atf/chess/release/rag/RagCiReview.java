package ro.atf.chess.release.rag;

import ro.atf.chess.release.GitTestChanges;
import ro.atf.chess.release.PromotionDocument;
import static ro.atf.chess.release.PromotionDocument.require;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Plans source-only Actions evidence without accepting or producing a release candidate receipt. */
final class RagCiReview {
    private static final String SCOPE = "CI_SOURCE";
    private static final String REUSE_PILOT = "ro.atf.chess.governance.documentation.DocumentationGovernanceTest";

    private RagCiReview() { }

    record Plan(RagEvidenceReview.Source source, RagPlanChecks checks, byte[] bytes) { }

    static Plan prepare(Path checkout, String base, String runId, Path output) throws IOException {
        Path destination = RagEvidenceReview.externalOutput(checkout, output);
        var plan = plan(checkout, base, runId);
        RagEvidenceReview.unchanged(checkout, plan.source());
        Files.write(destination, plan.bytes(), StandardOpenOption.CREATE_NEW);
        return plan;
    }

    static Map<String,Object> review(Path checkout, Path planFile, Path directory) throws IOException {
        var input = RagEvidenceReview.document(planFile);
        var fields = input.fields();
        PromotionDocument.keys(fields, Set.of("schema", "scope", "commit", "reviewBase", "runId", "checks"), "RAG CI plan");
        require(SCOPE.equals(fields.get("scope")), "RAG CI review requires a source-only plan");
        String base = PromotionDocument.text(fields, "reviewBase");
        String runId = PromotionDocument.text(fields, "runId");
        var plan = plan(checkout, base, runId);
        String commit = plan.source().snapshot().head();
        String hash = RagEvidenceReview.sha256(plan.bytes());
        require(hash.equals(input.sha256()), "RAG CI plan differs from the exact reviewed diff");
        var state = RagEvidenceReview.review(checkout, directory, plan.source(), plan.checks(), plan.checks().suites(),
                Map.of("commit", commit, "reviewBase", base, "runId", runId, "planSha256", hash));
        state.put("evidenceScope", SCOPE);
        if (plan.checks().suites().contains(REUSE_PILOT)) state.put("governanceReusePilot", REUSE_PILOT);
        return state;
    }

    static Map<String,Object> reuse(Path checkout, Path planFile, Path directory, Path checkpoint) throws IOException {
        var current = review(checkout, planFile, directory);
        var previous = RagEvidenceReview.document(checkpoint).fields();
        var suites = (List<?>) current.get("planChecks");
        require(suites.contains(REUSE_PILOT), "The RAG plan did not select the governance reuse pilot");
        require(SCOPE.equals(previous.get("evidenceScope")) && "MATCH".equals(previous.get("selection"))
                        && ("RECEIPTS_MATCHED".equals(previous.get("status")) || "NEEDS_REVIEW".equals(previous.get("status")))
                        && current.get("identity").equals(previous.get("identity"))
                        && suites.equals(previous.get("planChecks")),
                "Governance reuse needs a completed checkpoint for this source, selector and execution");
        var observed = PromotionDocument.map(current.get("receipts"), "original observed XML");
        var receipt = PromotionDocument.map(observed.get(REUSE_PILOT), "governance reuse receipt");
        require(receipt.containsKey("sha256") && receipt.containsKey("cases"), "Governance reuse requires valid original XML");
        var pins = PromotionDocument.map(previous.get("pins"), "original checkpoint pins");
        require(receipt.get("sha256").equals(pins.get(REUSE_PILOT)), "Governance reuse receipt bytes changed");
        return Map.of("mode", "SINGLE_CLASS_PILOT", "status", "REUSED", "identity", current.get("identity"),
                "suite", REUSE_PILOT, "selector", String.join(",", suites.stream().map(Object::toString).toList()),
                "receipt", receipt);
    }

    private static Plan plan(Path checkout, String base, String runId) throws IOException {
        RagEvidenceReview.checkRunId(runId);
        var snapshot = GitTestChanges.read(checkout, base);
        require(snapshot.clean(), "RAG CI evidence needs a clean source checkout");
        var source = RagEvidenceReview.source(checkout, snapshot);
        var checks = RagPlanChecks.resolve(checkout, snapshot.head(), source.selection().checks());
        return new Plan(source, checks, bytes(snapshot, runId, checks.suites()));
    }

    private static byte[] bytes(GitTestChanges.Snapshot snapshot, String runId, List<String> suites) {
        var text = new StringBuilder("""
                schema: 1
                scope: "%s"
                commit: "%s"
                reviewBase: "%s"
                runId: "%s"
                """.formatted(SCOPE, snapshot.head(), snapshot.base(), runId));
        if (suites.isEmpty()) {
            text.append("checks: []\n");
        } else {
            text.append("checks:\n");
            suites.forEach(suite -> text.append("  - ").append(suite).append('\n'));
        }
        return text.toString().getBytes(StandardCharsets.UTF_8);
    }
}
