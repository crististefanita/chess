package ro.atf.chess.governance.coverage;

import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.match.storage.MatchStore;
import atf.governance.xml.XmlDocuments;
import atf.testkit.AtfComponentTest;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;
import javax.xml.xpath.XPathFactory;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class MatchStoreCoverageGovernanceTest {
    private static final NamespaceContext POM = new NamespaceContext() {
        private final Map<String, String> bindings = Map.of("m", "http://maven.apache.org/POM/4.0.0",
                "xml", XMLConstants.XML_NS_URI, "xmlns", XMLConstants.XMLNS_ATTRIBUTE_NS_URI);
        @Override public String getNamespaceURI(String prefix) { return bindings.getOrDefault(prefix, XMLConstants.NULL_NS_URI); }
        @Override public String getPrefix(String uri) { var prefixes = getPrefixes(uri); return prefixes.hasNext() ? prefixes.next() : null; }
        @Override public Iterator<String> getPrefixes(String uri) {
            return bindings.entrySet().stream().filter(entry -> entry.getValue().equals(uri)).map(Map.Entry::getKey).iterator();
        }
    };

    @Test void checkedInProfileKeepsThePersistenceMeasureOptInAndOwned(Checks check) throws Exception {
        var pom = XmlDocuments.parse(ProjectRoot.locate().resolve("atf-tests/pom.xml"), XmlDocuments.DtdPolicy.REJECT);
        var xpath = XPathFactory.newInstance().newXPath();
        xpath.setNamespaceContext(POM);
        String plugin = "/m:project/m:build/m:plugins/m:plugin[m:artifactId='maven-surefire-plugin']/m:configuration";
        String profile = "/m:project/m:profiles/m:profile[m:id='coverage-audit']";
        String plugins = profile + "/m:build/m:plugins/m:plugin";
        String goals = plugins + "[m:artifactId='jacoco-maven-plugin']/m:executions/m:execution";
        String agent = goals + "[m:goals/m:goal='prepare-agent']/m:configuration";
        String report = goals + "[m:goals/m:goal='report']/m:configuration";
        String checkGoal = goals + "[m:goals/m:goal='check']/m:configuration";
        String fork = plugins + "[m:artifactId='maven-surefire-plugin']/m:configuration";

        check.same("The default Surefire suite remains independent of the measurement",
                List.of("**/ChessJvmSuite.java", "", "0"), List.of(xpath.evaluate(plugin + "/m:includes/m:include", pom),
                        xpath.evaluate(plugin + "/m:argLine", pom), xpath.evaluate("count(" + profile + "/m:activation)", pom)));
        check.same("The persistence audit includes only the explicit reanalysis test from the engine contract suite",
                String.join(",", "MatchStoreTest", "MatchLedgerReviewTest", "MatchStoreRecoveryTest",
                        "StockfishReviewPersistenceComponentTest",
                        "ExternalEngineAnalysisTest#explicitReanalysisPreservesTheArchiveAndRollsBackOnFailure",
                        "ReviewJournalComponentTest", "ReviewIncrementalPersistenceComponentTest"),
                xpath.evaluate(profile + "/m:properties/m:chess.coverage.tests", pom));
        check.same("Agent and report share one class selection while the gate is pinned to MatchStore",
                List.of("MatchStore", "ro.atf.chess.*.${chess.coverage.subject}",
                        "ro/atf/chess/**/${chess.coverage.subject}.class", MatchStore.class.getName().replace('.', '/') + ".class"),
                List.of(xpath.evaluate(profile + "/m:properties/m:chess.coverage.subject", pom),
                        xpath.evaluate(agent + "/m:includes/m:include", pom), xpath.evaluate(report + "/m:includes/m:include", pom),
                        xpath.evaluate(checkGoal + "/m:includes/m:include", pom)));
        check.same("Each inclusion has exactly one entry",
                List.of("1", "1", "1"), List.of(xpath.evaluate("count(" + agent + "/m:includes/m:include)", pom),
                        xpath.evaluate("count(" + report + "/m:includes/m:include)", pom),
                        xpath.evaluate("count(" + checkGoal + "/m:includes/m:include)", pom)));
        check.same("The profile starts one fresh execution file for all coverage goals",
                List.of("${project.build.directory}/coverage/jacoco.exec", "${chess.coverage.data}",
                        "${chess.coverage.data}", "${chess.coverage.data}", "false"),
                List.of(xpath.evaluate(profile + "/m:properties/m:chess.coverage.data", pom), xpath.evaluate(agent + "/m:destFile", pom),
                        xpath.evaluate(report + "/m:dataFile", pom), xpath.evaluate(checkGoal + "/m:dataFile", pom),
                        xpath.evaluate(agent + "/m:append", pom)));
        check.same("A focused report can use a separate directory and defaults to the established location",
                List.of("${project.build.directory}/coverage/report", "${chess.coverage.report}"),
                List.of(xpath.evaluate(profile + "/m:properties/m:chess.coverage.report", pom),
                        xpath.evaluate(report + "/m:outputDirectory", pom)));
        String limits = checkGoal + "/m:rules/m:rule[m:element='CLASS']/m:limits/m:limit[m:value='COVEREDCOUNT']";
        check.same("Verification fails below either measured MatchStore baseline",
                List.of("true", "167", "168"), List.of(xpath.evaluate(checkGoal + "/m:haltOnFailure", pom),
                        xpath.evaluate(limits + "[m:counter='BRANCH']/m:minimum", pom),
                        xpath.evaluate(limits + "[m:counter='LINE']/m:minimum", pom)));
        check.same("A single reused fork receives the late agent, caller flags and exact selector",
                List.of("1", "true", "chess.coverage.agent", "@{chess.coverage.agent} ${argLine}", "${chess.coverage.tests}", "true"),
                List.of(xpath.evaluate(fork + "/m:forkCount", pom), xpath.evaluate(fork + "/m:reuseForks", pom),
                        xpath.evaluate(agent + "/m:propertyName", pom), xpath.evaluate(fork + "/m:argLine", pom), xpath.evaluate(fork + "/m:test", pom),
                        xpath.evaluate(fork + "/m:failIfNoSpecifiedTests", pom)));
    }
}
