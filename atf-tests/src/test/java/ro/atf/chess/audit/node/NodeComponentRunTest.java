package ro.atf.chess.audit.node;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
@Timeout(30)
class NodeComponentRunTest {
    private static final Duration BUDGET = Duration.ofNanos(100);
    @TempDir Path output;

    @Test void preparesOrderedScriptsAndPreservesTheOptionalBundleArgument(Checks checks) {
        Path root = output.resolve("source tree");
        Path log = output.resolve("original.tap");
        String bundle = output.resolve("compiled Web site").toString();
        var scripts = new ArrayList<>(List.of("web/tests/first.test.mjs", "web/tests/second.test.mjs"));
        var environment = new HashMap<>(Map.of("J7_STOCKFISH_BUNDLE", bundle, "ATF_NODE_RUN_ID", "foreign"));
        var invocation = new NodeComponentRun.Invocation(scripts, environment, Duration.ofSeconds(210));
        scripts.clear();
        environment.clear();

        var builder = NodeComponentRun.builder(root, invocation, log, "the current run");
        checks.same("Node receives each test as a separate argument in the original order",
                List.of("node", "--test", "--test-reporter=tap", root.resolve("web/tests/first.test.mjs").toString(),
                        root.resolve("web/tests/second.test.mjs").toString()), builder.command());
        checks.same("The optional bundle path including spaces reaches the child verbatim", bundle,
                builder.environment().get("J7_STOCKFISH_BUNDLE"));
        checks.same("Caller environment cannot replace the original receipt identity", "the current run",
                builder.environment().get("ATF_NODE_RUN_ID"));
        checks.same("The original working directory and merged TAP destination are retained",
                List.of(root.toFile(), log.toFile(), true),
                List.of(builder.directory(), builder.redirectOutput().file(), builder.redirectErrorStream()));
        checks.same("The compiled engine keeps its original process budget", Duration.ofSeconds(210), invocation.budget());
        String executable = output.resolve("Node installation").resolve("node.exe").toString();
        var custom = new NodeComponentRun.Invocation(invocation.scripts(), invocation.environment(), invocation.budget(), executable);
        checks.same("A configured Node executable path is one argument even with spaces", executable,
                NodeComponentRun.builder(root, custom, log, "the current run").command().getFirst());
        checks.rejects("An empty selector cannot start Node test discovery in the checkout", IllegalArgumentException.class,
                () -> new NodeComponentRun.Invocation(List.of(), Map.of(), BUDGET));
    }

    @Test void launchAndExitShareOneDeadlineAndPreserveTheOriginalTap(Checks checks) throws Exception {
        var clock = new AtomicLong();
        var process = new ProbeProcess(true, 0);
        Path log = Files.writeString(output.resolve("result.tap"), "TAP version 13\n# original detail\n");

        String tap = NodeComponentRun.audited(checks, log, "Completed", "Exit", () -> {
            clock.set(37);
            return process;
        }, BUDGET, clock::get, Runnable::run);

        checks.same("Launch time is charged to the same deadline", 63L, process.runWaitNanos);
        checks.same("The original TAP is returned without interpretation", Files.readString(log), tap);
        checks.same("Normal completion leaves the process alone", false, process.destroyed);
    }

    @Test void expiredLaunchCleansAnEventualProcess(Checks checks) throws Exception {
        var release = new CountDownLatch(1);
        var cleaned = new CountDownLatch(1);
        var reads = new AtomicInteger();
        var process = new ProbeProcess(false, 0) {
            @Override public boolean waitFor(long time, TimeUnit unit) throws InterruptedException {
                boolean terminated = super.waitFor(time, unit);
                if (destroyed) cleaned.countDown();
                return terminated;
            }
        };
        try {
            checks.rejects("A pending launch exits at the deterministic deadline", TimeoutException.class,
                    () -> NodeComponentRun.execute(() -> {
                        try {
                            release.await();
                            return process;
                        } catch (InterruptedException interrupted) {
                            throw new IOException(interrupted);
                        }
                    }, BUDGET, () -> reads.getAndIncrement() == 0 ? 0 : 100, Thread::startVirtualThread));
        } finally {
            release.countDown();
        }
        checks.same("The eventual process is terminated and reaped", true, cleaned.await(10, TimeUnit.SECONDS));
    }

    @Test void launchThatConsumesTheEntireBudgetCannotQualify(Checks checks) {
        var clock = new AtomicLong();
        var process = new ProbeProcess(true, 0);

        checks.rejects("A reported exit cannot qualify once launch consumes the deadline", TimeoutException.class,
                () -> NodeComponentRun.execute(() -> {
                    clock.set(BUDGET.toNanos());
                    return process;
                }, BUDGET, clock::get, Runnable::run));
        checks.same("The exhausted launch still receives bounded cleanup", true, process.cleanupWait);
    }

