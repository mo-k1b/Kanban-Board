package kanbanboard.storage;

import kanbanboard.model.CardData;
import kanbanboard.model.Priority;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the saved state as one JSON file.
 */
public class BoardStorage {

    private final Path file;

    public BoardStorage(Path file) {
        this.file = file;
    }

    // The normal place of the file: the folder .kanbanboard inside the user's home folder.
    public static Path defaultFile() {
        return Path.of(System.getProperty("user.home"), ".kanbanboard", "board.json");
    }

    // Returns the saved state, or null if there is no file yet (the very first start).
    // Throws an IOException if the file cannot be read or is not a valid board file.
    public SavedState load() throws IOException {
        if (!Files.exists(file)) {
            return null;
        }
        String text = Files.readString(file, StandardCharsets.UTF_8);
        try {
            return fromJson(new JSONObject(text));
        } catch (RuntimeException e) {
            // Broken JSON, a missing field, an unknown priority, a bad date, ...
            throw new IOException("Invalid board file: " + e.getMessage(), e);
        }
    }

    // Writes the state. It goes to a temporary file first and then replaces the real file,
    // so a crash in the middle of writing can never leave a half-written board file behind.
    public void save(SavedState state) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(temp, toJson(state).toString(2), StandardCharsets.UTF_8);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    // Keeps a damaged file under the name board.json.broken, so the next save does not overwrite it.
    public void moveAside() throws IOException {
        Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
    }

    // ---------------------------------------------------------------- state -> JSON

    private JSONObject toJson(SavedState state) {
        JSONArray columns = new JSONArray();
        for (List<CardData> column : state.columns()) {
            JSONArray cards = new JSONArray();
            for (CardData card : column) {
                JSONObject json = new JSONObject();
                json.put("title", card.title());
                json.put("description", card.description());
                json.put("assignee", card.assignee());
                if (card.dueDate() != null) {
                    json.put("dueDate", card.dueDate().toString()); // for example 2026-12-04
                }
                json.put("priority", card.priority().name());
                cards.put(json);
            }
            columns.put(cards);
        }

        JSONObject root = new JSONObject();
        root.put("columns", columns);

        WindowSettings window = state.window();
        if (window != null) {
            JSONObject json = new JSONObject();
            json.put("x", window.x());
            json.put("y", window.y());
            json.put("width", window.width());
            json.put("height", window.height());
            json.put("maximized", window.maximized());
            root.put("window", json);
        }
        return root;
    }

    // ---------------------------------------------------------------- JSON -> state

    private SavedState fromJson(JSONObject root) {
        List<List<CardData>> columns = new ArrayList<>();
        JSONArray columnArray = root.getJSONArray("columns");
        for (int i = 0; i < columnArray.length(); i++) {
            List<CardData> cards = new ArrayList<>();
            JSONArray cardArray = columnArray.getJSONArray(i);
            for (int j = 0; j < cardArray.length(); j++) {
                JSONObject json = cardArray.getJSONObject(j);
                LocalDate dueDate = json.has("dueDate") ? LocalDate.parse(json.getString("dueDate")) : null;
                cards.add(new CardData(
                        json.getString("title"),
                        json.optString("description", ""),
                        json.optString("assignee", ""),
                        dueDate,
                        Priority.valueOf(json.getString("priority"))));
            }
            columns.add(cards);
        }

        // Unusable window settings are not worth losing the cards for: just ignore them.
        WindowSettings window = null;
        try {
            JSONObject json = root.optJSONObject("window");
            if (json != null) {
                window = new WindowSettings(json.getDouble("x"), json.getDouble("y"),
                        json.getDouble("width"), json.getDouble("height"), json.optBoolean("maximized", false));
            }
        } catch (RuntimeException e) {
            window = null;
        }
        return new SavedState(columns, window);
    }
}