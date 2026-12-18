# Termux Launcher

A fork of Termux that is also an Android **home launcher**: the terminal is the home screen, with
the app drawer, dock, widgets, status chrome and an embedded keyboard drawn around a live session.
The developer is the maintainer and uses it daily; **pong** is their phone. Project words (places,
surfaces, gestures, editions): [`GLOSSARY-MAP.md`](GLOSSARY-MAP.md) lists every term and the one
glossary file to read for it.

## Things that matter here

- **It is the home screen.** A crash leaves the phone without one. Keep null-tolerance at input
  boundaries, and never hold window drawing without a fail-safe (`RelaunchReveal` has three).
  `am force-stop` is not a clean restart: the system relaunches at once and reads shared prefs, so
  edit prefs before the force-stop.
- **Memory.** The process never dies, so every retained byte is paid for forever. Anything holding
  pixels sits behind a bounded store (`KittyImageStore.FrameBudget`, `LauncherIconStore`); count the
  pixels a drawable holds, not its declared size. See
  [`docs/agents/performance.md`](docs/agents/performance.md) for per-frame, at-rest and start-up work.
- **Feel.** No continuously repainting animations and no layout work per frame. "Janky" from the
  developer means it looks wrong, not that it dropped frames.
- **Editions.** `main`, `nix-edition` and `io-vaj-package` each have their own package and prefix:
  name the package through `context.getPackageName()` or `TermuxConstants`, never `com.termux`.

## Hazards

1. `gh` resolves to upstream `termux/termux-app`: pass `--repo PickleHik3/termux-launcher`.
2. The developer edits this tree while you work. A compile error in a file you did not touch is
   probably theirs: retry, don't fix or revert it.
3. Never commit a `*.zip` (bootstrap zips are gitignored; one cost a history rewrite).
4. Ask before installing on, force-stopping or sending input to pong, and pass `-s <serial>` to
   every adb command (bare `adb` often reaches the phone).
5. Merging `dev` into an edition branch: read [releasing.md](docs/agents/releasing.md) first.

## Building and testing

- Build with `gradle-slot <tasks>` in place of `./gradlew` (it queues builds across sessions).
  Never `./gradlew --stop`: it kills every session's daemon.
- Fast loop `gradle-slot :app:assembleDebug`; a phone build is `:app:assembleStaging` (a diagnostic
  round on pong may be debug; before a cut pong runs the base as staging, and
  `scripts/cut-prerelease.sh` checks it: [building](docs/agents/building.md)).
- Tests: `gradle-slot :app:testDebugUnitTest --tests '<classes you touched>'`
  (`scripts/touched-tests.sh v2-redesign` prints the filters). The full suite is
  `scripts/full-suite.sh`. Before handing work over, run `scripts/contract-tests.sh`
  (`--regenerate` after a settings declaration changes).
- A test earns its place by going red on a regression no other test catches. A bug fix gets one,
  at the seam where the bug lived, red before the fix (that is also the failing test
  diagnosing-bugs asks for). One layer per behaviour: a page-level test makes the rule-level
  restatement redundant. Assert what the user or the next layer sees; wiring (a repaint, a
  listener, a refresh call), constants and source text are left to the compiler and the device
  check. A bug only motion or a device shows is proven by the log or the recording instead.
- Open only the doc the task needs, and within it the section you need:
  - [building](docs/agents/building.md): build variants, installs, pong's install tiers;
  - [testing](docs/agents/testing.md): test scopes, device checks, owed checks;
  - [device map](docs/agents/device-map.md): reaching each screen, running commands inside the
    app, device quirks;
  - [Linux apps](docs/agents/linux-apps.md): the display, sound, proot-distro;
  - [tlstore](docs/agents/tlstore.md); [privileged lane](docs/agents/privileged-lane.md) (before
    touching `privileged/`); [issues](docs/agents/issue-tracker.md);
    [domain and ADRs](docs/agents/domain.md).

## This fork (MadameLabs/termux-launcher)

