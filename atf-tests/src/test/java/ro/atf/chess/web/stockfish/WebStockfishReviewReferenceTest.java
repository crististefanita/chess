package ro.atf.chess.web.stockfish;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysisTest;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.review.GameReview;
import atf.reporting.contract.AtfAssertion;
import atf.testkit.AtfComponentTest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis.Line;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis.Review;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis.ReviewedTurn;
import ro.atf.chess.web.stockfish.WebStockfishReviewReference.Request;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class WebStockfishReviewReferenceTest {
    @Test void preservesTheExactBatchesAndRatingMode(Checks check) {
        var match = ExternalEngineAnalysisTest.game("e2e4");
        var source = ExternalEngineAnalysisTest.observations(match);
        var expected = GameReview.external(match, source);
        var reference = new WebStockfishReviewReference(Map.of(new Request(match.checkpoint(), false), expected));

        check.same("Elapsed time can differ across hosts", List.of(true, true, true, true, true),
                compare(reference, match, withPlayedLine(match, source, 20, 200)));
        var changedScore = withPlayedLine(match, source, 21, 200);
        check.same("Raw score can differ even when the projected review rows agree", expected.turns(), changedScore.turns());
        check.same("A different raw score fails the report and played-batch assertions", List.of(true, false, true, true, false),
                compare(reference, match, changedScore));

        var nativeReport = new GameReview(expected.turns(), expected.opening(), expected.bookPlies(), expected.initialWhitePoints(),
                expected.white(), expected.black());
        check.same("A report without external evidence fails admission", List.of(false), compare(reference, match, nativeReport));

        var mate = ChessMatch.restore("1|f2f3 e7e5 g2g4 d8h4");
        var finished = ExternalEngineAnalysisTest.observations(mate);
        var unratedReference = new WebStockfishReviewReference(Map.of(new Request(mate.checkpoint(), false), GameReview.external(mate, finished)));
        var rated = GameReview.external(mate, new Review(finished.contextKey(), finished.turns(), true));
        check.same("An external review must use the requested rating mode", false,
                compare(unratedReference, mate, rated).getFirst());
    }

    private static List<Boolean> compare(WebStockfishReviewReference reference, ChessMatch match, GameReview observed) {
        var assertions = new ArrayList<AtfAssertion>();
        reference.verify("Fixture", match, false, observed, assertions);
        return assertions.stream().map(AtfAssertion::passed).toList();
    }

    private static GameReview withPlayedLine(ChessMatch match, Review source, int score, long elapsed) {
        var turn = source.turns().getFirst();
        var line = turn.played().best();
        var changed = new Line(line.rank(), line.depth(), score, line.mate(), line.wdl(), line.pv(),
                line.nodes(), line.seldepth(), elapsed);
        var played = ExternalEngineAnalysisTest.batch(match, 0, changed);
        return GameReview.external(match, new Review(source.contextKey(), List.of(new ReviewedTurn(1, turn.free(), played))));
    }
}
