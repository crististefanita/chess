package ro.atf.chess.android;

import ro.atf.chess.android.storage.AndroidGamePreferences;
import ro.atf.chess.android.review.GameReviewDialog;
import android.app.Activity;
import android.app.Dialog;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.review.GameReview;
import ro.atf.chess.match.storage.MatchStore;

/** Two short native phases separated by a real force-stop. Uses an isolated preference file in the sanity app. */
final class ReviewParityProbe {
    private final Instrumentation runner;
    private final Context context;
    private final String run;
    private final JSONArray assertions = new JSONArray();

    private ReviewParityProbe(Instrumentation runner, String run) {
        this.runner = runner; this.context = runner.getTargetContext(); this.run = run;
    }

    static Bundle run(Instrumentation runner, String phase, String run) throws Exception {
        if (!run.matches("[a-f0-9]{32}")) throw new IllegalArgumentException("A fresh native run ID is required");
        return new ReviewParityProbe(runner, run).execute(phase);
    }

    private Bundle execute(String phase) throws Exception {
        var disk = context.getSharedPreferences("review-parity-" + run, Context.MODE_PRIVATE);
        var store = new MatchStore(new AndroidGamePreferences(disk), Clock.systemUTC());
        var match = ChessMatch.restore("3|WHITE|BASIC|0|f2f3 e7e5 g2g4 d8h4");
        var output = new JSONObject().put("schema", 1).put("runId", run).put("phase", phase)
                .put("pid", android.os.Process.myPid()).put("checkpoint", match.checkpoint());
        long started = System.currentTimeMillis();
        try {
            if (phase.endsWith("collect")) {
                check("COLLECT_SOURCE", store.startMatch(1, match, false, false, false));
                String id = store.archivedId(1);
                check("COLLECT_PID", disk.edit().putInt("collect-pid", android.os.Process.myPid()).commit());
                try (var owner = AndroidStockfish.coaching(context)) {
                    boolean interrupted = false;
                    try { owner.review(match, true, ply -> { if (ply == 2) throw new CancellationException("Controlled prefix interruption"); }, store.stockfishReviewWork(id, match)); }
                    catch (CancellationException expected) { interrupted = true; }
                    check("COLLECT_INTERRUPTED", interrupted);
                }
                check("COLLECT_NO_FINAL", store.readReview(id, match) == null);
                var raw = observations(started);
                output.put("journals", raw);
                check("COLLECT_TWO_PAIRS", raw.length() == 4);
            } else {
                check("RESUME_NEW_PROCESS", disk.getInt("collect-pid", 0) > 0 && disk.getInt("collect-pid", 0) != android.os.Process.myPid());
                String id = store.archivedId(1);
                check("RESUME_SOURCE", match.checkpoint().equals(store.readMatch(1).checkpoint()));
                var progress = new java.util.ArrayList<Integer>(); GameReview result;
                try (var owner = AndroidStockfish.coaching(context)) {
                    result = owner.review(match, true, progress::add, store.stockfishReviewWork(id, match));
                }
                check("RESUME_PREFIX", progress.equals(List.of(2, 3, 4)));
                var raw = observations(started); output.put("journals", raw);
                check("RESUME_ONLY_SUFFIX", raw.length() == 4 && suffixOnly(raw));
                var beforeAggregate = observations(0).toString();
                try (var owner = AndroidStockfish.coaching(context)) {
                    var aggregate = owner.review(match, true, ignored -> {}, store.stockfishReviewWork(id, match));
                    check("AGGREGATE_SAME", result.equals(aggregate));
                }
                check("AGGREGATE_NO_SEARCH", beforeAggregate.equals(observations(0).toString()));
                check("ARCHIVE_ROUNDTRIP", store.saveReview(id, match, result)
                        && result.equals(new MatchStore(new AndroidGamePreferences(disk), Clock.systemUTC()).readReview(id, match)));
                output.put("review", new JSONObject(result.external().json()));
                showReview(match, result, output);
            }
            output.put("result", "PASS");
        } catch (Throwable failure) {
            output.put("result", "FAIL").put("failure", failure.toString());
            throw failure;
        } finally {
            output.put("assertions", assertions);
            File file = new File(context.getExternalFilesDir(null), "review-parity-" + run + "-" + phase + ".json");
            try (var out = new FileOutputStream(file)) { out.write(output.toString(2).getBytes(StandardCharsets.UTF_8)); }
        }
        var receipt = new Bundle(); receipt.putString("reviewParityAssertions", Integer.toString(assertions.length())); return receipt;
    }

