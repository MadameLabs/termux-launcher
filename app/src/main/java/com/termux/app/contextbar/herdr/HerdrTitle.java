package com.termux.app.contextbar.herdr;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * The window title a herdr client writes to the terminal it runs in (MadameLabs fork), under
 * herdr's default {@code window_title = "{hostname}: {workspace}"}. herdr renders it on the
 * server, so the machine is the one the focused workspace runs on, even when the workspace is on
 * another machine; the local server's {@code pane.list} only knows this device's panes.
 */
public final class HerdrTitle {

    /** The hostname of this device under the TLNix. */
    static final String LOCALHOST = "localhost";
    private static final String SEPARATOR = ": ";

    /** The machine's hostname, in lower case. */
    @NonNull public final String machine;
    @NonNull public final String workspace;

    private HerdrTitle(@NonNull String machine, @NonNull String workspace) {
        this.machine = machine;
        this.workspace = workspace;
    }

    /** Whether the workspace runs on this device. */
    public boolean local() {
        return LOCALHOST.equals(machine);
    }

    /** The title's machine and workspace, or null for a title herdr's default would not write. */
    @Nullable
    public static HerdrTitle parse(@Nullable String title) {
        if (title == null) return null;
        int at = title.indexOf(SEPARATOR);
        if (at <= 0) return null;
        String machine = title.substring(0, at).trim();
        String workspace = title.substring(at + SEPARATOR.length()).trim();
        // A hostname holds no blanks; a shell's "user@host:~" title has no ": ".
        if (machine.isEmpty() || workspace.isEmpty() || machine.contains(" ")) return null;
        return new HerdrTitle(machine.toLowerCase(Locale.ROOT), workspace);
    }
}
