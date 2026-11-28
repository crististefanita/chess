package ro.atf.chess.suites;

import atf.testkit.scope.TestRunScope;
import org.junit.platform.suite.api.*;

/** One offline evidence suite for opponent identity, rating mathematics, catalog and original receipts. */
@Suite
@SelectPackages("ro.atf.chess")
@IncludeEngines("junit-jupiter")
@IncludeClassNamePatterns("^.*\\.(StockfishOpponentModeComponentTest|StockfishCoachingComponentTest|StockfishNativeTransportTest|AndroidStockfishCoachingTest|ChessWebStockfishTransportTest|AiProfileRatingTest|AiProfileEvidenceTest|FourProfileEvidenceTest|NativeCatalogCollectorTest|QuestCatalogTest|MateInTwoCatalogTest|MateInThreeCatalogTest|TacticsCatalogTest)$")
@ConfigurationParameter(key=TestRunScope.CONFIGURATION_PARAMETER,value="suite")
@ConfigurationParameter(key="chess.suite",value="FourProfileCalibrationSuite")
public class FourProfileCalibrationSuite { }
