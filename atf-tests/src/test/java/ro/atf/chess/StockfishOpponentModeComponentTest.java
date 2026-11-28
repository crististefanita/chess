package ro.atf.chess;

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
                (phase, result) -> audit.add(phase))) {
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

    @Test void invalidExternalPvFailsClosedWithoutNativeFallback(Checks c) {
        var fake = new Fake(); fake.badPv = true;
        var offBook = ChessMatch.start(setup(), 2).play(ChessPosition.Move.fromUci("a2a3"))
                .play(ChessPosition.Move.fromUci("a7a6")).play(ChessPosition.Move.fromUci("b2b3"));
        try (var coaching = new StockfishCoaching(() -> new StockfishTransport(fake, PROVIDER, 200000, 3))) {
            c.rejects("Illegal external PV cannot become a playable move", IllegalArgumentException.class,
                    () -> coaching.chooseOpponentMove(offBook));
            c.same("Invalid Stockfish process is discarded", true, fake.closed);
        }
    }

    @Test void AndroidAndWebExposeThePlayableModeAndRouteItToStockfish(Checks c) throws Exception {
        var root = ProjectRoot.locate();
        String android = Files.readString(root.resolve("android/app/src/main/java/ro/atf/chess/android/ChessActivity.java"));
        String choices = Files.readString(root.resolve("android/app/src/main/res/values/match_arrays.xml"));
        String worker = Files.readString(root.resolve("web/src/main/web/engine-worker.mjs"));
        String webSetup = Files.readString(root.resolve("web/src/main/web/game-review.mjs"));
        String bridge = Files.readString(root.resolve("web/src/main/java/ro/atf/chess/ChessWebEngine.java"));
        c.same("Android setup exposes Hard + Stockfish Lite", true,
                choices.contains("@string/match_hard_stockfish") && android.contains("MatchSetup.OpponentEngine.STOCKFISH_LITE"));
        c.same("Android's playable turn calls Stockfish, not the native Hard kernel", true,
                android.contains("opponentCoaching().chooseOpponentMove(pending.match())"));
        c.same("Android engine failures release the worker and expose retry for the same position", true,
                android.contains("catch (RuntimeException failed)") && android.contains("botJob = null;")
                        && android.contains("botSaveFailed = true;") && android.contains("renderMatch();"));
        c.same("Web setup exposes a distinct Hard + Stockfish option", true,
                webSetup.contains("choice === 'HARD_STOCKFISH'") && webSetup.contains("opponentEngine: stockfish ? 'STOCKFISH_LITE' : 'NATIVE'"));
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

    private static final class Fake implements StockfishTransport.Channel {
        final ArrayDeque<String> rows = new ArrayDeque<>();
        final List<String> commands = new ArrayList<>();
        int multipv = 3, searches;
        boolean badPv, closed;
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
                searches++;
                String moves = position.contains(" moves ") ? position.split(" moves ", 2)[1] : "";
                var board = ChessMatch.restore("2|analysis|" + moves).position();
                var legal = board.legalMoves(); lastBest = legal.get(0).uci();
                for (int rank = 1; rank <= multipv; rank++) {
                    String pv = badPv ? "e2e5" : rank == 1 ? lastBest : legal.get(rank).uci();
                    rows.add("info depth 8 seldepth 12 multipv " + rank + " score cp " + (40 - rank)
                            + " wdl 400 400 200 nodes 200123 time 12 pv " + pv);
                }
                rows.add("bestmove " + lastBest);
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
