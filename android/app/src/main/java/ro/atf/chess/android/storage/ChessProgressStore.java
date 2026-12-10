package ro.atf.chess.android.storage;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.Clock;
import ro.atf.chess.match.storage.MatchStore;
import ro.atf.chess.puzzle.progress.QuestStore;

public final class ChessProgressStore {
    private static final String PLAYER_NAME = "player-name";
    private final SharedPreferences preferences;
    private final QuestStore quests;
    private final MatchStore matches;

    public ChessProgressStore(Context context) {
        preferences = context.getSharedPreferences("quest-progress", Context.MODE_PRIVATE);
        var adapter = new AndroidGamePreferences(preferences);
        quests = new QuestStore(adapter);
        matches = new MatchStore(adapter, Clock.systemUTC());
    }

    public QuestStore quests() { return quests; }
    public MatchStore matches() { return matches; }

    public String playerName() { return preferences.getString(PLAYER_NAME, ""); }

    public boolean savePlayerName(String name) {
        return (name.isEmpty() ? preferences.edit().remove(PLAYER_NAME) : preferences.edit().putString(PLAYER_NAME, name)).commit();
    }
}
