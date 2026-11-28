package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import java.util.stream.Collectors;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class CalibrationSuiteSelectionTest {
    @Test void measurementImportsStayExplicitWhileReleaseComponentsRetainProductContracts(Checks c) {
        var launcher = LauncherFactory.create();
        var plan = launcher.discover(LauncherDiscoveryRequestBuilder.request().selectors(selectClass(
                ro.atf.chess.suites.ChessComponentSuite.class)).build());
        var owners = plan.getRoots().stream().flatMap(root -> plan.getDescendants(root).stream())
                .flatMap(test -> test.getSource().stream()).filter(MethodSource.class::isInstance)
                .map(MethodSource.class::cast).map(MethodSource::getClassName).collect(Collectors.toSet());
        for (String required : new String[]{"StockfishOpponentModeComponentTest", "StockfishCoachingComponentTest", "AndroidOpponentEvidenceTest", "AiProfileRatingTest"})
            c.same("Release components retain product contract " + required, true, owners.contains("ro.atf.chess." + required));
        for (Class<?> measured : new Class<?>[]{FourProfileEvidenceTest.class, FourProfileQualityGoalsTest.class, LiteLeagueEvidenceTest.class}) {
            c.same("Campaign import is explicitly classified: " + measured.getSimpleName(), "benchmark",
                    measured.getAnnotation(org.junit.jupiter.api.Tag.class).value());
            c.same("Missing optional collection cannot silently skip release components: " + measured.getSimpleName(), false,
                    owners.contains(measured.getName()));
            var explicit = launcher.discover(LauncherDiscoveryRequestBuilder.request().selectors(selectClass(measured)).build());
            c.same("The original measured class remains directly discoverable: " + measured.getSimpleName(), true,
                    explicit.getRoots().stream().flatMap(root -> explicit.getDescendants(root).stream()).anyMatch(test -> test.isTest()));
        }
    }
}
