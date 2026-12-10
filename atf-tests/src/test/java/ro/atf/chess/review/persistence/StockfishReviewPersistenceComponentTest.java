package ro.atf.chess.review.persistence;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.engine.stockfish.StockfishCoaching;
import ro.atf.chess.engine.stockfish.StockfishTransport;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.storage.MatchStore;
import ro.atf.chess.puzzle.progress.MemoryPreferences;
import ro.atf.chess.review.GameReview;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Real coaching, journal, archive and UCI boundary; only the process channel and disk are fixtures. */
@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class StockfishReviewPersistenceComponentTest {
    private static final ExternalEngineAnalysis.Provider PROVIDER = new ExternalEngineAnalysis.Provider(
            "stockfish-19-android-test", "19", "a".repeat(64), "b".repeat(40),
            "{\"threads\":1,\"hashMb\":32,\"nodes\":200000,\"limitStrength\":false}");
    private static final String MOVES = "e2e4 e7e5 g1f3 b8c6";

    @Test void processRestartResumesOnlyMissingPairsAndFinalAssemblyPerformsNoSearch(Checks c) {
        var disk = new MemoryPreferences(); var match = game(MOVES); var store = store(disk);
        store.startMatch(1, match, false, false, false); String id = store.archivedId(1);
        var first = new Channel(); var durable = new ArrayList<Integer>();
        try (var owner = owner(first)) {
            c.rejects("An interruption after two committed pairs never publishes a partial review", CancellationException.class,
                    () -> owner.review(match, false, ply -> {
                        durable.add(ply);
                        if (ply == 2) throw new CancellationException("Simulated process loss");
                    }, store.stockfishReviewWork(id, match)));
        }
        c.same("Two complete free/played pairs were searched", 4, first.searches);
        c.same("Progress starts at the actual durable prefix", List.of(0, 1, 2), durable);
        var restarted = store(disk); var missing = new Channel(); GameReview resumed;
        try (var owner = owner(missing)) { resumed = owner.review(match, false, ignored -> {}, restarted.stockfishReviewWork(id, match)); }
        c.same("A fresh process searches only the missing suffix", 4, missing.searches);
        c.same("All four turns retain common completed horizons", List.of(8, 8, 8, 8), resumed.turns().stream().map(GameReview.Turn::depth).toList());
        var finished = match.resign(); restarted.saveMatch(1, finished, false, false, false);
        var aggregate = new Channel(); int writes = disk.commitAttempts;
        try (var owner = owner(aggregate)) {
            var finalReview = owner.review(finished, false, ignored -> {}, store(disk).stockfishReviewWork(id, finished));
            c.same("Final review derives the same measured scores", resumed.turns(), finalReview.turns());
            c.same("The completed external review is archived", true, restarted.saveReview(id, finished, finalReview));
            c.same("The archive round trip retains exact provider evidence", finalReview, store(disk).readReview(id, finished));
        }
        c.same("Final assembly after process restart performs no UCI searches", 0, aggregate.searches);
        c.same("Only the final archive is written", writes + 1, disk.commitAttempts);
    }

    @Test void aGrowingGameKeepsMeasuredHistoryAndABranchReplacesOnlyItsChangedSuffix(Checks c) {
        var disk = new MemoryPreferences(); var store = store(disk); var prefix = game("e2e4 e7e5");
        store.startMatch(1, prefix, false, false, false); String id = store.archivedId(1);
        try (var owner = owner(new Channel())) { owner.review(prefix, false, ignored -> {}, store.stockfishReviewWork(id, prefix)); }
        var grown = game(MOVES); store.saveMatch(1, grown, false, false, false); var channel = new Channel();
        try (var owner = owner(channel)) { owner.review(grown, false, ignored -> {}, store.stockfishReviewWork(id, grown)); }
        c.same("Growing by two plies requires only two new comparisons", 4, channel.searches);
        var branch = game("e2e4 e7e5 f1c4 b8c6"); store.saveMatch(1, branch, false, false, false);
        var branchChannel = new Channel(); var states = new ArrayList<String>();
        try (var owner = new StockfishCoaching(() -> new StockfishTransport(branchChannel, PROVIDER, 200000, 3), new StockfishCoaching.Audit() {
            public void observed(String phase, StockfishTransport.Search result) { }
            public void recovery(String state, int count) { states.add(state + ":" + count); }
        })) {
            var result = owner.review(branch, false, ignored -> {}, store.stockfishReviewWork(id, branch));
            c.same("Changed played move is rebound to the branch", "f1c4", result.turns().get(2).played().uci());
        }
        c.same("A branch retains only the exact two-ply prefix", List.of("TRIMMED:2"), states);
        c.same("Only the changed suffix is searched", 4, branchChannel.searches);
    }

    @Test void failedWritesCannotPublishProgressOrCompletionAndCanBeRetried(Checks c) {
        var disk = new MemoryPreferences(); var store = store(disk); var match = game("e2e4");
        store.startMatch(1, match, false, false, false); String id = store.archivedId(1);
        disk.rejectCommit = true; var progress = new ArrayList<Integer>(); var channel = new Channel();
        try (var owner = owner(channel)) {
            c.rejects("A failed comparison commit is visible", IllegalStateException.class,
                    () -> owner.review(match, false, progress::add, store.stockfishReviewWork(id, match)));
            c.same("A failed write cannot announce a durable ply", List.of(0), progress);
            c.same("A failed write creates no completed archive", null, store.readReview(id, match));
            disk.rejectCommit = false;
            var result = owner.review(match, false, ignored -> {}, store.stockfishReviewWork(id, match));
            c.same("A retry commits the actual cached observation", 1, result.turns().size());
            c.same("Retrying storage does not invent a new search", 2, channel.searches);
        }
    }

    @Test void corruptionAndAChangedProviderAreRecomputedInsteadOfBeingGraded(Checks c) {
        for (boolean changedProvider : List.of(false, true)) {
            var disk = new MemoryPreferences(); var store = store(disk); var match = game("e2e4");
            store.startMatch(1, match, false, false, false); String id = store.archivedId(1);
            try (var owner = owner(new Channel())) { owner.review(match, false, ignored -> {}, store.stockfishReviewWork(id, match)); }
            var provider = changedProvider ? new ExternalEngineAnalysis.Provider(PROVIDER.providerID(), PROVIDER.version(),
                    "c".repeat(64), PROVIDER.sourceCommit(), PROVIDER.optionsIdentity()) : PROVIDER;
            if (!changedProvider) disk.data.put("match-archive-" + id + "-stockfish-work", "damaged.journal");
            var states = new ArrayList<String>(); var channel = new Channel();
            try (var owner = new StockfishCoaching(() -> new StockfishTransport(channel, provider, 200000, 3), new StockfishCoaching.Audit() {
                public void observed(String phase, StockfishTransport.Search result) { }
                public void recovery(String state, int count) { states.add(state + ":" + count); }
            })) {
                var result = owner.review(match, false, ignored -> {}, store.stockfishReviewWork(id, match));
                c.same("Recomputed evidence keeps the actual active provider", provider, result.external().provider());
            }
            c.same("Foreign or damaged observations are explicitly rejected", List.of("REJECTED:0"), states);
            c.same("Both measured observations are freshly collected", 2, channel.searches);
        }
    }

    @Test void aLegacySaveWithoutAnIdentityCannotLoadOrWriteReviewWork(Checks c) {
        var disk = new MemoryPreferences();
        var match = game("e2e4");
        c.same("The legacy checkpoint and resume marker are durable", true, disk.edit()
                .putString("match-checkpoint", match.checkpoint()).putBoolean(MatchStore.RESUME_MATCH, true).commit());
        var reopened = store(disk);
        c.same("The legacy game still resumes from the exact position", List.of(match.checkpoint(), true),
                List.of(reopened.readSavedMatch(1).checkpoint(), reopened.resumeMatch()));
        String id = reopened.archivedId(1);
        c.same("The legacy slot has no durable ID", null, id);
        var work = reopened.stockfishReviewWork(id, match);
        var journal = StockfishReviewJournal.restore(match, PROVIDER, null).encode();
        var persisted = Map.copyOf(disk.data);
        int writes = disk.commitAttempts;

        var channel = new Channel();
        var progress = new ArrayList<Integer>();
        try (var owner = owner(channel)) {
            c.rejects("Missing identity cancels journal load", CancellationException.class,
                    () -> owner.review(match, false, progress::add, work));
        }
        c.rejects("Even a valid journal needs a durable match ID to be written", CancellationException.class,
                () -> work.save(PROVIDER, journal));
        c.same("Canceled work leaves the resumable save intact and produces no progress, searches or writes",
                List.of(List.of(), 0, persisted, writes), List.of(progress, channel.searches, disk.data, disk.commitAttempts));
    }

    @Test void replacedGameCancelsTheOldWriterAndCannotLeakIntoTheReplacement(Checks c) {
        var disk = new MemoryPreferences(); var store = store(disk); var match = game(MOVES);
        store.startMatch(1, match, false, false, false); var work = store.stockfishReviewWork(store.archivedId(1), match);
        store.startMatch(1, game("d2d4 d7d5"), false, false, false);
        var channel = new Channel();
        try (var owner = owner(channel)) {
            c.rejects("An obsolete source cancels before any new search", CancellationException.class,
                    () -> owner.review(match, false, ignored -> {}, work));
        }
        c.same("A canceled game performs zero engine searches", 0, channel.searches);
        c.same("Replacement history is unchanged", "d7d5", store.readMatch(1).lastMove().uci());
    }

    @Test void aReusedSlotRestoresTheArchivedJournalUnderItsOriginalIdentity(Checks c) {
        var disk = new MemoryPreferences();
        var original = store(disk);
        var finished = game("e2e4").resign();
        c.same("The finished match is archived", true, original.startMatch(1, finished, true, false, false));
        String id = original.archivedId(1);
        var work = original.stockfishReviewWork(id, finished);
        GameReview expected;
        try (var owner = owner(new Channel())) {
            expected = owner.review(finished, false, ignored -> { }, work);
        }
        String encoded = work.load(PROVIDER);
        c.same("The slot loses only its checkpoint", true, disk.edit().remove("match-checkpoint").commit());
        var incomplete = store(disk);
        int writesBeforeRead = disk.commitAttempts;
        c.same("The slot still points to the archived ID without a playable checkpoint",
                List.of(false, id), List.of(incomplete.hasMatch(1), incomplete.archivedId(1)));
        c.same("Without the slot checkpoint the archive supplies the same journal without a repair write",
                List.of(encoded, writesBeforeRead), List.of(incomplete.stockfishReviewWork(id, finished).load(PROVIDER), disk.commitAttempts));

        var replacement = game("d2d4");
        c.same("The reused slot holds a separate saved game", true, original.startMatch(1, replacement, false, false, false));

        var reopened = store(disk);
        String activeId = reopened.archivedId(1);
        c.same("The old identity still resolves to its exact finished checkpoint", finished.checkpoint(),
                reopened.readArchivedMatch(id).match().checkpoint());
        c.same("The replacement has a new identity", true, !id.equals(activeId));
        c.same("The replacement has no inherited journal bytes", null,
                reopened.stockfishReviewWork(activeId, replacement).load(PROVIDER));
        int writes = disk.commitAttempts;
        var channel = new Channel();
        var restored = reopened.stockfishReviewWork(id, finished);
        try (var owner = owner(channel)) {
            c.same("The archived journal restores the same review", expected,
                    owner.review(finished, false, ignored -> { }, restored));
        }
        c.same("Restoring a complete archived journal performs no searches or writes",
                List.of(0, writes, encoded), List.of(channel.searches, disk.commitAttempts, restored.load(PROVIDER)));
    }

    @Test void aStaleWorkerCannotReadOrOverwriteTheJournalAfterTheSameGameChanges(Checks c) {
        var disk = new MemoryPreferences();
        var original = store(disk);
        var match = game("e2e4 e7e5");
        c.same("The original checkpoint is saved", true, original.startMatch(1, match, false, false, false));
        String id = original.archivedId(1);
        var stale = original.stockfishReviewWork(id, match);
        try (var owner = owner(new Channel())) {
            owner.review(match, false, ignored -> { }, stale);
        }
        String encoded = stale.load(PROVIDER);
        for (var current : List.of(game("e2e4"), game("e2e4 c7c5"))) {
            String checkpoint = current.checkpoint();
            c.same("Updating the same saved game succeeds for " + checkpoint, true,
                    original.saveMatch(1, current, false, false, false));
            var reopened = store(disk);
            var prior = Map.copyOf(disk.data);
            int writes = disk.commitAttempts;

            c.rejects("A stale worker cannot read after " + checkpoint, CancellationException.class,
                    () -> stale.load(PROVIDER));
            c.rejects("A late write is canceled after " + checkpoint, CancellationException.class,
                    () -> stale.save(PROVIDER, encoded));
            c.same("The same identity, played moves and stored bytes survived both rejections",
                    List.of(id, checkpoint, prior, writes),
                    List.of(reopened.archivedId(1), reopened.readMatch().checkpoint(), disk.data, disk.commitAttempts));
            String retained = reopened.stockfishReviewWork(id, current).load(PROVIDER);
            c.same("The current game can still restore the exact one-ply common prefix", 1,
                    StockfishReviewJournal.restore(current, PROVIDER, retained).completed());
        }
    }

    @Test void theSameMovesUnderADifferentOpeningChoiceRequireNewReviewWork(Checks c) {
        var disk = new MemoryPreferences();
        var original = store(disk);
        var match = game("e2e4");
        c.same("The original checkpoint is saved", true, original.startMatch(1, match, false, false, false));
        String id = original.archivedId(1);
        var stale = original.stockfishReviewWork(id, match);
        try (var owner = owner(new Channel())) {
            owner.review(match, false, ignored -> { }, stale);
        }
        String encoded = stale.load(PROVIDER);

        var current = ChessMatch.start(match.setup(), 1).play(match.moveAt(1));
        c.same("The played move and board are identical under a different opening choice",
                List.of(match.lastMove(), true, false), List.of(current.lastMove(),
                        current.position().sameForRepetition(match.position()),
                        current.continueFrom(0).checkpoint().equals(match.continueFrom(0).checkpoint())));
        c.same("The restored checkpoint is saved under the same ID", true,
                original.saveMatch(1, current, false, false, false));
        var reopened = store(disk);
        c.same("Reopening retains the same ID and the new opening choice", List.of(id, current.checkpoint()),
                List.of(reopened.archivedId(1), reopened.readMatch().checkpoint()));
        var durable = Map.copyOf(disk.data);
        int writes = disk.commitAttempts;
        c.rejects("The previous opening choice cannot load the current journal", CancellationException.class,
                () -> stale.load(PROVIDER));
        c.rejects("The previous opening choice cannot write a late result", CancellationException.class,
                () -> stale.save(PROVIDER, encoded));
        c.same("The canceled worker leaves the complete persisted snapshot intact",
                List.of(durable, writes), List.of(disk.data, disk.commitAttempts));

        var channel = new Channel();
        var work = reopened.stockfishReviewWork(id, current);
        try (var owner = owner(channel)) {
            c.same("The restored opening choice has one newly reviewed move", 1,
                    owner.review(current, false, ignored -> { }, work).turns().size());
        }
        var restored = StockfishReviewJournal.restore(current, PROVIDER, store(disk).stockfishReviewWork(id, current).load(PROVIDER));
        c.same("The new pair is searched, committed once and reusable after reopening",
                List.of(2, writes + 1, "REUSED", 1),
                List.of(channel.searches, disk.commitAttempts, restored.restoration(), restored.completed()));
    }

    @Test void anOlderCollectorCannotOverwriteALongerDurablePrefix(Checks c) {
        var disk = new MemoryPreferences(); var store = store(disk); var match = game(MOVES);
        store.startMatch(1, match, false, false, false); String id = store.archivedId(1);
        try (var owner = owner(new Channel())) { owner.review(match, false, ignored -> {}, store.stockfishReviewWork(id, match)); }
        var current = store.stockfishReviewWork(id, match);
        String encoded = current.load(PROVIDER);
        var old = game("e2e4 e7e5");
        var shorter = StockfishReviewJournal.restore(old, PROVIDER, encoded);
        c.same("The older collector can only see its own two plies", 2, shorter.completed());
        int writes = disk.commitAttempts;

        store(disk).stockfishReviewWork(id, old).save(PROVIDER, shorter.encode());

        var reopened = store(disk).stockfishReviewWork(id, match);
        c.same("Late shorter work leaves the longer journal intact without a storage transaction",
                List.of(encoded, writes), List.of(reopened.load(PROVIDER), disk.commitAttempts));
        var complete = new Channel();
        try (var owner = owner(complete)) { owner.review(match, false, ignored -> { }, reopened); }
        c.same("Reopening the longer journal requires no searches", 0, complete.searches);
    }

    @Test void invalidJournalWritePreservesTheAcceptedJournal(Checks c) {
        var disk = new MemoryPreferences();
        var original = store(disk);
        var finished = game("e2e4").resign();
        c.same("The finished match is archived", true, original.startMatch(1, finished, false, false, false));
        String id = original.archivedId(1);
        var work = original.stockfishReviewWork(id, finished);
        GameReview expected;
        try (var owner = owner(new Channel())) {
            expected = owner.review(finished, false, ignored -> { }, work);
        }
        String encoded = work.load(PROVIDER);
        String withoutDigest = encoded.substring(0, encoded.indexOf('.') + 1);
        var accepted = Map.copyOf(disk.data);
        int writes = disk.commitAttempts;

        c.rejects("A journal without its digest is rejected at the write boundary", IllegalArgumentException.class,
                () -> work.save(PROVIDER, withoutDigest));
        c.same("Rejecting invalid work leaves the entire snapshot intact without a storage transaction",
                List.of(accepted, writes), List.of(disk.data, disk.commitAttempts));

        var restored = store(disk).stockfishReviewWork(id, finished);
        var channel = new Channel();
        try (var owner = owner(channel)) {
            c.same("Reopening after the rejected write restores the original review", expected,
                    owner.review(finished, false, ignored -> { }, restored));
        }
        c.same("The accepted journal is reused exactly without searches or writes",
                List.of(encoded, 0, writes), List.of(restored.load(PROVIDER), channel.searches, disk.commitAttempts));
    }

    @Test void journalRejectsDifferentHorizonsAndAnObservationForAnotherPlayedMove(Checks c) {
        var match = game("e2e4"); var channel = new Channel();
        try (var engine = new StockfishTransport(channel, PROVIDER, 200000, 3)) {
            var free = engine.search(match, 0, null).batch();
            var played = engine.search(match, 0, match.moveAt(1)).batch();
            var work = StockfishReviewJournal.restore(match, PROVIDER, null);
            var otherDepth = new ExternalEngineAnalysis.Batch(played.context(), played.provider(), 9, played.lines());
            c.rejects("A purported deeper batch without matching line depths is rejected", IllegalArgumentException.class,
                    () -> work.append(new ExternalEngineAnalysis.ReviewedTurn(1, free, otherDepth)));
            c.rejects("Another root cannot become the played observation", IllegalArgumentException.class,
                    () -> work.append(new ExternalEngineAnalysis.ReviewedTurn(1, free, free)));
            c.same("Rejected observations never advance the durable prefix", 0, work.completed());
            work.append(new ExternalEngineAnalysis.ReviewedTurn(1, free, played));
            var restored = StockfishReviewJournal.restore(match, PROVIDER, work.encode());
            c.same("A validated pair keeps all raw score, PV and resource fields", work.turns(), restored.turns());
        }
    }

    @Test void cancellationFromRestoredProgressCannotPublishACompleteCachedReview(Checks c) {
        var disk = new MemoryPreferences(); var store = store(disk); var match = game("e2e4");
        store.startMatch(1, match, false, false, false); var work = store.stockfishReviewWork(store.archivedId(1), match);
        try (var first = owner(new Channel())) { first.review(match, false, ignored -> {}, work); }
        var channel = new Channel();
        try (var owner = owner(channel)) {
            c.rejects("Closing during restored-prefix progress cannot publish a cached report", CancellationException.class,
                    () -> owner.review(match, false, ignored -> owner.close(), work));
        }
        c.same("Cancellation on a complete journal performs no new search", 0, channel.searches);
        c.same("An existing complete durable prefix survives cancellation", 1,
                StockfishReviewJournal.restore(match, PROVIDER, work.load(PROVIDER)).completed());
    }

    static ChessMatch game(String moves) { return ChessMatch.restore("2|analysis|" + moves); }
    private static MatchStore store(MemoryPreferences disk) { return new MatchStore(disk, Clock.systemUTC()); }
    private static StockfishCoaching owner(Channel channel) { return new StockfishCoaching(() -> new StockfishTransport(channel, PROVIDER, 200000, 3)); }

    static final class Channel implements StockfishTransport.Channel {
        final ArrayDeque<String> rows = new ArrayDeque<>();
        String position = ""; int multi = 3, searches; boolean closed;
        public void send(String command) {
            if (command.equals("uci")) {
                rows.add("id name Stockfish 19");
                for (String option : List.of("Threads", "Hash", "MultiPV", "Skill Level", "UCI_LimitStrength", "UCI_ShowWDL", "Ponder", "EvalFile"))
                    rows.add("option name " + option + " type string default");
                rows.add("uciok");
            } else if (command.equals("isready")) rows.add("readyok");
            else if (command.startsWith("position ")) position = command;
            else if (command.startsWith("setoption name MultiPV value ")) multi = Integer.parseInt(command.substring(command.lastIndexOf(' ') + 1));
            else if (command.startsWith("go ")) {
                searches++;
                String moves = position.contains(" moves ") ? position.split(" moves ", 2)[1] : "";
                var choices = game(moves).position().legalMoves();
                String forced = command.contains(" searchmoves ") ? command.split(" searchmoves ", 2)[1] : null;
                for (int rank = 1; rank <= multi; rank++) {
                    String move = forced == null ? choices.get(rank - 1).uci() : forced;
                    rows.add("info depth 8 multipv " + rank + " score cp " + (40 - rank) + " wdl 400 400 200 nodes 201000 time 12 pv " + move);
                }
                rows.add("bestmove " + (forced == null ? choices.get(0).uci() : forced));
            }
        }
        public String receive(long timeout) throws IOException { if (closed) throw new IOException("closed"); return rows.poll(); }
        public void close() { closed = true; }
    }
}