This checkout is **not** the upstream project. It is the Madame Labs fork of
[PickleHik3/termux-launcher](https://github.com/PickleHik3/termux-launcher), rebased onto upstream's
`nix-v2.0.0-pre.10` pre-release tag (synced 2026-12-18; previously `nix-v2.0.0-pre.7` on 2026-11-24) and built to install as **`com.termux`** with the Nix bootstrap. Everything
below this section is upstream's manual and still applies to the code; where it talks about
editions, releases, pong, CI or `gh`, this section wins.

**Remotes.** `origin` is `MadameLabs/termux-launcher` (this fork, branch `main`); `upstream` is
`PickleHik3/termux-launcher`. Upstream's own text calls `termux/termux-app` "upstream" — here it is
not a remote at all. Pass `--repo MadameLabs/termux-launcher` to every `gh` command. Never open an
issue, PR or release on `PickleHik3/termux-launcher` unless the developer asks for that exact
thing.

**One branch, one build.** `main` is the only branch that matters. There are no edition branches,
no `dev`, no tags and no release cut here; the "Branches and releases" section below describes
upstream's process, not this fork's.

**The identity is chosen at build time, not by branch.** The root `build.gradle` sets
`ext.termuxPackageName` from the environment variable `TERMUX_APP_PACKAGE_NAME` (default
`com.termux.launcher.nix`, upstream's Nix edition). `app/build.gradle` uses it for `applicationId`
and the `TERMUX_PACKAGE_NAME` placeholder, and `termux-shared` exposes it as
`BuildConfig.TERMUX_PACKAGE_NAME`, which `TermuxConstants.TERMUX_PACKAGE_NAME` reads. Keep those
three wired to the one value: a merge that brings back a literal package name in any of them
silently builds the wrong app. The bootstrap is chosen separately by `TERMUX_PACKAGE_VARIANT`
(default `apt-android-7`); this fork's build is the pair `com.termux` + `nix`. Because a Nix build
can now carry the regular Termux package name, edition checks must go through
`TourEdition.running(context)`, which also reads the build variant — never
`TourEdition.of(packageName)` alone.

**What the fork adds on top of upstream** (keep it through every sync):

- The **Groq** speech engine for upstream's voice card (`com.termux.ai.GroqTranscriber`,
  `docs/en/Voice_Input.md#groq`). **Speech engine** `groq` runs the on-device card unchanged with
  the virtual model id `GroqTranscriber.MODEL_ID`; `TaiManager.transcribe` and `sttWarm` answer
  that id in the app process, before any speech-model resolution, so nothing of the runtime
  process is involved. The key is the remote model's (`TaiRemoteSettings`, Groq preset): the fork
  keeps no key of its own. Cleanup is upstream's, unchanged.
- The terminal toolbar's command input row below the key pages (`terminal_toolbar_command_row`,
  `TerminalToolbarViewPager.bindCommandRow`).
- Back lowers the embedded keyboard (`InAppKeyboardBack`, registered outermost in the back
  registry).
- No system-IME lift on the accessory stack (`resolveAccessoryStackBottomMarginPx`):
  `adjustResize` already lifts the content on HyperOS, and the insets lift doubled it on the
  Poco F7 in full screen.
- Full screen uses the visible status bar inset for the root's top padding, not the legacy
  cutout inset HyperOS keeps (`TermuxActivityRootView`).
- `scripts/nix/com-termux-profile-compat.nix`: a nix-on-droid module that makes package
  activation work when the Nix build runs as `com.termux` (test:
  `scripts/nix/test-com-termux-profile-compat.py`).
- The Claude GitHub workflows (`.github/workflows/claude.yml`, `claude-code-review.yml`).
- The **context chips** (`app/contextbar`, `docs/en/Context_Bar_And_Command_Box.md`): machine,
  folder, chat and usage limits of the focused pane, in the clock's cell or above the extra keys.
  The terminal keeps the remote OSC 7 user and host and `SetUserVar` values for them
  (`TerminalEmulator`, `ghostty_jni.c`); the foreground folder is read from procfs on a reader
  thread (`ForegroundFolder`). The stored preference key is still `orientation_chips_in_row`.
- The **floating command box** (`CommandBoxPopup`, `CommandBoxPreferencesFragment`), with its own
  glass card in Appearance and the `terminal.toggle_command_box` tool.
- The **full QWERTY layer** of the in-app keyboard (`full_qwerty.xml`, `switch_full` on Alt's
  down-left swipe; `inapp-keyboard/UPSTREAM.md`).
- Show clock toggle (`status_clock_shown`), F1 to F12 on the numeric pad, and dead-key accents
  under the kitty keyboard protocol.

**Syncing with upstream.** Apply the fork's own diff onto the newest `nix-v*-pre.N` tag (not `upstream/pre`, which builds the Termux edition) in a
`sync/…` branch, resolve, build, then fast-forward `main`. Expect conflicts in
`TermuxActivity` (voice fields and the accessory margin), `values/strings.xml` (both voice blocks
stay), the keyboard/voice preference XML and `docs/en/` index pages. After resolving, check that
`build.gradle`, `app/build.gradle`, `termux-shared/build.gradle` and `TermuxConstants` still read
`termuxPackageName`, and that no new caller uses `AppEdition.of` with a package name alone.

