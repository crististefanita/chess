package ro.atf.chess.calibration.anchor;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.calibration.FourProfileMeasurement;
import ro.atf.chess.calibration.league.LiteOpponentRating;
import ro.atf.chess.resources.ChessYaml;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.calibration.rating.AiProfileRating;
import atf.testkit.AtfComponentTest;
import java.util.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest @ExtendWith(ExtentAudit.class)
class AnchorCalibrationPolicyTest {
    @org.junit.jupiter.api.io.TempDir Path temporary;
    @Test void aProviderLabelCannotHideChangedRuntimeBytes(Checks c)throws Exception {
        Path original=ProjectRoot.locate().resolve("web/src/main/web/stockfish");
        var manifest=FourProfileMeasurement.JSON.readTree(Files.readAllBytes(original.resolve("manifest.json")));
        for(var file:manifest.path("files"))Files.copy(original.resolve(file.path("path").asText()),temporary.resolve(file.path("path").asText()));
        Path loader=temporary.resolve("stockfish-19-lite-single.js");
        c.same("Actual Lite bytes agree with the declared provider",FourProfileMeasurement.LITE_SHA,AnchorCalibration.runtimeAssets(loader).get("stockfish-19-lite-single.wasm"));
        Files.writeString(loader,"changed",StandardOpenOption.APPEND);
        c.rejects("A label cannot replace the JS loader identity",IllegalArgumentException.class,()->AnchorCalibration.runtimeAssets(loader));
        Files.copy(original.resolve(loader.getFileName()),loader,StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(temporary.resolve("stockfish-19-lite-single.wasm"),"changed",StandardOpenOption.APPEND);
        c.rejects("A real JS loader cannot conceal substituted WASM",IllegalArgumentException.class,()->AnchorCalibration.runtimeAssets(loader));
    }
    @Test void aDegenerateFinalBootstrapIsNotStatisticalPrecision(Checks c) {
        var draws=new ArrayList<AiProfileRating.Game>();
        for(int i=0;i<4;i++)draws.add(new AiProfileRating.Game("draw"+i,"p"+i/2,"family"+i/2,i%2==0?"WHITE":"BLACK",1));
        var rating=AiProfileRating.summarizeClusters(draws,1320,1000,73129);
        c.same("The raw all-draw point remains replayable",1320.0,rating.resolvedPerformance());
        c.same("A zero-width empirical bootstrap is not a calibrated interval",false,AnchorCalibrationPolicy.finiteInterval(rating));
        c.same("An integrity PASS cannot make a degenerate final eligible",false,AnchorCalibrationPolicy.usable(rating));
    }
    @Test void saturatedAndCensoredPilotsCannotSelectAnAnchorButDrawsAreInformation(Checks c) {
        c.same("All losses cannot calibrate Basic",false,AnchorCalibrationPolicy.eligible(new AnchorCalibrationPolicy.Pilot(256,0,0,4,0)));
        c.same("All wins cannot calibrate Lite",false,AnchorCalibrationPolicy.eligible(new AnchorCalibrationPolicy.Pilot(256,4,0,0,0)));
        c.same("A fully resolved all-draw pilot is balanced and eligible",true,AnchorCalibrationPolicy.eligible(new AnchorCalibrationPolicy.Pilot(256,0,4,0,0)));
        c.same("Three draws and one censor meet the frozen resolved-fraction gate",true,AnchorCalibrationPolicy.eligible(new AnchorCalibrationPolicy.Pilot(256,0,3,0,1)));
        c.same("Half the cohort unfinished is ineligible even with a perfect score balance",false,AnchorCalibrationPolicy.eligible(new AnchorCalibrationPolicy.Pilot(256,1,0,1,2)));
        c.same("One censored game out of four remains explicit and eligible",true,AnchorCalibrationPolicy.eligible(new AnchorCalibrationPolicy.Pilot(256,1,1,1,1)));
        c.same("No eligible pilot must remain unavailable",true,AnchorCalibrationPolicy.select(List.of(new AnchorCalibrationPolicy.Pilot(256,0,0,4,0))).isEmpty());
        c.rejects("Invalid pilot counters cannot invent evidence",IllegalArgumentException.class,()->new AnchorCalibrationPolicy.Pilot(256,1,-1,0,0));
    }
    @Test void selectionUsesOnlyThePilotAndDeterministicTieBreaks(Checks c) {
        var balanced=new AnchorCalibrationPolicy.Pilot(1024,2,0,2,0);var weaker=new AnchorCalibrationPolicy.Pilot(256,3,0,1,0);
        c.same("Balance beats cheaper but skewed pilot",1024,AnchorCalibrationPolicy.select(List.of(weaker,balanced)).orElseThrow());
        c.same("Equal pilots choose the cheaper anchor",256,AnchorCalibrationPolicy.select(List.of(balanced,new AnchorCalibrationPolicy.Pilot(256,2,0,2,0))).orElseThrow());
        c.same("A saturated weak subject gets the predeclared weaker fallback",64,AnchorCalibrationPolicy.fallback(List.of(new AnchorCalibrationPolicy.Pilot(256,0,0,4,0)),AnchorCalibrationPolicy.profile("BASIC")));
        c.same("A saturated strong subject gets the predeclared stronger fallback",2000000,AnchorCalibrationPolicy.fallback(List.of(new AnchorCalibrationPolicy.Pilot(250000,4,0,0,0)),AnchorCalibrationPolicy.profile("STOCKFISH_LITE")));
    }
    @Test void everyAttemptCountsAndFinalAncestryIsSeparate(Checks c) {
        AnchorCalibrationPolicy.validate(AnchorCalibrationPolicy.POLICY);
        var changed=new LinkedHashMap<Object,Object>(AnchorCalibrationPolicy.POLICY);changed.put("max-attempted-games",99);
        c.rejects("Both fallback cohorts fit inside the same 100 attempts",IllegalArgumentException.class,()->AnchorCalibrationPolicy.validate(changed));
        changed.put("max-attempted-games",101);
        c.rejects("A larger configured ceiling cannot evade the user cap",IllegalArgumentException.class,()->AnchorCalibrationPolicy.validate(changed));
        var profiles=new LinkedHashMap<Object,Object>(ChessYaml.map(AnchorCalibrationPolicy.POLICY,"profiles"));
        var basic=new LinkedHashMap<Object,Object>(ChessYaml.map(profiles,"BASIC"));basic.put("final-pairs",Integer.MAX_VALUE);profiles.put("BASIC",basic);
        var overflow=new LinkedHashMap<Object,Object>(AnchorCalibrationPolicy.POLICY);overflow.put("profiles",profiles);
        c.rejects("Integer overflow cannot hide extra attempted games",IllegalArgumentException.class,()->AnchorCalibrationPolicy.validate(overflow));
        var finals=AnchorCalibration.finals(new LinkedHashMap<>(Map.of("BASIC",256,"STOCKFISH_LITE",250000)));
        c.same("Final roster is 76 games, not 76 pairs",76,finals.size()*2);
        var pilots=Set.of(LiteOpponentRating.cluster(AnchorCalibration.PILOT_A),LiteOpponentRating.cluster(AnchorCalibration.PILOT_B));
        c.same("Pilot families never enter the final cluster bootstrap",true,finals.stream().noneMatch(s->pilots.contains(LiteOpponentRating.cluster(s.moves()))));
        c.same("Every profile/start has one distinct pair",finals.size(),(int)finals.stream().map(AnchorCalibration.Start::id).distinct().count());
        c.evidence("Frozen anchor-refresh YAML",AnchorCalibrationPolicy.POLICY.toString());
    }
}
