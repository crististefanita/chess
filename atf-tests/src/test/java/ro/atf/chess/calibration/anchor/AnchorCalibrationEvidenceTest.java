package ro.atf.chess.calibration.anchor;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.calibration.FourProfileEvidenceTest;
import ro.atf.chess.calibration.league.LiteOpponentRating;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.resources.ChessYaml;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.calibration.rating.AiProfileRating;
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
import static ro.atf.chess.calibration.FourProfileMeasurement.*;

/** Measurement acceptance, not a promise that a diagnostic rating meets a target value. */
@AtfComponentTest @org.junit.jupiter.api.Tag("benchmark") @ExtendWith(ExtentAudit.class)
@EnabledIfSystemProperty(named="chess.anchorRefresh",matches=".+")
class AnchorCalibrationEvidenceTest {
    @TempDir Path temporary;
    private Path root(){return Path.of(System.getProperty("chess.anchorRefresh"));}
    private JsonNode read(String path)throws Exception{return JSON.readTree(Files.readAllBytes(root().resolve(path)));}
    private JsonNode read(Path directory,String path)throws Exception{return JSON.readTree(Files.readAllBytes(directory.resolve(path)));}
    /** Compare the serialized contract: small Java longs become JSON integer nodes on disk. */
    private JsonNode tree(Object value)throws Exception{return JSON.readTree(JSON.writeValueAsString(value));}

