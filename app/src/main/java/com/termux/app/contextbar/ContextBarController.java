package com.termux.app.contextbar;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.termux.app.contextbar.herdr.HerdrClient;
import com.termux.app.contextbar.herdr.HerdrPane;
import com.termux.app.contextbar.herdr.HerdrSession;
import com.termux.app.contextbar.herdr.HerdrTitle;
import com.termux.shared.termux.TermuxConstants;
import com.termux.terminal.TerminalEmulator;
import com.termux.terminal.TerminalSession;

import java.io.File;
import java.util.Collections;
import java.util.List;

/**
 * Feeds the context bar from the focused pane (MadameLabs fork). Polls on a slow tick, as the
 * tmux bar it replaces does, stretched in lazy mode and stopped while paused, and redraws only when
 * what it would draw changed. The foreground program's folder is read from procfs on a reader
 * thread and drawn on the next pass. Everything it reads from the launcher comes through
 * {@link Source}, so the activity is touched in one place.
 */
public final class ContextBarController {

    /** What the controller reads from the launcher. */
    public interface Source {
        /** The session behind the focused pane, or null. */
        @Nullable TerminalSession focusedSession();
        /** The foreground argv of the pane whose shell is {@code shellPid}, or null if unknown. */
        @Nullable List<String> foregroundCommand(int shellPid);
        /** Whether a coding agent is recognised in that pane. */
        boolean agentPresent(int shellPid);
        /** Asks the foreground resolver for fresh answers; they arrive on a later tick. */
        void requestForegroundRefresh();
        /** The tick, {@link #TICK_MS} or longer in lazy mode. */
        default long tickMs() { return TICK_MS; }
        /** The terminal's typeface, which carries the Nerd Font glyphs the chips draw. */
        @Nullable android.graphics.Typeface terminalTypeface();
        /** Whether the chips stand in the status row (on) or in the clock's cell (off). */
        boolean chipsInRow();
        /** Lets the clock's cell hold the chips, or not while they stand in the row. */
        void allowChipsInSlot(boolean allowed);
        /** MadameLabs fork: whether the keys panel's chat row has a name to show. */
        default void chatRowShown(boolean shown) {}
    }

    /** How often the bar is refreshed, like tmux's status-interval. */
    public static final long TICK_MS = 2000L;

    public static final String VAR_FIVE_HOUR = "ml_5h";
    public static final String VAR_WEEKLY = "ml_semana";
    /** MadameLabs fork: when the 5 h limit renews, HH:MM, from the statusline script. */
    public static final String VAR_FIVE_HOUR_RESET = "ml_5h_reset";
    /** MadameLabs fork: the day the weekly limit renews, from the statusline script. */
    public static final String VAR_WEEKLY_RESET = "ml_semana_reset";
    /** The conversation's name, from the statusline script; the terminal title is the fallback. */
    public static final String VAR_CHAT = "ml_chat";

    /** The chips in the clock's cell of the widget slot. */
    @NonNull private final ContextBarView mView;
    /** The chips in the status row, beside the window pills; null without that row. */
    @Nullable private final ContextBarView mRowView;
    @NonNull private final Source mSource;
    @NonNull private final Handler mHandler = new Handler(Looper.getMainLooper());
    @Nullable private String mLastDrawn;
    private boolean mRunning;

