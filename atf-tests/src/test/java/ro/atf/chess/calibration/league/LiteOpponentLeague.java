package ro.atf.chess.calibration.league;

import ro.atf.chess.calibration.FourProfileEvidenceTest;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.resources.ChessYaml;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.calibration.rating.AiProfileRating;
import ro.atf.chess.opening.study.OpeningCatalog;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;
import static ro.atf.chess.calibration.FourProfileMeasurement.*;

/** Predeclared anchor selection is separate from the final family-cluster estimate. */
final class LiteOpponentLeague {
    record Start(String id,String family,String moves,long choice,int nodes) { }
    static final Map<?,?> POLICY=ChessYaml.resource("lite-opponent-calibration.yaml");
    static final int ELO=ChessYaml.number(POLICY,"anchor-elo"), CAP=ChessYaml.number(POLICY,"max-plies");

    public static void main(String[] args)throws Exception {
        if(args.length!=3)throw new IllegalArgumentException("External output, anchor executable, Lite loader");
        validatePolicy(POLICY);
        Path out=Path.of(args[0]).toAbsolutePath().normalize();
        if(out.startsWith(ProjectRoot.locate())||Files.exists(out.resolve("identity.json")))throw new IllegalArgumentException("Fresh external evidence only");
        Files.createDirectories(out);
        int pilotFamilies=ChessYaml.number(POLICY,"pilot-families"), finalFamilies=ChessYaml.number(POLICY,"final-families");
        int maxPrefix=ChessYaml.list(POLICY,"final-prefix-plies").stream().mapToInt(p->((Number)p).intValue()).max().orElseThrow();
        var excluded=new HashSet<>(ChessYaml.list(POLICY,"excluded-families"));
        var openings=OpeningCatalog.load().stream().filter(o->o.steps().size()>=maxPrefix&&!excluded.contains(o.id())).sorted(Comparator.comparing(OpeningCatalog.Opening::id)).limit(pilotFamilies+finalFamilies).toList();
        if(openings.size()!=pilotFamilies+finalFamilies)throw new IllegalArgumentException("Insufficient authored families");
        String run=UUID.randomUUID().toString();
        write(out.resolve("identity.json"),Map.of("runId",run,"policy",POLICY,"families",openings.stream().map(OpeningCatalog.Opening::id).toList(),
                "liteSha256",LITE_SHA,"anchorSha256",sha(Files.readAllBytes(Path.of(args[1]))),"scope","Offline product opponent, no human/FIDE Elo or Native gain claim"));
        var pilot=new ArrayList<Start>();
        for(var n:ChessYaml.list(POLICY,"anchor-nodes"))for(var o:openings.subList(0,pilotFamilies))pilot.add(start(o,4,((Number)n).intValue()));
        write(out.resolve("pilot-plan.json"),pilot); playAll(out.resolve("pilot"),run,pilot,args[1],args[2]);
        var scores=pilotScores(out.resolve("pilot"),pilot);
        double low=((Number)POLICY.get("eligible-score-low")).doubleValue(), high=((Number)POLICY.get("eligible-score-high")).doubleValue();
        double target=((Number)POLICY.get("target-score")).doubleValue();
        boolean eligible=scores.values().stream().anyMatch(s->s>=low&&s<=high);
        if(!eligible) {
            boolean strong=scores.values().stream().mapToDouble(Double::doubleValue).average().orElseThrow()>.5;
            int fallback=ChessYaml.number(POLICY,strong?"fallback-high-nodes":"fallback-low-nodes");
            var extra=openings.subList(0,pilotFamilies).stream().map(o->start(o,6,fallback)).toList();
            write(out.resolve("pilot-extra-plan.json"),extra);playAll(out.resolve("pilot-extra"),run,extra,args[1],args[2]);
            scores.putAll(pilotScores(out.resolve("pilot-extra"),extra));
        }
        int nodes=scores.entrySet().stream().min(Comparator.comparingDouble(e->Math.abs(e.getValue()-target))).orElseThrow().getKey();
        var finals=new ArrayList<Start>();
        for(var o:openings.subList(pilotFamilies,pilotFamilies+finalFamilies))for(var p:ChessYaml.list(POLICY,"final-prefix-plies"))finals.add(start(o,((Number)p).intValue(),nodes));
        if(finals.size()*2+pilot.size()*2+2*pilotFamilies>ChessYaml.number(POLICY,"max-total-games"))throw new IllegalArgumentException("Game ceiling violated");
        write(out.resolve("selection.json"),Map.of("pilotScores",scores,"selectedNodes",nodes,"selection","Closest pilot score to .5; no final outcome used"));
        write(out.resolve("final-plan.json"),finals);
        write(out.resolve("rating-clusters.json"),LiteOpponentRating.clusterPlan(out));
        playAll(out.resolve("final"),run,finals,args[1],args[2]);
        var rows=new ArrayList<AiProfileRating.Game>();
        for(var s:finals)for(var side:Side.values()) {
            var r=FourProfileEvidenceTest.verify(out.resolve("final").resolve(s.id()+"-"+side),run);
            rows.add(new AiProfileRating.Game(r.path("id").asText(),s.id(),LiteOpponentRating.cluster(s.moves()),side.name(),r.path("scoreTwice").asInt()));
        }
        write(out.resolve("rating-clustered.json"),AiProfileRating.summarizeClusters(rows,ELO,ChessYaml.number(POLICY,"bootstrap-samples"),ChessYaml.number(POLICY,"bootstrap-seed")));
    }

