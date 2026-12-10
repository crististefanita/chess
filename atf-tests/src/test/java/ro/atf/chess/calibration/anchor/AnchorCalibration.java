package ro.atf.chess.calibration.anchor;

import ro.atf.chess.calibration.FourProfileEvidenceTest;
import ro.atf.chess.calibration.league.LiteOpponentRating;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.resources.ChessYaml;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.calibration.rating.AiProfileRating;
import ro.atf.chess.opening.study.OpeningCatalog;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;
import static ro.atf.chess.calibration.FourProfileMeasurement.*;

/** Opt-in offline anchor refresh. Pilot, fallback and final attempts share one hard ceiling. */
final class AnchorCalibration {
    record Start(String id,String profile,String family,String moves,long choice,int anchorElo,int anchorNodes) { }
    static final String PILOT_A="b2b3 e7e5 c1b2 b8c6 e2e3 g8f6";
    static final String PILOT_B="g2g3 d7d5 f1g2 e7e5 d2d3 g8f6";

    public static void main(String[] args)throws Exception {
        if(args.length!=3&&args.length!=4)throw new IllegalArgumentException("Fresh external output, anchor binary, Lite JS, optional sealed pilot root");
        AnchorCalibrationPolicy.validate(AnchorCalibrationPolicy.POLICY);
        Path out=Path.of(args[0]).toAbsolutePath().normalize();
        if(out.startsWith(ProjectRoot.locate())||Files.exists(out))throw new IllegalArgumentException("Fresh external evidence required");
        var runtime=runtimeAssets(Path.of(args[2]));
        Path pilotRoot=args.length==4?Path.of(args[3]).toAbsolutePath().normalize():out;
        int prior=args.length==4?verifyImportedPilot(pilotRoot):0;
        String pilotRun=args.length==4?JSON.readTree(Files.readAllBytes(pilotRoot.resolve("identity.json"))).path("runId").asText():null;
        Files.createDirectories(out);String run=UUID.randomUUID().toString();
        var identity=new LinkedHashMap<String,Object>();identity.put("runId",run);identity.put("policy",AnchorCalibrationPolicy.POLICY);
        identity.put("anchorSha256",sha(Files.readAllBytes(Path.of(args[1]))));identity.put("liteLoaderSha256",sha(Files.readAllBytes(Path.of(args[2]))));
        identity.put("liteProviderSha256",LITE_SHA);identity.put("scope","Separate pilot and final cohorts; anchor-relative diagnostic, not human/FIDE Elo or a bot improvement");
        identity.put("runtimeAssets",runtime);
        if(prior>0){identity.put("importedPilot",out.relativize(pilotRoot).toString());identity.put("pilotRunId",pilotRun);identity.put("importedBudgetSha256",sha(Files.readAllBytes(pilotRoot.resolve("source-budget.json"))));}
        write(out.resolve("identity.json"),identity);
        write(out.resolve("runtime-assets.json"),runtime);
        var pilots=new ArrayList<Start>();
        for(String profile:List.of("BASIC","STOCKFISH_LITE"))for(Object raw:ChessYaml.list(AnchorCalibrationPolicy.profile(profile),"pilot-nodes"))
            pilots.addAll(pilot(profile,((Number)raw).intValue()));
        var attempted=new AtomicInteger(prior);
        if(prior==0){playAll(out,"pilot",run,pilots,args[1],args[2],attempted);pilotRun=run;}
        var selected=new LinkedHashMap<String,Integer>();var selection=new LinkedHashMap<String,Object>();
        for(String profile:List.of("BASIC","STOCKFISH_LITE")) {
            var results=pilotScores(pilotRoot.resolve("pilot"),pilotRun,pilots,profile);
            if(AnchorCalibrationPolicy.select(results).isEmpty()) {
                if(prior>0)throw new IllegalArgumentException("Imported pilot is not eligible; preserve it without spending new final games");
                int nodes=AnchorCalibrationPolicy.fallback(results,AnchorCalibrationPolicy.profile(profile));
                var extra=pilot(profile,nodes);playAll(out,"fallback-"+profile,run,extra,args[1],args[2],attempted);
                results.addAll(pilotScores(out.resolve("fallback-"+profile),run,extra,profile));
            }
            var chosen=AnchorCalibrationPolicy.select(results);
            selection.put(profile,Map.of("observedPilots",results,"selectedNodes",chosen.orElse(-1),"eligible",chosen.isPresent()));
            if(chosen.isPresent())selected.put(profile,chosen.getAsInt());
        }
        write(out.resolve("selection.json"),selection);
        var finals=finals(selected);
        if(attempted.get()+2*finals.size()>100)throw new IllegalArgumentException("Imported attempts plus final roster exceed 100");
        playAll(out,"final",run,finals,args[1],args[2],attempted);
        write(out.resolve("attempts.json"),Map.of("attempted",attempted.get(),"priorAttempted",prior,"newAttempted",attempted.get()-prior,"ceiling",100,"includes","All pilot, fallback and final attempts, including operational interruptions; no discarded or replacement games"));
        summarize(out,run,finals);
    }

