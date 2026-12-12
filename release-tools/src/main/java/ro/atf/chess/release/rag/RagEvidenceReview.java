package ro.atf.chess.release.rag;

import ro.atf.chess.release.GitTestChanges;
import ro.atf.chess.release.ReleaseEvidence;
import ro.atf.chess.release.qualification.GovernancePreflight;
import ro.atf.chess.release.PromotionDocument;
import ro.atf.chess.release.qualification.PromotionQualification;
import static ro.atf.chess.release.PromotionDocument.require;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Binds advisory guidance to identified JVM receipts. Release admission remains with ReleaseGate. */
final class RagEvidenceReview {
    private static final int MAX_BYTES = 8 * 1024 * 1024;

    private RagEvidenceReview() { }

    record Receipt(String suite, String sha256, int cases) { }
    record Prepared(ReleaseRag.Inventory guidance, String commit, String reviewBase, String sha256,
                    String runId, RagPlanChecks checks) { }
    record Result(ReleaseRag.Inventory guidance, ReleaseEvidence.Candidate candidate, String candidateReceiptSha256,
                  String reviewBase, String planSha256, String runId, List<Receipt> receipts) {
        Result {
            receipts = List.copyOf(receipts);
        }
    }

    static Prepared prepare(Path checkout, Path candidateFile, String base, String runId, Path output) throws IOException {
        checkRunId(runId);
        var candidateDocument = document(candidateFile);
        var candidate = candidate(candidateDocument.fields());
        Path destination = externalOutput(checkout, output);
        var source = source(checkout, candidate, base);
        var checks = RagPlanChecks.select(checkout, candidate.commit(), source.selection().checks());
        var plan = new StringBuilder("""
                schema: 2
                candidateReceiptSha256: "%s"
                reviewBase: "%s"
                runId: "%s"
                checks:
                """.formatted(candidateDocument.sha256(), source.snapshot().base(), runId));
        checks.suites().forEach(suite -> plan.append("  - ").append(suite).append('\n'));
        unchanged(checkout, source);
        byte[] bytes = plan.toString().getBytes(StandardCharsets.UTF_8);
        Files.write(destination, bytes, StandardOpenOption.CREATE_NEW);
        return new Prepared(source.selection().inventory(), candidate.commit(), source.snapshot().base(), sha256(bytes), runId, checks);
    }

