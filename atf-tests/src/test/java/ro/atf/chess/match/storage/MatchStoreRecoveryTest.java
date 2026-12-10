package ro.atf.chess.match.storage;

import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.puzzle.progress.MemoryPreferences;
import ro.atf.chess.review.GameReview;
import ro.atf.chess.review.GameReviewBookmark;
import ro.atf.chess.review.GameReviewCodec;
import atf.testkit.AtfComponentTest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.review.GameReviewTimeline.Branch;
import ro.atf.chess.review.GameReviewTimeline.Snapshot;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class MatchStoreRecoveryTest {
    private static final String MATE = "1|f2f3 e7e5 g2g4 d8h4";

    @Test void rejectedLegacyCompletionCanBeRecoveredAfterReopening(Checks check) {
        var disk = new MemoryPreferences();
        disk.data.put("match-checkpoint", MATE);
        disk.data.put("match-checkpoint-2", 7);
        var legacy = Map.copyOf(disk.data);
        var ids = new AtomicInteger();
        disk.rejectCommit = true;
        store(disk, ids).migrateCompletedMatches();
        check.same("The rejected migration leaves the two legacy payloads intact", legacy, disk.data);
        check.same("Only the well-formed legacy checkpoint attempts a transaction", 1, disk.commitAttempts);

        disk.rejectCommit = false;
        var reopened = store(disk, ids);
        reopened.migrateCompletedMatches();
        String id = reopened.archivedId(1);
        var archive = reopened.readArchivedMatch(id);
        check.same("Reopening recovers one finished match with its original checkpoint and outcome",
                List.of(MATE, ChessMatch.Result.BLACK_WINS, 0L),
                List.of(archive.match().checkpoint(), archive.match().result(), archive.finishedAt()));
        check.same("The archive contains just the recovered slot identity", List.of(id),
                reopened.archivedMatches().stream().map(MatchStore.ArchivedMatch::id).toList());
        check.same("No legacy checkpoint in this fixture is playable", List.of(), reopened.savedMatchSlots());
        var recovered = Map.copyOf(disk.data);
        int attempts = disk.commitAttempts;
        store(disk, ids).migrateCompletedMatches();
        check.same("Another restart keeps the recovered bytes and does not commit again", recovered, disk.data);
        check.same("The migration is silent once its ID has been stored", attempts, disk.commitAttempts);
    }

    @Test void rejectedLegacyReviewKeepsItsPayloadAndAttemptMarkerRetryable(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var before = store(disk, ids);
        var match = ChessMatch.restore(MATE);
        check.same("A completed game is available for importing analysis", true,
                before.startMatch(1, match, false, false, false));
        String id = before.archivedId(1);
        String digest = GameReviewCodec.checkpointDigest(match);
        String review = GameReviewCodec.encode(match, GameReview.analyzeLine(match, ignored -> { }));
        var position = new Snapshot(3, Branch.HISTORY, 0);
        String oldBookmark = GameReviewBookmark.encode("old-review", match, position, digest);
        var snapshot = Map.copyOf(disk.data);

        disk.rejectCommit = true;
        var failure = assertThrows(IllegalStateException.class,
                () -> before.importLegacyReview("old-review", match, review, oldBookmark, digest));
        check.same("A rejected write exposes the original migration error",
                "The legacy review check could not be saved", failure.getMessage());
        check.same("Failed import stores neither the analysis nor its attempt marker", snapshot, disk.data);

        disk.rejectCommit = false;
        var reopened = store(disk, ids);
        check.same("The reopened store can retry the failed import", true,
                reopened.importLegacyReview("old-review", match, review, oldBookmark, digest));
        var saved = reopened.readReviewRecord(id);
        check.same("Recovery preserves the exact analysis", review, saved.review());
        check.same("Recovery binds the old cursor to the existing archive ID", position,
                GameReviewBookmark.decode(id, match, saved.bookmark(), digest));
        int attempts = disk.commitAttempts;
        check.same("Repeating a committed import returns false", false,
                store(disk, ids).importLegacyReview("old-review", match, review, oldBookmark, digest));
        check.same("An already committed import does not write again", attempts, disk.commitAttempts);
    }

    @Test void absentArchiveIdsCannotAliasAStoredTextId(Checks check) {
        var disk = new MemoryPreferences();
        var original = new MatchStore(disk, () -> 1234L, () -> "null");
        var match = ChessMatch.restore(MATE);
        check.same("The finished game is saved under a literal text ID", true,
                original.startMatch(1, match, true, false, false));
        var stored = Map.copyOf(disk.data);
        int writes = disk.commitAttempts;

        var reopened = store(disk, new AtomicInteger());
        check.same("Neither a missing nor an unknown ID has an archive checkpoint", List.of(false, false),
                List.of(reopened.hasArchived(null), reopened.hasArchived("unknown")));
        check.same("A missing ID cannot open an archive whose text ID is null", null, reopened.readArchivedMatch(null));
        check.same("An unknown ID has no archived game", null, reopened.readArchivedMatch("unknown"));

        var archived = reopened.readArchivedMatch("null");
        check.same("The literal ID reopens the original completed game and orientation",
                List.of(true, "null", MATE, ChessMatch.Result.BLACK_WINS, true, 1234L),
                List.of(reopened.hasArchived("null"), archived.id(), archived.match().checkpoint(), archived.match().result(),
                        archived.blackBelow(), archived.finishedAt()));
        check.same("Archive lookups preserve all stored bytes and perform no transaction",
                List.of(stored, writes), List.of(disk.data, disk.commitAttempts));
    }

    @Test void malformedArchiveFieldTypesCannotHideAnIndependentFinishedGame(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var original = store(disk, ids);
        var match = ChessMatch.restore(MATE);
        original.startMatch(1, match, false, false, false);
        original.startMatch(2, match, true, false, false);
        String healthy = original.archivedId(1);
        String damaged = original.archivedId(2);
        disk.data.put("match-archive-" + damaged + "-finished-at", "wrong type");
        disk.data.put("match-archive-unfinished-checkpoint", match.continueFrom(1).checkpoint());
        disk.data.put("match-archive-orphaned-finished-at", 10L);
        disk.data.put("match-archive-" + healthy + "-review-bookmark", 12);
        var stored = Map.copyOf(disk.data);
        int attempts = disk.commitAttempts;

        var reopened = store(disk, ids);
        check.same("Only entries with a checkpoint key are present", List.of(true, true, false),
                List.of(reopened.hasArchived(damaged), reopened.hasArchived("unfinished"), reopened.hasArchived("orphaned")));
        check.same("A mistyped archive field prevents reopening its game", null, reopened.readArchivedMatch(damaged));
        check.same("A playable checkpoint cannot open as a finished game", null, reopened.readArchivedMatch("unfinished"));
        check.same("Metadata alone cannot reopen an archive without a checkpoint", null, reopened.readArchivedMatch("orphaned"));
        check.same("The damaged entries cannot hide the independent result", List.of(healthy),
                reopened.archivedMatches().stream().map(MatchStore.ArchivedMatch::id).toList());
        check.same("The healthy archive keeps its exact saved match", MATE,
                reopened.readArchivedMatch(healthy).match().checkpoint());
        check.same("A mistyped cursor on the healthy archive falls back to its default", null,
                reopened.readReviewBookmark(healthy, match));
        check.same("Reading damaged records preserves the stored snapshot without a repair transaction",
                List.of(stored, attempts), List.of(disk.data, disk.commitAttempts));
    }

    @Test void damagedReviewPayloadsLeaveBothArchivedGamesReadable(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var original = store(disk, ids);
        var finished = ChessMatch.restore("1|e2e4").resign();
        var otherCheckpoint = finished.withAnalysis(true);
        var report = GameReview.analyze(finished, ignored -> { });
        check.same("Both checkpoints are archived and only the original has a report", List.of(true, true, true),
                List.of(original.startMatch(1, finished, false, false, false),
                        original.startMatch(2, otherCheckpoint, false, false, false),
                        original.saveReview(original.archivedId(1), finished, report)));
        String healthyId = original.archivedId(1);
        String damagedId = original.archivedId(2);
        String reviewKey = "match-archive-" + damagedId + "-review";

        var reopened = store(disk, ids);
        check.same("A request without an archive ID cannot reopen a report", null, reopened.readReview(null, finished));
        check.same("An archive without a report still has its game", otherCheckpoint.checkpoint(),
                reopened.readArchivedMatch(damagedId).match().checkpoint());
        check.same("Opening an archive without a report yields no cached analysis", null,
                reopened.readReview(damagedId, otherCheckpoint));

        for (var entry : List.of(Map.entry("Malformed encoding", "invalid review!"), Map.entry("Wrong payload type", 17),
                Map.entry("Report bound to a different checkpoint", GameReviewCodec.encode(finished, report)))) {
            disk.data.put(reviewKey, entry.getValue());
            var persisted = Map.copyOf(disk.data);
            int writes = disk.commitAttempts;
            var restored = store(disk, ids);
            var archived = restored.readArchivedMatch(damagedId).match();
            check.same(entry.getKey() + " cannot supply a cached report", null, restored.readReview(damagedId, archived));
            check.same("Both archived boards and the independent report survive a read without repair",
                    List.of(otherCheckpoint.checkpoint(), finished.checkpoint(), report, persisted, writes),
                    List.of(archived.checkpoint(), restored.readArchivedMatch(healthyId).match().checkpoint(),
                            restored.readReview(healthyId, finished), disk.data, disk.commitAttempts));
        }
    }

    @Test void reviewWritesRequireTheExactFinishedArchiveCheckpoint(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var original = store(disk, ids);
        var finished = ChessMatch.restore("1|e2e4").resign();
        var report = GameReview.analyze(finished, ignored -> { });
        check.same("The finished checkpoint is archived", true, original.startMatch(1, finished, false, false, false));
        String id = original.archivedId(1);

        var reopened = store(disk, ids);
        var persisted = Map.copyOf(disk.data);
        int writes = disk.commitAttempts;
        check.same("A missing ID, missing match or a different checkpoint is refused", List.of(false, false, false),
                List.of(reopened.saveReview(null, finished, report), reopened.saveReview(id, null, report),
                        reopened.saveReview(id, finished.withAnalysis(true), report)));
        check.same("Unowned writes leave the archive untouched without opening a transaction",
                List.of(persisted, writes), List.of(disk.data, disk.commitAttempts));

        var active = ChessMatch.restore("1|e2e4");
        String checkpointKey = "match-archive-" + id + "-checkpoint";
        disk.data.put(checkpointKey, active.checkpoint());
        check.same("Even a byte-matching active checkpoint cannot acquire an archived report", false,
                store(disk, ids).saveReview(id, active, report));
        disk.data.put(checkpointKey, 17);
        check.same("A mistyped archive checkpoint cannot acquire a report", false,
                store(disk, ids).saveReview(id, finished, report));
        var damaged = new HashMap<>(persisted);
        damaged.put(checkpointKey, 17);
        check.same("Refusing unusable checkpoints writes neither a report nor a repaired archive",
                List.of(damaged, writes), List.of(disk.data, disk.commitAttempts));
    }

    @Test void aRefusedReviewSaveCanBeRetriedWithoutLosingTheBookmark(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var original = store(disk, ids);
        var finished = ChessMatch.restore("1|e2e4").resign();
        var report = GameReview.analyze(finished, ignored -> { });
        check.same("The finished checkpoint is archived", true, original.startMatch(1, finished, true, false, false));
        String id = original.archivedId(1);
        var bookmark = new Snapshot(0, Branch.HISTORY, 0);
        check.same("The archive has a saved history position", true, original.saveReviewBookmark(id, finished, bookmark));
        String reviewKey = "match-archive-" + id + "-review";
        disk.data.put(reviewKey, "unreadable older report");
        var persisted = Map.copyOf(disk.data);
        int writes = disk.commitAttempts;

        disk.rejectCommit = true;
        check.same("A valid repair reports storage refusal", false, original.saveReview(id, finished, report));
        var reopened = store(disk, ids);
        check.same("Reopening retains the same snapshot and saved position after refusal",
                List.of(persisted, bookmark, writes + 1),
                List.of(disk.data, reopened.readReviewBookmark(id, finished), disk.commitAttempts));
        check.same("The failed repair supplies no cached analysis", null, reopened.readReview(id, finished));

        disk.rejectCommit = false;
        check.same("A successful retry writes a report for the exact archive", true, reopened.saveReview(id, finished, report));
        var restored = store(disk, ids);
        var expected = new HashMap<>(persisted);
        expected.put(reviewKey, GameReviewCodec.encode(finished, report));
        check.same("The retry changes only the report and restores the original position",
                List.of(expected, report, bookmark, writes + 2),
                List.of(disk.data, restored.readReview(id, finished), restored.readReviewBookmark(id, finished), disk.commitAttempts));
    }

    @Test void invalidOrUncommittedReviewPositionLeavesTheStoredPositionIntact(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var before = store(disk, ids);
        var match = ChessMatch.restore(MATE);
        before.startMatch(1, match, false, false, false);
        String id = before.archivedId(1);
        String digest = GameReviewCodec.checkpointDigest(match);
        String review = GameReviewCodec.encode(match, GameReview.analyzeLine(match, ignored -> { }));
        var played = new Snapshot(3, Branch.PLAYED, 1, true);
        var history = new Snapshot(2, Branch.HISTORY, 0);
        check.same("The finished game has analysis and a saved Why position", List.of(true, true),
                List.of(before.saveReviewRecord(id, match, review, digest),
                        before.saveReviewBookmark(id, match, played, digest)));
        var original = Map.copyOf(disk.data);
        int attempts = disk.commitAttempts;

        check.same("A cursor beyond the final move is refused without a write", List.of(false, attempts),
                List.of(before.saveReviewBookmark(id, match, new Snapshot(match.ply() + 1, Branch.HISTORY, 0), digest),
                        disk.commitAttempts));
        disk.rejectCommit = true;
        check.same("A valid cursor change reports storage refusal", false,
                before.saveReviewBookmark(id, match, history, digest));
        var reopened = store(disk, ids);
        var saved = reopened.readReviewRecord(id);
        check.same("Restart keeps the exact analysis and played variation after both refusals",
                List.of(original, review, played), List.of(disk.data, saved.review(),
                        GameReviewBookmark.decode(id, match, saved.bookmark(), digest)));

        disk.rejectCommit = false;
        check.same("The reopened store can commit the requested history position", true,
                reopened.saveReviewBookmark(id, match, history, digest));
        var restored = store(disk, ids).readReviewRecord(id);
        check.same("The retry persists the new cursor and keeps the original analysis", List.of(review, history),
                List.of(restored.review(), GameReviewBookmark.decode(id, match, restored.bookmark(), digest)));
    }

    @Test void damagedSavedGameOrderStillLetsThePlayerResumeTheExactGame(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var match = ChessMatch.restore("3|BLACK|ADVANCED|0|e2e4");
        var original = store(disk, ids);
        check.same("The in-progress game is persisted with an identity", true,
                original.startMatch(7, match, true, false, false));
        String identity = original.archivedId(7);
        disk.data.put("match-creation-7", "unreadable order");
        disk.data.put("match-checkpoint-2", ChessMatch.start().checkpoint());
        disk.data.put("match-checkpoint-6", "unreadable board");
        var before = Map.copyOf(disk.data);
        int attempts = disk.commitAttempts;

        var reopened = store(disk, ids);
        check.same("Saved games uses slot order when creation order is unreadable or absent",
                List.of(7, 2), reopened.savedMatchSlots());
        check.same("Opening the list does not rewrite either damaged key",
                List.of(before, attempts), List.of(disk.data, disk.commitAttempts));
        check.same("The player can select the saved game", true, reopened.selectSaved(7));

        var resumed = store(disk, ids);
        check.same("A new store resumes the same game, position and orientation",
                List.of(7, true, identity, match.checkpoint(), true),
                List.of(resumed.activeMatchSlot(), resumed.resumeMatch(), resumed.archivedId(7),
                        resumed.readMatch().checkpoint(), resumed.matchBlackBelow()));
    }

    @Test void selectingASavedGameRetriesWithoutLosingTheExistingResumeTarget(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var before = store(disk, ids);
        var saved = ChessMatch.restore("3|BLACK|ADVANCED|0|e2e4");
        check.same("The target game is saved", true, before.startMatch(4, saved, true, false, false));
        String id = before.archivedId(4);
        check.same("A different slot is active", true, before.startMatch(7, ChessMatch.start(), false, false, false));
        disk.edit().putBoolean(MatchStore.RESUME_CHAPTER, true).remove(MatchStore.RESUME_MATCH).commit();
        disk.data.put("match-checkpoint-2", "unreadable board");
        var prior = Map.copyOf(disk.data);
        int writes = disk.commitAttempts;

        var reopened = store(disk, ids);
        check.same("A stale Saved row is refused without a transaction", false, reopened.selectSaved(2));
        check.same("Rejecting the stale row preserves the resume target and durable bytes",
                List.of(prior, writes), List.of(disk.data, disk.commitAttempts));
        disk.rejectCommit = true;
        check.same("A failed selection reports the storage refusal", false, reopened.selectSaved(4));
        var afterRefusal = store(disk, ids);
        check.same("Reopening retains the chapter target, active slot and the exact saved state",
                List.of(true, false, 7, prior, writes + 1),
                List.of(disk.contains(MatchStore.RESUME_CHAPTER), afterRefusal.resumeMatch(), afterRefusal.activeMatchSlot(),
                        disk.data, disk.commitAttempts));

        disk.rejectCommit = false;
        check.same("Retrying the selection commits successfully", true, afterRefusal.selectSaved(4));
        var resumed = store(disk, ids);
        check.same("One successful transaction replaces the chapter target with the exact selected game",
                List.of(false, true, 4, id, saved.checkpoint(), true, writes + 2),
                List.of(disk.contains(MatchStore.RESUME_CHAPTER), resumed.resumeMatch(), resumed.activeMatchSlot(),
                        resumed.archivedId(4), resumed.readMatch().checkpoint(), resumed.matchBlackBelow(), disk.commitAttempts));
    }

    @Test void reopensPortableArchivesWhenTheIndexIsMissingOrDamaged(Checks check) {
        var disk = new MatchLedgerPreferences();
        var ids = new AtomicInteger();
        var time = new AtomicLong();
        var original = new MatchStore(disk, time::incrementAndGet, () -> "game-" + ids.incrementAndGet());
        var mate = ChessMatch.restore(MATE);
        var draw = ChessMatch.start().offerDraw();
        original.startMatch(1, mate, true, false, false);
        String first = original.archivedId(1);
        original.startMatch(1, draw, false, true, true);
        String second = original.archivedId(1);
        original.startMatch(1, ChessMatch.start(), false, false, false);
        disk.edit().putString("match-archive-unfinished-work", "not an archive")
                .putString("match-archive-checkpoint", "missing identity").commit();
        String intact = disk.snapshot();
        var expected = List.of(
                List.of(second, draw.checkpoint(), ChessMatch.Result.AGREED_DRAW, false, true, 2L),
                List.of(first, MATE, ChessMatch.Result.BLACK_WINS, true, false, 1L));
        record Damage(String name, String order) { }
        for (var damage : List.of(new Damage("missing", null), new Damage("wrong type", ""),
                new Damage("empty", ""), new Damage("truncated", second),
                new Damage("duplicate", second + "," + second), new Damage("stale", second + ",retired"),
                new Damage("trailing separator", second + "," + first + ","))) {
            var stored = new MatchLedgerPreferences(intact);
            var corrupted = stored.edit();
            if (damage.order() == null) corrupted.remove("match-archive-order");
            else if (damage.name().equals("wrong type")) corrupted.putInt("match-archive-order", 42);
            else corrupted.putString("match-archive-order", damage.order());
            corrupted.commit();
            String snapshot = stored.snapshot();

            var reopened = new MatchLedgerPreferences(snapshot);
            var matches = store(reopened, ids);
            var observed = matches.archivedMatches().stream().map(entry -> List.of(entry.id(), entry.match().checkpoint(),
                    entry.match().result(), entry.blackBelow(), entry.manualUsed(), entry.finishedAt())).toList();
            check.same("A " + damage.name() + " index preserves both results after a portable reopen", expected, observed);
            check.same("Recovery reads keep the " + damage.name() + " snapshot byte for byte", snapshot, reopened.snapshot());
        }

        var undated = new MatchLedgerPreferences(intact);
        undated.edit().remove("match-archive-order").remove("match-archive-" + first + "-finished-at")
                .putLong("match-archive-" + second + "-finished-at", 0)
                .putString("match-archive-mistyped-date-checkpoint", MATE)
                .putInt("match-archive-mistyped-date-finished-at", 42).commit();
        String oldSnapshot = undated.snapshot();
        var legacy = new MatchLedgerPreferences(oldSnapshot);
        check.same("Missing finish dates use stable ID order and an unreadable archive is isolated",
                List.of(first, second), archiveIds(store(legacy, ids)));
        check.same("Recovery leaves both unknown dates and damaged archive bytes available",
                oldSnapshot, legacy.snapshot());
    }

    @Test void aRejectedArchiveRepairPreservesAllResultsForRetry(Checks check) {
        var disk = new MemoryPreferences();
        var sequence = new AtomicLong();
        var ids = new AtomicInteger();
        var original = new MatchStore(disk, sequence::incrementAndGet, () -> "game-" + ids.incrementAndGet());
        var mate = ChessMatch.restore(MATE);
        var finished = new ArrayList<String>();
        for (int i = 0; i < MatchArchive.LIMIT; i++) {
            original.startMatch(1, mate, false, false, false);
            finished.addFirst(original.archivedId(1));
        }
        var kept = finished.getFirst();
        var oldest = finished.getLast();
        var review = GameReview.analyze(mate, ignored -> { });
        var bookmark = new Snapshot(2, Branch.HISTORY, 0);
        check.same("The retained game has a saved review and cursor", List.of(true, true),
                List.of(original.saveReview(kept, mate, review), original.saveReviewBookmark(kept, mate, bookmark)));
        var active = mate.continueFrom(mate.ply() - 1);
        original.startMatch(1, active, true, false, false);
        String next = original.archivedId(1);
        disk.data.put("match-archive-order", false);
        disk.data.put("match-archive-damaged-checkpoint", "unreadable board");
        disk.data.put("match-archive-damaged-finished-at", sequence.get() + 1);
        var invalidKeys = List.of("study-archive-replay-history-checkpoint",
                "match-archive-   -checkpoint", "match-archive-legacy,split-checkpoint");
        for (String key : invalidKeys) disk.data.put(key, MATE);
        var before = Map.copyOf(disk.data);
        int attempts = disk.commitAttempts;

        disk.rejectCommit = true;
        var rejected = store(disk, ids);
        check.same("The refused transaction rejects both the result and repaired index", false,
                rejected.saveMatch(1, mate, true, false, false));
        check.same("Refusal leaves the original bytes intact and attempts one commit",
                List.of(before, attempts + 1), List.of(disk.data, disk.commitAttempts));
        var reopened = new MatchStore(disk, () -> sequence.get() - 1, () -> "game-" + ids.incrementAndGet());
        check.same("Reopening recovers all ten original results and the same unfinished game",
                List.of(finished, next, active.checkpoint()),
                List.of(archiveIds(reopened), reopened.archivedId(1), reopened.readSavedMatch(1).checkpoint()));

        disk.rejectCommit = false;
        check.same("Retry commits the completed game and repaired index together", true,
                reopened.saveMatch(1, mate, true, false, false));
        var expected = new ArrayList<>(finished.subList(0, finished.size() - 1));
        expected.addFirst(next);
        var recovered = store(disk, ids);
        check.same("The repaired index preserves completion order even when finish times tie",
                expected, archiveIds(recovered));
        check.same("The stored index contains only those IDs in the recovered order",
                String.join(",", expected), disk.data.get("match-archive-order"));
        check.same("Only the oldest result is evicted and the retained game keeps its review and cursor",
                List.of(false, review, bookmark), List.of(recovered.hasArchived(oldest),
                        recovered.readReview(kept, mate), recovered.readReviewBookmark(kept, mate)));
        check.same("Unreadable records take no place in retention and their bytes remain available",
                "unreadable board", disk.data.get("match-archive-damaged-checkpoint"));
        check.same("Foreign keys, blank IDs and comma-separated IDs keep their bytes outside the repaired index",
                List.of(MATE, MATE, MATE), invalidKeys.stream().map(disk.data::get).toList());
        check.same("Repeating a saved completion leaves the same archive with no duplicate ID", true,
                recovered.saveMatch(1, mate, true, false, false) && archiveIds(store(disk, ids)).equals(expected));
    }

    private static List<String> archiveIds(MatchStore store) {
        return store.archivedMatches().stream().map(MatchStore.ArchivedMatch::id).toList();
    }

    private static MatchStore store(MatchStore.Preferences disk, AtomicInteger ids) {
        return new MatchStore(disk, () -> 1_794_830_400_000L, () -> "archive-" + ids.incrementAndGet());
    }
}
