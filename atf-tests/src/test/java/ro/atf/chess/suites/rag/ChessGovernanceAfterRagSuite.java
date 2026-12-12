package ro.atf.chess.suites.rag;

import atf.testkit.scope.TestRunScope;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.ExcludeTags;
import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/** Supplement to the authenticated documentation receipt in the opt-in RAG run. */
@Suite
@SelectPackages("ro.atf.chess")
@IncludeClassNamePatterns("^[^$]+Test$")
@IncludeEngines("junit-jupiter")
@IncludeTags("component & governance")
@ExcludeTags("rag-shared-documentation")
@ConfigurationParameter(key = TestRunScope.CONFIGURATION_PARAMETER, value = "suite")
@ConfigurationParameter(key = "chess.suite", value = "ChessGovernanceAfterRagSuite")
public class ChessGovernanceAfterRagSuite { }
