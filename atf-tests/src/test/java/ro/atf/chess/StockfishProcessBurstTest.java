package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class StockfishProcessBurstTest {
    private static final String HISTORY = "e2e4 e7e5 f1c4 b8c6 d1h5 e8e7 d2d3 e7f6";
    private static final List<String> MATING_ROOTS = List.of("h5f7", "c1g5", "h5g5");
    private static final int DEPTHS = 245;
    private static final ExternalEngineAnalysis.Provider PROVIDER = new ExternalEngineAnalysis.Provider(
            "stockfish-19-android-component-fixture", "19", "a".repeat(64), "b".repeat(40),
            "{\"threads\":1,\"hashMb\":32,\"nodes\":200000,\"limitStrength\":false}");

    @Test void delayedConsumptionKeepsTheEntireMateBurstInHintsAndFinalReview(Checks check) {
        var match = ChessMatch.restore("2|analysis|" + HISTORY);
        var finished = match.play(ChessPosition.Move.fromUci("c1g5"));
        var liveProcess = new BurstProcess();
        try (var coaching = coaching(liveProcess)) {
            var hint = coaching.hint(match, 8);
            check.same("All three measured mate alternatives survive a delayed consumer", MATING_ROOTS,
                    hint.external().orElseThrow().lines().stream().map(line -> line.root().uci()).toList());
            check.same("The hint retains the last complete iteration", DEPTHS, hint.external().orElseThrow().depth());
            check.same("The process really filled the output queue before the hint could consume it", true,
                    liveProcess.saturated);
        }

        var finalProcess = new BurstProcess();
        try (var coaching = coaching(finalProcess)) {
            var progress = new ArrayList<Integer>();
            var review = coaching.review(finished, false, progress::add);
            check.same("A separate process encounters the same output pressure in final review", true, finalProcess.saturated);
            check.same("Final review completes every ply including the mating move",
                    java.util.stream.IntStream.rangeClosed(1, finished.ply()).boxed().toList(), progress);
            var finalTurn = review.external().turns().getLast();
            check.same("Review pairs the exact free and played mating lines at a common depth",
                    List.of(DEPTHS, DEPTHS, "h5f7", "c1g5", 1, 1),
                    List.of(finalTurn.free().depth(), finalTurn.played().depth(),
                            finalTurn.free().best().root().uci(), finalTurn.played().best().root().uci(),
                            finalTurn.free().best().mate(), finalTurn.played().best().mate()));
        }
    }

    @Test void closingWhileTheReaderIsBackpressuredReleasesItWithoutPublishingAHint(Checks check) throws Exception {
        var process = new BurstProcess();
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        process.saturationHook = () -> {
            entered.countDown();
            try {
                if (!release.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test consumer stayed suspended");
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(stopped);
            }
        };
        var match = ChessMatch.restore("2|analysis|" + HISTORY);
        try (var coaching = coaching(process);
             var worker = java.util.concurrent.Executors.newSingleThreadExecutor()) {
            var hint = worker.submit(() -> coaching.hint(match, 8));
            try {
                check.same("The reader is held at a full queue", true, entered.await(3, TimeUnit.SECONDS));
                coaching.close();
                check.same("Closing interrupts a reader blocked on the queue", true,
                        process.readerClosed.await(2, TimeUnit.SECONDS));
            } finally { release.countDown(); }
            check.rejects("A canceled search never publishes a mate hint", java.util.concurrent.ExecutionException.class,
                    () -> hint.get(3, TimeUnit.SECONDS));
        } finally { release.countDown(); }
    }

    private static StockfishCoaching coaching(BurstProcess process) {
        return new StockfishCoaching(() -> StockfishTransport.process(process, PROVIDER, 200_000, 3));
    }

    /** Speaks UCI at the real Process boundary, with the mate burst observed at this saved position. */
    private static final class BurstProcess extends Process {
        private final LinkedBlockingQueue<byte[]> replies = new LinkedBlockingQueue<>();
        private final AtomicInteger delivered = new AtomicInteger();
        private final CountDownLatch readerClosed = new CountDownLatch(1);
        private final CountDownLatch stopped = new CountDownLatch(1);
        private volatile Thread reader;
        private String history = "";
        private int multiPv = 3;
        private boolean saturated;
        private Runnable saturationHook = () -> { };

        private final InputStream output = new InputStream() {
            @Override public int read(byte[] target, int offset, int length) throws IOException {
                reader = Thread.currentThread();
                try {
                    byte[] line = replies.take();
                    if (line.length == 0) return -1;
                    if (line.length > length) throw new IOException("Fixture line exceeds read buffer");
                    System.arraycopy(line, 0, target, offset, line.length);
                    delivered.incrementAndGet();
                    return line.length;
                } catch (InterruptedException stopped) {
                    Thread.currentThread().interrupt();
                    throw new java.io.InterruptedIOException("Fixture process reader interrupted");
                }
            }
            @Override public int read() throws IOException {
                byte[] single = new byte[1];
                return read(single, 0, 1) < 0 ? -1 : single[0] & 255;
            }
            @Override public void close() { readerClosed.countDown(); }
        };

        private final OutputStream commands = new OutputStream() {
            private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            @Override public void write(int value) throws IOException {
                if (value == '\n') {
                    String command = buffer.toString(StandardCharsets.UTF_8);
                    buffer.reset();
                    respond(command);
                } else buffer.write(value);
            }
        };

        private void respond(String command) throws IOException {
            if (command.equals("uci")) {
                reply("id name Stockfish 19");
                for (String option : List.of("Threads", "Hash", "MultiPV", "Skill Level",
                        "UCI_LimitStrength", "UCI_ShowWDL", "Ponder")) reply("option name " + option + " type check");
                reply("uciok");
            } else if (command.equals("isready")) reply("readyok");
            else if (command.startsWith("position startpos")) history = command.substring("position startpos".length()).strip();
            else if (command.startsWith("setoption name MultiPV value ")) multiPv = Integer.parseInt(command.substring(29));
            else if (command.startsWith("go nodes ")) search(command);
            else if (command.equals("quit")) destroy();
        }

        private void search(String command) throws IOException {
            int forcedAt = command.indexOf(" searchmoves ");
            String forced = forcedAt < 0 ? null : command.substring(forcedAt + " searchmoves ".length());
            boolean mating = history.equals("moves " + HISTORY);
            boolean burst = mating && forced == null;
            var board = ChessMatch.restore("2|analysis|" + (history.isEmpty() ? "" : history.substring(6))).position();
            var roots = forced != null ? List.of(forced) : mating ? MATING_ROOTS
                    : board.legalMoves().stream().limit(multiPv).map(ChessPosition.Move::uci).toList();
            int before = delivered.get();
            for (int depth = 1; depth <= (mating ? DEPTHS : 8); depth++) {
                for (int i = 0; i < roots.size(); i++) {
                    reply("info depth " + depth + " multipv " + (i + 1)
                            + (mating ? " score mate 1 wdl 1000 0 0" : " score cp " + (50 - i * 5) + " wdl 200 600 200")
                            + " nodes 200 time 1 pv " + roots.get(i));
                }
            }
            reply("bestmove " + roots.getFirst());
            if (burst) waitForSaturation(before);
        }

        private void waitForSaturation(int before) throws IOException {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
            // The input fixture reports the first line beyond capacity while the search is still writing go.
            while (System.nanoTime() < deadline) {
                Thread current = reader;
                if (delivered.get() >= before + 513 && current != null
                        && (current.getState() == Thread.State.WAITING || readerClosed.getCount() == 0)) {
                    saturated = true;
                    saturationHook.run();
                    return;
                }
                LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(1));
            }
            throw new IOException("Fixture never reached the full output queue");
        }

        private void reply(String line) { replies.add((line + "\n").getBytes(StandardCharsets.UTF_8)); }
        @Override public InputStream getInputStream() { return output; }
        @Override public OutputStream getOutputStream() { return commands; }
        @Override public InputStream getErrorStream() { return InputStream.nullInputStream(); }
        @Override public int waitFor() throws InterruptedException { stopped.await(); return 0; }
        @Override public boolean waitFor(long timeout, TimeUnit unit) throws InterruptedException { return stopped.await(timeout, unit); }
        @Override public int exitValue() {
            if (stopped.getCount() != 0) throw new IllegalThreadStateException();
            return 0;
        }
        @Override public void destroy() { stopped.countDown(); replies.add(new byte[0]); }
    }
}
