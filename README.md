# VS Code Navigation Helpers

An IntelliJ plugin that adds a few VS Code-style navigation actions.

## Toggle bottom tool window

`Toggle Bottom Tool Window` treats all bottom-anchored IntelliJ tool windows as
one conceptual panel. If any bottom tool window is visible, the action hides the
bottom area. Otherwise, it restores the last bottom tool window hidden through
the action. Terminal is the first-use fallback.

This action is intended for VS Code's `Cmd+J` muscle memory without making the
shortcut Terminal-specific.

## Splitter focus by index

IntelliJ ships `Goto Next Splitter` / `Goto Previous Splitter`, which only cycle
through panes. There's no built-in way to jump straight to, say, the third
split. This plugin adds the actions `Focus Splitter 1` through `Focus Splitter 9`
so you can bind each to a shortcut and jump directly.

## Behavior

- Panes are numbered 1-9, ordered by screen position (left to right, then top to
  bottom), so index 1 is always the leftmost pane.
- If the index you press is one past the last pane, the last pane is split to
  create it. Higher indices do nothing.

## Build

```sh
./build.sh
```

This compiles against your local IntelliJ installation using the bundled JDK and
produces `splitter-focus.jar`. It assumes IntelliJ is at
`/Applications/IntelliJ IDEA.app`; override with `IDEA_HOME` if yours differs:

```sh
IDEA_HOME="/path/to/IntelliJ IDEA.app" ./build.sh
```

It's built against the IDE you compile on. After a major IDE upgrade, rebuild and
bump `since-build` in `resources/META-INF/plugin.xml` if needed.

## Install

Copy the jar into your IDE's plugins directory, for example on macOS:

```sh
mkdir -p "$HOME/Library/Application Support/JetBrains/<IDE><version>/plugins/splitter-focus/lib"
cp splitter-focus.jar "$HOME/Library/Application Support/JetBrains/<IDE><version>/plugins/splitter-focus/lib/"
```

Restart the IDE, then assign shortcuts under **Settings | Keymap** (search for
"Toggle Bottom Tool Window" or "Focus Splitter").

## License

MIT. See [LICENSE](LICENSE).