    @Test void completeRosterPilotSelectionAndRatingsReplayFromOriginals(Checks c)throws Exception {
        var identity=read("identity.json");String run=identity.path("runId").asText();
        boolean imported=identity.has("importedPilot");
        Path pilotRoot=imported?root().resolve(identity.path("importedPilot").asText()).normalize():root();
        String pilotRun=imported?identity.path("pilotRunId").asText():run;
        int prior=imported?AnchorCalibration.verifyImportedPilot(pilotRoot):0;
        if(imported) {
            c.same("Every original and interrupted attempt remains charged",read(pilotRoot,"source-budget.json").path("attempted").asInt(),prior);
            c.same("The sealed pilot cannot be substituted",identity.path("importedBudgetSha256").asText(),sha(Files.readAllBytes(pilotRoot.resolve("source-budget.json"))));
            c.evidence("Pilot rule amendment before any final outcomes",Files.readString(pilotRoot.resolve("protocol-amendment.json")));
            c.evidence("All prior attempts, original bytes and the operational stop",Files.readString(pilotRoot.resolve("source-budget.json")));
            var priorPgns=new ArrayList<Object>();
            for(var file:read(pilotRoot,"source-budget.json").path("files"))if(file.path("path").asText().endsWith("game.pgn"))
                priorPgns.add(Map.of("path",file.path("path").asText(),"pgn",Files.readString(pilotRoot.resolve(file.path("path").asText()))));
            c.evidence("All original pilot and unused diagnostic PGNs, including the stopped prefix",JSON.writerWithDefaultPrettyPrinter().writeValueAsString(priorPgns));
        }
        c.same("The actual collection uses the tested frozen policy",JSON.valueToTree(AnchorCalibrationPolicy.POLICY),identity.path("policy"));
        var runtime=read("runtime-assets.json");
        var expectedRuntime=new TreeMap<String,String>();
        for(var file:JSON.readTree(Files.readAllBytes(ProjectRoot.locate().resolve("web/src/main/web/stockfish/manifest.json"))).path("files"))
            expectedRuntime.put(file.path("path").asText(),file.path("sha256").asText());
        c.same("Runtime identities are the complete pinned product manifest",JSON.valueToTree(expectedRuntime),runtime);
        c.same("The declared Lite provider matches the verified WASM bytes",identity.path("liteProviderSha256").asText(),runtime.path("stockfish-19-lite-single.wasm").asText());
        c.same("The actual collector loader matches the verified JS bytes",identity.path("liteLoaderSha256").asText(),runtime.path("stockfish-19-lite-single.js").asText());
        var selection=read("selection.json");var selected=new LinkedHashMap<String,Integer>();int attempted=0;
        var expectedPilot=new ArrayList<AnchorCalibration.Start>();
        for(String profile:List.of("BASIC","STOCKFISH_LITE"))for(Object nodes:ChessYaml.list(AnchorCalibrationPolicy.profile(profile),"pilot-nodes"))
            expectedPilot.addAll(AnchorCalibration.pilot(profile,((Number)nodes).intValue()));
        c.same("The complete pilot roster predates and cannot follow its outcomes",tree(expectedPilot),read(pilotRoot,"pilot/plan.json").path("starts"));
        for(String profile:List.of("BASIC","STOCKFISH_LITE")) {
            var pilots=new ArrayList<AnchorCalibrationPolicy.Pilot>();
            for(String phase:imported?List.of("pilot"):List.of("pilot","fallback-"+profile)) {
                if(!Files.exists(pilotRoot.resolve(phase)))continue;
                var counters=new TreeMap<Integer,int[]>();var plan=read(pilotRoot,phase+"/plan.json");
                c.same("No foreign phase in "+phase,pilotRun,plan.path("runId").asText());
                c.same("The phase name is part of its provenance",phase,plan.path("phase").asText());
                if(!phase.equals("pilot"))c.same(profile+" fallback must be the single predeclared direction",
                        tree(AnchorCalibration.pilot(profile,AnchorCalibrationPolicy.fallback(pilots,AnchorCalibrationPolicy.profile(profile)))),plan.path("starts"));
                for(var raw:plan.path("starts")) {
                    var start=JSON.treeToValue(raw,AnchorCalibration.Start.class);if(!start.profile().equals(profile))continue;
                    for(var side:ChessPosition.Side.values()) {
                        var r=AnchorCalibration.verify(pilotRoot.resolve(phase).resolve(start.id()+"-"+side),pilotRun,start,side);attempted++;
                        int score=r.path("scoreTwice").asInt();counters.computeIfAbsent(start.anchorNodes(),n->new int[4])[score==2?0:score==1?1:score==0?2:3]++;
                        c.same("Original pilot legally replays: "+start.id()+"-"+side,true,r.path("replayVerified").asBoolean());
                    }
                }
                counters.forEach((n,v)->pilots.add(new AnchorCalibrationPolicy.Pilot(n,v[0],v[1],v[2],v[3])));
                if(phase.equals("pilot")&&!imported)c.same(profile+" fallback occurs if and only if both pilots are ineligible",
                        AnchorCalibrationPolicy.select(pilots).isEmpty(),Files.exists(pilotRoot.resolve("fallback-"+profile)));
            }
            c.same(profile+" pilot counters are original, not selected final games",JSON.valueToTree(pilots),selection.path(profile).path("observedPilots"));
            int chosen=AnchorCalibrationPolicy.select(pilots).orElse(-1);
            c.same(profile+" anchor selection is independently reproducible",chosen,selection.path(profile).path("selectedNodes").asInt());
            c.same(profile+" eligibility label cannot contradict the selected pilot",chosen>0,selection.path(profile).path("eligible").asBoolean());
            if(chosen>0)selected.put(profile,chosen);
        }
        if(imported)attempted=prior;
        var starts=AnchorCalibration.finals(selected);var finalPlan=read("final/plan.json");
        c.same("The final phase belongs to the same run",run,finalPlan.path("runId").asText());
        c.same("The final phase cannot substitute a pilot", "final",finalPlan.path("phase").asText());
        c.same("Final plan cannot substitute easier starts after the pilot",tree(starts),finalPlan.path("starts"));
        var observedRatings=read("ratings.json");
        for(String profile:List.of("BASIC","STOCKFISH_LITE")) {
            var games=new ArrayList<AiProfileRating.Game>();var embedded=new ArrayList<Object>();
            var samples=new LinkedHashMap<String,JsonNode>();
            for(var start:starts)if(start.profile().equals(profile))for(var side:ChessPosition.Side.values()) {
                Path dir=root().resolve("final").resolve(start.id()+"-"+side);
                var r=AnchorCalibration.verify(dir,run,start,side);attempted++;
                var attempt=JSON.readTree(Files.readAllBytes(dir.resolve("attempt.json")));
                c.same("The attempted pair is source-bound before play: "+r.path("id").asText(),
                        tree(Map.of("runId",run,"start",start,"side",side)),attempt);
                c.same("Full original decision replay: "+r.path("id").asText(),true,r.path("replayVerified").asBoolean());
                games.add(new AiProfileRating.Game(r.path("id").asText(),start.id(),LiteOpponentRating.cluster(start.moves()),side.name(),r.path("scoreTwice").asInt()));
                embedded.add(Map.of("result",r,"pgn",Files.readString(dir.resolve("game.pgn"))));
                if(samples.size()<2)for(String line:Files.readAllLines(dir.resolve("steps.jsonl"))) {
                    var row=JSON.readTree(line);String actor=row.path("actor").asText();
                    if(actor.equals("ANCHOR")||actor.equals(profile)&&(!profile.equals("STOCKFISH_LITE")||row.path("evidence").isArray()))samples.putIfAbsent(actor,row);
                    if(samples.size()==2)break;
                }
            }
            if(games.isEmpty())continue;
            var computed=AiProfileRating.summarizeClusters(games,ChessYaml.number(AnchorCalibrationPolicy.profile(profile),"anchor-elo"),
                    ChessYaml.number(AnchorCalibrationPolicy.POLICY,"bootstrap-samples"),ChessYaml.number(AnchorCalibrationPolicy.POLICY,"bootstrap-seed"));
            c.same(profile+" rating, censor sensitivity and family bootstrap reproduce exactly",JSON.readTree(JSON.writeValueAsString(computed)),observedRatings.path(profile).path("summary"));
            c.same(profile+" a degenerate interval cannot masquerade as precision",AnchorCalibrationPolicy.finiteInterval(computed),observedRatings.path(profile).path("finiteInterval").asBoolean());
            c.same(profile+" eligibility remains distinct from a successful integrity audit",AnchorCalibrationPolicy.usable(computed),observedRatings.path(profile).path("policyEligible").asBoolean());
            c.evidence(profile+" original final outcomes and complete PGNs",JSON.writerWithDefaultPrettyPrinter().writeValueAsString(embedded));
            c.evidence(profile+" first original decision from each actor; full ledgers remain separately replayable",JSON.writerWithDefaultPrettyPrinter().writeValueAsString(samples));
        }
        c.same("Every attempted pilot/fallback/final game counts",attempted,read("attempts.json").path("attempted").asInt());
        c.same("Prior attempts cannot be reset by a new final run ID",prior,read("attempts.json").path("priorAttempted").asInt());
        c.same("New attempted-game counter is derived, never independent",attempted-prior,read("attempts.json").path("newAttempted").asInt());
        c.same("The published ceiling retains the user limit",100,read("attempts.json").path("ceiling").asInt());
        c.same("The actual run cannot exceed 100 games",true,attempted<=100);
        try(var files=Files.walk(root())){c.same("No omitted, extra or secretly retried new attempts",(long)attempted-prior,files.filter(p->p.getFileName().toString().equals("attempt.json")).count());}
        try(var files=Files.walk(root().resolve("final"))){c.same("A final result cannot hide a failed collection receipt",0L,files.filter(p->p.getFileName().toString().equals("failure.json")).count());}
        for(String name:List.of("identity.json","runtime-assets.json","selection.json","attempts.json","ratings.json"))c.evidence(name,Files.readString(root().resolve(name)));
    }

