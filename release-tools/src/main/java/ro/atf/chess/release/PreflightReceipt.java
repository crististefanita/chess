package ro.atf.chess.release;

import ro.atf.chess.release.qualification.GovernancePreflight;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/** Binds the original XML bytes from the selected launch to its candidate and review base. */
final class PreflightReceipt {
    static final List<String> SUITES = List.of("DocumentationGovernanceTest", "ReleaseGovernanceTest",
            "ExtentGovernanceTest", "TestChangeReview");
    static final String SELECTOR = String.join(",", SUITES);
    private static final String RECEIPT = "preflight-receipt.txt";

    private PreflightReceipt() { }

    static void admit(Path reports, GitTestChanges.Snapshot snapshot, String run, boolean record) throws IOException {
        if (run == null || !run.matches("[a-f0-9]{32}")) {
            throw new IOException("Declare the expected 32-character preflight execution ID");
        }
        Path receipt = reports.resolve(RECEIPT);
        List<String> expected = List.of("J7_PREFLIGHT 1", "candidate=" + snapshot.head(), "base=" + snapshot.base(),
                "runId=" + run, "selector=" + SELECTOR);
        if (!record && !Files.isRegularFile(receipt, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Missing preflight run receipt: " + RECEIPT);
        }
        List<String> recorded = record ? List.of() : Files.readAllLines(receipt);
        if (!record && (recorded.size() != expected.size() + SUITES.size()
                || !recorded.subList(0, expected.size()).equals(expected))) {
            throw new IOException("Preflight receipt belongs to another candidate, review base, run or selection");
        }

        var entries = new ArrayList<>(expected);
        for (String name : SUITES) {
            String filename = "TEST-" + GovernancePreflight.receiptClass(name) + ".xml";
            Path file = reports.resolve(filename);
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Missing governance receipt: " + name);
            }
            byte[] xml = Files.readAllBytes(file);
            String entry = filename + "=" + digest(xml);
            if (!record && !recorded.get(entries.size()).equals(entry)) {
                throw new IOException("Governance report differs from the preflight run receipt: " + name);
            }
            entries.add(entry);
            var suite = GovernancePreflight.verifyReport(xml, name, snapshot.head(), run, SELECTOR);
            if (name.equals("TestChangeReview")) TestChangeReceipt.verify(suite, snapshot);
        }
        if (record) Files.writeString(receipt, String.join("\n", entries) + "\n", StandardOpenOption.CREATE_NEW);
    }

    private static String digest(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