    static void validatePolicy(Map<?,?> policy) {
        int pilots=ChessYaml.number(policy,"pilot-families"), finals=ChessYaml.number(policy,"final-families");
        var prefixes=ChessYaml.list(policy,"final-prefix-plies");var nodes=ChessYaml.list(policy,"anchor-nodes");
        int limit=ChessYaml.number(policy,"max-total-games");
        int prior=ChessYaml.number(policy,"prior-attempted-games");
        int maximum=2*pilots*(nodes.size()+1)+2*finals*prefixes.size();
        double low=((Number)policy.get("eligible-score-low")).doubleValue(),high=((Number)policy.get("eligible-score-high")).doubleValue(),target=((Number)policy.get("target-score")).doubleValue();
        if(pilots<2||finals<2||prefixes.isEmpty()||new HashSet<>(prefixes).size()!=prefixes.size()
                ||prefixes.stream().anyMatch(p->!(p instanceof Number n)||n.intValue()<2||n.intValue()>16)
                ||nodes.isEmpty()||nodes.stream().anyMatch(p->!(p instanceof Number n)||n.intValue()<1000)
                ||maximum>limit||prior<0||limit+prior>100||!(0<low&&low<target&&target<high&&high<1))
            throw new IllegalArgumentException("Invalid or over-budget calibration policy");
    }

