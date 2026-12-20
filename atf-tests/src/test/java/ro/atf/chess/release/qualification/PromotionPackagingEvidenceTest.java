package ro.atf.chess.release.qualification;

import ro.atf.chess.release.rag.RagRouteCatalog;
import atf.testkit.AtfComponentTest;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class PromotionPackagingEvidenceTest {
    @Test
    void requiresEvidenceFromThePlatformWhosePackagingChanged(Checks check) {
        check.same("The Web build entry point requires a browser receipt", List.of("web-compact"),
                PromotionQualification.requiredUi(List.of("web/tools/Build-ChessWeb.ps1")));
        check.same("A diff removing the previous build entry still requires a browser receipt", List.of("web-compact"),
                PromotionQualification.requiredUi(List.of("web/Build-ChessWeb.ps1")));
        check.same("The Android manifest requires analysis and replay receipts",
                List.of("analysis-compact", "replay-compact"),
                PromotionQualification.requiredUi(List.of("android/app/src/main/AndroidManifest.xml")));
    }

    @Test
    void routesPackagingAndAutomationToTheirEvidenceOwners(Checks check) {
        for (String path : List.of("web/tools/Build-ChessWeb.ps1", "web/Build-ChessWeb.ps1",
                "android/app/src/main/AndroidManifest.xml")) {
            check.same("The packaging input reaches the UI promotion guide: " + path, true,
                    RagRouteCatalog.ROUTES.stream().anyMatch(route -> route.topic() == RagRouteCatalog.Topic.PROMOTION_SCOPE
                            && route.matches(path)));
        }
        check.same("Component automation reaches the JVM suite guide", true,
                RagRouteCatalog.ROUTES.stream().anyMatch(route -> route.topic() == RagRouteCatalog.Topic.JVM_SUITES
                        && route.matches(".github/workflows/chess-components.yml")));
    }

    @Test
    void keepsPublicationAndTestInputsOutsideSupplementalUiScope(Checks check) {
        check.same("A delivery request or instrumentation manifest does not change packaged UI", List.of(),
                PromotionQualification.requiredUi(List.of("web/publication.request", "web/scripts/deploy-pages.mjs",
                        "android/app/src/androidTest/AndroidManifest.xml", ".github/workflows/chess-components.yml")));
    }
}
