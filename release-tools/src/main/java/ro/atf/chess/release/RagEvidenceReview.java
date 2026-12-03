package ro.atf.chess.release;

import static ro.atf.chess.release.PromotionDocument.require;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Binds advisory guidance to identified JVM receipts. Release admission remains with ReleaseGate. */
final class RagEvidenceReview {
    private static final int MAX_BYTES = 8 * 1024 * 1024;

    private RagEvidenceReview() { }

    record Receipt(String suite, String sha256, int cases) { }
    record Result(ReleaseRag.Inventory guidance, ReleaseEvidence.Candidate candidate, String candidateReceiptSha256,
                  String reviewBase, String planSha256, String runId, List<Receipt> receipts) {
        Result {
            receipts = List.copyOf(receipts);
        }
    }

    static Result verify(Path checkout, Path candidateFile, Path planFile, Path receiptIndex) throws IOException {
        var candidateDocument = document(candidateFile);
        var candidate = candidate(candidateDocument.fields());
        var plan = document(planFile);
        keys(plan.fields(), Set.of("schema", "candidateReceiptSha256", "reviewBase", "runId", "checks"), "RAG plan");
        require(candidateDocument.sha256().equals(PromotionDocument.text(plan.fields(), "candidateReceiptSha256")),
                "RAG plan belongs to another candidate receipt");
        String base = PromotionDocument.text(plan.fields(), "reviewBase");
        String runId = PromotionDocument.text(plan.fields(), "runId");
        require(runId.matches("[a-f0-9]{32}"), "RAG plan needs a 32-character execution ID");
        var suites = suites(plan.fields().get("checks"));
        String selector = String.join(",", suites);
        var index = document(receiptIndex);
        keys(index.fields(), Set.of("schema", "planSha256", "receipts"), "RAG receipt index");
        require(plan.sha256().equals(PromotionDocument.text(index.fields(), "planSha256")),
                "RAG receipt index belongs to another exact plan");
        var digests = PromotionDocument.map(index.fields().get("receipts"), "RAG receipt digests");
        require(digests.keySet().equals(Set.copyOf(suites)), "Missing or unexpected receipts for the RAG plan");

        var before = GitTestChanges.read(checkout, base);
        require(before.clean() && before.head().equals(candidate.commit()) && !before.base().equals(before.head()),
                "RAG evidence needs the clean candidate source and a distinct reviewed ancestor");
        var selection = ReleaseRag.select(checkout, GitTestChanges.changedPaths(checkout, before.base(), before.head()));
        var receipts = new ArrayList<Receipt>();
        Path directory = receiptIndex.toAbsolutePath().normalize().getParent();
        for (String suite : suites) {
            String name = suite.substring(suite.lastIndexOf('.') + 1);
            require(selection.checks().contains(name), "RAG did not select this verification: " + suite);
            verifyOwner(checkout.resolve("atf-tests/src/test/java"), suite, name);
            byte[] bytes = read(directory.resolve("TEST-" + suite + ".xml"));
            String digest = sha256(bytes);
            require(digest.equals(PromotionDocument.text(digests, suite)), "RAG receipt digest mismatch: " + suite);
            int cases = GovernancePreflight.verifyRagReceipt(bytes, suite, candidate.commit(), runId, plan.sha256(), selector);
            receipts.add(new Receipt(suite, digest, cases));
        }
        require(before.equals(GitTestChanges.read(checkout, base)), "Reviewed source changed during RAG evidence verification");
        return new Result(selection.inventory(), candidate, candidateDocument.sha256(), before.base(),
                plan.sha256(), runId, receipts);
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
            require(item instanceof String suite && suite.matches("ro\\.atf\\.chess(?:\\.[a-z][a-z0-9_]*)*\\.[A-Z][A-Za-z0-9_]*"),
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

    private static void keys(Map<String,Object> fields, Set<String> expected, String label) throws IOException {
        PromotionDocument.keys(fields, expected, label);
        require(Integer.valueOf(1).equals(fields.get("schema")), "Unsupported " + label + " schema");
    }

    private record Document(Map<String,Object> fields, String sha256) { }

    private static Document document(Path file) throws IOException {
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

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
