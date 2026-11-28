package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/** Imports original game decisions; a successful audit is not a Native playing-strength gain. */
@AtfComponentTest
@ExtendWith(ExtentAudit.class)
@EnabledIfSystemProperty(named="chess.liteLeague",matches=".+")
class LiteLeagueEvidenceTest {
    @TempDir Path temporary;
    private static final com.fasterxml.jackson.databind.ObjectMapper JSON=FourProfileMeasurement.JSON;
    private Path root(){return Path.of(System.getProperty("chess.liteLeague"));}
    private JsonNode read(String name)throws Exception{return JSON.readTree(Files.readString(root().resolve(name)));}

    @Test void allPlannedGamesReplayAndFinalRatingExcludesPilotFamilies(Checks c)throws Exception {
        var identity=read("identity.json");String run=identity.path("runId").asText();
        var policy=identity.path("policy");var pilotFamilies=new HashSet<String>();
        var excluded=new TreeSet<String>();policy.path("excluded-families").forEach(f->excluded.add(f.asText()));
        Path previous=root().getParent().resolve("league");int earlierAttempts=0;var previousFamilies=new TreeSet<String>();
        for(String phase:List.of("pilot","pilot-extra","final"))try(var directories=Files.list(previous.resolve(phase))) {
            for(var directory:directories.filter(Files::isDirectory).toList()) {
                earlierAttempts++;previousFamilies.add(directory.getFileName().toString().replaceFirst("-p\\d+-n\\d+-(WHITE|BLACK)$",""));
            }
        }
        c.same("Interrupted earlier attempts count against the same user ceiling",earlierAttempts,policy.path("prior-attempted-games").asInt());
        c.same("Every previously started family is excluded prospectively",previousFamilies,excluded);
        var rows=new ArrayList<AiProfileRating.Game>();int total=0;
        var selected=read("selection.json");int nodes=selected.path("selectedNodes").asInt();
        for(String phase:List.of("pilot","pilot-extra","final")) {
            Path plan=root().resolve(phase+"-plan.json");if(!Files.exists(plan))continue;
            for(var start:JSON.readTree(Files.readString(plan)))for(var side:ChessPosition.Side.values()) {
                String id=start.path("id").asText()+"-"+side;
                c.same("No consumed family enters the new pilot or final: "+id,false,excluded.contains(start.path("family").asText()));
                Path directory=root().resolve(phase).resolve(id);
                c.same("No technical failure hidden in "+phase+"/"+id,false,Files.exists(directory.resolve("failure.json")));
                var result=FourProfileEvidenceTest.verify(directory,run);total++;
                c.same("Original full legal replay: "+id,true,result.path("replayVerified").asBoolean());
                var first=JSON.readTree(Files.readAllLines(directory.resolve("steps.jsonl")).getFirst());
                var initial=ChessMatch.restore(first.path("before").asText());
                c.same("Planned opening prefix: "+id,start.path("moves").asText(),FourProfileMeasurement.uci(initial.moveHistory()));
                c.same("Planned anchor budget: "+id,start.path("nodes").asInt(),result.path("anchorNodes").asInt());
                c.same("PGN reconstructs the original final checkpoint: "+id,
                        FourProfileMeasurement.pgn(id,"STOCKFISH_LITE",side,LiteOpponentLeague.ELO,ChessMatch.restore(result.path("checkpoint").asText())),
                        Files.readString(directory.resolve("game.pgn")));
                if(!phase.equals("final"))pilotFamilies.add(start.path("family").asText());
                else {
                    c.same("Pilot family excluded from final estimate: "+id,false,pilotFamilies.contains(start.path("family").asText()));
                    c.same("One anchor selected before final play: "+id,nodes,result.path("anchorNodes").asInt());
                    rows.add(new AiProfileRating.Game(id,start.path("id").asText(),start.path("family").asText(),side.name(),result.path("scoreTwice").asInt()));
                }
            }
        }
        int expected=2*policy.path("final-families").asInt()*policy.path("final-prefix-plies").size();
        c.same("All predeclared final games and both colors are present",expected,rows.size());
        c.same("All games, including pilots and prior interrupted attempts, respect the user ceiling",true,
                total+policy.path("prior-attempted-games").asInt()<=100&&total<=policy.path("max-total-games").asInt());
        var computed=AiProfileRating.summarize(rows,policy.path("anchor-elo").asInt(),policy.path("bootstrap-samples").asInt(),policy.path("bootstrap-seed").asLong());
        c.same("Elo, unfinished sensitivity and family interval reconstruct from original games",
                JSON.readTree(JSON.writeValueAsString(computed)),read("rating.json"));
        c.observed("Measured performance scope","Anchor-relative with original wins, draws, losses and censored games",JSON.writeValueAsString(computed),true);
    }

    @Test void changedLedgerAndRehashedForeignPhaseCannotInheritTheRun(Checks c)throws Exception {
        var start=read("final-plan.json").get(0);String id=start.path("id").asText()+"-WHITE";
        Path original=root().resolve("final").resolve(id);String run=read("identity.json").path("runId").asText();
        for(String file:List.of("result.json","steps.jsonl"))Files.copy(original.resolve(file),temporary.resolve(file));
        String result=Files.readString(temporary.resolve("result.json"));String steps=Files.readString(temporary.resolve("steps.jsonl"));
        Files.writeString(temporary.resolve("steps.jsonl"),steps+"\n");
        c.rejects("Substituted raw bytes fail the original digest",IllegalArgumentException.class,()->FourProfileEvidenceTest.verify(temporary,run));
        var first=(ObjectNode)JSON.readTree(steps.lines().findFirst().orElseThrow());first.put("runId","foreign-phase");
        String replaced=JSON.writeValueAsString(first)+"\n"+steps.substring(steps.indexOf('\n')+1);
        Files.writeString(temporary.resolve("steps.jsonl"),replaced);
        var changed=(ObjectNode)JSON.readTree(result);changed.put("stepsSha256",FourProfileMeasurement.sha(replaced.getBytes(StandardCharsets.UTF_8)));
        Files.writeString(temporary.resolve("result.json"),JSON.writeValueAsString(changed));
        c.rejects("Rehashing does not admit a phase from another run",IllegalArgumentException.class,()->FourProfileEvidenceTest.verify(temporary,run));
        Files.writeString(temporary.resolve("steps.jsonl"),steps);Files.writeString(temporary.resolve("result.json"),result);
        c.rejects("A complete game cannot be relabelled as another run",IllegalArgumentException.class,()->FourProfileEvidenceTest.verify(temporary,"foreign-run"));
    }
}
