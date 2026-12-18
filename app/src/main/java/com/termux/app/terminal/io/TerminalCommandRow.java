package com.termux.app.terminal.io;

import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.termux.R;
import com.termux.app.TermuxActivity;
import com.termux.terminal.TerminalSession;

/**
 * MadameLabs fork: the persistent command row under the extra-keys bar. The text input is not a
 * page of the bar here but its own row, where a system keyboard such as Gboard types.
 */
public final class TerminalCommandRow {

    private TerminalCommandRow() {}

    /** Binds the persistent command row without taking focus away from the terminal on startup. */
    public static void bind(@NonNull TermuxActivity activity, @Nullable String savedTextInput) {
        final Button button = activity.findViewById(R.id.terminal_toolbar_text_input_button);
        final EditText editText = activity.findViewById(R.id.terminal_toolbar_text_input);
        if (button == null || editText == null) return;
        button.setText("⎘");
        button.setOnClickListener(v ->
            TermuxTerminalExtraKeys.pasteWhereTheKeyboardPastes(activity));
        button.setOnLongClickListener(v -> {
            activity.endTerminalToolbarExternalTextInput();
            activity.getTerminalView().requestFocus();
            return true;
        });

        editText.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                activity.beginTerminalToolbarExternalTextInput(editText);
            }
            return false;
        });
        // MadameLabs fork: the view whose focus the row holds, so it is handed back to that one.
        final com.termux.view.TerminalView[] lentFrom = new com.termux.view.TerminalView[1];
        editText.setOnFocusChangeListener((view, hasFocus) -> {
            if (lentFrom[0] != null) lentFrom[0].setFocusLent(false);
            lentFrom[0] = hasFocus ? activity.getTerminalView() : null;
            if (lentFrom[0] != null) lentFrom[0].setFocusLent(true);
            if (hasFocus) {
                activity.beginTerminalToolbarExternalTextInput(editText);
            } else if (activity.hasWindowFocus()) {
                activity.endTerminalToolbarExternalTextInput();
            }
            // Focus lost while the window itself is unfocused is lifecycle churn (screen
            // off, keyguard) — ending external input there suppresses an IME that cannot
            // be hidden yet, stranding it on screen. onResume restores the state instead.
        });
        if (savedTextInput != null) {
            editText.setText(savedTextInput);
        }
        editText.setOnEditorActionListener((v, actionId, event) -> {
            TerminalSession session = activity.getCurrentSession();
            if (session != null) {
                if (session.isRunning()) {
                    String textToSend = editText.getText().toString();
                    if (textToSend.length() == 0)
                        textToSend = "\r";
                    session.write(textToSend);
                } else {
                    activity.getTermuxTerminalSessionClient().removeFinishedSession(session);
                }
                editText.setText("");
            }
            return true;
        });
    }

    static void focus(@NonNull TermuxActivity activity) {
        EditText input = activity.findViewById(R.id.terminal_toolbar_text_input);
        if (input == null) return;
        input.requestFocus();
        activity.beginTerminalToolbarExternalTextInput(input);
    }
}
