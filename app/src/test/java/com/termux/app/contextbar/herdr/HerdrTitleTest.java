package com.termux.app.contextbar.herdr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HerdrTitleTest {

    @Test
    public void herdrsDefaultTitleNamesTheMachineAndTheWorkspace() {
        HerdrTitle title = HerdrTitle.parse("Arthur-PC: dev");
        assertEquals("arthur-pc", title.machine);
        assertEquals("dev", title.workspace);
        assertFalse(title.local());
    }

    @Test
    public void thisDeviceIsLocalhostUnderTheTlnix() {
        assertTrue(HerdrTitle.parse("localhost: contas").local());
    }

    @Test
    public void aWorkspaceNameMayHoldTheSeparatorItself() {
        HerdrTitle title = HerdrTitle.parse("labs: a: b");
        assertEquals("labs", title.machine);
        assertEquals("a: b", title.workspace);
    }

    @Test
    public void anythingElseIsNoHerdrTitle() {
        assertNull(HerdrTitle.parse(null));
        assertNull(HerdrTitle.parse(""));
        assertNull(HerdrTitle.parse("nix-on-droid@localhost:~"));
        assertNull(HerdrTitle.parse(": dev"));
        assertNull(HerdrTitle.parse("arch: "));
        assertNull(HerdrTitle.parse("two words: dev"));
    }
}
