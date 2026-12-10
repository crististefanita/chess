package ro.atf.chess.calibration;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.puzzle.QuestCatalog;
import ro.atf.chess.calibration.rating.AiProfileRating;
import atf.testkit.AtfComponentTest;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/** Offline evidence replay: success here is measurement integrity, not an all-puzzles-solved claim. */
@AtfComponentTest
@org.junit.jupiter.api.Tag("benchmark")
@ExtendWith(ExtentAudit.class)
@EnabledIfSystemProperty(named="chess.fourProfiles",matches=".+")
public class FourProfileEvidenceTest {
    @TempDir Path temporary;

    @Test void allFourProfilesHaveBothColorsAndReconstructibleRatings(Checks check)throws Exception {
        var root=Path.of(System.getProperty("chess.fourProfiles"));
        var json=FourProfileMeasurement.JSON;
        var plan=json.readTree(Files.readString(root.resolve("league/plan.json")));
        check.same("Exactly the four requested playing profiles",json.valueToTree(FourProfileMeasurement.PROFILES),plan.path("profiles"));
        var ratings=json.readTree(Files.readString(root.resolve("ratings.json")));
        for(String profile:FourProfileMeasurement.PROFILES) {
            Path league=root.resolve(profile.equals("STOCKFISH_LITE")?"lite-web-league":"league");
            var actualPlan=json.readTree(Files.readString(league.resolve("plan.json")));
            var games=new ArrayList<AiProfileRating.Game>();
            for(var start:plan.path("starts"))for(var color:ChessPosition.Side.values()) {
                String id=profile+"-"+start.path("id").asText()+"-"+color;
                Path directory=league.resolve(id);
                var result=verify(directory,actualPlan.path("runId").asText());
                check.same("Legal full-history replay and terminal result: "+id,true,result.path("replayVerified").asBoolean());
                games.add(new AiProfileRating.Game(id,start.path("id").asText(),start.path("id").asText(),color.name(),result.path("scoreTwice").asInt()));
            }
            int anchor=profile.equals("STOCKFISH_LITE")?2600:1500;
            var computed=AiProfileRating.summarize(games,anchor,20000,41273);
            check.same(profile+" performance, censoring and family interval reconstruct from raw outcomes",json.readTree(json.writeValueAsString(computed)),ratings.path(profile));
        }
    }

