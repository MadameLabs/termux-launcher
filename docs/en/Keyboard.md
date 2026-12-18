# The built-in keyboard
<!-- asked: how do I open the keyboard settings? | corner swipes type the wrong symbol | keyboard corner swipes -->

This page covers the on-screen keyboard that ships inside the launcher: showing and hiding it, its
swipes and layers, and the settings that change how it types and looks. The keys in the Dock are a
separate thing; see [The Dock](Dock.md).

The keyboard is a port of [Unexpected Keyboard](https://github.com/Julow/Unexpected-Keyboard) by
Jules Aguillon. Every key carries up to eight extra characters on its corners, typed by swiping
the key toward them. The port is built into the app as a view, so there is nothing to install and
your system keyboard in other apps is unchanged.

## Show, hide or switch it off
<!-- asked: how do I hide the keyboard? | keyboard will not go away | show hide keyboard -->

- **Tap a terminal** to bring the keyboard up. A text field in a Linux app raises it too, and a
  program can raise and lower it with `launcherctl`.
- On a Workspace the keyboard has a short **handle** at its top: tap it to put the keyboard away,
  or drag it up or down.
- With the keyboard down, its top edge **peeks** from the bottom of the screen: tap it, or pull it
  up, to bring the keyboard back.
- Whatever raised the keyboard lowers it: leaving a page puts away the keyboard its search, palette
  or text field raised.

**Settings → Keyboard & input → Keyboard** chooses **Trmx's** (the default), **Your phone's** or
**None**. On the Display its keys go to the Linux program.

## Corner swipes and modifiers
<!-- asked: how do I paste with the keyboard? | Ctrl key will not stay locked | keyboard copy paste -->

- Swipe a key toward a corner to type the character printed there.
- **Ctrl** and **Alt** are real modifiers. Tap one to latch it for the next key; hold it to lock
  it until you tap it again.
- A swipe up-right on **Ctrl** is the **Trmx key**: let go and the next key runs a shortcut, or
  hold to see your shortcuts. See [Keyboard shortcuts](Keyboard_Shortcuts.md).
- On the QWERTY layout, swipes on **A**, **X**, **C** and **V** are **Select all**, **Cut**,
  **Copy** and **Paste**, wherever you type: a terminal, a Linux window or a text field.

## Swipes on the bottom row
<!-- asked: how do I open the command palette? | move the cursor with the space bar | which key opens clipboard history -->

| Key | Swipe | What it does |
|---|---|---|
| Ctrl | up-left | Fn layer |
| Ctrl | up-right | Alt |
| Ctrl | down-left | Super (Meta) |
| Ctrl | down-right | Open Settings |
| Layouts key | up | Clipboard history (see [Clipboard history](Touch_Links_And_Clipboard.md#clipboard-history)) |
| Layouts key | down | Switch to another Android keyboard |
| Space bar | up | [Command palette](Command_Palette_And_Actions.md) |
| Space bar | slide left / right | Move the text cursor |
| Space bar | down | Previous layout in your layout cycle |
| Key right of the space bar | up, down, left, right | Arrow keys |
| Key right of the space bar | up-left / up-right / down-left / down-right | Home / Page Up / Page Down / End |
| Enter | up | Voice input (see [Voice input](Voice_Input.md)) |

There is no Alt key on the bottom row, and no Shift key of its own: the key where Shift used to be is Alt, with Shift on its up-right corner and Caps Lock on its down-right, on every layout that has letters and on the `123+` pad. Backspace's up-right swipe is Delete.

## The Fn layer
<!-- asked: how do I turn on the Fn layer? | Fn layer types F keys instead of letters | Fn layer keys -->

Fn is the up-left swipe on the Ctrl key; there is no separate Fn key. While it is on:

- the top row types F1 to F10, and Z and X type F11 and F12;
- A and S type Esc and Tab;
- D, F and G type Home, Up and End; H, J, K and L type Page Up, Left, Down and Right;
- C, V and B type Insert, Delete and Page Down;
- N and M send `^C` and `^D`.

## The full QWERTY layer

The `abc+` key opens a symbols-first keyboard in ten columns, as wide as your
layout. The top row types `!@#$%^&*()`, with F1 to F12 on the down-right corners (F11 and F12 on
the up-right corners of `(` and `)`). Every other symbol sits on a letter's corners, down-left
first, then up-left: `` ` ~ `` on `!`, `= +` on `(`, `- _` on `)`, `[ {` and `] }` on O and P,
`; :`, `' "` and `\ |` on J, K and L, `, <`, `. >` and `/ ?` on B, N and M. Tab is on Q's
down-right corner and Esc on A's. The bottom row is the launcher layout's: Ctrl, the layouts key, the space
bar, one direction key with the arrows on its swipes, and Enter. The layouts key, now showing a
console icon, brings your layout back.

## The layouts key

Every layout and pad has one key for moving between them, in the same place: right of Ctrl on the
QWERTY, Minimal, `abc+` and `#+=` layouts, first on the bottom row of the `123+` and `πλ∇¬` pads.
Each layout has an icon: a keyboard for `abc+`, `123`
for `123+`, a `#` for `#+=`, a Σ for `πλ∇¬` and a console for your own layout. A tap goes to
`abc+` from the QWERTY and Minimal layouts, and back to your layout from everywhere else. Its corners always lead to the same place; the corner of the layout you are on,
and the one the tap already goes to, stay empty.

| Corner | Goes to |
|---|---|
| up-left | `abc+`, the full QWERTY layer |
| up-right | `123+`, the numeric pad |
| down-left | `#+=`, the symbols pad |
| down-right | `πλ∇¬`, the Greek and math pad |

To get the key in your own `~/.termux/keyboard/layout.xml`, add
`<key c="switch_full" ne="switch_numeric" sw="switch_symbols" se="switch_greekmath" n="switch_clipboard" s="change_method"/>`
after Ctrl.

## The symbols pad

`#+=` is the symbols page of a phone keyboard without its digits, ten columns wide. Each ASCII
symbol has a key of its own (`{` and `}` ride the up-left corners of `[` and `]`), and the less
common ones sit on corners, grouped by meaning: `©` `®` `™` on `@`, `§` on `#`, `€` `£` `¥` `¢`
on `$`, `•` on `-`, `π` `Δ` on `+`, `×` `÷` on `*`, `✓` on `!`, `√` `°` on `^`. The bottom row
has the comma and the full stop either side of the space bar; Esc and Tab are on Backspace's
up-left and down-left corners.

The **Minimal** layout (Settings → Keyboard → Layouts) has no letters: two rows of terminal keys
(Esc, cut, copy, paste, clipboard, the direction key, Backspace; Ctrl, the layouts key, the
space bar, voice typing, Enter) for typing letters with another keyboard.

## Layouts
<!-- asked: how do I change the keyboard layout? | my custom layout file is not used | keyboard layout cycle -->

**Settings → Keyboard & input → Keyboard layout** picks the letters (QWERTY, QWERTZ, AZERTY,
Dvorak, Colemak or Custom), and **Your layout** edits the keys and their swipes.
**Settings → Keyboard & input → Keyboard layouts** ("The layouts you switch between")
picks which layouts the keyboard steps through, in order, up to 16. The first entry, **Launcher
layout (layout.xml, else QWERTY)**, is your own `~/.termux/keyboard/layout.xml` when it exists and
the bundled QWERTY otherwise. A swipe down on the space bar steps through the cycle. The palette
rows **Cycle keyboard layout** and **Switch keyboard layout** do the same, and the palette lists
each layout by name once the cycle holds more than one.

**Keyboard extra keys**, on the same page, adds optional keys (copy, paste, F11 and
F12, dead keys and more) to the keyboard's own layout. It does not touch the Dock's buttons.
While the clipboard holds a picture, the paste key shows a photo instead, and pasting puts in the
picture as a file. A screenshot taken in the last half hour, after your last copy, is offered the
same way: paste puts it in once, then the key goes back to the clipboard. Paste with a modifier
(plain paste) always takes the clipboard. Offering screenshots needs the storage permission
(**Settings → System → Permissions & services**, or `termux-setup-storage`).

## Size and look
<!-- asked: how do I make the keyboard transparent? | keyboard keys feel too large now | keyboard height opacity -->

- **Height**, **Opacity** and **Blur**: tap the keyboard in [edit mode](Edit_Mode.md) for its card.
  **Settings → Keyboard & input → Height and key spacing** opens the same card. Opacity and Blur
  can be the keyboard's own or follow Global.
- **Settings → Keyboard & input → Keyboard style** ("Theme, key colours and typeface") holds a live
  preview, the colour groups (**Key fill**, **Border**, **Label**, **Corner labels**, **Bottom
  label**, **Background**), swatches you tap or drag across keys to paint them, and a hex editor.
- **Font**, on the same page: **Choose font file…** takes a TTF or OTF file from internal storage;
  **Use system default** goes back. With a custom font the space bar's icons keep the bundled
  symbols font.

The floating and split keyboards of 1.x are gone; the keyboard has one docked form.

## Typing and feedback
<!-- asked: how do I turn off key vibration? | keyboard clicks are driving me crazy | key sound vibrate -->

**Settings → Keyboard & input** holds **Key sound**, **Key preview** and **Vibrate on keypress**.

## Hardware keyboards
<!-- asked: how do I connect a hardware keyboard? | hardware keyboard does not type in terminal | hardware keyboard settings -->

**Settings → Keyboard & input → Hardware keyboard**:

- **Hide on-screen keyboard** while a hardware keyboard is connected.
- **Android language shortcut**: "Ctrl+Space switches Android keyboard languages. Off sends it to
  the terminal." Off by default.

If your phone's keyboard covers terminal content, try **Settings → Workspace → Clipboard →
Keyboard resize workaround**; turn it off if it causes gaps or jumpy resizing.

## Your own layout
<!-- asked: how do I create a custom keyboard layout? | my layout xml file does not load | custom keyboard layout -->

`~/.termux/keyboard/layout.xml` replaces the whole bundled layout, every key and every swipe. The
app never creates it. Start from the shipped example:

```sh
mkdir -p ~/.termux/keyboard
cp ~/.termux/launcher/examples/keyboard-layout.xml ~/.termux/keyboard/layout.xml
termux-reload-settings
```

The pads work the same way: `~/.termux/keyboard/layouts/symbols.xml`, `numeric.xml`,
`greekmath.xml` and `full_qwerty.xml` replace the `#+=`, `123+`, `πλ∇¬` and `abc+` pads, and
deleting the file brings the shipped pad back. Their shipped sources are under
`inapp-keyboard/src/main/res/xml/` in the repository; copy one there as a start.

Any swipe slot can run a launcher action written `tool:<action id>`, optionally
`tool:<action id>:<glyph>` to choose what the slot draws (see
[Command palette and actions](Command_Palette_And_Actions.md) for the ids). Label font and key
radius are settings, not attributes of the file.
