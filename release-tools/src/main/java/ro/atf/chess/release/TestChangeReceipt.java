package ro.atf.chess.release;

import atf.governance.reports.NativeXmlReports;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

final class TestChangeReceipt {
    private static final String CASE = "verifiesReviewedChanges(Checks)";

    private TestChangeReceipt() { }

    static void verify(Element suite, GitTestChanges.Snapshot snapshot) throws IOException {
        var cases = NativeXmlReports.children(suite, "testcase");
        if (cases.size() != 1) throw new IOException("TestChangeReview receipt did not pass exactly one case");
        Element proof = cases.getFirst();
        String marker = "J7_TEST_CHANGES " + snapshot.base() + " " + snapshot.head();
        var markers = new ArrayList<String>();
        for (Element output : NativeXmlReports.children(proof, "system-out")) {
            output.getTextContent().lines().filter(line -> line.startsWith("J7_TEST_CHANGES ")).forEach(markers::add);
        }
        if (!proof.getAttribute("name").equals(CASE) || !markers.equals(List.of(marker))) {
            throw new IOException("TestChangeReview belongs to another Git base or candidate, or has no verified result");
        }
    }
}