    @Test void changedBytesForeignPhasesInventedCountsAndForeignAnchorsAreRejected(Checks c)throws Exception {
        String run=read("identity.json").path("runId").asText();
        String phase=read("final/plan.json").path("starts").isEmpty()?"pilot":"final";
        var start=JSON.treeToValue(read(phase+"/plan.json").path("starts").get(0),AnchorCalibration.Start.class);
        var side=ChessPosition.Side.WHITE;Path original=root().resolve(phase).resolve(start.id()+"-"+side);
        for(String file:List.of("result.json","steps.jsonl","anchor-commands.json"))Files.copy(original.resolve(file),temporary.resolve(file));
        String result=Files.readString(temporary.resolve("result.json")),steps=Files.readString(temporary.resolve("steps.jsonl"));
        var edited=(ObjectNode)JSON.readTree(result);edited.put("runId","foreign-run");Files.writeString(temporary.resolve("result.json"),edited.toString());
        c.rejects("Another run cannot inherit the original roster",IllegalArgumentException.class,()->AnchorCalibration.verify(temporary,run,start,side));
        Files.writeString(temporary.resolve("result.json"),result);Files.writeString(temporary.resolve("steps.jsonl"),steps+"\n");
        c.rejects("Modified original UCI/native bytes fail the digest",IllegalArgumentException.class,()->AnchorCalibration.verify(temporary,run,start,side));
        var first=(ObjectNode)JSON.readTree(steps.lines().findFirst().orElseThrow());first.put("runId","foreign-phase");
        String foreign=first+"\n"+steps.substring(steps.indexOf('\n')+1);Files.writeString(temporary.resolve("steps.jsonl"),foreign);
        edited=(ObjectNode)JSON.readTree(result);edited.put("stepsSha256",sha(foreign.getBytes(StandardCharsets.UTF_8)));Files.writeString(temporary.resolve("result.json"),edited.toString());
        c.rejects("Rehashing a foreign phase cannot repair its provenance",IllegalArgumentException.class,()->AnchorCalibration.verify(temporary,run,start,side));
        Files.writeString(temporary.resolve("steps.jsonl"),steps);edited=(ObjectNode)JSON.readTree(result);edited.put("plies",999);Files.writeString(temporary.resolve("result.json"),edited.toString());
        c.rejects("Invented move counts cannot enter a rating",IllegalArgumentException.class,()->AnchorCalibration.verify(temporary,run,start,side));
        Files.writeString(temporary.resolve("result.json"),result);
        var foreignAnchor=new AnchorCalibration.Start(start.id(),start.profile(),start.family(),start.moves(),start.choice(),start.anchorElo()+1,start.anchorNodes());
        c.rejects("A replayable game against another anchor is still foreign",IllegalArgumentException.class,()->AnchorCalibration.verify(temporary,run,foreignAnchor,side));
        var foreignChoice=new AnchorCalibration.Start(start.id(),start.profile(),start.family(),start.moves(),start.choice()+1,start.anchorElo(),start.anchorNodes());
        c.rejects("The same opening position with a foreign repertoire choice cannot inherit this plan",IllegalArgumentException.class,()->AnchorCalibration.verify(temporary,run,foreignChoice,side));
        c.same("The unmodified original remains a valid positive control",true,AnchorCalibration.verify(temporary,run,start,side).path("replayVerified").asBoolean());
        c.evidence("Original valid receipt before negative mutations",result);
    }

