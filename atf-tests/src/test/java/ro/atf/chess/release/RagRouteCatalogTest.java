package ro.atf.chess.release;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class RagRouteCatalogTest {
    @Test void allTopicsRenderTheirEditionText(Checks check) {
        for (var topic : RagRouteCatalog.Topic.values()) {
            var wording = RagEditionText.wording(topic);
            String guidance = topic.render(wording.template());
            check.same(topic.name() + " names a heading", true, wording.heading().matches("#{1,6} .+"));
            check.same(topic.name() + " has rendered verification guidance", true,
                    !guidance.isBlank() && !guidance.contains("{}"));
        }
    }

    @Test void aMissingOrExtraPlaceholderCannotChangeVerification(Checks check) {
        var topic = RagRouteCatalog.Topic.TEST_CHANGE_REVIEW;
        check.rejects("Missing verification identifiers fail closed", IllegalArgumentException.class,
                () -> topic.render("{}"));
        check.rejects("Extra verification placeholders fail closed", IllegalArgumentException.class,
                () -> topic.render("{} {} {}"));
        check.same("The review keeps both commands in catalog order",
                "TestChangeReview / ReleaseGate preflight", topic.render("{} / {}"));
    }

    @Test void ownersAndExecutableArgumentsComeFromTheSharedCatalog(Checks check) {
        var review = RagRouteCatalog.Topic.GAME_REVIEW;
        check.same("Game analysis keeps its testing guide owner", "docs/testing/README.md", review.document());
        check.same("The review preserves test order and native flags",
                "GameReviewTest|GameReviewTimelineTest|GameReviewLayoutTest|GameReviewGraphLayoutTest|GameReviewGovernanceTest|MatchStoreTest|BoardSanity -Distribution -GameReviewOnly",
                review.render("{}|{}|{}|{}|{}|{}|{}"));
        check.same("The Stockfish verification keeps the pinned invocation",
                "ChessWebStockfishTransportTest|node --test web/tests/stockfish/stockfish*.test.mjs",
                RagRouteCatalog.Topic.WEB_STOCKFISH.render("{}|{}"));
        check.same("The promotion hint keeps the complete qualification command",
                "UiPromotionGateTest|ReleaseGate qualification",
                RagRouteCatalog.Topic.PROMOTION_QUALIFICATION.render("{}|{}"));
    }
}