    /** Procfs reads run here, off the main thread. */
    private static final java.util.concurrent.ExecutorService READER =
        java.util.concurrent.Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "ContextBarFolder");
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            return thread;
        });
    @NonNull private final ForegroundFolder mFolder = new ForegroundFolder();
    /** The last folder read, for {@link #mFolderPid}; written on the main thread only. */
    @Nullable private String mFolderPath;
    private int mFolderPid = -1;
    private boolean mFolderInFlight;
    /**
     * The focused pane of the herdr server the focused pane shows, for {@link #mHerdrPid}; herdr
     * keeps its panes' OSC 7, title and user variables to itself, so they are asked of its socket.
     * Written on the main thread only.
     */
    @Nullable private HerdrPane mHerdrPane;
    private int mHerdrPid = -1;
    private boolean mHerdrInFlight;
    /** Whether the focused pane shows a herdr client, as the last {@link #read} found. Main thread. */
    private boolean mHerdrFront;

    private final Runnable mTick = new Runnable() {
        @Override public void run() {
            if (!mRunning) return;
            // The reads wait while no chip is on screen; the pass itself is cheap and settles
            // which place shows, so a toggle moved in Settings still lands.
            if (isShowing()) {
                mSource.requestForegroundRefresh();
                requestFolder();
                requestHerdr();
            }
            onRefresh();
            mHandler.postDelayed(this, Math.max(TICK_MS, mSource.tickMs()));
        }
    };

    public ContextBarController(@NonNull ContextBarView view,
                                    @Nullable ContextBarView rowView, @NonNull Source source) {
        mView = view;
        mRowView = rowView;
        mSource = source;
    }

    public void start() {
        if (mRunning) return;
        mRunning = true;
        mHandler.post(mTick);
    }

    public void stop() {
        mRunning = false;
        mHandler.removeCallbacks(mTick);
    }

    /** Whether either place the chips can stand in is on screen; nothing is read while neither is. */
    private boolean isShowing() {
        return mView.isShown() || (mRowView != null && mRowView.isShown());
    }

    /** Reads the focused pane's foreground folder on the reader thread, one read at a time. */
    private void requestFolder() {
        TerminalSession session = mSource.focusedSession();
        int pid = session == null ? -1 : session.getPid();
        if (pid <= 0 || mFolderInFlight) return;
        mFolderInFlight = true;
        READER.execute(() -> {
            String path = mFolder.read(pid);
            mHandler.post(() -> {
                mFolderInFlight = false;
                boolean changed = pid != mFolderPid || !java.util.Objects.equals(path, mFolderPath);
                mFolderPid = pid;
                mFolderPath = path;
                if (changed && mRunning) onRefresh();
            });
        });
    }

    /**
     * When the focused pane shows a herdr client, asks that server for its focused pane on the
     * reader thread, one read at a time.
     */
    private void requestHerdr() {
        TerminalSession session = mSource.focusedSession();
        int pid = session == null ? -1 : session.getPid();
        if (pid <= 0 || mHerdrInFlight) return;
        String name = HerdrSession.sessionOf(foreground(pid));
        File socket = name == null ? null : HerdrSession.socket(TermuxConstants.TERMUX_HOME_DIR, name);
        if (socket == null) {
            mHerdrPane = null;
            mHerdrPid = -1;
            return;
        }
        mHerdrInFlight = true;
        READER.execute(() -> {
            HerdrPane pane = HerdrClient.focused(socket);
            mHandler.post(() -> {
                mHerdrInFlight = false;
                mHerdrPid = pid;
                mHerdrPane = pane;
                if (mRunning) onRefresh();
            });
        });
    }

    @NonNull
    private List<String> foreground(int pid) {
        List<String> argv = mSource.foregroundCommand(pid);
        return argv == null ? Collections.<String>emptyList() : argv;
    }

    /** What the bar shows for a herdr client: the server's focused pane, not herdr itself. */
    @NonNull
    static ContextInput herdrInput(@NonNull HerdrPane pane, @NonNull List<String> foreground) {
        return new ContextInput(null, null, pane.cwd, foreground,
            chatName(pane.token(VAR_CHAT), pane.title), pane.agent,
            pane.token(VAR_FIVE_HOUR), pane.token(VAR_WEEKLY),
            pane.token(VAR_FIVE_HOUR_RESET), pane.token(VAR_WEEKLY_RESET));
    }

    /**
     * F12, herdr's {@code next_workspace} in the TLNix's {@code config.toml}: what a tap on the
     * machine or folder chip sends while a herdr client is in front (MadameLabs fork).
     */
    static final String NEXT_WORKSPACE = "\033[24~";

    private final Runnable mNextWorkspace = this::nextWorkspace;

    /** Sends F12 to the herdr client in front, then redraws once its title has had time to change. */
    private void nextWorkspace() {
        TerminalSession session = mSource.focusedSession();
        if (session == null || !mHerdrFront) return;
        session.write(NEXT_WORKSPACE);
        mHandler.postDelayed(() -> { if (mRunning) onRefresh(); }, 300);
    }

    /** Redraws now, for a focus change or a resolved foreground. */
    public void onRefresh() {
        boolean inRow = mRowView != null && mSource.chipsInRow();
        mSource.allowChipsInSlot(!inRow);
        if (mRowView != null) mRowView.setVisibility(inRow ? android.view.View.VISIBLE : android.view.View.GONE);
        ContextBarView view = inRow ? mRowView : mView;
        view.setChipTypeface(mSource.terminalTypeface());
        // The chips wrap their text, so they are fitted to the run their place can give them,
        // not to their own last width: just over half of the slot (as the clock gets), or of the
        // status row, whose window pills keep the rest.
        android.view.ViewParent parent = view.getParent();
        // In the keys panel the row scrolls sideways, so nothing is cut to fit it.
        int room = inRow ? Integer.MAX_VALUE / 4
            : parent instanceof android.view.View
            ? Math.round(((android.view.View) parent).getWidth() * .55f) : view.getWidth();
        // In the clock's cell the slot says what the chips really get: the whole row when nothing
        // stands beside them, which the 55% left mostly empty while the chat was cut.
        if (!inRow && parent instanceof com.termux.app.statusbar.TopPaneWidgetSlot) {
            int slotRoom = ((com.termux.app.statusbar.TopPaneWidgetSlot) parent).contextBarRoomPx();
            if (slotRoom > 0) room = slotRoom;
        }
        ContextLine line = ContextModel.fit(ContextModel.resolve(read(),
                inRow ? Integer.MAX_VALUE : ContextModel.CHAT_MAX),
            view.maxChars(room));
        // read() has just said whether herdr is in front: only then do the chips take a tap.
        mView.setHerdrTap(mHerdrFront ? mNextWorkspace : null);
        if (mRowView != null) mRowView.setHerdrTap(mHerdrFront ? mNextWorkspace : null);
        String key = inRow + "\u0000" + room + "\u0000" + line.machine + '\u0000' + line.path + '\u0000' + line.chat + '\u0000'
            + line.fiveHour + '\u0000' + line.weekly + '\u0000' + line.fiveHourReset
            + '\u0000' + line.weeklyReset;
        if (key.equals(mLastDrawn)) return;
        mLastDrawn = key;
        view.render(line);
        if (inRow) mSource.chatRowShown(view.chatShown());
    }

    @Nullable
    static String chatName(@Nullable String var, @Nullable String title) {
        return var != null && !var.trim().isEmpty() ? var : title;
    }

    /**
     * What the bar shows for a herdr client whose title puts the focused workspace on another
     * machine: that machine and the workspace's name. The local server's panes say nothing of it.
     * Null for a local workspace or a title that is not herdr's.
     */
    @Nullable
    static ContextInput herdrRemoteInput(@Nullable HerdrTitle title, @NonNull List<String> foreground) {
        if (title == null || title.local()) return null;
        return new ContextInput(title.machine, title.workspace, null, foreground, null, false, null, null);
    }

    @Nullable private String mDiagHerdr;

    @NonNull
    private ContextInput read() {
        mHerdrFront = false;
        TerminalSession session = mSource.focusedSession();
        TerminalEmulator emulator = session == null ? null : session.getEmulator();
        if (session == null || emulator == null) {
            return new ContextInput(null, null, null, null, null, false, null, null);
        }
        int pid = session.getPid();
        List<String> foreground = foreground(pid);
        mHerdrFront = HerdrSession.sessionOf(foreground) != null;
        // DIAG(chip-herdr): what the bar reads for the herdr client, on change; revert before merge.
        String diag = "pid=" + pid + " fg=" + foreground + " title=" + session.getTitle()
            + " pane=" + (mHerdrPane != null) + " panePid=" + mHerdrPid;
        if (!diag.equals(mDiagHerdr)) {
            mDiagHerdr = diag;
            android.util.Log.d("ContextBarHerdr", diag);
        }
        if (mHerdrFront) {
            ContextInput remote = herdrRemoteInput(HerdrTitle.parse(session.getTitle()), foreground);
            if (remote != null) return remote;
            if (mHerdrPane != null && mHerdrPid == pid) return herdrInput(mHerdrPane, foreground);
        }
        // The foreground process's own folder first: a `cd` inside a subshell or an agent never
        // reaches the shell's prompt, so the shell's last OSC 7 would be stale.
        String cwd = pid == mFolderPid ? mFolderPath : null;
        return new ContextInput(emulator.getRemoteUserHost(), emulator.getRemotePath(),
            cwd != null ? cwd : emulator.getReportedWorkingDirectory(), mSource.foregroundCommand(pid),
            chatName(emulator.getUserVar(VAR_CHAT), session.getTitle()),
            mSource.agentPresent(pid), emulator.getUserVar(VAR_FIVE_HOUR),
            emulator.getUserVar(VAR_WEEKLY), emulator.getUserVar(VAR_FIVE_HOUR_RESET),
            emulator.getUserVar(VAR_WEEKLY_RESET));
    }
}