    @Test void timeoutConfirmsTerminationAndKeepsTheFailedCompletionRow(Checks checks) throws Exception {
        var child = new ProbeChild();
        var process = new ProbeProcess(false, 0) {
            @Override public Stream<ProcessHandle> descendants() { return Stream.of(child); }
        };
        var audit = new Checks();
        Path log = Files.writeString(output.resolve("timeout.tap"), "# last complete observation\n");

        checks.rejects("Timeout fails before a synthetic exit can be recorded", AssertionFailedError.class,
                () -> NodeComponentRun.audited(audit, log, "Completed", "Exit", () -> process, BUDGET, () -> 0, Runnable::run));
        checks.same("The process was terminated and awaited", List.of(true, true),
                List.of(process.destroyed, process.cleanupWait));
        checks.same("The descendant was terminated and awaited", List.of(true, true),
                List.of(child.destroyed, child.awaited));
        checks.same("The report has exactly one failed completion assertion", List.of("Completed:false"),
                audit.rows().stream().map(row -> row.name() + ":" + row.passed()).toList());
        checks.same("Partial TAP is preserved as supporting evidence", Files.readString(log),
                audit.evidence().getFirst().content());
    }

    @Test void interruptedCallerCleansTheProcessAndKeepsItsInterrupt(Checks checks) throws Exception {
        var process = new ProbeProcess(false, 0) {
            @Override public boolean waitFor(long time, TimeUnit unit) throws InterruptedException {
                if (!destroyed) throw new InterruptedException("controlled wait interruption");
                return super.waitFor(time, unit);
            }
        };
        boolean interrupted;
        try {
            checks.rejects("Interruption reaches the caller unchanged in kind", InterruptedException.class,
                    () -> NodeComponentRun.execute(() -> process, BUDGET, () -> 0, Runnable::run));
        } finally {
            interrupted = Thread.interrupted();
        }
        checks.same("The interrupt flag is restored after cleanup", true, interrupted);
        checks.same("Cleanup still waits for the terminated process", true, process.cleanupWait);
    }

    @Test void failedStartAndFailedPreviewKeepThePrimaryCause(Checks checks) {
        var original = new IOException("controlled launch failure");
        var audit = new Checks();
        IOException failure = assertThrows(IOException.class, () -> NodeComponentRun.audited(
                audit, output.resolve("missing.tap"), "Completed", "Exit", () -> { throw original; },
                BUDGET, () -> 0, Runnable::run));
        checks.same("The launch exception instance is preserved", true, failure == original);
        checks.same("Missing output is secondary to the launch failure", 1, failure.getSuppressed().length);
        checks.same("A failed launch creates no completion or exit row", 0, audit.size());
    }

    @Test void nonzeroExitStaysFailedWithABoundedTapPreview(Checks checks) throws Exception {
        var audit = new Checks();
        Path log = Files.writeString(output.resolve("failure.tap"), "x".repeat(40_000));
        var process = new ProbeProcess(true, 7);

        checks.rejects("Nonzero exit cannot qualify even when the process completed", AssertionFailedError.class,
                () -> NodeComponentRun.audited(audit, log, "Completed", "Exit", () -> process, BUDGET, () -> 0, Runnable::run));
        checks.same("The original exit code remains the observed value", "7", audit.rows().getLast().actual());
        checks.same("The preview is bounded and explicitly truncated", true,
                audit.evidence().getFirst().content().equals("x".repeat(32_768) + "\n[preview truncated]"));
    }

    private static class ProbeProcess extends Process {
        private final boolean finishes;
        private final int code;
        boolean destroyed;
        boolean cleanupWait;
        long runWaitNanos;

        ProbeProcess(boolean finishes, int code) {
            this.finishes = finishes;
            this.code = code;
        }

        @Override public boolean waitFor(long time, TimeUnit unit) throws InterruptedException {
            if (destroyed) {
                cleanupWait = true;
                return true;
            }
            runWaitNanos = unit.toNanos(time);
            return finishes;
        }

        @Override public Stream<ProcessHandle> descendants() { return Stream.empty(); }
        @Override public Process destroyForcibly() { destroyed = true; return this; }
        @Override public int exitValue() { return code; }
        @Override public int waitFor() { throw new AssertionError("Unbounded wait"); }
        @Override public void destroy() { throw new AssertionError("Expected forcible shutdown"); }
        @Override public OutputStream getOutputStream() { return OutputStream.nullOutputStream(); }
        @Override public InputStream getInputStream() { throw new AssertionError("TAP is redirected to disk"); }
        @Override public InputStream getErrorStream() { throw new AssertionError("Stderr is redirected to disk"); }
    }

    private static final class ProbeChild implements ProcessHandle {
        boolean destroyed;
        boolean awaited;

        @Override public long pid() { return 53; }
        @Override public boolean isAlive() { return !destroyed; }
        @Override public boolean destroyForcibly() { destroyed = true; return true; }
        @Override public CompletableFuture<ProcessHandle> onExit() {
            awaited = true;
            if (!destroyed) throw new AssertionError("Expected child termination first");
            return CompletableFuture.completedFuture(this);
        }
        @Override public int compareTo(ProcessHandle other) { return Long.compare(pid(), other.pid()); }
        @Override public boolean supportsNormalTermination() { return false; }
        @Override public boolean destroy() { throw new AssertionError("Expected forcible shutdown"); }
        @Override public Optional<ProcessHandle> parent() { return Optional.empty(); }
        @Override public Stream<ProcessHandle> children() { return Stream.empty(); }
        @Override public Stream<ProcessHandle> descendants() { return Stream.empty(); }
        @Override public Info info() { throw new AssertionError("The audit does not read process metadata"); }
    }
}
