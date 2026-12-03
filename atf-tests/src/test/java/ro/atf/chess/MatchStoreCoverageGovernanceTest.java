package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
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
    @Test void checkedInProfileKeepsThePersistenceMeasureOptInAndOwned(Checks check) throws Exception {
        var parser = DocumentBuilderFactory.newDefaultInstance();
        parser.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var pom = parser.newDocumentBuilder().parse(ProjectRoot.locate().resolve("atf-tests/pom.xml").toFile());
        var xpath = XPathFactory.newInstance().newXPath();
        String plugin = "/project/build/plugins/plugin[artifactId='maven-surefire-plugin']/configuration";
        String profile = "/project/profiles/profile[id='coverage-audit']";
        String plugins = profile + "/build/plugins/plugin";
        String agent = plugins + "[artifactId='jacoco-maven-plugin']/executions/execution[goals/goal='prepare-agent']/configuration";
        String report = plugins + "[artifactId='jacoco-maven-plugin']/executions/execution[goals/goal='report']/configuration";
        String checkGoal = plugins + "[artifactId='jacoco-maven-plugin']/executions/execution[goals/goal='check']/configuration";
        String fork = plugins + "[artifactId='maven-surefire-plugin']/configuration";

        check.same("The default Surefire suite remains independent of the measurement",
                List.of("**/ChessJvmSuite.java", "", "0"), List.of(xpath.evaluate(plugin + "/includes/include", pom),
                        xpath.evaluate(plugin + "/argLine", pom), xpath.evaluate("count(" + profile + "/activation)", pom)));
        check.same("The selected persistence cohort includes the existing contracts and direct recovery tests",
                "MatchStoreTest,MatchLedgerReviewTest,MatchStoreRecoveryTest",
                xpath.evaluate(profile + "/properties/chess.coverage.tests", pom));
        check.same("Agent, report and gate measure the exact same outer production class",
                List.of("ro.atf.chess.MatchStore", "ro/atf/chess/MatchStore.class", "ro/atf/chess/MatchStore.class"),
                List.of(xpath.evaluate(agent + "/includes/include", pom), xpath.evaluate(report + "/includes/include", pom),
                        xpath.evaluate(checkGoal + "/includes/include", pom)));
        check.same("Each inclusion has exactly one entry",
                List.of("1", "1", "1"), List.of(xpath.evaluate("count(" + agent + "/includes/include)", pom),
                        xpath.evaluate("count(" + report + "/includes/include)", pom),
                        xpath.evaluate("count(" + checkGoal + "/includes/include)", pom)));
        check.same("The profile starts one fresh execution file for all coverage goals",
                List.of("${project.build.directory}/coverage/jacoco.exec", "${chess.coverage.data}",
                        "${chess.coverage.data}", "${chess.coverage.data}", "false"),
                List.of(xpath.evaluate(profile + "/properties/chess.coverage.data", pom), xpath.evaluate(agent + "/destFile", pom),
                        xpath.evaluate(report + "/dataFile", pom), xpath.evaluate(checkGoal + "/dataFile", pom),
                        xpath.evaluate(agent + "/append", pom)));
        String limits = checkGoal + "/rules/rule[element='CLASS']/limits/limit[value='COVEREDCOUNT']";
        check.same("Verification fails below either measured MatchStore baseline",
                List.of("true", "167", "168"), List.of(xpath.evaluate(checkGoal + "/haltOnFailure", pom),
                        xpath.evaluate(limits + "[counter='BRANCH']/minimum", pom),
                        xpath.evaluate(limits + "[counter='LINE']/minimum", pom)));
        check.same("A single reused fork receives the late agent, caller flags and exact selector",
                List.of("1", "true", "chess.coverage.agent", "@{chess.coverage.agent} ${argLine}", "${chess.coverage.tests}", "true"),
                List.of(xpath.evaluate(fork + "/forkCount", pom), xpath.evaluate(fork + "/reuseForks", pom),
                        xpath.evaluate(agent + "/propertyName", pom), xpath.evaluate(fork + "/argLine", pom), xpath.evaluate(fork + "/test", pom),
                        xpath.evaluate(fork + "/failIfNoSpecifiedTests", pom)));
    }
}
