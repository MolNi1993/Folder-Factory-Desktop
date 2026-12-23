<p align="center">
  <img src="docs/icon.png" width="112" alt="Folder Factory app icon">
</p>

<h1 align="center">Folder Factory Desktop</h1>

<p align="center">
  <b>Create whole folder trees on Windows and Linux from simple line lists</b><br>
  Offline · Up to five levels · Eleven languages · Free and open source
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10 and 11, 64-bit" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="No internet connection required" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <b>English</b> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Folder Factory turns lists into folders: one line becomes one folder. Type the names or import them from a file, add subfolders that are created in every main folder, go up to five levels deep, and let the app build everything in a folder you choose. Existing folders are reused and completed, nothing is overwritten or deleted.

This is the desktop edition of the Android app [Folder Factory](../../../Folder-Factory), with the same functions and the same version number. Windows and Linux share one source code, so both editions behave the same.

**Download:** the files for Windows and Linux are on the [Releases page](../../releases/latest). Requires Windows 10 or 11 (64-bit) or a 64-bit Linux distribution (x86-64, glibc 2.17 or newer).

| | |
|---|---|
| <img src="docs/screenshots/en/1-main.png" alt="Main window"> | <img src="docs/screenshots/en/2-destinations.png" alt="Choosing destinations for a deeper level"> |
| Main window | Choosing destinations for a deeper level |
| <img src="docs/screenshots/en/3-progress.png" alt="Progress"> | <img src="docs/screenshots/en/4-settings.png" alt="Settings"> |
| Progress | Settings |

## Features

- **Main folders** from typed text or an imported file: TXT (UTF-8, UTF-16 or ANSI), DOCX, PDF with a text layer, Samsung Notes SDOCX with typed text.
- **Up to five levels:** subfolders inside every main folder, plus three further levels. On each deeper level you can limit new folders to selected destinations of the level above; without a selection they are created everywhere.
- **Nothing gets lost:** existing folders are reused and only missing ones are added, so a job can simply be run again. Files and folders are never overwritten or deleted.
- **Names are checked before the start**, by the rules of your operating system, so that a job does not fail halfway.
- **Made for the desktop:** drag files onto the lists and a destination folder onto the window, undo with Ctrl+Z, start with Ctrl+Enter.
- **Progress** with percentage, count, elapsed and estimated remaining time, on Windows also on the taskbar button.
- **Background processing:** close the window and the job continues in the notification area, or minimised on desktops without one. The computer stays awake until it is done, and a notification tells you when.
- **11 interface languages:** English, German, Chinese (simplified), Hindi, Spanish, French, Arabic, Bengali, Portuguese, Russian and Urdu. Arabic and Urdu are shown right to left.
- **Debug log** that switches itself off (see below).

## Installation

| File | For |
|---|---|
| `Folder-Factory-Desktop-v4.0-Windows-Setup.exe` | Windows, installed for the current user, no administrator rights needed |
| `Folder-Factory-Desktop-v4.0-Windows-portable.zip` | Windows without installation: unpack and start `Folder Factory.exe`. Settings stay in the folder `data` next to it |
| `Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage` | every Linux distribution |
| `Folder-Factory-Desktop-v4.0-Linux-amd64.deb` | Debian, Ubuntu, Linux Mint and relatives |

**Windows:** the files are not code-signed, so SmartScreen shows a warning on first start (“More info” → “Run anyway”).

**AppImage:** make the file executable and start it:

```sh
chmod +x Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
./Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
```

**Debian package:** the program appears in the application menu afterwards:

```sh
sudo apt install ./Folder-Factory-Desktop-v4.0-Linux-amd64.deb
```

A Java installation is not needed; the packages bring their own. If you like, compare your download with `SHA256SUMS.txt` from the same release. On first start, choose your language. You can change it later under **Settings**.

## How to use

1. Enter the main folders, one per line, or click **Import file (.txt, .docx, .pdf, .sdocx)**.
2. Optionally enter subfolders; they are created in every main folder.
3. For deeper levels, open **Sub-subfolders** and the following sections. **Choose destinations** limits where the new folders go.
4. Click **Choose destination folder**.
5. Click **Create folders**. You can close the window while it works and choose **Keep running**. **Open destination folder** shows the result.

Your lists are kept for the next start; **Reset all** clears them. A folder given on the command line becomes the destination, a list file fills the main folders.

## Limits

- Import files up to 20 MB, at most 100,000 folders per job, folder names of at most 240 characters without slashes or control characters.
- Windows also rules out `< > : " | ? *`, a dot at the end and reserved names such as `CON` or `NUL`. On Linux, a name can take up at most 255 bytes, which is about 127 Cyrillic letters or 85 Chinese characters.
- Text is read, not recognised: scanned PDFs and handwriting in Samsung Notes contain no usable text.

## Debug log

- On during the first 24 hours after installation, afterwards only for a chosen period after each start (1 minute by default, up to permanently).
- Can be switched on at once from the ⋮ menu or in the settings; it then stays on until you switch it off.
- A job that starts while logging is on is logged until it ends.
- One UTF-8 text file per start and per job. You can view and export it in the program. Files older than 30 days are deleted automatically, at most 100 are kept.
- Logs are written in English, so that bug reports look the same in every language.

## Privacy

- No internet connection, no ads, no tracking, no account.
- Logs contain folder names, names of imported files, times, the operating system and errors, and stay on your computer. Look through a log before you share it.
- Settings and logs are in `%APPDATA%\Folder-Factory` (Windows) or `~/.config/folder-factory` (Linux), temporary files in `%LOCALAPPDATA%\Folder-Factory` or `~/.cache/folder-factory`. Uninstalling keeps the settings.

## Build from source

Program and tests need JDK 25 and Maven 3.9:

```sh
mvn package
java --enable-native-access=ALL-UNNAMED -jar target/folder-factory.jar
```

`packaging/build-packages.sh` builds all packages for both systems on Linux and puts them into `target/release`. The tools it needs are listed at the top of the script. The Windows packages are made this way too; they were checked with Wine.

| Folder | Content |
|---|---|
| `src/main/java` | the program; `FolderPlan.java` and `FolderExecutor.java` hold the folder logic |
| `src/test/java` | automatic tests and the tool that draws the screenshots |
| `packaging` | launcher and installer for Windows, AppImage and Debian package |
| `tools` | texts of the interface |

## Translations

All interface texts are in `tools/strings_data.py`. After a change, `python3 tools/gen_strings.py` rewrites the text files in `src/main/resources` and checks that the placeholders match.

## License

Apache License 2.0 – see [LICENSE](LICENSE) and [NOTICE](NOTICE). The program uses Apache PDFBox and FlatLaf (both Apache License 2.0). The packages also contain a Java runtime (Eclipse Temurin, GPL 2 with Classpath Exception). Details: [THIRD-PARTY-NOTICES.txt](licenses/THIRD-PARTY-NOTICES.txt).

---

<sub>This page and the translations of the program were created with AI assistance. Corrections are welcome.</sub>