    static int verifyImportedPilot(Path source)throws Exception {
        var original=JSON.readTree(Files.readAllBytes(source.resolve("identity.json")));
        var budget=JSON.readTree(Files.readAllBytes(source.resolve("source-budget.json")));
        var amendment=JSON.readTree(Files.readAllBytes(source.resolve("protocol-amendment.json")));
        require(Set.of(1,2).contains(original.path("policy").path("schema").asInt()),"Unsupported imported pilot schema");
        require(amendment.path("beforeFinal").asBoolean()&&!Files.exists(source.resolve("final")),"Pilot amendment must predate every final game");
        require(budget.path("sourceRunId").equals(original.path("runId"))&&amendment.path("sourceRunId").equals(original.path("runId")),"Foreign imported pilot run");
        require(budget.path("sourceIdentitySha256").asText().equals(sha(Files.readAllBytes(source.resolve("identity.json")))),"Changed imported identity");
        var normalized=original.path("policy").deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode)normalized).put("schema",2).put("allow-drawn-pilot",true);
        require(normalized.equals(JSON.valueToTree(AnchorCalibrationPolicy.POLICY)),"Imported pilot used another budget or design");
        for(var file:budget.path("files")) {
            Path path=source.resolve(file.path("path").asText()).normalize();require(path.startsWith(source),"Foreign imported file path");
            require(sha(Files.readAllBytes(path)).equals(file.path("sha256").asText()),"Changed sealed pilot bytes");
        }
        int count=0;String run=original.path("runId").asText();
        try(var files=Files.walk(source)) {
            for(Path attempt:files.filter(p->p.getFileName().toString().equals("attempt.json")).toList()) {
                var a=JSON.readTree(Files.readAllBytes(attempt));var start=JSON.treeToValue(a.path("start"),Start.class);var side=Side.valueOf(a.path("side").asText());
                require(a.path("runId").asText().equals(run),"Foreign imported attempt");
                Path directory=attempt.getParent();var result=JSON.readTree(Files.readAllBytes(directory.resolve("result.json")));
                if(result.has("availabilityFailure")) {
                    result=FourProfileEvidenceTest.verify(directory,run);
                    require(result.path("availabilityFailure").path("kind").asText().equals("OPERATIONAL_STOP")
                            &&result.path("scoreTwice").asInt()==-1&&result.path("result").asText().equals("IN_PROGRESS"),"Invalid interrupted diagnostic");
                    require(directory.getParent().getFileName().toString().startsWith("fallback-"),"A final/pilot result cannot be stopped for selection");
                } else verify(directory,run,start,side);
                count++;
            }
        }
        require(count==budget.path("attempted").asInt()&&count>=16&&count<=24,"Invalid imported attempted-game count");
        return count;
    }

    static Map<String,String> runtimeAssets(Path loader)throws Exception {
        var manifest=JSON.readTree(Files.readAllBytes(ProjectRoot.locate().resolve("web/src/main/web/stockfish/manifest.json")));
        require(manifest.path("sourceCommit").asText().equals(LITE_SOURCE),"Foreign Lite source");
        require(loader.getFileName().toString().equals("stockfish-19-lite-single.js"),"Unexpected Lite loader");
        var checked=new TreeMap<String,String>();
        for(var file:manifest.path("files")) {
            String name=file.path("path").asText();
            require(!name.contains("/")&&!name.contains("\\")&&!name.contains(".."),"Unsafe runtime manifest path");
            Path asset=loader.toAbsolutePath().getParent().resolve(name);byte[] bytes=Files.readAllBytes(asset);
            require(bytes.length==file.path("bytes").asInt()&&sha(bytes).equals(file.path("sha256").asText()),"Changed Lite runtime: "+name);
            checked.put(name,sha(bytes));
        }
        require(LITE_SHA.equals(checked.get("stockfish-19-lite-single.wasm")),"Foreign Lite WASM");
        return checked;
    }

    static List<Start> pilot(String profile,int nodes) {
        int elo=ChessYaml.number(AnchorCalibrationPolicy.profile(profile),"anchor-elo");
        return List.of(new Start(profile+"-flank-a-n"+nodes,profile,"flank-a",PILOT_A,0,elo,nodes),
                new Start(profile+"-flank-b-n"+nodes,profile,"flank-b",PILOT_B,1,elo,nodes));
    }
    static List<Start> finals(Map<String,Integer> selected) {
        var output=new ArrayList<Start>();
        var openings=OpeningCatalog.load().stream().filter(o->o.steps().size()>=10).sorted(Comparator.comparing(OpeningCatalog.Opening::id)).toList();
        for(var entry:selected.entrySet()) {
            String profile=entry.getKey();int count=ChessYaml.number(AnchorCalibrationPolicy.profile(profile),"final-pairs");
            var starts=new ArrayList<Start>();
            for(int prefix:List.of(6,10))for(var o:openings) {
                String moves=uci(o.steps().subList(0,prefix).stream().map(OpeningCatalog.Step::move).toList());
                if(Set.of(LiteOpponentRating.cluster(PILOT_A),LiteOpponentRating.cluster(PILOT_B)).contains(LiteOpponentRating.cluster(moves)))
                    throw new IllegalArgumentException("Pilot/final structural contamination");
                starts.add(new Start(profile+"-"+o.id()+"-p"+prefix,profile,o.id(),moves,prefix,
                        ChessYaml.number(AnchorCalibrationPolicy.profile(profile),"anchor-elo"),entry.getValue()));
            }
            if(starts.size()<count)throw new IllegalArgumentException("Insufficient final starts");
            output.addAll(starts.subList(0,count));
        }
        return output;
    }
    private static List<AnchorCalibrationPolicy.Pilot> pilotScores(Path phase,String run,List<Start> starts,String profile)throws Exception {
        var grouped=new TreeMap<Integer,int[]>();
        for(var start:starts)if(start.profile().equals(profile))for(Side side:Side.values()) {
            var r=verify(phase.resolve(start.id()+"-"+side),run,start,side);
            int s=r.path("scoreTwice").asInt();grouped.computeIfAbsent(start.anchorNodes(),ignored->new int[4])[s==2?0:s==1?1:s==0?2:3]++;
        }
        var result=new ArrayList<AnchorCalibrationPolicy.Pilot>();
        grouped.forEach((n,c)->result.add(new AnchorCalibrationPolicy.Pilot(n,c[0],c[1],c[2],c[3])));return result;
    }
    private static void playAll(Path out,String phase,String run,List<Start> starts,String anchor,String lite,AtomicInteger attempts)throws Exception {
        Path directory=out.resolve(phase);Files.createDirectory(directory);write(directory.resolve("plan.json"),Map.of("runId",run,"phase",phase,"starts",starts));
        var jobs=new ArrayList<Callable<Void>>();
        for(var start:starts)for(Side side:Side.values())jobs.add(()->{
            if(attempts.incrementAndGet()>ChessYaml.number(AnchorCalibrationPolicy.POLICY,"max-attempted-games"))throw new IllegalStateException("Attempt ceiling exceeded");
            play(directory,run,start,side,anchor,lite);return null;
        });
        try(var pool=Executors.newFixedThreadPool(3)){for(var future:pool.invokeAll(jobs))future.get();}
    }
    private static void play(Path out,String run,Start start,Side side,String binary,String lite)throws Exception {
        String id=start.id()+"-"+side;Path dir=out.resolve(id);Files.createDirectory(dir);
        write(dir.resolve("attempt.json"),Map.of("runId",run,"start",start,"side",side));
        boolean external=start.profile().equals("STOCKFISH_LITE");var level=external?MatchSetup.Level.HARD:MatchSetup.Level.valueOf(start.profile());
        var game=initial(start,side);
        var audit=new ArrayList<Object>();
        var commands=List.of("setoption name Threads value 1","setoption name Hash value 16","setoption name UCI_LimitStrength value true",
                "setoption name UCI_Elo value "+start.anchorElo(),"ucinewgame");
        try(var anchor=new Uci(new ProcessBuilder(binary).start());var owner=external?coaching(lite,audit):null;
                var ledger=Files.newBufferedWriter(dir.resolve("steps.jsonl"),StandardOpenOption.CREATE_NEW)) {
            for(String command:commands)anchor.send(command);anchor.ready();write(dir.resolve("anchor-commands.json"),commands);
            while(game.result()==ChessMatch.Result.IN_PROGRESS&&game.ply()<ChessYaml.number(AnchorCalibrationPolicy.POLICY,"max-plies")) {
                audit.clear();long began=System.nanoTime();Move move;Object evidence;boolean subject=game.position().turn()==side;
                if(subject&&external){var book=game.stockfishBookMove();move=owner.chooseOpponentMove(game);evidence=book==null?List.copyOf(audit):Map.of("source","shared-hard-book","move",move.uci());}
                else if(subject){var actual=game.analyzeBot(level);move=actual.decision().move();evidence=actual;}
                else{var pick=anchor.pick("startpos moves "+uci(game.moveHistory()),start.anchorNodes(),1,false);move=pick.move();evidence=pick.evidence();}
                var row=new LinkedHashMap<String,Object>();row.put("runId",run);row.put("gameId",id);row.put("before",game.checkpoint());row.put("ply",game.ply());
                row.put("side",game.position().turn());row.put("actor",subject?start.profile():"ANCHOR");row.put("move",move.uci());row.put("evidence",evidence);row.put("elapsedNanos",System.nanoTime()-began);
                ledger.write(JSON.writeValueAsString(row));ledger.newLine();ledger.flush();game=game.play(move);
            }
        } catch(Exception error) {
            write(dir.resolve("failure.json"),Map.of("runId",run,"id",id,"checkpoint",game.checkpoint(),"error",error.toString(),"observations",audit));throw error;
        }
        var result=new LinkedHashMap<String,Object>();result.put("runId",run);result.put("id",id);result.put("family",start.family());result.put("profile",start.profile());result.put("side",side);
        result.put("anchorElo",start.anchorElo());result.put("anchorNodes",start.anchorNodes());result.put("result",game.result());result.put("plies",game.ply());result.put("checkpoint",game.checkpoint());result.put("scoreTwice",score(game.result(),side));
        result.put("stepsSha256",sha(Files.readAllBytes(dir.resolve("steps.jsonl"))));result.put("anchorCommandsSha256",sha(Files.readAllBytes(dir.resolve("anchor-commands.json"))));write(dir.resolve("result.json"),result);
        Files.writeString(dir.resolve("game.pgn"),pgn(id,start.profile(),side,start.anchorElo(),game),StandardOpenOption.CREATE_NEW);
        System.out.println(out.getFileName()+" "+id+" "+game.result()+" "+game.ply());
    }
    static JsonNode verify(Path dir,String run,Start expected,Side side)throws Exception {
        var result=FourProfileEvidenceTest.verify(dir,run);
        require(result.path("id").asText().equals(expected.id()+"-"+side)&&result.path("profile").asText().equals(expected.profile())
                &&result.path("family").asText().equals(expected.family())&&result.path("side").asText().equals(side.name())
                &&result.path("anchorElo").asInt()==expected.anchorElo()&&result.path("anchorNodes").asInt()==expected.anchorNodes(),"Foreign anchor, subject or start");
        var first=JSON.readTree(Files.readAllLines(dir.resolve("steps.jsonl")).getFirst());
        var initial=ChessMatch.restore(first.path("before").asText());
        require(initial.checkpoint().equals(initial(expected,side).checkpoint()),"Foreign opening, setup or repertoire choice");
        require(result.path("plies").asInt()==ChessMatch.restore(result.path("checkpoint").asText()).ply(),"Invented ply count");
        if(result.path("result").asText().equals("IN_PROGRESS"))require(result.path("plies").asInt()==ChessYaml.number(AnchorCalibrationPolicy.POLICY,"max-plies"),"Early censoring");
        byte[] commands=Files.readAllBytes(dir.resolve("anchor-commands.json"));
        require(sha(commands).equals(result.path("anchorCommandsSha256").asText()),"Changed anchor initialization");
        var observed=JSON.readTree(commands);
        require(observed.equals(JSON.valueToTree(List.of("setoption name Threads value 1","setoption name Hash value 16","setoption name UCI_LimitStrength value true",
                "setoption name UCI_Elo value "+expected.anchorElo(),"ucinewgame"))),"Foreign initialized strength");
        return result;
    }
    private static ChessMatch initial(Start start,Side side) {
        boolean external=start.profile().equals("STOCKFISH_LITE");
        var level=external?MatchSetup.Level.HARD:MatchSetup.Level.valueOf(start.profile());
        var game=ChessMatch.start(new MatchSetup(side.other(),level,false,"Atlas",external?MatchSetup.OpponentEngine.STOCKFISH_LITE:MatchSetup.OpponentEngine.NATIVE),start.choice());
        for(String move:start.moves().split(" "))game=game.play(Move.fromUci(move));
        return game;
    }
    static void summarize(Path root,String run,List<Start> starts)throws Exception {
        var result=new LinkedHashMap<String,Object>();
        for(String profile:List.of("BASIC","STOCKFISH_LITE")) {
            var rows=new ArrayList<AiProfileRating.Game>();
            for(var start:starts)if(start.profile().equals(profile))for(Side side:Side.values()) {
                var r=verify(root.resolve("final").resolve(start.id()+"-"+side),run,start,side);
                rows.add(new AiProfileRating.Game(r.path("id").asText(),start.id(),LiteOpponentRating.cluster(start.moves()),side.name(),r.path("scoreTwice").asInt()));
            }
            if(rows.isEmpty()){result.put(profile,Map.of("status","PILOT_INELIGIBLE"));continue;}
            var summary=AiProfileRating.summarizeClusters(rows,ChessYaml.number(AnchorCalibrationPolicy.profile(profile),"anchor-elo"),
                    ChessYaml.number(AnchorCalibrationPolicy.POLICY,"bootstrap-samples"),ChessYaml.number(AnchorCalibrationPolicy.POLICY,"bootstrap-seed"));
            result.put(profile,Map.of("summary",summary,"finiteInterval",AnchorCalibrationPolicy.finiteInterval(summary),"policyEligible",AnchorCalibrationPolicy.usable(summary)));
        }
        write(root.resolve("ratings.json"),result);
    }
    private static void require(boolean condition,String message){if(!condition)throw new IllegalArgumentException(message);}
}
