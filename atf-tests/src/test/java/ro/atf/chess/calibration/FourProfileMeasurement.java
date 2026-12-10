package ro.atf.chess.calibration;

import ro.atf.chess.calibration.league.AiLeague;
import ro.atf.chess.engine.hard.HardMaster;
import ro.atf.chess.engine.hard.confirmation.HardConfirmationLeague;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.engine.stockfish.StockfishCoaching;
import ro.atf.chess.engine.stockfish.StockfishTransport;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.puzzle.QuestCatalog;
import ro.atf.chess.resources.ChessYaml;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.calibration.rating.AiProfileRating;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;
import ro.atf.chess.match.MatchSetup.Level;

/** Opt-in offline collector. Original work is flushed before the selected move is applied. */
public final class FourProfileMeasurement {
    static final List<String> PROFILES = List.of("BASIC", "ADVANCED", "HARD", "STOCKFISH_LITE");
    public static final String LITE_SHA = "ee4f115bdb2d32cadf96cada104a05b5ec257d7ad6f57582190b49bc71f096de";
    public static final String LITE_SOURCE = "0d5dd7944f88c817c07a26bc4fb1905d5f9c46d6";
    public static final com.fasterxml.jackson.databind.ObjectMapper JSON = LearningGameAudit.mapper();
    static final int CAP = 220;
    private record Chapter(String name, List<QuestCatalog.Quest> quests) { }
    public record Pick(Move move, Object evidence) { }

    public static void main(String[] args) throws Exception {
        if (args.length != 4) throw new IllegalArgumentException("league|puzzles, external output, anchor executable, Lite JS");
        Path out = Path.of(args[1]).toAbsolutePath().normalize();
        if (out.startsWith(ProjectRoot.locate())) throw new IllegalArgumentException("External observations only");
        if (args[0].equals("summarize")) { summarize(out); return; }
        if (args[0].equals("seal-incomplete")) { sealIncomplete(out); return; }
        Files.createDirectories(out);
        Path plan = out.resolve("plan.json");
        boolean resume=args[0].equals("league-resume");
        if (Files.exists(plan) && !resume) throw new IllegalArgumentException("Preserve completed and interrupted observations");
        if (HardMaster.usesA()) throw new IllegalArgumentException("This collector pins Native LEGACY");
        String run = resume ? JSON.readTree(Files.readString(plan)).path("runId").asText() : UUID.randomUUID().toString();
        var selected = System.getProperty("chess.measure.profile", "ALL").equals("ALL") ? PROFILES
                : List.of(System.getProperty("chess.measure.profile"));
        if (!PROFILES.containsAll(selected)) throw new IllegalArgumentException("Unknown selected profile");
        var starts = AiLeague.load(ChessYaml.resource("ai-league.yaml")).openings();
        var fields = new LinkedHashMap<String,Object>();
        fields.put("runId", run); fields.put("source", sourceRevision()); fields.put("profiles", selected);
        try(var bytes=FourProfileMeasurement.class.getResourceAsStream("FourProfileMeasurement.class")) {
            if(bytes==null)throw new IllegalStateException("Missing producer bytecode identity");
            fields.put("producerClassSha256",sha(bytes.readAllBytes()));
        }
        fields.put("scope", args[0]); fields.put("maxPlies", CAP); fields.put("anchorNodes", 6000);
        fields.put("anchorEloNative", 1500); fields.put("anchorEloLite", 2600);
        fields.put("liteNodes", 200000); fields.put("liteMultiPV", 1); fields.put("liteSha256", LITE_SHA);
        fields.put("anchorSha256", sha(Files.readAllBytes(Path.of(args[2]))));
        fields.put("starts", starts.stream().map(s -> Map.of("id",s.id(),"moves",s.moves())).toList());
        fields.put("sampling", "12 consumed opening families, one color pair per family; diagnostic, not fresh transfer");
        fields.put("puzzlePolicy", "Ordinary opponent first; authored key read after search. Canonical defenses; stop at first unaccepted stage. Not all-free-defense proof.");
        if(!resume) write(plan, fields);
        try (var pool = Executors.newFixedThreadPool(args[0].startsWith("league") ? 3 : 4)) {
            var jobs = new ArrayList<Callable<Void>>();
            if (args[0].startsWith("league")) {
                // Interleave profiles; no profile can benefit from selecting a completed subset.
                for (var start : starts) for (String profile : selected) for (Side side : Side.values()) {
                    jobs.add(() -> { game(out,run,profile,start,side,args[2],args[3]); return null; });
                }
            } else if (args[0].equals("puzzles")) {
                for (String profile : selected) jobs.add(() -> { puzzles(out,run,profile,args[3]); return null; });
            } else throw new IllegalArgumentException("Unknown measurement");
            var futures = pool.invokeAll(jobs);
            for (var future : futures) future.get();
        }
        if (args[0].startsWith("league")) {
            var summaries = new LinkedHashMap<String,Object>();
            for (String profile : selected) {
                var games = new ArrayList<AiProfileRating.Game>();
                for (var start : starts) for (Side side : Side.values()) {
                    var result = JSON.readTree(Files.readString(out.resolve(profile+"-"+start.id()+"-"+side).resolve("result.json")));
                    games.add(new AiProfileRating.Game(result.path("id").asText(),start.id(),start.id(),side.name(),result.path("scoreTwice").asInt()));
                }
                summaries.put(profile,AiProfileRating.summarize(games, profile.equals("STOCKFISH_LITE")?2600:1500,20000,41273));
            }
            write(out.resolve("ratings.json"),summaries);
        }
    }

