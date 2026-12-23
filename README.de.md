<p align="center">
  <img src="docs/icon.png" width="112" alt="App-Symbol von Folder Factory">
</p>

<h1 align="center">Folder Factory Desktop</h1>

<p align="center">
  <b>Ganze Ordnerbäume unter Windows und Linux aus einfachen Zeilenlisten anlegen</b><br>
  Offline · Bis zu fünf Ebenen · Elf Sprachen · Frei und quelloffen
</p>

<p align="center">
  <a href="LICENSE"><img alt="Lizenz: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10 und 11, 64 Bit" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="Keine Internetverbindung nötig" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <b>Deutsch</b> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Folder Factory macht aus Listen Ordner: Eine Zeile wird ein Ordner. Namen eintippen oder aus einer Datei übernehmen, Unterordner ergänzen, die in jedem Hauptordner entstehen, bis zu fünf Ebenen tief gehen – und die App legt alles in einem frei gewählten Ordner an. Vorhandene Ordner werden wiederverwendet und ergänzt; nichts wird überschrieben oder gelöscht.

Dies ist die Desktop-Ausgabe der Android-App [Folder Factory](../../../Folder-Factory), mit denselben Funktionen und derselben Versionsnummer. Windows und Linux teilen sich einen Quellcode, deshalb verhalten sich beide Ausgaben gleich.

**Download:** Die Dateien für Windows und Linux liegen auf der [Release-Seite](../../releases/latest). Benötigt Windows 10 oder 11 (64 Bit) oder eine 64-Bit-Linux-Distribution (x86-64, glibc 2.17 oder neuer).

| | |
|---|---|
| <img src="docs/screenshots/de/1-main.png" alt="Hauptfenster"> | <img src="docs/screenshots/de/2-destinations.png" alt="Zielorte für eine tiefere Ebene auswählen"> |
| Hauptfenster | Zielorte für eine tiefere Ebene auswählen |
| <img src="docs/screenshots/de/3-progress.png" alt="Fortschritt"> | <img src="docs/screenshots/de/4-settings.png" alt="Einstellungen"> |
| Fortschritt | Einstellungen |

## Funktionen

- **Hauptordner** aus eingetipptem Text oder einer Datei: TXT (UTF-8, UTF-16 oder ANSI), DOCX, PDF mit Textschicht, Samsung Notes SDOCX mit getipptem Text.
- **Bis zu fünf Ebenen:** Unterordner in jedem Hauptordner sowie drei weitere Ebenen. Auf jeder tieferen Ebene lassen sich die neuen Ordner auf ausgewählte Zielorte der Ebene darüber beschränken; ohne Auswahl entstehen sie überall.
- **Nichts geht verloren:** Vorhandene Ordner werden wiederverwendet, nur fehlende kommen hinzu – ein Auftrag kann einfach erneut laufen. Dateien und Ordner werden nie überschrieben oder gelöscht.
- **Namensprüfung vor dem Start** nach den Regeln des Betriebssystems, damit kein Auftrag auf halbem Weg scheitert.
- **Für den Desktop gemacht:** Dateien auf die Listen und einen Zielordner auf das Fenster ziehen, mit Strg+Z rückgängig machen, mit Strg+Enter starten.
- **Fortschritt** mit Prozent, Anzahl, vergangener Zeit und geschätzter Restzeit, unter Windows auch auf der Schaltfläche in der Taskleiste.
- **Arbeit im Hintergrund:** Das Fenster lässt sich schließen, während der Auftrag im Infobereich weiterläuft (minimiert, wenn der Desktop keinen hat). Der Computer bleibt so lange wach, und eine Benachrichtigung meldet das Ende.
- **11 Oberflächensprachen:** Englisch, Deutsch, Chinesisch (vereinfacht), Hindi, Spanisch, Französisch, Arabisch, Bengali, Portugiesisch, Russisch und Urdu. Arabisch und Urdu werden von rechts nach links dargestellt.
- **Debug-Protokoll**, das sich selbst wieder abschaltet (siehe unten).

## Installation

| Datei | Für |
|---|---|
| `Folder-Factory-Desktop-v4.0-Windows-Setup.exe` | Windows, Installation für das eigene Benutzerkonto, ohne Administratorrechte |
| `Folder-Factory-Desktop-v4.0-Windows-portable.zip` | Windows ohne Installation: entpacken und `Folder Factory.exe` starten. Die Einstellungen bleiben im Ordner `data` daneben |
| `Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage` | jede Linux-Distribution |
| `Folder-Factory-Desktop-v4.0-Linux-amd64.deb` | Debian, Ubuntu, Linux Mint und verwandte |

**Windows:** Die Dateien sind nicht signiert, deshalb zeigt SmartScreen beim ersten Start eine Warnung („Weitere Informationen“ → „Trotzdem ausführen“).

**AppImage:** die Datei ausführbar machen und starten:

```sh
chmod +x Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
./Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
```

**Debian-Paket:** Das Programm erscheint danach im Anwendungsmenü:

```sh
sudo apt install ./Folder-Factory-Desktop-v4.0-Linux-amd64.deb
```

