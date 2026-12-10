package ro.atf.chess.calibration.league;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.resources.ChessYaml;
import atf.testkit.AtfComponentTest;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest @ExtendWith(ExtentAudit.class)
class LiteCalibrationPolicyTest {
    @Test void relatedOpeningLabelsCannotCreateIndependentRatingClusters(Checks c) {
        c.same("Ruy and Scotch share their actual starting branch",
                LiteOpponentRating.cluster("e2e4 e7e5 g1f3 b8c6 f1b5"),LiteOpponentRating.cluster("e2e4 e7e5 g1f3 b8c6 d2d4"));
        c.same("Sicilian and Alapin share their first two actual plies",
                LiteOpponentRating.cluster("e2e4 c7c5 g1f3 d7d6"),LiteOpponentRating.cluster("e2e4 c7c5 c2c3 d7d5"));
        c.same("Scandinavian remains a separate starting branch",false,
                LiteOpponentRating.cluster("e2e4 d7d5").equals(LiteOpponentRating.cluster("e2e4 c7c5")));
        c.rejects("Missing starting history cannot produce a cluster",IllegalArgumentException.class,()->LiteOpponentRating.cluster("e2e4"));
    }
    @Test void selectionCannotSpendMoreThanTheDeclaredGameCeiling(Checks c) {
        LiteOpponentLeague.validatePolicy(LiteOpponentLeague.POLICY);
        var policy=new LinkedHashMap<>(LiteOpponentLeague.POLICY);
        c.same("Current predeclared ceiling is below the user maximum",true,ChessYaml.number(policy,"max-total-games")<=100);
        var tooSmall=new LinkedHashMap<Object,Object>(policy);tooSmall.put("max-total-games",51);
        c.rejects("Pilot and fallback games count against the same budget",IllegalArgumentException.class,()->LiteOpponentLeague.validatePolicy(tooSmall));
        var expanded=new LinkedHashMap<Object,Object>(policy);expanded.put("final-families",50);
        c.rejects("Extra families cannot silently exceed the ceiling",IllegalArgumentException.class,()->LiteOpponentLeague.validatePolicy(expanded));
        var duplicate=new LinkedHashMap<Object,Object>(policy);duplicate.put("final-prefix-plies",List.of(2,2,4,8));
        c.rejects("Repeated prefixes cannot masquerade as independent positions",IllegalArgumentException.class,()->LiteOpponentLeague.validatePolicy(duplicate));
        var hidden=new LinkedHashMap<Object,Object>(policy);hidden.put("prior-attempted-games",50);
        c.rejects("Earlier stopped attempts still count toward the user ceiling",IllegalArgumentException.class,()->LiteOpponentLeague.validatePolicy(hidden));
    }
}
