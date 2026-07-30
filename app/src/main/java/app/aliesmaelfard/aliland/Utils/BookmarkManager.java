package app.aliesmaelfard.aliland.Utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class BookmarkManager {

    private static final String PREF_NAME = "bookmarks";
    private static final String KEY_IDS = "saved_ids";

    private final SharedPreferences prefs;

    public BookmarkManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Save article (newest first)
    public void save(int articleId) {
        List<Integer> ids = getAll();

        // Remove if already exists
        ids.remove((Integer) articleId);

        // Add to top
        ids.add(0, articleId);

        saveList(ids);
    }

    // Remove article
    public void remove(int articleId) {
        List<Integer> ids = getAll();
        ids.remove((Integer) articleId);
        saveList(ids);
    }

    // Check if saved
    public boolean isSaved(int articleId) {
        return getAll().contains(articleId);
    }

    // Get all IDs (ordered - newest first)
    public List<Integer> getAll() {
        String saved = prefs.getString(KEY_IDS, "");
        List<Integer> result = new ArrayList<>();

        if (saved == null || saved.trim().isEmpty()) {
            return result;
        }

        String[] parts = saved.split(",");
        for (String part : parts) {
            try {
                result.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {}
        }
        return result;
    }

    private void saveList(List<Integer> ids) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            sb.append(ids.get(i));
            if (i < ids.size() - 1) {
                sb.append(",");
            }
        }
        prefs.edit().putString(KEY_IDS, sb.toString()).apply();
    }
}