    static Result index(Path checkout, Path candidateFile, Path planFile, Path receiptIndex) throws IOException {
        Path destination = externalOutput(checkout, receiptIndex);
        require(!isReceiptName(destination.getFileName().toString()), "RAG index cannot use a Surefire XML name");
        var plan = bind(checkout, candidateFile, planFile);
        require(plan.generated(), "RAG index generation requires a schema 2 plan");
        Path directory = destination.getParent();
        verifyInventory(directory, plan.suites());
        var receipts = receipts(plan, directory, Map.of());
        unchanged(checkout, plan.source());
        var index = new StringBuilder("""
                schema: 1
                planSha256: "%s"
                receipts:
                """.formatted(plan.sha256()));
        receipts.forEach(receipt -> index.append("  ").append(receipt.suite()).append(": \"")
                .append(receipt.sha256()).append("\"\n"));
        Files.writeString(destination, index, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        return result(plan, receipts);
    }

    static Result verify(Path checkout, Path candidateFile, Path planFile, Path receiptIndex) throws IOException {
        var plan = bind(checkout, candidateFile, planFile);
        var index = document(receiptIndex);
        PromotionDocument.keys(index.fields(), Set.of("schema", "planSha256", "receipts"), "RAG receipt index");
        require(Integer.valueOf(1).equals(index.fields().get("schema")), "Unsupported RAG receipt index schema");
        require(plan.sha256().equals(PromotionDocument.text(index.fields(), "planSha256")),
                "RAG receipt index belongs to another exact plan");
        var digests = PromotionDocument.map(index.fields().get("receipts"), "RAG receipt digests");
        require(digests.keySet().equals(Set.copyOf(plan.suites())), "Missing or unexpected receipts for the RAG plan");
        Path directory = receiptIndex.toAbsolutePath().normalize().getParent();
        if (plan.generated()) verifyInventory(directory, plan.suites());
        var receipts = receipts(plan, directory, digests);
        unchanged(checkout, plan.source());
        return result(plan, receipts);
    }

    private static List<Receipt> receipts(BoundPlan plan, Path directory, Map<String,Object> digests) throws IOException {
        String selector = String.join(",", plan.suites());
        var receipts = new ArrayList<Receipt>();
        for (String suite : plan.suites()) {
            receipts.add(readReceipt(plan, directory, digests, selector, suite));
        }
        return List.copyOf(receipts);
    }

    private static Receipt readReceipt(BoundPlan plan, Path directory, Map<String,Object> digests,
                                       String selector, String suite) throws IOException {
        return readReceipt(directory, Map.of("commit", plan.candidate().commit(), "runId", plan.runId(),
                "planSha256", plan.sha256()), digests, selector, suite);
    }

    private static Receipt readReceipt(Path directory, Map<String,String> identity, Map<String,Object> digests,
                                       String selector, String suite) throws IOException {
        byte[] bytes = read(directory.resolve(receiptName(suite)));
        String digest = sha256(bytes);
        if (!digests.isEmpty()) require(digest.equals(PromotionDocument.text(digests, suite)), "RAG receipt digest mismatch: " + suite);
        int cases = GovernancePreflight.verifyRagReceipt(bytes, suite, identity.get("commit"), identity.get("runId"),
                identity.get("planSha256"), selector);
        return new Receipt(suite, digest, cases);
    }

    private static String receiptName(String suite) { return "TEST-" + suite + ".xml"; }

    private static boolean isReceiptName(String name) { return name.startsWith("TEST-") && name.endsWith(".xml"); }

    private static void verifyInventory(Path directory, List<String> suites) throws IOException {
        var expected = suites.stream().map(RagEvidenceReview::receiptName).collect(Collectors.toSet());
        var present = receiptFiles(directory);
        var missing = expected.stream().filter(name -> !present.contains(name)).sorted().toList();
        var extra = present.stream().filter(name -> !expected.contains(name)).sorted().toList();
        require(missing.isEmpty() && extra.isEmpty(), "RAG receipt files differ from plan; missing=" + missing + " unexpected=" + extra);
    }

    private static Set<String> receiptFiles(Path directory) throws IOException {
        try (var files = Files.list(directory)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(RagEvidenceReview::isReceiptName).collect(Collectors.toSet());
        }
    }

    static Map<String,Object> pilot(Path checkout, Path candidateFile, String reviewBase, String runId,
                                    Path planFile, Path receiptDirectory) throws IOException {
        var plan = loadPlan(checkout, candidateFile, planFile);
        var source = plan.source();
        require(plan.generated(), "LangGraph pilot requires a schema 2 RAG plan");
        require(source.snapshot().base().equals(reviewBase) && plan.runId().equals(runId),
                "LangGraph pilot review base or execution ID differs from the plan");
        var selected = RagPlanChecks.select(checkout, plan.candidate().commit(), source.selection().checks());
        return review(checkout, receiptDirectory, source, selected, plan.suites(),
                Map.of("commit", plan.candidate().commit(), "reviewBase", reviewBase, "runId", runId,
                        "buildSha256", plan.candidateSha256(), "planSha256", plan.sha256()));
    }

    static Map<String,Object> review(Path checkout, Path receiptDirectory, Source source, RagPlanChecks selected,
                                     List<String> planned, Map<String,String> identity) throws IOException {
        Path directory = receiptDirectory.toRealPath();
        require(Files.isDirectory(directory) && !directory.startsWith(checkout.toRealPath()),
                "LangGraph pilot needs an external receipt directory");
        var observed = new LinkedHashMap<String,Object>();
        var present = receiptFiles(directory);
        var expected = planned.stream().map(RagEvidenceReview::receiptName).collect(Collectors.toSet());
        if (selected.suites().equals(planned)) {
            String selector = String.join(",", planned);
            for (String suite : planned) {
                String filename = receiptName(suite);
                if (present.contains(filename)) {
                    try {
                        var receipt = readReceipt(directory, identity, Map.of(), selector, suite);
                        observed.put(suite, Map.of("sha256", receipt.sha256(), "cases", receipt.cases()));
                    } catch (IOException rejected) {
                        observed.put(suite, Map.of("error", rejected.getMessage()));
                    }
                }
            }
        }
        unchanged(checkout, source);
        var snapshot = new LinkedHashMap<String,Object>();
        snapshot.put("identity", identity);
        snapshot.put("paths", source.paths());
        snapshot.put("diffChecks", selected.suites());
        snapshot.put("planChecks", planned);
        snapshot.put("separateChecks", selected.separateChecks());
        snapshot.put("requiredUi", PromotionQualification.requiredUi(source.paths()));
        snapshot.put("needsReview", source.selection().inventory().needsReview());
        snapshot.put("receipts", observed);
        snapshot.put("unexpected", present.stream().filter(name -> !expected.contains(name)).sorted().toList());
        return snapshot;
    }

    private static BoundPlan bind(Path checkout, Path candidateFile, Path planFile) throws IOException {
        var plan = loadPlan(checkout, candidateFile, planFile);
        var source = plan.source();
        var suites = plan.suites();
        if (plan.generated()) {
            var checks = RagPlanChecks.select(checkout, plan.candidate().commit(), source.selection().checks());
            require(checks.suites().equals(suites), "Generated RAG plan checks differ from the exact reviewed diff");
        } else {
            for (String suite : suites) {
                String name = suite.substring(suite.lastIndexOf('.') + 1);
                require(source.selection().checks().contains(name), "RAG did not select this verification: " + suite);
                verifyOwner(checkout.resolve("atf-tests/src/test/java"), suite, name);
            }
        }
        return plan;
    }

    private static BoundPlan loadPlan(Path checkout, Path candidateFile, Path planFile) throws IOException {
        var candidateDocument = document(candidateFile);
        var candidate = candidate(candidateDocument.fields());
        var plan = document(planFile);
        PromotionDocument.keys(plan.fields(), Set.of("schema", "candidateReceiptSha256", "reviewBase", "runId", "checks"), "RAG plan");
        boolean generated = Integer.valueOf(2).equals(plan.fields().get("schema"));
        require(generated || Integer.valueOf(1).equals(plan.fields().get("schema")), "Unsupported RAG plan schema");
        require(candidateDocument.sha256().equals(PromotionDocument.text(plan.fields(), "candidateReceiptSha256")),
                "RAG plan belongs to another candidate receipt");
        String base = PromotionDocument.text(plan.fields(), "reviewBase");
        String runId = PromotionDocument.text(plan.fields(), "runId");
        checkRunId(runId);
        var suites = suites(plan.fields().get("checks"));
        var source = source(checkout, candidate, base);
        return new BoundPlan(candidate, candidateDocument.sha256(), source, plan.sha256(), runId, suites, generated);
    }

    record Source(GitTestChanges.Snapshot snapshot, List<String> paths, ReleaseRag.Selection selection) { }
    private record BoundPlan(ReleaseEvidence.Candidate candidate, String candidateSha256, Source source, String sha256,
                             String runId, List<String> suites, boolean generated) { }

    private static Source source(Path checkout, ReleaseEvidence.Candidate candidate, String base) throws IOException {
        var snapshot = GitTestChanges.read(checkout, base);
        require(snapshot.clean() && snapshot.head().equals(candidate.commit()) && !snapshot.base().equals(snapshot.head()),
                "RAG evidence needs the clean candidate source and a distinct reviewed ancestor");
        return source(checkout, snapshot);
    }

    static Source source(Path checkout, GitTestChanges.Snapshot snapshot) throws IOException {
        var paths = GitTestChanges.changedPaths(checkout, snapshot.base(), snapshot.head());
        return new Source(snapshot, paths, ReleaseRag.select(checkout, paths));
    }

    private static Result result(BoundPlan plan, List<Receipt> receipts) {
        var source = plan.source();
        return new Result(source.selection().inventory(), plan.candidate(), plan.candidateSha256(), source.snapshot().base(),
                plan.sha256(), plan.runId(), receipts);
    }

    static void unchanged(Path checkout, Source source) throws IOException {
        require(source.snapshot().equals(GitTestChanges.read(checkout, source.snapshot().base())),
                "Reviewed source changed during RAG evidence verification");
    }

    static Path externalOutput(Path checkout, Path output) throws IOException {
        Path absolute = output.toAbsolutePath().normalize();
        require(absolute.getParent() != null, "RAG output needs an existing external parent directory");
        Path parent = absolute.getParent().toRealPath();
        require(Files.isDirectory(parent) && !parent.startsWith(checkout.toRealPath()),
                "RAG output must be outside the reviewed checkout");
        Path destination = parent.resolve(absolute.getFileName());
        require(!Files.exists(destination, LinkOption.NOFOLLOW_LINKS), "RAG output already exists: " + destination);
        return destination;
    }

    static void checkRunId(String runId) throws IOException {
        require(runId.matches("[a-f0-9]{32}"), "RAG plan needs a 32-character execution ID");
    }

    private static void verifyOwner(Path sources, String suite, String simpleName) throws IOException {
        Path source = sources.resolve(suite.replace('.', '/') + ".java");
        require(Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS), "Missing JVM verification source: " + suite);
        try (var names = Files.find(sources, Integer.MAX_VALUE, (file, attributes) ->
                attributes.isRegularFile() && file.getFileName().toString().equals(simpleName + ".java"))) {
            require(names.limit(2).count() == 1, "Ambiguous RAG verification source: " + simpleName);
        }
    }

