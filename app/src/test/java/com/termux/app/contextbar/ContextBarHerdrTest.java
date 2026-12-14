package com.termux.app.contextbar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.termux.app.contextbar.herdr.HerdrPane;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class ContextBarHerdrTest {

    private static final List<String> CLIENT = Arrays.asList("herdr", "--session", "dev");

    private static HerdrPane pane(String extra) {
        return HerdrPane.focused("{\"result\":{\"panes\":[{\"focused\":true,"
            + "\"foreground_cwd\":\"/home/dev\",\"terminal_title_stripped\":\"Claude Code\","
            + "\"agent_status\":\"working\"" + extra + "}]}}");
    }

    @Test
    public void theFocusedHerdrPaneFillsTheBar() {
        ContextInput in = ContextBarController.herdrInput(pane(",\"tokens\":{\"ml_5h\":\"42\","
            + "\"ml_semana\":\"17\",\"ml_5h_reset\":\"01h20\",\"ml_semana_reset\":\"28/11\","
            + "\"ml_chat\":\"herdr-na-barra\"}"), CLIENT);
        assertEquals("/home/dev", in.localPath);
        assertNull(in.remoteUserHost);
        assertEquals("herdr-na-barra", in.title);
        assertTrue(in.agentPresent);
        assertEquals("42", in.fiveHour);
        assertEquals("17", in.weekly);
        assertEquals("01h20", in.fiveHourReset);
        assertEquals("28/11", in.weeklyReset);
        assertEquals(CLIENT, in.foregroundCommand);
    }

    @Test
    public void withoutTheChatTokenThePaneTitleNamesTheChat() {
        assertEquals("Claude Code", ContextBarController.herdrInput(pane(""), CLIENT).title);
    }

    @Test
    public void theLineShowsTheHerdrPaneNotHerdrItself() {
        ContextLine line = ContextModel.resolve(ContextBarController.herdrInput(
            pane(",\"tokens\":{\"ml_5h\":\"42\",\"ml_semana\":\"17\"}"), CLIENT), ContextModel.CHAT_MAX);
        assertEquals(ContextModel.LOCAL_MACHINE, line.machine);
        assertEquals(Integer.valueOf(42), line.fiveHour);
        assertFalse(line.chat == null || line.chat.isEmpty());
    }

    @Test
    public void aWorkspaceOnAnotherMachineShowsThatMachineAndTheWorkspace() {
        ContextInput in = ContextBarController.herdrRemoteInput(
            com.termux.app.contextbar.herdr.HerdrTitle.parse("Arthur-PC: dev"), CLIENT);
        ContextLine line = ContextModel.resolve(in);
        assertEquals("arthur-pc", line.machine);
        assertEquals("dev", line.path);
        assertNull(line.chat);
    }

    @Test
    public void aLocalWorkspaceIsLeftToTheLocalServersPanes() {
        assertNull(ContextBarController.herdrRemoteInput(
            com.termux.app.contextbar.herdr.HerdrTitle.parse("localhost: dev"), CLIENT));
        assertNull(ContextBarController.herdrRemoteInput(null, CLIENT));
    }

    @Test
    public void theTapSendsTheTerminalsOwnF12() {
        assertEquals(com.termux.terminal.KeyHandler.getCode(
                android.view.KeyEvent.KEYCODE_F12, 0, false, false),
            ContextBarController.NEXT_WORKSPACE);
    }
}