    @Test void modifiedAndForeignNativeEvidenceIsRejected(Checks check)throws Exception {
        var root=Path.of(System.getProperty("chess.fourProfiles"));var json=FourProfileMeasurement.JSON;
        var plan=json.readTree(Files.readString(root.resolve("league/plan.json")));
        Path original=root.resolve("league/BASIC-english-symmetrical-WHITE");
        for(String name:List.of("result.json","steps.jsonl"))Files.copy(original.resolve(name),temporary.resolve(name));
        String run=plan.path("runId").asText();String result=Files.readString(temporary.resolve("result.json"));
        var changed=(com.fasterxml.jackson.databind.node.ObjectNode)json.readTree(result);changed.put("runId","foreign-run");
        Files.writeString(temporary.resolve("result.json"),json.writeValueAsString(changed));
        check.rejects("A result from another run cannot inherit this calibration",IllegalArgumentException.class,()->verify(temporary,run));
        Files.writeString(temporary.resolve("result.json"),result);
        String steps=Files.readString(temporary.resolve("steps.jsonl"));
        Files.writeString(temporary.resolve("steps.jsonl"),steps+"\n");
        check.rejects("Changed raw move observations fail the separately stored digest",IllegalArgumentException.class,()->verify(temporary,run));
        Files.writeString(temporary.resolve("steps.jsonl"),steps);
        var first=(com.fasterxml.jackson.databind.node.ObjectNode)json.readTree(steps.lines().findFirst().orElseThrow());
        first.put("runId","foreign-phase");
        String replaced=json.writeValueAsString(first)+"\n"+steps.substring(steps.indexOf('\n')+1);
        Files.writeString(temporary.resolve("steps.jsonl"),replaced);
        changed=(com.fasterxml.jackson.databind.node.ObjectNode)json.readTree(result);
        changed.put("stepsSha256",FourProfileMeasurement.sha(replaced.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        Files.writeString(temporary.resolve("result.json"),json.writeValueAsString(changed));
        check.rejects("Even a rehashed foreign move phase fails semantic provenance",IllegalArgumentException.class,()->verify(temporary,run));
    }

    @Test void everyPuzzleAttemptIsBoundToItsActualPrefixAndRecomputedVerdict(Checks check)throws Exception {
        var evidenceRoot=Path.of(System.getProperty("chess.fourProfiles"));var json=FourProfileMeasurement.JSON;
        var chapters=new LinkedHashMap<String,List<QuestCatalog.Quest>>();
        chapters.put("mate-in-one",QuestCatalog.load());chapters.put("mate-in-two",QuestCatalog.loadMateInTwo());
        chapters.put("mate-in-three",QuestCatalog.loadMateInThree());chapters.put("tactics",QuestCatalog.loadTactics());
        chapters.put("training",QuestCatalog.loadTraining());chapters.put("intermezzo",QuestCatalog.loadIntermezzo());
        for(String profile:FourProfileMeasurement.PROFILES) {
            var root=evidenceRoot.resolve(profile.equals("STOCKFISH_LITE")?"lite-puzzles":"puzzles");
            var plan=json.readTree(Files.readString(root.resolve("plan.json")));
            var summary=json.readTree(Files.readString(root.resolve(profile+"-puzzles-summary.json")));
            byte[] bytes=Files.readAllBytes(root.resolve(profile+"-puzzles.jsonl"));
            check.same(profile+" original puzzle ledger digest",summary.path("ledgerSha256").asText(),FourProfileMeasurement.sha(bytes));
            var lines=new String(bytes,java.nio.charset.StandardCharsets.UTF_8).lines().iterator();
            int chapterIndex=0;
            for(var entry:chapters.entrySet()) {
                int first=0,complete=0,attempts=0;
                for(var q:entry.getValue()) {
                    var game=ChessMatch.fromPosition(q.position());boolean all=true;
                    for(int stage=0;stage<q.playerMoves();stage++) {
                        require(lines.hasNext(),"Missing puzzle stage");var row=json.readTree(lines.next());
                        require(row.path("runId").equals(plan.path("runId"))&&row.path("profile").asText().equals(profile),"Foreign puzzle phase");
                        require(row.path("chapter").asText().equals(entry.getKey())&&row.path("id").asText().equals(q.id())&&row.path("stage").asInt(-1)==stage,"Missing or reordered exercise");
                        require(row.path("fen").asText().equals(q.fen())&&row.path("prefix").asText().equals(FourProfileMeasurement.uci(game.moveHistory())),"Foreign puzzle position");
                        var move=ChessPosition.Move.fromUci(row.path("move").asText());require(game.position().legalMoves().contains(move),"Illegal puzzle decision");
                        var verdict=q.assess(move,stage);boolean accepted=verdict.continues()||verdict.solved();
                        require(accepted==row.path("accepted").asBoolean()&&q.playerMove(stage).uci().equals(row.path("keyReadAfterSearch").asText()),"Invented puzzle success");
                        if(stage==0&&accepted)first++;attempts++;if(!accepted){all=false;break;}
                        if(stage<q.playerMoves()-1)game=game.play(q.playerMove(stage)).play(q.defenseAfter(stage));
                    }
                    if(all)complete++;
                }
                check.same(profile+" "+entry.getKey()+" measured first/complete/attempts (not an all-solved assertion)",
                        json.valueToTree(Map.of("chapter",entry.getKey(),"total",entry.getValue().size(),"first",first,"complete",complete,"attempts",attempts)),summary.path("chapters").get(chapterIndex++));
            }
            check.same(profile+" no extra or duplicate puzzle observations",false,lines.hasNext());
        }
    }

    public static com.fasterxml.jackson.databind.JsonNode verify(Path directory,String run)throws Exception {
        return CalibrationGameReplay.verify(directory, run);
    }
    private static void require(boolean value,String message){if(!value)throw new IllegalArgumentException(message);}
}
