package ro.atf.chess.suites;

import atf.testkit.scope.TestRunScope;
import org.junit.platform.suite.api.*;

/** Offline anchor selection and raw-game replay; no Android execution or strength promise. */
@Suite @SelectPackages("ro.atf.chess") @IncludeEngines("junit-jupiter")
@IncludeClassNamePatterns("^.*\\.(AnchorCalibrationPolicyTest|AnchorCalibrationEvidenceTest|AiProfileRatingTest|LiteCalibrationPolicyTest)$")
@ConfigurationParameter(key=TestRunScope.CONFIGURATION_PARAMETER,value="suite")
@ConfigurationParameter(key="chess.suite",value="AnchorCalibrationSuite")
public class AnchorCalibrationSuite { }
