package com.termux.app.contextbar.herdr;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Asks a herdr server for its focused pane over the API socket (MadameLabs fork). Blocking: the
 * context bar calls it on its reader thread, once a tick, never on the main thread.
 */
public final class HerdrClient {

    /** A server that does not answer in this long is treated as absent for the tick. */
    static final int TIMEOUT_MS = 500;
    private static final byte[] REQUEST =
        "{\"id\":\"contextbar\",\"method\":\"pane.list\",\"params\":{}}\n".getBytes(StandardCharsets.UTF_8);

    private HerdrClient() {}

    /** The focused pane of the server behind {@code socket}, or null when it cannot be read. */
    @Nullable
    public static HerdrPane focused(@NonNull File socket) {
        if (!socket.exists()) return null;
        try (LocalSocket s = new LocalSocket()) {
            s.connect(new LocalSocketAddress(socket.getAbsolutePath(), LocalSocketAddress.Namespace.FILESYSTEM));
            s.setSoTimeout(TIMEOUT_MS);
            OutputStream out = s.getOutputStream();
            out.write(REQUEST);
            out.flush();
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            return HerdrPane.focused(in.readLine());
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
