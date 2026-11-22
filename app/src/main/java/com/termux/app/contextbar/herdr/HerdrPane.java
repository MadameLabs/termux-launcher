package com.termux.app.contextbar.herdr;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** The focused pane of a herdr server, as its {@code pane.list} answer tells it (MadameLabs fork). */
public final class HerdrPane {

    /** The folder of the pane's foreground program, or null. */
    @Nullable public final String cwd;
    /** The title the pane's program set, without herdr's status glyphs, or null. */
    @Nullable public final String title;
    /** Whether a coding agent runs in the pane. */
    public final boolean agent;
    @NonNull private final Map<String, String> mTokens;

    HerdrPane(@Nullable String cwd, @Nullable String title, boolean agent, @NonNull Map<String, String> tokens) {
        this.cwd = cwd;
        this.title = title;
        this.agent = agent;
        mTokens = tokens;
    }

    /** A metadata token reported on the pane ({@code herdr pane report-metadata}), or null. */
    @Nullable
    public String token(@NonNull String name) {
        return mTokens.get(name);
    }

    /** The focused pane in one {@code pane.list} answer line, or null for an error or junk. */
    @Nullable
    public static HerdrPane focused(@Nullable String answer) {
        if (answer == null || answer.isEmpty()) return null;
        try {
            JSONObject result = new JSONObject(answer).optJSONObject("result");
            JSONArray panes = result == null ? null : result.optJSONArray("panes");
            if (panes == null) return null;
            for (int i = 0; i < panes.length(); i++) {
                JSONObject pane = panes.optJSONObject(i);
                if (pane != null && pane.optBoolean("focused")) return from(pane);
            }
            return null;
        } catch (JSONException e) {
            return null;
        }
    }

    @NonNull
    private static HerdrPane from(@NonNull JSONObject pane) {
        Map<String, String> tokens = new HashMap<>();
        JSONObject raw = pane.optJSONObject("tokens");
        if (raw != null) {
            for (Iterator<String> keys = raw.keys(); keys.hasNext(); ) {
                String key = keys.next();
                String value = raw.optString(key, null);
                if (value != null) tokens.put(key, value);
            }
        }
        String cwd = text(pane, "foreground_cwd");
        // herdr spots the common agents itself; a pane that reports the numbers runs one anyway.
        boolean agent = !"unknown".equals(pane.optString("agent_status", "unknown"))
            || tokens.containsKey("ml_5h");
        return new HerdrPane(cwd != null ? cwd : text(pane, "cwd"), text(pane, "terminal_title_stripped"),
            agent, Collections.unmodifiableMap(tokens));
    }

    @Nullable
    private static String text(@NonNull JSONObject o, @NonNull String key) {
        String value = o.optString(key, "");
        return value.isEmpty() ? null : value;
    }
}
