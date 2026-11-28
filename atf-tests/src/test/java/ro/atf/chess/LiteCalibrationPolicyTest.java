package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest @ExtendWith(ExtentAudit.class)
class LiteCalibrationPolicyTest {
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