    static void summarize(Path root) throws Exception {
        var summaries=new LinkedHashMap<String,Object>();
        for(String profile:PROFILES) {
            Path league=root.resolve(profile.equals("STOCKFISH_LITE")?"lite-web-league":"league");
            var plan=JSON.readTree(Files.readString(league.resolve("plan.json")));
            var games=new ArrayList<AiProfileRating.Game>();
            for(var start:plan.path("starts"))for(Side side:Side.values()) {
                String id=profile+"-"+start.path("id").asText()+"-"+side;
                var result=FourProfileEvidenceTest.verify(league.resolve(id),plan.path("runId").asText());
                games.add(new AiProfileRating.Game(id,start.path("id").asText(),start.path("id").asText(),side.name(),result.path("scoreTwice").asInt()));
            }
            summaries.put(profile,AiProfileRating.summarize(games,profile.equals("STOCKFISH_LITE")?2600:1500,20000,41273));
        }
        write(root.resolve("ratings.json"),summaries);
    }

    /** Records missing completions as unavailable, never as draws or completed games. Original bytes stay intact. */
    static void sealIncomplete(Path league) throws Exception {
        var plan=JSON.readTree(Files.readString(league.resolve("plan.json")));
        for(var start:plan.path("starts"))for(Side side:Side.values()) {
            String id="STOCKFISH_LITE-"+start.path("id").asText()+"-"+side;
            Path dir=league.resolve(id);
            if(Files.exists(dir.resolve("result.json")))continue;
            ChessMatch game=null;
            for(String line:Files.readAllLines(dir.resolve("steps.jsonl"))) {
                var row=JSON.readTree(line);
                if(game==null)game=ChessMatch.restore(row.path("before").asText());
                if(!game.checkpoint().equals(row.path("before").asText()))throw new IllegalArgumentException("Broken prefix");
                game=game.play(Move.fromUci(row.path("move").asText()));
            }
            if(game==null||game.result()!=ChessMatch.Result.IN_PROGRESS)throw new IllegalArgumentException("Missing or non-live interrupted prefix");
            var failure=Map.of("kind","COLLECTION_INCOMPLETE","message","The collector exited unsuccessfully before this game produced a result. The run log reports No exact PV for Stockfish bestmove; per-game failing raw UCI was not captured.");
            var result=new LinkedHashMap<String,Object>();result.put("runId",plan.path("runId").asText());result.put("id",id);
            result.put("profile","STOCKFISH_LITE");result.put("family",start.path("id").asText());result.put("side",side);
            result.put("anchorElo",2600);result.put("scoreTwice",-1);result.put("result",game.result());result.put("checkpoint",game.checkpoint());
            result.put("plies",game.ply());result.put("availabilityFailure",failure);result.put("stepsSha256",sha(Files.readAllBytes(dir.resolve("steps.jsonl"))));
            write(dir.resolve("result.json"),result);
            Files.writeString(dir.resolve("game.pgn"),pgn(id,"STOCKFISH_LITE",side,2600,game),StandardOpenOption.CREATE_NEW);
        }
    }

