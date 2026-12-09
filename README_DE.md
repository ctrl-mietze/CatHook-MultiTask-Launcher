<p>
  <img src="docs/assets/banner.svg" alt="CatHook MultiTask" width="100%">
</p>

[English](README.md) · **Deutsch** · [Downloads](https://github.com/ctrl-mietze/CatHook-MultiTask-Launcher/releases/latest)

MultiTask öffnet dieselbe Android-App als separaten Task im selben Benutzerprofil. Du kannst einen Task im MultiTask-Workspace öffnen oder Android den Task selbst verwalten lassen.

## Die zwei Startmodi

- **Start as my task** öffnet die App in einem Fenster im MultiTask-Workspace.
- **Start as app’s own task** öffnet die App als eigenen Android-Task. Die verfügbaren Tasks siehst du im Task Manager.
- **Legacy / Easy Mode** behält den klassischen Einstieg über die App-Liste.

## App starten

Die Anleitungen zeigen Setup, Startmodi und Kompatibilitätsoptionen:

- [Erste Schritte](docs/tutorials/START_HERE.md)
- [Task im Workspace](docs/tutorials/START_AS_MY_TASK.md)
- [Eigener Android-Task](docs/tutorials/START_AS_APP_OWN_TASK.md)
- [Optionales Root-Modul](docs/tutorials/ROOT_MODULE.md)
- [Legacy / Easy Mode](docs/tutorials/LEGACY_EASY_MODE.md)

## LSPosed

Modul aktivieren und **MultiTask + System Framework** im Scope lassen. Für den normalen Launcher-Betrieb müssen **nicht** alle Ziel-Apps einzeln ausgewählt werden.

Eine bestimmte Ziel-App nur dann zusätzlich auswählen, wenn dort der optionale In-App-Schnellbutton gewünscht ist. SystemUI ist für den Start nicht erforderlich.

> Android beziehungsweise die Ziel-App entscheidet letztlich über die Task-Erstellung. `singleTask`, `singleInstance` oder `documentLaunchMode="never"` können die Wiederverwendung eines vorhandenen Tasks erzwingen.

## Selbst bauen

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

## Technische Daten

| Eigenschaft | Wert |
|---|---|
| Paket | `com.catcore.ctrlmietze.multitask` |
| Version | `2.0.0.0` (`versionCode 20008`) |
| Android | 9–16 / API 28–36 |
| Sprache | Java 17 |
| Xposed API | 82 |
| Empfohlener Scope | MultiTask + System Framework |

## Datenschutz

MultiTask enthält keine Werbung, kein Tracking und keine Telemetrie. Die App ersetzt keine Systemdateien und verändert keine fremden APKs. Optionale Runtime-Werte werden über Androids Konfigurationsschnittstelle gesetzt und können auf Systemstandard zurückgesetzt werden.
