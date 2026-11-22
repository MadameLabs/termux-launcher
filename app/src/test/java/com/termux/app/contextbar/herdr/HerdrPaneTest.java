package com.termux.app.contextbar.herdr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HerdrPaneTest {

    /** A `pane.list` answer as herdr 0.9.5 sends it (probe of 2026-11-21), trimmed to two panes. */
    private static final String LIST = "{\"id\":\"cb\",\"result\":{\"type\":\"pane_list\",\"panes\":["
        + "{\"pane_id\":\"w1:p1\",\"workspace_id\":\"w1\",\"tab_id\":\"w1:t1\",\"focused\":false,"
        + "\"cwd\":\"/home\",\"foreground_cwd\":\"/home\",\"label\":\"Shell\","
        + "\"terminal_title\":\"nix-on-droid@localhost:~\",\"terminal_title_stripped\":\"nix-on-droid@localhost:~\","
        + "\"agent_status\":\"unknown\"},"
        + "{\"pane_id\":\"w2:p1\",\"workspace_id\":\"w2\",\"tab_id\":\"w2:t1\",\"focused\":true,"
        + "\"cwd\":\"/home\",\"foreground_cwd\":\"/home/dev\",\"label\":\"Claude\","
        + "\"terminal_title\":\"\\u2733 Herdr na barra\",\"terminal_title_stripped\":\"Herdr na barra\","
        + "\"agent_status\":\"working\","
        + "\"tokens\":{\"ml_5h\":\"42\",\"ml_semana\":\"17\",\"ml_chat\":\"herdr-na-barra\"}}]}}";

    @Test
    public void readsTheFocusedPane() {
        HerdrPane pane = HerdrPane.focused(LIST);
        assertEquals("/home/dev", pane.cwd);
        assertEquals("Herdr na barra", pane.title);
        assertTrue(pane.agent);
        assertEquals("42", pane.token("ml_5h"));
        assertEquals("17", pane.token("ml_semana"));
        assertEquals("herdr-na-barra", pane.token("ml_chat"));
        assertNull(pane.token("ml_5h_reset"));
    }

    @Test
    public void aShellPaneHasNoAgent() {
        String one = LIST.replace("\"focused\":false", "\"focused\":TRUE").replace("\"focused\":true", "\"focused\":false")
            .replace("\"focused\":TRUE", "\"focused\":true");
        HerdrPane pane = HerdrPane.focused(one);
        assertEquals("/home", pane.cwd);
        assertFalse(pane.agent);
        assertNull(pane.token("ml_5h"));
    }

    @Test
    public void reportedNumbersCountAsAnAgentEvenIfHerdrMissedIt() {
        HerdrPane pane = HerdrPane.focused(LIST.replace("\"working\"", "\"unknown\""));
        assertTrue(pane.agent);
    }

    @Test
    public void errorsAndJunkAreNull() {
        assertNull(HerdrPane.focused(null));
        assertNull(HerdrPane.focused(""));
        assertNull(HerdrPane.focused("{not json"));
        assertNull(HerdrPane.focused("{\"id\":\"cb\",\"error\":{\"code\":\"x\"}}"));
        assertNull(HerdrPane.focused(LIST.replace("\"focused\":true", "\"focused\":false")));
    }
}
