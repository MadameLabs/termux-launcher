package com.termux.app.contextbar.herdr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class HerdrSessionTest {

    @Test
    public void plainHerdrIsTheDefaultSession() {
        assertEquals("default", HerdrSession.sessionOf(Arrays.asList("herdr")));
        assertEquals("default", HerdrSession.sessionOf(
            Arrays.asList("/data/data/com.termux/files/home/.local/bin/herdr")));
    }

    @Test
    public void namedSessionComesFromTheFlagOrTheAttach() {
        assertEquals("dev", HerdrSession.sessionOf(Arrays.asList("herdr", "--session", "dev")));
        assertEquals("dev", HerdrSession.sessionOf(Arrays.asList("herdr", "--session=dev")));
        assertEquals("status", HerdrSession.sessionOf(Arrays.asList("herdr", "session", "attach", "status")));
    }

    @Test
    public void notAClientIsNull() {
        assertNull(HerdrSession.sessionOf(Collections.<String>emptyList()));
        assertNull(HerdrSession.sessionOf(Arrays.asList("zsh")));
        assertNull(HerdrSession.sessionOf(Arrays.asList("herdr", "server")));
        assertNull(HerdrSession.sessionOf(Arrays.asList("herdr", "pane", "list")));
        // Over SSH the socket is on the other machine.
        assertNull(HerdrSession.sessionOf(Arrays.asList("herdr", "--remote", "arch")));
        assertNull(HerdrSession.sessionOf(Arrays.asList("herdrx")));
    }

    @Test
    public void socketsLiveUnderTheConfigDir() {
        File home = new File("/h");
        assertEquals(new File("/h/.config/herdr/herdr.sock"), HerdrSession.socket(home, "default"));
        assertEquals(new File("/h/.config/herdr/sessions/dev/herdr.sock"), HerdrSession.socket(home, "dev"));
    }

    @Test
    public void aSessionNameNeverLeavesTheSessionsDir() {
        assertNull(HerdrSession.socket(new File("/h"), "../x"));
        assertNull(HerdrSession.socket(new File("/h"), "a/b"));
        assertNull(HerdrSession.socket(new File("/h"), ""));
    }
}
