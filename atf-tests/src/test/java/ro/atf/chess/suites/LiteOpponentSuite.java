package ro.atf.chess.suites;

import atf.testkit.scope.TestRunScope;
import org.junit.platform.suite.api.*;

/** Decision contracts, strict coaching, real compiled Web and optional original league replay. */
@Suite
@SelectPackages("ro.atf.chess")
@IncludeEngines("junit-jupiter")
@IncludeClassNamePatterns("^.*\\.(StockfishOpponentModeComponentTest|StockfishCoachingComponentTest|ExternalEngineAnalysisTest|AndroidStockfishCoachingTest|ChessWebStockfishTransportTest|AiProfileRatingTest|LiteCalibrationPolicyTest|LiteLeagueEvidenceTest|ExtentGovernanceTest)$")
@ConfigurationParameter(key=TestRunScope.CONFIGURATION_PARAMETER,value="suite")
@ConfigurationParameter(key="chess.suite",value="LiteOpponentSuite")
public class LiteOpponentSuite { }