    private static Start start(OpeningCatalog.Opening o,int prefix,int nodes) {
        String moves=uci(o.steps().subList(0,prefix).stream().map(OpeningCatalog.Step::move).toList());
        return new Start(o.id()+"-p"+prefix+"-n"+nodes,o.id(),moves,prefix,nodes);
    }
    private static Map<Integer,Double> pilotScores(Path out,List<Start> starts)throws Exception {
        var scores=new TreeMap<Integer,List<Double>>();
        for(var s:starts)for(var side:Side.values()) {
            var r=JSON.readTree(Files.readString(out.resolve(s.id()+"-"+side).resolve("result.json")));
            int score=r.path("scoreTwice").asInt();
            if(score>=0)scores.computeIfAbsent(s.nodes(),ignored->new ArrayList<>()).add(score/2.0);
        }
        var result=new TreeMap<Integer,Double>();scores.forEach((n,values)->result.put(n,values.stream().mapToDouble(Double::doubleValue).average().orElseThrow()));
        if(result.isEmpty())throw new IllegalArgumentException("Pilot has no resolved games; do not fit an anchor");
        return result;
    }
    private static void playAll(Path out,String run,List<Start> starts,String anchor,String lite)throws Exception {
        Files.createDirectories(out);
        var jobs=new ArrayList<Callable<Void>>();
        for(var start:starts)for(var side:Side.values())jobs.add(()->{play(out,run,start,side,anchor,lite);return null;});
        try(var pool=Executors.newFixedThreadPool(3)){for(var future:pool.invokeAll(jobs))future.get();}
    }
    private static void play(Path out,String run,Start start,Side side,String binary,String lite)throws Exception {
        String id=start.id()+"-"+side;Path dir=out.resolve(id);Files.createDirectory(dir);
        var setup=new MatchSetup(side.other(),MatchSetup.Level.HARD,false,"Atlas",MatchSetup.OpponentEngine.STOCKFISH_LITE);
        var game=ChessMatch.start(setup,start.choice());
        for(var raw:start.moves().split(" "))game=game.play(Move.fromUci(raw));
        var audit=new ArrayList<Object>();
        try(var anchor=new Uci(new ProcessBuilder(binary).start());var owner=coaching(lite,audit);
            var ledger=Files.newBufferedWriter(dir.resolve("steps.jsonl"),StandardOpenOption.CREATE_NEW)) {
            anchor.send("setoption name Threads value 1");anchor.send("setoption name Hash value 16");
            anchor.send("setoption name UCI_LimitStrength value true");anchor.send("setoption name UCI_Elo value "+ELO);
            anchor.send("ucinewgame");anchor.ready();
            while(game.result()==ChessMatch.Result.IN_PROGRESS&&game.ply()<CAP) {
                audit.clear();long began=System.nanoTime();Move move;Object evidence;boolean subject=game.position().turn()==side;
                if(subject){var book=game.stockfishBookMove();move=owner.chooseOpponentMove(game);evidence=book==null?List.copyOf(audit):Map.of("source","shared-hard-book","move",move.uci());}
                else{var pick=anchor.pick("startpos moves "+uci(game.moveHistory()),start.nodes(),1,false);move=pick.move();evidence=pick.evidence();}
                var row=new LinkedHashMap<String,Object>();row.put("runId",run);row.put("gameId",id);row.put("before",game.checkpoint());row.put("ply",game.ply());
                row.put("side",game.position().turn());row.put("actor",subject?"STOCKFISH_LITE":"ANCHOR");row.put("move",move.uci());row.put("evidence",evidence);row.put("elapsedNanos",System.nanoTime()-began);
                ledger.write(JSON.writeValueAsString(row));ledger.newLine();ledger.flush();game=game.play(move);
            }
        } catch(Exception error) {
            write(dir.resolve("failure.json"),Map.of("runId",run,"id",id,"checkpoint",game.checkpoint(),"error",error.toString(),"observations",audit));throw error;
        }
        var r=new LinkedHashMap<String,Object>();r.put("runId",run);r.put("id",id);r.put("family",start.family());r.put("profile","STOCKFISH_LITE");r.put("side",side);
        r.put("anchorElo",ELO);r.put("anchorNodes",start.nodes());r.put("result",game.result());r.put("plies",game.ply());r.put("checkpoint",game.checkpoint());r.put("scoreTwice",score(game.result(),side));
        r.put("stepsSha256",sha(Files.readAllBytes(dir.resolve("steps.jsonl"))));write(dir.resolve("result.json"),r);
        Files.writeString(dir.resolve("game.pgn"),pgn(id,"STOCKFISH_LITE",side,ELO,game),StandardOpenOption.CREATE_NEW);
        System.out.println(out.getFileName()+" "+id+" "+game.result()+" "+game.ply());
    }
}