    private static List<String> suites(Object value) throws IOException {
        require(value instanceof List<?> list && !list.isEmpty(), "RAG plan needs an explicit verification list");
        var unique = new HashSet<String>();
        var result = new ArrayList<String>();
        for (Object item : (List<?>) value) {
            require(item instanceof String suite && suite.matches(RagPlanChecks.JVM_CLASS),
                    "RAG evidence requires fully qualified Chess JUnit class names");
            String suite = (String) item;
            require(unique.add(suite), "Duplicate RAG verification: " + suite);
            result.add(suite);
        }
        return List.copyOf(result);
    }

    private static ReleaseEvidence.Candidate candidate(Map<String,Object> fields) throws IOException {
        Object size = fields.get("apkBytes");
        require((size instanceof Integer || size instanceof Long) && ((Number) size).longValue() > 0,
                "Invalid APK size in the candidate receipt");
        return new ReleaseEvidence.Candidate(PromotionDocument.text(fields, "version"),
                PromotionDocument.text(fields, "sourceCommit"), ((Number) size).longValue(),
                PromotionDocument.text(fields, "apkSha256"));
    }

    record Document(Map<String,Object> fields, String sha256) { }

    static Document document(Path file) throws IOException {
        byte[] bytes = read(file);
        String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        return new Document(PromotionDocument.parse(text, file.toString()), sha256(bytes));
    }

    private static byte[] read(Path file) throws IOException {
        require(Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS), "Missing or linked RAG evidence: " + file);
        try (var stream = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            byte[] bytes = stream.readNBytes(MAX_BYTES + 1);
            require(bytes.length <= MAX_BYTES, "Oversized RAG evidence: " + file);
            return bytes;
        }
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