**Building and installing this fork.** Build from the repo root with the Android SDK in
`ANDROID_HOME` (or `local.properties`) and **JDK 21** in `JAVA_HOME`, as upstream's CI does — the
LiteRT-LM classes are Java 21 bytecode and JDK 17 fails with "class file has wrong version 65.0".
Run the unit tests under `LC_ALL=C.UTF-8`: a few TAI tests format decimals with the host locale
and fail on a pt_BR machine (`1,5` for `1.5`).

```sh
TERMUX_APP_PACKAGE_NAME=com.termux TERMUX_PACKAGE_VARIANT=nix ./gradlew :app:assembleDebug
```

The APK is debug-signed with `testkey_untrusted.jks`. It cannot install over a `com.termux` from
Google Play or F-Droid (different signature): that one has to be uninstalled first, and
uninstalling deletes its whole `$HOME` and prefix. Never do that without the developer's explicit
go-ahead, and suggest a backup first. Upgrades over an install of this fork are plain
`adb -s <serial> install -r`. `scripts/dev-install.sh` is upstream's and looks for
`apt-android-7` APK names, so it does not fit this build as is.

**Devices.** The developer's phones are Xiaomi/POCO on HyperOS/MIUI; the Poco F7 is the reference
for the IME and full-screen fixes. "pong" below is upstream's phone, not one of ours. The
phone-safety rule still holds: ask before installing, force-stopping or injecting input, and pass
`-s <serial>` to every adb command.

**Hub rule still open.** The Madame Labs hub keeps skills out of every repository, but upstream
versions `.agents/skills/`, so this fork inherits it. Removing it would conflict on every sync;
leave it until the developer decides.


## Code

Follow `.editorconfig` and the surrounding code.

- New activity-facing behaviour goes through a Host interface or module (`TerminalHost`,
  `ChromeRenderer`, `DockLayoutPolicy`), not into `TermuxActivity`.
- Keep geometry and policy pure and tested (`DockLayoutPolicy`, `PaneShape`); views apply the
  answer. A number two phases share (keyboard reveal, dock lift) comes from one policy both read.
- No magic padding, negative margins or per-size special cases. Never request a layout from inside
  measure, layout or draw.
- Docked and Floating dock styles resolve geometry differently on purpose: don't unify them.
- Every path that shows the system IME calls `TermuxActivity.onSystemImeRequested()` first.
- `inapp-keyboard/` is vendored Unexpected Keyboard: record local changes in
  `inapp-keyboard/UPSTREAM.md`.

Changes often work on the tested path only. Consider: both dock styles, keyboard up and down, one
pane and many, inherited and own surface values, light/dark/Material You, font scale, editions.

## User-facing text

A short title and one sentence saying what the user gets. No mechanism, protocol names or design
history: "Arrange panes automatically as you open and move them", not "tiles like Hyprland".

## Already decided

Raise these if you think they are wrong; don't silently undo them.

- No negative or concave corner radius. A stored `-1` radius means "follow the style", resolved only
  in `resolveAutoCornerRadiusDp`.
- Z order is the window layer (`WindowLayer`, joined through `WindowLayers`); no `bringToFront`.
- Shipped defaults are pinned for existing installs (`adoptShippedSurfaceDefaults()`). Only raising
  `AppearanceReset.NUMBER` resets carried-over appearance, and only on the developer's say.
- `SettingsLayoutUtils.applyItemLayout` overwrites every preference's layout; a preference with its
  own layout goes on the exemption list.
- `targetSdkVersion` stays 28 everywhere, companions included (sdk 29+ denies exec in `$PREFIX`).
- No exec fallback through the system linker.

## Branches, commits and PRs

| The work | Branch from and merge into |
|---|---|
| A feature or behaviour change, or a fix for the pre-release channel | `v2-redesign` |
| A fix for the current stable | `dev` |

- The main checkout is on `v2-redesign` and shared with the developer and other sessions: work in a
  worktree. Never touch the local `pre` branch (the developer's testing branch).
- Merge into `v2-redesign` with `scripts/merge-gated.sh <branch>` after a review (a hook enforces it).
- Conventional-commit subjects, one concern per commit. A commit that changes what users of a
  released build see ends with a `Notes:` trailer (its release-notes line).
- Open a PR or cut a release only when the developer asks. Releases: [releasing.md](docs/agents/releasing.md).