Java muss nicht installiert sein, die Pakete bringen es mit. Wer möchte, vergleicht den Download mit `SHA256SUMS.txt` aus demselben Release. Beim ersten Start die Sprache wählen. Sie lässt sich später unter **Einstellungen** ändern.

## Bedienung

1. Hauptordner eingeben, einen pro Zeile, oder **Datei einlesen (.txt, .docx, .pdf, .sdocx)** anklicken.
2. Optional Unterordner eingeben; sie entstehen in jedem Hauptordner.
3. Für tiefere Ebenen **Unterunterordner** und die folgenden Bereiche aufklappen. **Zielorte auswählen** legt fest, wohin die neuen Ordner kommen.
4. **Zielordner auswählen** anklicken.
5. **Ordner erstellen** anklicken. Währenddessen kann man das Fenster schließen und **Im Hintergrund weiter** wählen. **Zielordner öffnen** zeigt das Ergebnis.

Die Listen bleiben für den nächsten Start erhalten; **Alles zurücksetzen** leert sie. Ein Ordner auf der Befehlszeile wird zum Zielordner, eine Listendatei füllt die Hauptordner.

## Grenzen

- Importdateien bis 20 MB, höchstens 100.000 Ordner pro Auftrag, Ordnernamen mit höchstens 240 Zeichen ohne Schrägstriche oder Steuerzeichen.
- Windows schließt außerdem `< > : " | ? *`, einen Punkt am Ende und reservierte Namen wie `CON` oder `NUL` aus. Unter Linux darf ein Name höchstens 255 Byte belegen, das sind etwa 127 kyrillische Buchstaben oder 85 chinesische Zeichen.
- Text wird gelesen, nicht erkannt: Gescannte PDFs und Handschrift in Samsung Notes enthalten keinen nutzbaren Text.

## Debug-Protokoll

- Aktiv in den ersten 24 Stunden nach der Installation, danach nur für einen wählbaren Zeitraum nach jedem Start (standardmäßig 1 Minute, bis hin zu dauerhaft).
- Lässt sich über das Menü ⋮ oder in den Einstellungen sofort einschalten und bleibt dann an, bis man es ausschaltet.
- Ein Auftrag, der bei aktivem Protokoll beginnt, wird bis zu seinem Ende protokolliert.
- Pro Start und pro Auftrag entsteht eine UTF-8-Textdatei. Sie lässt sich im Programm ansehen und exportieren. Dateien älter als 30 Tage werden automatisch gelöscht, höchstens 100 bleiben erhalten.
- Die Protokolle sind auf Englisch, damit Fehlerberichte in jeder Sprache gleich aussehen.

## Datenschutz

- Keine Internetverbindung, keine Werbung, kein Tracking, kein Konto.
- Protokolle enthalten Ordnernamen, Namen eingelesener Dateien, Zeiten, das Betriebssystem und Fehler und bleiben auf dem Computer. Vor dem Weitergeben ein Protokoll bitte durchsehen.
- Einstellungen und Protokolle liegen in `%APPDATA%\Folder-Factory` (Windows) oder `~/.config/folder-factory` (Linux), temporäre Dateien in `%LOCALAPPDATA%\Folder-Factory` oder `~/.cache/folder-factory`. Beim Deinstallieren bleiben die Einstellungen erhalten.

## Aus dem Quellcode bauen

Programm und Tests brauchen JDK 25 und Maven 3.9:

```sh
mvn package
java --enable-native-access=ALL-UNNAMED -jar target/folder-factory.jar
```

`packaging/build-packages.sh` baut unter Linux alle Pakete für beide Systeme und legt sie in `target/release` ab. Die nötigen Werkzeuge stehen am Anfang des Skripts. Auch die Windows-Pakete entstehen so; geprüft wurden sie mit Wine.

| Ordner | Inhalt |
|---|---|
| `src/main/java` | das Programm; `FolderPlan.java` und `FolderExecutor.java` enthalten die Ordnerlogik |
| `src/test/java` | automatische Tests und das Werkzeug, das die Bildschirmfotos zeichnet |
| `packaging` | Starter und Installer für Windows, AppImage und Debian-Paket |
| `tools` | Texte der Oberfläche |

## Übersetzungen

Alle Texte der Oberfläche stehen in `tools/strings_data.py`. Nach einer Änderung schreibt `python3 tools/gen_strings.py` die Textdateien in `src/main/resources` neu und prüft, ob die Platzhalter übereinstimmen.

## Lizenz

Apache License 2.0 – siehe [LICENSE](LICENSE) und [NOTICE](NOTICE). Das Programm verwendet Apache PDFBox und FlatLaf (beide Apache License 2.0). Die Pakete enthalten außerdem eine Java-Laufzeit (Eclipse Temurin, GPL 2 mit Classpath Exception). Einzelheiten: [THIRD-PARTY-NOTICES.txt](licenses/THIRD-PARTY-NOTICES.txt).

---

<sub>Diese Seite und die Übersetzungen des Programms wurden mit KI-Unterstützung erstellt. Korrekturen sind willkommen.</sub>