    private static void game(Path out,String run,String profile,AiLeague.Opening start,Side side,String anchor,String lite) throws Exception {
        String id=profile+"-"+start.id()+"-"+side;
        Path dir=out.resolve(id);
        if(Files.isRegularFile(dir.resolve("result.json")))return;
        Files.createDirectories(dir);
        boolean external=profile.equals("STOCKFISH_LITE");
        Level level=external?Level.HARD:Level.valueOf(profile);
        var setup=new MatchSetup(side.other(),level,false,"Atlas",external?MatchSetup.OpponentEngine.STOCKFISH_LITE:MatchSetup.OpponentEngine.NATIVE);
        var game=ChessMatch.start(setup,0);
        for(String move:start.moves().split(" ")) game=game.play(Move.fromUci(move));
        boolean continuation=Files.exists(dir.resolve("steps.jsonl"));
        if(continuation) {
            for(String line:Files.readAllLines(dir.resolve("steps.jsonl"))) {
                var row=JSON.readTree(line);
                if(!row.path("runId").asText().equals(run)||!row.path("before").asText().equals(game.checkpoint()))throw new IllegalArgumentException("Foreign continuation");
                game=game.play(Move.fromUci(row.path("move").asText()));
            }
            write(dir.resolve("continuation.json"),Map.of("prefixSha256",sha(Files.readAllBytes(dir.resolve("steps.jsonl"))),
                    "checkpoint",game.checkpoint(),"reason","Exact-prefix technical continuation after matching the actual bestmove to its observed exact PV; new anchor session, original settings; no result selection"));
        }
        int anchorElo=external?2600:1500;
        var original=new ArrayList<Object>();
        try(var opponent=new Uci(new ProcessBuilder(anchor).start());
            var coach=external?coaching(lite,original):null;
            var ledger=Files.newBufferedWriter(dir.resolve("steps.jsonl"),continuation?StandardOpenOption.APPEND:StandardOpenOption.CREATE_NEW)) {
            opponent.send("setoption name Threads value 1"); opponent.send("setoption name Hash value 16");
            opponent.send("setoption name UCI_LimitStrength value true"); opponent.send("setoption name UCI_Elo value "+anchorElo);
            opponent.send("ucinewgame"); opponent.ready();
            while(game.result()==ChessMatch.Result.IN_PROGRESS && game.ply()<CAP) {
                long began=System.nanoTime(); Pick pick;
                if(game.position().turn()==side) {
                    if(external) {
                        original.clear(); var book=game.stockfishBookMove();
                        Move move=coach.chooseOpponentMove(game);
                        pick=new Pick(move,book!=null?Map.of("source","shared-hard-book","move",move.uci()):List.copyOf(original));
                    } else {
                        var actual=game.analyzeBot(level); pick=new Pick(actual.decision().move(),actual);
                    }
                } else pick=opponent.pick("startpos moves "+uci(game.moveHistory()),6000,1,false);
                long nanos=System.nanoTime()-began;
                if(!game.position().legalMoves().contains(pick.move())) throw new IllegalStateException("Illegal decision "+id);
                var record=new LinkedHashMap<String,Object>(); record.put("runId",run); record.put("gameId",id);
                record.put("ply",game.ply()); record.put("before",game.checkpoint()); record.put("side",game.position().turn());
                record.put("actor",game.position().turn()==side?profile:"ANCHOR"); record.put("move",pick.move().uci());
                record.put("elapsedNanos",nanos); record.put("evidence",pick.evidence());
                ledger.write(JSON.writeValueAsString(record)); ledger.newLine(); ledger.flush();
                game=game.play(pick.move());
            }
        }
        int score=score(game.result(),side);
        var result=new LinkedHashMap<String,Object>();result.put("runId",run);result.put("id",id);result.put("profile",profile);
        result.put("family",start.id());result.put("side",side);result.put("anchorElo",anchorElo);result.put("scoreTwice",score);
        result.put("result",game.result());result.put("checkpoint",game.checkpoint());result.put("plies",game.ply());
        result.put("stepsSha256",sha(Files.readAllBytes(dir.resolve("steps.jsonl"))));
        write(dir.resolve("result.json"),result);
        Files.writeString(dir.resolve("game.pgn"),pgn(id,profile,side,anchorElo,game),StandardOpenOption.CREATE_NEW);
        System.out.println("GAME "+id+" "+game.result()+" plies="+game.ply());
    }

