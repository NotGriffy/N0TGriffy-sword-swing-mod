# NotGriffy Sword Swing

Client-side Fabric mod for Minecraft 1.21 / 1.21.1. Changes the speed of the
first-person sword swing (10-300%). Visual only.

**Status: not yet compiled against Minecraft or run in-game.**

## Build the JAR with GitHub (nothing to install)
1. Create a new GitHub repository and upload the contents of this folder,
   including the hidden `.github` folder.
2. Open the Actions tab and wait for "Build mod".
3. Download `notgriffy-sword-swing-jar` from the finished run. Use the JAR
   without `-sources` in its name.
If the run fails, copy the error text from the log.

## Build locally
Needs JDK 21 and Gradle 8.12: run `gradle build`; the JAR is in `build/libs`.

## Install
Fabric Loader + Fabric API, then put the JAR in `mods`. Mod Menu is optional.
Right Shift opens settings (rebindable under Controls).

## Layout
- `SwordSwingClient` - keybind, tick timing, sword detection
- `SwingClock` - visual swing timer
- `SwingConfig` - `config/notgriffy_swing.json`
- `mixin/ItemInHandRendererMixin` - the only render hook
- `gui/` - settings screen, widgets, 3D preview

At 100% the in-game swing is exactly vanilla.