    private void showReview(ChessMatch match, GameReview result, JSONObject output) throws Exception {
        Activity activity = runner.startActivitySync(new Intent(context, AnalysisActivity.class)
                .putExtra("line", "2|analysis|").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        var worker = Executors.newSingleThreadExecutor(); final Dialog[] dialog = {null};
        try {
            runner.runOnMainSync(() -> dialog[0] = GameReviewDialog.show(activity, match, result, worker,
                    move -> move.uci(), false, false, "Player", "AI Basic", ignored -> {}, null, ignored -> {},
                    ignored -> {}, (ply, close) -> {}, () -> {}));
            runner.waitForIdleSync();
            var board = dialog[0].findViewById(R.id.game_review_board);
            var header = dialog[0].findViewById(R.id.game_review_return);
            var original = bounds(board);
            check("UI_BACK_HEADER", header != null && header.isShown() && bounds(header).bottom <= original.top);
            check("UI_SQUARE_BOARD", original.width() > 0 && original.width() == original.height());
            int index = 0;
            for (int id : List.of(R.id.game_review_previous, R.id.game_review_show_best, R.id.game_review_next,
                    R.id.game_review_next_key, R.id.game_review_actions)) {
                var view = dialog[0].findViewById(id); var rectangle = bounds(view); var window = new Rect();
                dialog[0].getWindow().getDecorView().getWindowVisibleDisplayFrame(window);
                check("UI_TARGET_" + ++index, view.isShown() && window.contains(rectangle)
                        && rectangle.width() >= Math.round(48 * context.getResources().getDisplayMetrics().density));
            }
            var caption = (TextView) dialog[0].findViewById(R.id.game_review_selection);
            String before = caption.getText().toString();
            runner.runOnMainSync(() -> dialog[0].findViewById(R.id.game_review_previous).performClick()); runner.waitForIdleSync();
            check("UI_HISTORY_PREVIOUS", !before.equals(caption.getText().toString()) && original.equals(bounds(board)));
            runner.runOnMainSync(() -> dialog[0].findViewById(R.id.game_review_next).performClick()); runner.waitForIdleSync();
            check("UI_HISTORY_NEXT", before.equals(caption.getText().toString()) && original.equals(bounds(board)));
            check("UI_GRAPH_AND_REPORT", dialog[0].findViewById(R.id.game_review_graph).isShown()
                    && dialog[0].findViewById(R.id.game_review_moves).isShown());
            Bitmap frame = runner.getUiAutomation().takeScreenshot();
            check("UI_ACTUAL_FRAME", frame != null && frame.getWidth() > 0 && frame.getHeight() > 0);
            try (var out = new FileOutputStream(new File(context.getExternalFilesDir(null), "review-parity-" + run + ".png"))) {
                frame.compress(Bitmap.CompressFormat.PNG, 100, out);
            } finally { if (frame != null) frame.recycle(); }
            output.put("fontScale", activity.getResources().getConfiguration().fontScale)
                    .put("board", original.flattenToString()).put("caption", before);
        } finally {
            runner.runOnMainSync(() -> { if (dialog[0] != null) dialog[0].dismiss(); activity.finish(); }); worker.shutdownNow();
        }
    }

    private static Rect bounds(View view) {
        int[] xy = new int[2]; view.getLocationOnScreen(xy); return new Rect(xy[0], xy[1], xy[0] + view.getWidth(), xy[1] + view.getHeight());
    }
    private boolean suffixOnly(JSONArray rows) throws Exception {
        for (int i = 0; i < rows.length(); i++) if (rows.getJSONObject(i).getJSONObject("context").getInt("ply") < 2) return false;
        return true;
    }
    private JSONArray observations(long since) throws Exception {
        var rows = new JSONArray(); File directory = new File(context.getFilesDir(), "stockfish-audit");
        File[] files = directory.listFiles((parent, name) -> name.endsWith(".json"));
        if (files != null) java.util.Arrays.sort(files, java.util.Comparator.comparing(File::getName));
        if (files != null) for (File file : files) {
            var row = new JSONObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            if (row.getLong("createdAtMillis") >= since && "ACTUAL_ANDROID_STOCKFISH_UCI_SEARCH".equals(row.optString("scope"))) rows.put(row);
        }
        return rows;
    }
    private void check(String name, boolean actual) throws Exception {
        assertions.put(new JSONObject().put("name", name).put("expected", true).put("actual", actual).put("passed", actual));
        if (!actual) throw new AssertionError(name);
    }
}
