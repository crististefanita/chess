package ro.atf.chess.release.qualification;

import atf.governance.reports.NativeXmlReports;
import atf.governance.xml.XmlDocuments;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.w3c.dom.Element;

/** Admission of actual governance executions, independent of historical archive readers. */
public final class GovernancePreflight {
    public static final List<String> SUITES = List.of("DocumentationGovernanceTest", "ReleaseGovernanceTest", "ExtentGovernanceTest");

    private static final Map<String, String> RECEIPT_CLASSES = Map.of(
            "DocumentationGovernanceTest", "ro.atf.chess.governance.documentation.DocumentationGovernanceTest",
            "ReleaseGovernanceTest", "ro.atf.chess.release.policy.ReleaseGovernanceTest",
            "ExtentGovernanceTest", "ro.atf.chess.governance.audit.ExtentGovernanceTest",
            "TestChangeReview", "ro.atf.chess.release.changes.TestChangeReview");

    private GovernancePreflight() { }

    public static String receiptClass(String selector) throws IOException {
        String suite = RECEIPT_CLASSES.get(selector);
        require(suite != null, "Unknown governance receipt owner: " + selector);
        return suite;
    }

    public static void verify(Path reports, String commit, String runId, List<String> suites) throws IOException {
        require(commit != null && commit.matches("[a-f0-9]{40}") && runId != null && runId.matches("[a-f0-9]{32}"),
                "Declare the expected preflight commit and 32-character execution ID");
        require(Files.isDirectory(reports, LinkOption.NOFOLLOW_LINKS), "Missing governance receipt directory");
        try {
            for (String name : suites) {
                String suite = receiptClass(name);
                Path file = reports.resolve("TEST-" + suite + ".xml");
                require(Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS), "Missing governance receipt: " + name);
                verifySuite(NativeXmlReports.root(file, "testsuite"), suite, name, commit, runId);
            }
        } catch (NativeXmlReports.InvalidReport invalid) {
            throw new IOException("Cannot read governance receipts", invalid);
        }
    }

    public static int verifyRagReceipt(byte[] bytes, String suite, String commit, String runId, String planSha256,
                                String selector) throws IOException {
        try {
            var result = XmlDocuments.parse(bytes, XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
            int cases = verifySuite(result, suite, suite, commit, runId);
            require(property(result, "chess.rag.planSha256").equals(planSha256),
                    "RAG execution receipt belongs to another exact plan: " + suite);
            require(property(result, "test").equals(selector),
                    "RAG execution did not select the whole planned suite list: " + suite);
            return cases;
        } catch (NativeXmlReports.InvalidReport invalid) {
            throw new IOException("Cannot read RAG receipt: " + suite, invalid);
        }
    }

    public static Element verifyReport(byte[] bytes, String name, String commit, String runId, String selector) throws IOException {
        try {
            var suite = XmlDocuments.parse(bytes, XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
            verifySuite(suite, receiptClass(name), name, commit, runId);
            require(property(suite, "test").equals(selector), "Wrong preflight selector: " + name);
            return suite;
        } catch (NativeXmlReports.InvalidReport invalid) {
            throw new IOException("Cannot read governance receipt: " + name, invalid);
        }
    }

    private static int verifySuite(Element result, String suite, String name, String commit, String runId) throws IOException {
        require(result.getTagName().equals("testsuite") && result.getAttribute("name").equals(suite),
                "Wrong governance suite: " + name);
        require(property(result, "chess.preflight.commit").equals(commit)
                        && property(result, "chess.preflight.runId").equals(runId),
                "Governance receipt belongs to another source or run: " + name);
        List<Element> cases = children(result, "testcase");
        require(!cases.isEmpty() && result.getAttribute("tests").equals(Integer.toString(cases.size()))
                        && result.getElementsByTagName("testcase").getLength() == cases.size(),
                "Governance receipt has no real cases or a false count: " + name);
        for (String failure : List.of("failure", "error", "skipped")) {
            String counter = failure.equals("failure") ? "failures" : failure.equals("error") ? "errors" : "skipped";
            require(result.getAttribute(counter).equals("0") && result.getElementsByTagName(failure).getLength() == 0,
                    "Governance execution contains " + failure + ": " + name);
        }
        var names = new HashSet<String>();
        for (Element test : cases) {
            require(test.getAttribute("classname").equals(suite) && !test.getAttribute("name").isBlank()
                            && names.add(test.getAttribute("name")),
                    "Wrong, empty or duplicate governance testcase: " + name);
        }
        return cases.size();
    }

    private static String property(Element result, String name) throws IOException {
        var properties = children(result, "properties");
        require(properties.size() == 1, "Missing or duplicate governance properties");
        var values = children(properties.getFirst(), "property").stream()
                .filter(item -> item.getAttribute("name").equals(name)).toList();
        require(values.size() == 1, "Missing or duplicate governance identity: " + name);
        return values.getFirst().getAttribute("value");
    }

    private static List<Element> children(Element parent, String tag) throws IOException {
        return NativeXmlReports.children(parent, tag);
    }

    private static void require(boolean condition, String reason) throws IOException {
        if (!condition) throw new IOException(reason);
    }
}
