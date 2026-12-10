package ro.atf.chess.android.stockfish;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.engine.stockfish.StockfishCoaching;
import ro.atf.chess.engine.stockfish.StockfishTransport;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class StockfishOpponentModeComponentTest {
    private static final ExternalEngineAnalysis.Provider PROVIDER = new ExternalEngineAnalysis.Provider(
            "stockfish-19-android-x86_64", "19.0.1", "a".repeat(64), "edb0d9db6731067ec50ce619ff372b463bc4dd5d",
            "{\"threads\":1,\"hashMb\":32,\"nodes\":200000,\"limitStrength\":false}");

    @Test void selectedEngineIsPersistedAndCannotFallBackToNative(Checks c) {
        var setup = setup();
        var game = ChessMatch.start(setup, 3);
        var restored = ChessMatch.restore(game.checkpoint());
        c.same("New checkpoint identifies the external-opponent schema", true, game.checkpoint().startsWith("5|3|7|"));
        c.same("Restart preserves Stockfish Lite selection", MatchSetup.OpponentEngine.STOCKFISH_LITE,
                restored.setup().opponentEngine());
        c.same("Restart preserves Hard difficulty", MatchSetup.Level.HARD, restored.setup().level());
        c.same("Analysis preference survives with engine selection", setup, restored.setup());
        c.rejects("External games fail closed if a native bot caller bypasses the engine adapter",
                IllegalStateException.class, restored::chooseBotMove);
        c.same("Older named checkpoints migrate to the Native opponent", MatchSetup.OpponentEngine.NATIVE,
                ChessMatch.restore("6|WHITE|HARD|0|Alex|").setup().opponentEngine());
    }

    @Test void sharedHardBookRunsBeforeStockfishThenExternalMoveIsLegalAndAudited(Checks c) {
        var fake = new Fake(); var audit = new ArrayList<String>();
        try (var coaching = new StockfishCoaching(() -> new StockfishTransport(fake, PROVIDER, 200000, 3),
                new StockfishCoaching.Audit() {
                    public void observed(String phase, StockfishTransport.Search result) { audit.add(phase); }
                    public void opponent(StockfishTransport.OpponentSearch result) { audit.add("opponent-decision"); }
                })) {
            var bookMatch = ChessMatch.start(setup(), 1).play(ChessPosition.Move.fromUci("e2e4"));
            var book = bookMatch.stockfishBookMove();
            c.same("The shared Hard repertoire supplies its known reply", true, book != null);
            c.same("The opening reply is reused without a Stockfish search", book, coaching.chooseOpponentMove(bookMatch));
            c.same("The opening book incurs no UCI search", 0, fake.searches);

            var offBook = ChessMatch.start(setup(), 2).play(ChessPosition.Move.fromUci("a2a3"))
                    .play(ChessPosition.Move.fromUci("a7a6")).play(ChessPosition.Move.fromUci("b2b3"));
            c.same("The unusual prefix exits the repertoire", null, offBook.stockfishBookMove());
            var selected = coaching.chooseOpponentMove(offBook);
            c.same("Stockfish returns a legal root accepted by J7", true, offBook.position().legalMoves().contains(selected));
            c.same("The selected root matches the completed exact PV", selected.uci(), fake.lastBest);
            c.same("The configured node request is explicit", true, fake.commands.contains("go nodes 200000"));
            c.same("The move decision is separately audited", true, audit.contains("opponent-decision"));
        }
    }

    @Test void illegalBestmoveFailsClosedWithoutNativeFallback(Checks c) {
        var fake = new Fake(); fake.badBest = true;
        var offBook = ChessMatch.start(setup(), 2).play(ChessPosition.Move.fromUci("a2a3"))
                .play(ChessPosition.Move.fromUci("a7a6")).play(ChessPosition.Move.fromUci("b2b3"));
        try (var coaching = new StockfishCoaching(() -> new StockfishTransport(fake, PROVIDER, 200000, 3))) {
            c.rejects("An illegal bestmove cannot become a playable move", IllegalArgumentException.class,
                    () -> coaching.chooseOpponentMove(offBook));
            c.same("Invalid Stockfish process is discarded", true, fake.closed);
        }
    }

    @Test void finalBestmoveDoesNotInheritAnotherRootsExactEvaluation(Checks c) {
        var fake = new Fake(); fake.revertedBest = true;
        var game = ChessMatch.start(setup()).play(ChessPosition.Move.fromUci("a2a3"))
                .play(ChessPosition.Move.fromUci("a7a6")).play(ChessPosition.Move.fromUci("b2b3"));
        var results = new ArrayList<StockfishTransport.OpponentSearch>();
        try (var coaching = new StockfishCoaching(() -> new StockfishTransport(fake, PROVIDER, 200000, 3),
                new StockfishCoaching.Audit() {
                    public void observed(String phase, StockfishTransport.Search result) { }
                    public void opponent(StockfishTransport.OpponentSearch result) { results.add(result); }
                })) {
            var selected = coaching.chooseOpponentMove(game);
            c.same("A final root with an exact observed line remains playable", fake.lastBest, selected.uci());
            c.same("Opponent UCI requests one line independently of the coaching configuration", 1, fake.multipv);
            c.same("The decision has no invented score or horizon", false, results.getFirst().decision().json().contains("\"depth\""));
            c.same("Competing observations remain raw audit data", true, results.getFirst().transcript().contains("info depth 9"));
        }
    }

    @Test void AndroidAndWebExposeThePlayableModeAndRouteItToStockfish(Checks c) throws Exception {
        var root = ProjectRoot.locate();
        String android = Files.readString(root.resolve("android/app/src/main/java/ro/atf/chess/android/ChessActivity.java"));
        String choices = Files.readString(root.resolve("android/app/src/main/res/values/match_arrays.xml"));
        String worker = Files.readString(root.resolve("web/src/main/web/engine-worker.mjs"));
        String webSetup = Files.readString(root.resolve("web/src/main/web/game-review.mjs"));
        String bridge = Files.readString(root.resolve("web/src/main/java/ro/atf/chess/ChessWebEngine.java"));
        c.same("Android setup exposes Stockfish Lite", true,
                choices.contains("@string/match_stockfish_lite") && android.contains("MatchSetup.OpponentEngine.STOCKFISH_LITE"));
        c.same("Android's playable turn calls Stockfish, not the native Hard kernel", true,
                android.contains("opponentCoaching().chooseOpponentMove(pending.match())"));
        c.same("Android engine failures release the worker and expose retry for the same position", true,
                android.contains("catch (RuntimeException failed)") && android.contains("botJob = null;")
                        && android.contains("botSaveFailed = true;") && android.contains("renderMatch();"));
        c.same("Web setup exposes a distinct Stockfish Lite option", true,
                webSetup.contains("choice === 'STOCKFISH_LITE'") && webSetup.contains("opponentEngine: stockfish ? 'STOCKFISH_LITE' : 'NATIVE'"));
        c.same("Web worker wires the Java validation bridge before accepting the root", true,
                worker.contains("prepareExternalOpponentMove, validateExternalOpponentMove")
                        && worker.contains("validateExternalOpponentMove(checkpoint, JSON.stringify(observed))"));
        c.same("Java exports context preparation and exact legality validation", true,
                bridge.contains("prepareExternalOpponentMove(String checkpoint)")
                        && bridge.contains("validateExternalOpponentMove(String checkpoint, String observed)"));
    }

    private static MatchSetup setup() {
        return new MatchSetup(ChessPosition.Side.WHITE, MatchSetup.Level.HARD, true, "Alex",
                MatchSetup.OpponentEngine.STOCKFISH_LITE);
    }

    @Test void recordedCatalanAndPetroffBoundsPermitPlayButNeverExactCoaching(Checks c) throws Exception {
        var json=LearningGameAudit.mapper();
        try(var input=getClass().getResourceAsStream("/stockfish-opponent-stops.json")) {
            for(var fixture:json.readTree(input).path("cases")) {
                var game=ChessMatch.restore(fixture.path("checkpoint").asText());
                var rows=new ArrayList<String>();fixture.path("rows").forEach(row->rows.add(row.asText()));
                var fake=new Fake();fake.responses=rows;
                try(var owner=new StockfishCoaching(()->new StockfishTransport(fake,PROVIDER,200000,3))) {
                    c.same(fixture.path("id").asText()+" keeps the actual UCI bestmove",fixture.path("bestmove").asText(),owner.chooseOpponentMove(game).uci());
                }
                var strict=new Fake();strict.responses=rows;
                var failures=new ArrayList<StockfishTransport.Failure>();
                try(var owner=new StockfishCoaching(()->new StockfishTransport(strict,PROVIDER,200000,1),new StockfishCoaching.Audit(){
                    public void observed(String phase,StockfishTransport.Search result) { }
                    public void failed(StockfishTransport.Failure failure){failures.add(failure);}
                })) {
                    c.rejects("A lower-bound-only chosen root is still unavailable for exact coaching",IllegalArgumentException.class,()->owner.hint(game,game.ply()));
                    c.same("Failed analysis keeps its raw output",true,failures.getFirst().transcript().contains("lowerbound"));
                    c.same("Failure is bound to its complete original checkpoint",game.checkpoint(),failures.getFirst().context().checkpoint());
                    c.same("The original exact-PV failure is reproduced",true,failures.getFirst().error().contains("No exact PV"));
                    c.evidence(fixture.path("id").asText()+" original failed analysis exchange",
                            failures.getFirst().context().json()+"\n"+failures.getFirst().error()+"\n"+failures.getFirst().transcript());
                }
                var decision=new ExternalEngineAnalysis.Opponent(ExternalEngineAnalysis.context(game,game.ply()),PROVIDER,fixture.path("bestmove").asText());
                c.rejects("An unscored playing decision cannot become exact analysis",IllegalArgumentException.class,
                        ()->ExternalEngineAnalysis.batch(game,game.ply(),decision.json()));
                c.rejects("A move decision cannot assert an invented depth",IllegalArgumentException.class,
                        ()->ExternalEngineAnalysis.opponent(game,decision.json().replace("\"kind\"","\"depth\":16,\"kind\"")));
                c.rejects("Opponent context cannot be reused at another ply",IllegalArgumentException.class,
                        ()->ExternalEngineAnalysis.opponent(game.play(ChessPosition.Move.fromUci(fixture.path("bestmove").asText())),decision.json()));
            }
        }
    }

    @Test void stockfishNameIsConsistentAcrossSetupLocalesAndDocumentation(Checks c) throws Exception {
        var root = ProjectRoot.locate();
        var xpath = javax.xml.xpath.XPathFactory.newInstance().newXPath();
        for (String locale : List.of("values", "values-ro")) {
            var file = root.resolve("android/app/src/main/res/" + locale + "/strings.xml");
            var xml = ro.atf.chess.governance.xml.ChessXmlDocuments.read(file);
            c.same("Android " + locale + " defines the name only once", "1",
                    xpath.evaluate("count(/resources/string[@name='match_stockfish_lite'])", xml));
            c.same("Android " + locale + " uses the canonical opponent name", "Stockfish Lite",
                    xpath.evaluate("/resources/string[@name='match_stockfish_lite']", xml));
        }
        String web = Files.readString(root.resolve("web/src/main/web/index.html"));
        c.same("Web setup has the same persisted engine identity and visible name", true,
                web.contains("<option value=\"STOCKFISH_LITE\">Stockfish Lite</option>"));
        for (String file : List.of("README.md", "web/README.md", "web/parity.md", "web/stockfish.md",
                "docs/feedback/hard.md", "docs/feedback/stockfish-web.md")) {
            c.same("Current documentation uses one opponent name: " + file, false,
                    Files.readString(root.resolve(file)).contains("Hard + Stockfish"));
        }
    }

    private static final class Fake implements StockfishTransport.Channel {
        final ArrayDeque<String> rows = new ArrayDeque<>();
        final List<String> commands = new ArrayList<>();
        int multipv = 3, searches;
        boolean badBest, closed, revertedBest;
        List<String> responses;
        String position = "", lastBest;

        @Override public void send(String command) {
            commands.add(command);
            if (command.equals("uci")) {
                rows.add("id name Stockfish 19.0.1");
                for (String option : List.of("Threads", "Hash", "MultiPV", "Skill Level", "UCI_LimitStrength", "UCI_ShowWDL", "Ponder", "EvalFile")) {
                    rows.add("option name " + option + " type string default");
                }
                rows.add("uciok");
            } else if (command.equals("isready")) rows.add("readyok");
            else if (command.startsWith("position ")) position = command;
            else if (command.startsWith("setoption name MultiPV value ")) multipv = Integer.parseInt(command.substring(command.lastIndexOf(' ') + 1));
            else if (command.startsWith("go ")) {
                searches++; if (responses != null) { rows.addAll(responses); return; }
                String moves = position.contains(" moves ") ? position.split(" moves ", 2)[1] : "";
                var board = ChessMatch.restore("2|analysis|" + moves).position();
                var legal = board.legalMoves(); lastBest = legal.get(0).uci();
                for (int rank = 1; rank <= multipv; rank++) {
                    String pv = badBest ? "e2e5" : rank == 1 ? lastBest : legal.get(rank).uci();
                    rows.add("info depth 8 seldepth 12 multipv " + rank + " score cp " + (40 - rank)
                            + " wdl 400 400 200 nodes 200123 time 12 pv " + pv);
                }
                if (revertedBest) rows.add("info depth 9 seldepth 12 multipv 1 score cp 40 wdl 400 400 200 nodes 200124 time 13 pv " + legal.get(1).uci());
                rows.add("bestmove " + (badBest ? "e2e5" : lastBest));
            }
        }

        @Override public String receive(long timeout) throws IOException, InterruptedException {
            if (closed) throw new IOException("closed");
            if (!rows.isEmpty()) return rows.remove();
            Thread.sleep(Math.min(timeout, 10)); return null;
        }

        @Override public void close() { closed = true; }
    }
}
