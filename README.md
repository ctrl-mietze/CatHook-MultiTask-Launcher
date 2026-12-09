<p>
  <img src="docs/assets/banner.svg" alt="CatHook MultiTask" width="100%">
</p>

**English** · [Deutsch](README_DE.md) · [Downloads](https://github.com/ctrl-mietze/CatHook-MultiTask-Launcher/releases/latest)

MultiTask opens the same Android app in a separate task without switching user profiles. Open an app in the MultiTask workspace or let Android manage its task.

## Two ways to launch

- **Start as my task** opens the app in a window in the MultiTask workspace.
- **Start as app’s own task** opens the app as a separate Android task. See running tasks in Task Manager.
- **Legacy / Easy Mode** keeps the original app-first flow.

## How to start

The README stays short on purpose. The setup and start methods each have their own guide:

- **[How to start](docs/tutorials/START_HERE.md)**
- **[Start as my task](docs/tutorials/START_AS_MY_TASK.md)**
- **[Start as app's own task](docs/tutorials/START_AS_APP_OWN_TASK.md)**
- **[Optional Root Module](docs/tutorials/ROOT_MODULE.md)**
- **[Legacy / Easy Mode](docs/tutorials/LEGACY_EASY_MODE.md)**

## LSPosed setup

Enable the integrated MultiTask module and keep **MultiTask + System Framework** in scope. A userspace/soft reboot is recommended whenever the already-running System Framework needs to load a changed hook implementation.

Normal target apps do not need to be selected just to use the V2 system task bridge.

> Android still has final authority over activity/task behavior. Restrictive launch modes, secure surfaces and OEM behavior can limit duplicate tasks or VirtualDisplay hosting.

## Build

### Android Studio

```bash
gradle :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

### Termux

```bash
chmod +x build-termux.sh
./build-termux.sh
```

## Technical details

| Property | Value |
|---|---|
| Package | `com.catcore.ctrlmietze.multitask` |
| Version | `2.0.0.0` (`versionCode 20008`) |
| Android | 9–16 / API 28–36 |
| Language | Java 17 |
| Xposed API | 82 |
| Default LSPosed scope | MultiTask + System Framework |

## Privacy

MultiTask contains no ads, tracking or telemetry. It does not replace system files or modify third-party APKs. Optional runtime tuning uses Android's configuration interface and can be reset to system defaults.
