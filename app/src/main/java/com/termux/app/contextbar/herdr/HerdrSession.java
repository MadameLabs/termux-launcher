package com.termux.app.contextbar.herdr;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.util.List;

/**
 * Which herdr session a pane's foreground program shows, and where its API socket is (MadameLabs
 * fork). herdr swallows the OSC 7, title and user variables its panes write, so the context bar
 * asks the server instead; this tells it which server.
 */
public final class HerdrSession {

    public static final String DEFAULT = "default";

    private HerdrSession() {}

    /**
     * The session a herdr client shows, or null when {@code argv} is not a local herdr client:
     * another program, a herdr subcommand ({@code server}, {@code pane}, ...), or a client of a
     * remote machine, whose socket is on the other side.
     */
    @Nullable
    public static String sessionOf(@NonNull List<String> argv) {
        if (argv.isEmpty()) return null;
        String program = argv.get(0);
        if (!"herdr".equals(program.substring(program.lastIndexOf('/') + 1))) return null;
        String session = DEFAULT;
        for (int i = 1; i < argv.size(); i++) {
            String arg = argv.get(i);
            if (arg.equals("--session") && i + 1 < argv.size()) {
                session = argv.get(++i);
            } else if (arg.startsWith("--session=")) {
                session = arg.substring("--session=".length());
            } else if (arg.equals("--remote") || arg.startsWith("--remote=")
                || arg.equals("--machine") || arg.startsWith("--machine=")) {
                return null;
            } else if (arg.startsWith("-")) {
                continue;
            } else if (arg.equals("session") && i + 2 < argv.size() && argv.get(i + 1).equals("attach")) {
                return argv.get(i + 2);
            } else {
                return null;
            }
        }
        return session;
    }

    /**
     * The API socket of {@code session} under {@code home}, or null for a name that would leave
     * the sessions dir.
     */
    @Nullable
    public static File socket(@NonNull File home, @NonNull String session) {
        File config = new File(home, ".config/herdr");
        if (DEFAULT.equals(session)) return new File(config, "herdr.sock");
        if (session.isEmpty() || session.contains("/") || session.equals(".") || session.equals("..")) {
            return null;
        }
        return new File(config, "sessions/" + session + "/herdr.sock");
    }
}