    public static StockfishCoaching coaching(String script,List<Object> audit) {
        var provider=new ExternalEngineAnalysis.Provider("stockfish-19.0.1-lite-single","19.0.1",LITE_SHA,LITE_SOURCE,
                "{\"threads\":1,\"hashMb\":32,\"nodes\":200000,\"limitStrength\":false}");
        return new StockfishCoaching(()-> {
            try{return StockfishTransport.process(new ProcessBuilder("node",script).start(),provider,200000,1);}
            catch(IOException e){throw new UncheckedIOException(e);}
        },new StockfishCoaching.Audit() {
            public void observed(String phase,StockfishTransport.Search search){audit.add(Map.of("phase",phase,"search",search));}
            public void opponent(StockfishTransport.OpponentSearch result){
                try { audit.add(Map.of("phase","opponent-decision","opponent",Map.of("decision",JSON.readTree(result.decision().json()),"transcript",result.transcript()))); }
                catch(IOException failure){throw new UncheckedIOException(failure);}
            }
            public void failed(StockfishTransport.Failure failure){audit.add(Map.of("phase","failed","failure",failure));}
        });
    }

    private static void puzzles(Path out,String run,String profile,String lite) throws Exception {
        var chapters=List.of(new Chapter("mate-in-one",QuestCatalog.load()),new Chapter("mate-in-two",QuestCatalog.loadMateInTwo()),
                new Chapter("mate-in-three",QuestCatalog.loadMateInThree()),new Chapter("tactics",QuestCatalog.loadTactics()),
                new Chapter("training",QuestCatalog.loadTraining()),new Chapter("intermezzo",QuestCatalog.loadIntermezzo()));
        boolean external=profile.equals("STOCKFISH_LITE");Level level=external?Level.HARD:Level.valueOf(profile);
        var summary=new ArrayList<Object>();
        try(var engine=external?new Uci(new ProcessBuilder("node",lite).start()):null;
            var ledger=Files.newBufferedWriter(out.resolve(profile+"-puzzles.jsonl"),StandardOpenOption.CREATE_NEW)) {
            if(engine!=null){engine.send("setoption name Threads value 1");engine.send("setoption name Hash value 32");engine.send("setoption name UCI_LimitStrength value false");engine.send("setoption name Skill Level value 20");engine.send("setoption name UCI_ShowWDL value true");engine.ready();}
            for(var chapter:chapters) {
                int first=0,complete=0,attempts=0;
                for(var quest:chapter.quests()) {
                    var game=ChessMatch.fromPosition(quest.position(),new MatchSetup(quest.position().turn().other(),level,false));
                    boolean all=true;
                    for(int stage=0;stage<quest.playerMoves();stage++) {
                        long began=System.nanoTime(); Pick pick;
                        try {
                            if(external) pick=engine.pick("fen "+quest.fen()+(game.moveHistory().isEmpty()?"":" moves "+uci(game.moveHistory())),200000,1,true);
                            else {var actual=game.analyzeBot(level);pick=new Pick(actual.decision().move(),actual);}
                        } catch (Exception failure) {
                            System.err.println("PUZZLE_FAILURE "+profile+" "+quest.id()+":"+stage+" "+failure);
                            throw failure;
                        }
                        long elapsed=System.nanoTime()-began;
                        if(!game.position().legalMoves().contains(pick.move()))throw new IllegalStateException("Illegal puzzle decision");
                        var verdict=quest.assess(pick.move(),stage);boolean accepted=verdict.continues()||verdict.solved();
                        var record=new LinkedHashMap<String,Object>();record.put("runId",run);record.put("profile",profile);
                        record.put("chapter",chapter.name());record.put("id",quest.id());record.put("fen",quest.fen());record.put("prefix",uci(game.moveHistory()));
                        record.put("stage",stage);record.put("move",pick.move().uci());record.put("evidence",pick.evidence());record.put("elapsedNanos",elapsed);
                        record.put("keyReadAfterSearch",quest.playerMove(stage).uci());record.put("accepted",accepted);
                        ledger.write(JSON.writeValueAsString(record));ledger.newLine();ledger.flush();attempts++;
                        if(stage==0&&accepted)first++;
                        if(!accepted){all=false;break;}
                        if(stage<quest.playerMoves()-1)game=game.play(quest.playerMove(stage)).play(quest.defenseAfter(stage));
                    }
                    if(all)complete++;
                }
                summary.add(Map.of("chapter",chapter.name(),"total",chapter.quests().size(),"first",first,"complete",complete,"attempts",attempts));
                System.out.println("PUZZLES "+profile+" "+chapter.name()+" first="+first+" complete="+complete+"/"+chapter.quests().size());
            }
        }
        write(out.resolve(profile+"-puzzles-summary.json"),Map.of("runId",run,"profile",profile,"chapters",summary,
                "ledgerSha256",sha(Files.readAllBytes(out.resolve(profile+"-puzzles.jsonl")))));
    }

