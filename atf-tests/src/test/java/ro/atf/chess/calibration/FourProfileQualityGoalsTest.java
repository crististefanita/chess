package ro.atf.chess.calibration;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import atf.testkit.AtfComponentTest;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

/** Explicit unresolved goals. An integrity PASS cannot turn these measurements into product qualification. */
@AtfComponentTest
@org.junit.jupiter.api.Tag("benchmark")
@ExtendWith(ExtentAudit.class)
@EnabledIfSystemProperty(named="chess.fourProfileGoals",matches=".+")
class FourProfileQualityGoalsTest {
    @Test void everyScheduledOpponentDecisionMustBeAvailable(Checks c)throws Exception {
        var folder=Path.of(System.getProperty("chess.fourProfileGoals"));int unavailable=0;
        try(var files=Files.walk(folder.resolve("lite-web-league"))){
            for(var file:files.filter(f->f.getFileName().toString().equals("result.json")).toList())
                if(FourProfileMeasurement.JSON.readTree(Files.readString(file)).has("availabilityFailure"))unavailable++;
        }
        c.same("No scheduled Stockfish Lite game can be qualified while its collector has an unavailable decision",0,unavailable);
    }
    @Test void allHardAuthoredRoutesMustPassToClaimAllPuzzlesSolved(Checks c)throws Exception {
        var folder=Path.of(System.getProperty("chess.fourProfileGoals"));
        var summary=FourProfileMeasurement.JSON.readTree(Files.readString(folder.resolve("puzzles/HARD-puzzles-summary.json")));
        int missing=0;for(var chapter:summary.path("chapters"))missing+=chapter.path("total").asInt()-chapter.path("complete").asInt();
        c.same("Whole-route completion is mandatory before an all-solved claim",0,missing);
    }
}
