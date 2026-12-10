package ro.atf.chess.calibration.rating;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

import java.util.List;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class PairedEloResolvedTest {
    @Test
    void resolvedScoreAndUnfinishedEnvelopeUseTheirOwnDenominators(Checks check) {
        var pairs = List.of(new PairedElo.Pair(1, 0, 0, 1),
                new PairedElo.Pair(0, 2, 0, 0), new PairedElo.Pair(0, 0, 0, 2));
        var resolved = PairedElo.estimateResolved(pairs, 4000, 2531).orElseThrow();
        var envelope = PairedElo.estimate(pairs, 4000, 2531);
        check.same("The resolved statistic uses the three games with a result", 3, resolved.games());
        check.same("Two openings contribute a resolved game", 2, resolved.pairs());
        check.same("The three resolved results contribute two points", 2.0 / 3, resolved.score());
        check.same("The resolved Elo advertises both paired limits", true,
                resolved.eloLow95() <= resolved.elo() && resolved.elo() <= resolved.eloHigh95());
        check.same("The lower unfinished sensitivity counts all three unfinished games as losses", true,
                Math.abs(envelope.scoreLow() - 2.0 / 6) < 1e-12);
        check.same("The upper unfinished sensitivity counts all three unfinished games as wins", true,
                Math.abs(envelope.scoreHigh() - 5.0 / 6) < 1e-12);
        check.same("Repeating the opening bootstrap with the same seed reproduces the interval", resolved,
                PairedElo.estimateResolved(pairs, 4000, 2531).orElseThrow());
    }

    @Test
    void unresolvedAndBoundarySamplesDoNotInventFiniteElo(Checks check) {
        var unfinished = new PairedElo.Pair(0, 0, 0, 2);
        var wins = new PairedElo.Pair(2, 0, 0, 0);
        check.same("An entirely unfinished study is not measured", true,
                PairedElo.estimateResolved(List.of(unfinished, unfinished), 4000, 29).isEmpty());
        check.same("One contributing opening does not support a paired interval", true,
                PairedElo.estimateResolved(List.of(wins, unfinished), 4000, 29).isEmpty());
        check.same("Two winning pairs have unbounded resolved Elo", Double.POSITIVE_INFINITY,
                PairedElo.estimateResolved(List.of(wins, wins), 4000, 29).orElseThrow().elo());
    }
}