    public static int score(ChessMatch.Result result,Side side) {
        return result==ChessMatch.Result.IN_PROGRESS?-1:result==ChessMatch.Result.WHITE_WINS?(side==Side.WHITE?2:0):
                result==ChessMatch.Result.BLACK_WINS?(side==Side.BLACK?2:0):1;
    }
    public static String uci(List<Move> moves){return String.join(" ",moves.stream().map(Move::uci).toList());}
    public static String sha(byte[] bytes)throws Exception{return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));}
    private static String sourceRevision()throws Exception {
        var process=new ProcessBuilder("git","rev-parse","HEAD").directory(ProjectRoot.locate().toFile()).redirectErrorStream(true).start();
        String value=new String(process.getInputStream().readAllBytes(),StandardCharsets.UTF_8).trim();
        if(process.waitFor()!=0||!value.matches("[0-9a-f]{40}"))throw new IllegalStateException("Cannot identify producer checkout");
        return value;
    }
    public static void write(Path path,Object value)throws Exception{Files.writeString(path,JSON.writerWithDefaultPrettyPrinter().writeValueAsString(value),StandardOpenOption.CREATE_NEW);}
    public static String pgn(String id,String profile,Side side,int anchor,ChessMatch game) {
        String result=switch(game.result()){case WHITE_WINS->"1-0";case BLACK_WINS->"0-1";case IN_PROGRESS->"*";default->"1/2-1/2";};
        var out=new StringBuilder("[Event \"J7 four-profile diagnostic\"]\n[Site \"offline\"]\n[GameId \"").append(id)
                .append("\"]\n[White \"").append(side==Side.WHITE?profile:"SF19-"+anchor).append("\"]\n[Black \"")
                .append(side==Side.BLACK?profile:"SF19-"+anchor).append("\"]\n[Result \"").append(result).append("\"]\n\n");
        for(int p=0;p<game.ply();p++){if(p%2==0)out.append(p/2+1).append(". ");out.append(HardConfirmationLeague.san(game.positionAt(p),game.moveAt(p+1))).append(' ');}
        return out.append(result).append('\n').toString();
    }
    /** Captures the complete original exchange, including the requested node budget and bestmove. */
    public static final class Uci implements AutoCloseable {
        final Process child;final BufferedWriter input;final BlockingQueue<String> lines=new LinkedBlockingQueue<>();
        public Uci(Process child)throws Exception {
            this.child=child;input=new BufferedWriter(new OutputStreamWriter(child.getOutputStream(),StandardCharsets.UTF_8));
            Thread.ofVirtual().start(()->{try(var r=new BufferedReader(new InputStreamReader(child.getInputStream(),StandardCharsets.UTF_8))){for(String s;(s=r.readLine())!=null;)lines.add(s);}catch(IOException e){lines.add("ERROR "+e);}finally{lines.add("EOF");}});
            Thread.ofVirtual().start(()->{try(var r=child.getErrorStream()){r.transferTo(OutputStream.nullOutputStream());}catch(IOException ignored){}});
            send("uci");boolean named=false;for(String s;!(s=next()).equals("uciok");)if(s.startsWith("id name Stockfish 19"))named=true;
            if(!named)throw new IllegalStateException("Foreign engine");
        }
        public void send(String s)throws IOException{input.write(s);input.newLine();input.flush();}
        String next()throws Exception{String s=lines.poll(120,TimeUnit.SECONDS);if(s==null||s.equals("EOF")||s.startsWith("ERROR "))throw new IOException("UCI unavailable: "+s);return s;}
        public void ready()throws Exception{send("isready");while(!next().equals("readyok")){};}
        public Pick pick(String position,int nodes,int pv,boolean clear)throws Exception {
            var raw=new ArrayList<String>();
            if(clear){send("ucinewgame");raw.add("> ucinewgame");}
            String option="setoption name MultiPV value "+pv;send(option);raw.add("> "+option);ready();
            send("position "+position);raw.add("> position "+position);send("go nodes "+nodes);raw.add("> go nodes "+nodes);
            String end;while(!(end=next()).startsWith("bestmove "))raw.add("< "+end);raw.add("< "+end);
            return new Pick(Move.fromUci(end.split(" ")[1]),raw);
        }
        public void close(){try{send("quit");if(!child.waitFor(2,TimeUnit.SECONDS))child.destroyForcibly();}catch(Exception e){child.destroyForcibly();}}
    }
}
