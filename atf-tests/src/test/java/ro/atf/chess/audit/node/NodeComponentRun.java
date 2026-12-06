package ro.atf.chess.audit.node;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.LongSupplier;
import ro.atf.chess.audit.Checks;

/** Owns one Node component process. Redirecting merged output to disk avoids pipe drains. */
public final class NodeComponentRun {
    private static final Duration RUN_BUDGET = Duration.ofSeconds(30);
    private static final Duration CLEANUP_BUDGET = Duration.ofSeconds(10);
    private static final int FAILURE_PREVIEW_BYTES = 32_768;

    private NodeComponentRun() { }

    public record Invocation(List<String> scripts, Map<String, String> environment, Duration budget, String executable) {
        public Invocation(List<String> scripts, Map<String, String> environment, Duration budget) {
            this(scripts, environment, budget, "node");
        }

        public Invocation {
            scripts = List.copyOf(scripts);
            environment = Map.copyOf(environment);
            if (scripts.isEmpty()) throw new IllegalArgumentException("Select at least one Node test script");
        }
    }

    public static String run(Checks checks, Path root, String script, Path log, String run,
                             String completion, String exit) throws IOException, InterruptedException {
        return run(checks, root, new Invocation(List.of(script), Map.of(), RUN_BUDGET), log, run, completion, exit);
    }

    public static String run(Checks checks, Path root, Invocation invocation, Path log, String run,
                             String completion, String exit) throws IOException, InterruptedException {
        var builder = builder(root, invocation, log, run);
        return audited(checks, log, completion, exit, builder::start, invocation.budget(), System::nanoTime,
                Thread::startVirtualThread);
    }

    static ProcessBuilder builder(Path root, Invocation invocation, Path log, String run) {
        var command = new ArrayList<>(List.of(invocation.executable(), "--test", "--test-reporter=tap"));
        invocation.scripts().forEach(script -> command.add(root.resolve(script).toString()));
        var builder = new ProcessBuilder(command).directory(root.toFile())
                .redirectErrorStream(true).redirectOutput(log.toFile());
        builder.environment().putAll(invocation.environment());
        builder.environment().put("ATF_NODE_RUN_ID", run);
        return builder;
    }

    static String audited(Checks checks, Path log, String completion, String exit, Starter starter,
                          Duration budget, LongSupplier clock, Executor launchWorker) throws IOException, InterruptedException {
        try {
            int code;
            try {
                code = execute(starter, budget, clock, launchWorker);
            } catch (TimeoutException timeout) {
                try {
                    checks.same(completion, true, false);
                } catch (AssertionError assertion) {
                    assertion.addSuppressed(timeout);
                    throw assertion;
                }
                throw new AssertionError(completion, timeout);
            }
            checks.same(completion, true, true);
            checks.same(exit, 0, code);
            return Files.readString(log);
        } catch (IOException | InterruptedException | RuntimeException | AssertionError failure) {
            evidence(checks, log, failure);
            throw failure;
        }
    }

    static int execute(Starter starter, Duration budget, LongSupplier clock, Executor launchWorker)
            throws IOException, InterruptedException, TimeoutException {
        var deadline = new Deadline(clock, budget);
        var launched = new CompletableFuture<Process>();
        launchWorker.execute(() -> {
            try {
                Process process = starter.start();
                if (!launched.complete(process)) {
                    launched.whenComplete((unused, failure) -> stop(process, failure));
                }
            } catch (IOException | RuntimeException | Error failure) {
                launched.completeExceptionally(failure);
            }
        });
        Process process = null;
        try {
            try {
                process = launched.get(deadline.remaining(), TimeUnit.NANOSECONDS);
            } catch (TimeoutException timeout) {
                throw new TimeoutException("Node launch exceeded " + budget);
            }
            long remaining = deadline.remaining();
            if (remaining == 0 || !process.waitFor(remaining, TimeUnit.NANOSECONDS)) {
                throw new TimeoutException("Node execution exceeded " + budget);
            }
            return process.exitValue();
        } catch (ExecutionException launchFailure) {
            Throwable cause = launchFailure.getCause();
            if (cause instanceof IOException io) throw io;
            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error error) throw error;
            throw new IOException("Node launch failed", cause);
        } catch (TimeoutException | InterruptedException failure) {
            try {
                if (process != null) {
                    stop(process, failure);
                } else if (!launched.completeExceptionally(failure)) {
                    // Launch won the race. The caller still owns that process.
                    launched.handle((started, launchFailure) -> {
                        if (started != null) stop(started, failure);
                        else suppress(failure, launchFailure);
                        return null;
                    }).join();
                }
            } finally {
                if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            }
            throw failure;
        }
    }

    private static void stop(Process process, Throwable failure) {
        var deadline = new Deadline(System::nanoTime, CLEANUP_BUDGET);
        List<ProcessHandle> children = List.of();
        try (var descendants = process.descendants()) {
            children = descendants.toList();
        } catch (RuntimeException cleanupFailure) {
            suppress(failure, cleanupFailure);
        }
        for (ProcessHandle child : children) {
            try {
                child.destroyForcibly();
            } catch (RuntimeException cleanupFailure) {
                suppress(failure, cleanupFailure);
            }
        }
        try {
            process.destroyForcibly();
            if (!process.waitFor(deadline.remaining(), TimeUnit.NANOSECONDS)) {
                suppress(failure, new IOException("Node did not terminate within " + CLEANUP_BUDGET));
            }
        } catch (InterruptedException interrupted) {
            suppress(failure, interrupted);
            Thread.currentThread().interrupt();
        } catch (RuntimeException cleanupFailure) {
            suppress(failure, cleanupFailure);
        }
        for (ProcessHandle child : children) {
            try {
                child.onExit().get(deadline.remaining(), TimeUnit.NANOSECONDS);
            } catch (InterruptedException interrupted) {
                suppress(failure, interrupted);
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException | RuntimeException cleanupFailure) {
                suppress(failure, new IOException("Could not confirm termination of Node descendant " + child.pid(), cleanupFailure));
            }
        }
    }

    private static void evidence(Checks checks, Path log, Throwable failure) {
        try (var stream = Files.newInputStream(log)) {
            byte[] preview = stream.readNBytes(FAILURE_PREVIEW_BYTES + 1);
            int size = Math.min(preview.length, FAILURE_PREVIEW_BYTES);
            String text = new String(preview, 0, size, StandardCharsets.UTF_8);
            checks.evidence("Node TAP · captured before failure",
                    preview.length > size ? text + "\n[preview truncated]" : text);
        } catch (IOException readFailure) {
            suppress(failure, readFailure);
        }
    }

    private static void suppress(Throwable failure, Throwable detail) {
        if (failure != detail) failure.addSuppressed(detail);
    }

    @FunctionalInterface
    interface Starter {
        Process start() throws IOException;
    }

    private record Deadline(LongSupplier clock, long end) {
        Deadline(LongSupplier clock, Duration duration) {
            this(clock, clock.getAsLong() + duration.toNanos());
        }

        long remaining() {
            return Math.max(0, end - clock.getAsLong());
        }
    }
}
