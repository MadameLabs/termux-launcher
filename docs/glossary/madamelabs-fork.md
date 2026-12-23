# MadameLabs fork glossary

Terms added by the MadameLabs fork (migrated from the retired monolithic `docs/GLOSSARY.md`).

**Command box** (MadameLabs fork):
A floating card moved and resized by hand for composing a command before it reaches the focused
session, opened by the **Toggle command box** key (`terminal.toggle_command_box`). It has its own
glass card in Appearance. Guide: `docs/en/Command_Box.md`.
_Avoid_: caixa, input popup

**Layouts key** (MadameLabs fork):
The in-app keyboard key, right of Alt (first on the bottom row of the numeric and Greek/math
pads), that moves between layouts: a tap goes to `abc+` or back (`>_`), and its corners always
lead to `abc+` (up-left), `123+` (up-right), `#+=` (down-left) and `πλ∇¬` (down-right).
_Avoid_: ABC key, switch key

**Symbols pad** (MadameLabs fork):
The `#+=` pad of the in-app keyboard: every ASCII symbol on a key of its own, ten columns, no
digits, the rarer symbols (currencies, ©, ×, √) on corners. A pad, never in the layout ring.
_Avoid_: symbols layout, page 2

**Full QWERTY layer** (MadameLabs fork):
A pad of the in-app keyboard in ten columns: a top row of shifted symbols with F1 to F12 on its
corners, and every other punctuation key, Tab and Esc on the letters' corners. Reached by `abc+`
(the Alt key's down-left swipe), left by the same swipe (`>_`). A pad like the numeric one, never
in the layout ring.
_Avoid_: PC layout, full keyboard

**Groq engine** *(MadameLabs fork only)*:
The **Speech engine** that runs the voice card with Groq's Whisper in place of an on-device speech
model: each phrase is transcribed remotely with the remote model's Groq key, and everything after
transcription (card, cleanup, Insert) is upstream's. See `docs/en/Voice_Input.md#groq`.
_Avoid_: Groq dictation (the fork's retired panel), voice post-processing