    @Test void anOperationalPilotStopCannotMasqueradeAsAFinalOutcome(Checks c)throws Exception {
        String run=read("identity.json").path("runId").asText();
        var start=JSON.treeToValue(read("final/plan.json").path("starts").get(0),AnchorCalibration.Start.class);
        var side=ChessPosition.Side.WHITE;Path original=root().resolve("final").resolve(start.id()+"-"+side);
        for(String file:List.of("result.json","anchor-commands.json"))Files.copy(original.resolve(file),temporary.resolve(file));
        var lines=Files.readAllLines(original.resolve("steps.jsonl"));ChessMatch game=null;
        var kept=lines.subList(0,lines.size()-1);
        for(String line:kept) {
            var row=JSON.readTree(line);if(game==null)game=ChessMatch.restore(row.path("before").asText());
            game=game.play(ChessPosition.Move.fromUci(row.path("move").asText()));
        }
        String shortened=String.join("\n",kept)+"\n";Files.writeString(temporary.resolve("steps.jsonl"),shortened);
        var edited=(ObjectNode)JSON.readTree(Files.readAllBytes(temporary.resolve("result.json")));
        edited.put("checkpoint",game.checkpoint()).put("plies",game.ply()).put("result","IN_PROGRESS").put("scoreTwice",-1)
                .put("stepsSha256",sha(shortened.getBytes(StandardCharsets.UTF_8)));
        edited.putObject("availabilityFailure").put("kind","OPERATIONAL_STOP");
        Files.writeString(temporary.resolve("result.json"),edited.toString());
        c.same("The shortened fixture is a real legal progress prefix",true,FourProfileEvidenceTest.verify(temporary,run).path("replayVerified").asBoolean());
        c.rejects("A rehashed legal prefix and pilot stop label cannot terminate a final game early",IllegalArgumentException.class,()->AnchorCalibration.verify(temporary,run,start,side));
        c.evidence("Early final-stop counterexample with valid legal history",edited.toPrettyString());
    }
}
