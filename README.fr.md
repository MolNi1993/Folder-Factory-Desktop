<p align="center">
  <img src="docs/icon.png" width="112" alt="Icône de l’application Folder Factory">
</p>

<h1 align="center">Folder Factory Desktop</h1>

<p align="center">
  <b>Créer des arborescences de dossiers complètes sous Windows et Linux à partir de simples listes</b><br>
  Hors ligne · Jusqu’à cinq niveaux · Onze langues · Libre et gratuit
</p>

<p align="center">
  <a href="LICENSE"><img alt="Licence : Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10 et 11, 64 bits" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="Aucune connexion Internet requise" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <b>Français</b> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Folder Factory transforme des listes en dossiers : une ligne devient un dossier. Saisissez les noms ou importez-les depuis un fichier, ajoutez des sous-dossiers créés dans chaque dossier principal, descendez jusqu’à cinq niveaux, et l’appli crée le tout dans le dossier de votre choix. Les dossiers existants sont réutilisés et complétés ; rien n’est écrasé ni supprimé.

Il s’agit de l’édition de bureau de l’application Android [Folder Factory](../../../Folder-Factory), avec les mêmes fonctions et le même numéro de version. Windows et Linux partagent un seul code source ; les deux éditions se comportent donc de la même façon.

**Téléchargement :** les fichiers pour Windows et Linux se trouvent sur la [page des versions](../../releases/latest). Nécessite Windows 10 ou 11 (64 bits) ou une distribution Linux 64 bits (x86-64, glibc 2.17 ou plus récente).

| | |
|---|---|
| <img src="docs/screenshots/fr/1-main.png" alt="Fenêtre principale"> | <img src="docs/screenshots/fr/2-destinations.png" alt="Choix des emplacements d’un niveau plus profond"> |
| Fenêtre principale | Choix des emplacements d’un niveau plus profond |
| <img src="docs/screenshots/fr/3-progress.png" alt="Progression"> | <img src="docs/screenshots/fr/4-settings.png" alt="Paramètres"> |
| Progression | Paramètres |

## Fonctions

- **Dossiers principaux** à partir d’un texte saisi ou d’un fichier importé : TXT (UTF-8, UTF-16 ou ANSI), DOCX, PDF avec couche de texte, Samsung Notes SDOCX avec texte saisi.
- **Jusqu’à cinq niveaux :** des sous-dossiers dans chaque dossier principal, plus trois niveaux supplémentaires. À chaque niveau plus profond, vous pouvez limiter les nouveaux dossiers à certains emplacements du niveau supérieur ; sans sélection, ils sont créés partout.
- **Rien ne se perd :** les dossiers existants sont réutilisés et seuls les manquants sont ajoutés ; une tâche peut simplement être relancée. Aucun fichier ni dossier n’est jamais écrasé ou supprimé.
- **Noms vérifiés avant le démarrage** selon les règles de votre système, pour qu’une tâche n’échoue pas à mi-chemin.
- **Pensé pour l’ordinateur :** glissez des fichiers sur les listes et un dossier de destination sur la fenêtre, annulez avec Ctrl+Z, lancez avec Ctrl+Entrée.
- **Progression** avec pourcentage, nombre, temps écoulé et temps restant estimé, sous Windows également sur le bouton de la barre des tâches.
- **Travail en arrière-plan :** fermez la fenêtre et la tâche continue dans la zone de notification, ou en fenêtre réduite si le bureau n’en a pas. L’ordinateur reste éveillé jusqu’à la fin, puis une notification vous prévient.
- **11 langues d’interface :** anglais, allemand, chinois (simplifié), hindi, espagnol, français, arabe, bengali, portugais, russe et ourdou. L’arabe et l’ourdou s’affichent de droite à gauche.
- **Journal de débogage** qui se désactive tout seul (voir plus bas).

## Installation

| Fichier | Pour |
|---|---|
| `Folder-Factory-Desktop-v4.0-Windows-Setup.exe` | Windows, installation pour l’utilisateur actuel, sans droits d’administrateur |
| `Folder-Factory-Desktop-v4.0-Windows-portable.zip` | Windows sans installation : décompressez et lancez `Folder Factory.exe`. Les paramètres restent dans le dossier `data` à côté |
| `Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage` | toutes les distributions Linux |
| `Folder-Factory-Desktop-v4.0-Linux-amd64.deb` | Debian, Ubuntu, Linux Mint et dérivées |

**Windows :** les fichiers ne sont pas signés ; SmartScreen affiche donc un avertissement au premier démarrage (« Informations complémentaires » → « Exécuter quand même »).

**AppImage :** rendez le fichier exécutable et lancez-le :

```sh
chmod +x Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
./Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
```

**Paquet Debian :** le programme apparaît ensuite dans le menu des applications :

```sh
sudo apt install ./Folder-Factory-Desktop-v4.0-Linux-amd64.deb
```

Il n’est pas nécessaire d’installer Java, les paquets le contiennent. Si vous le souhaitez, comparez votre téléchargement avec `SHA256SUMS.txt` de la même version. Au premier démarrage, choisissez la langue. Vous pourrez la changer plus tard dans **Paramètres**.

## Utilisation

1. Saisissez les dossiers principaux, un par ligne, ou cliquez sur **Importer un fichier (.txt, .docx, .pdf, .sdocx)**.
2. Saisissez éventuellement des sous-dossiers ; ils sont créés dans chaque dossier principal.
3. Pour les niveaux plus profonds, ouvrez **Sous-sous-dossiers** et les sections suivantes. **Choisir les emplacements** limite l’endroit où vont les nouveaux dossiers.
4. Cliquez sur **Choisir le dossier de destination**.
5. Cliquez sur **Créer les dossiers**. Pendant ce temps, vous pouvez fermer la fenêtre et choisir **Continuer en arrière-plan**. **Ouvrir le dossier de destination** affiche le résultat.

Vos listes sont conservées pour le démarrage suivant ; **Tout réinitialiser** les vide. Un dossier indiqué sur la ligne de commande devient la destination, un fichier de liste remplit les dossiers principaux.

## Limites

- Fichiers importés jusqu’à 20 Mo, 100 000 dossiers au maximum par tâche, noms de dossiers de 240 caractères au plus, sans barres obliques ni caractères de contrôle.
- Windows exclut aussi `< > : " | ? *`, un point à la fin et les noms réservés comme `CON` ou `NUL`. Sous Linux, un nom peut occuper 255 octets au maximum, soit environ 127 lettres cyrilliques ou 85 caractères chinois.
- Le texte est lu, pas reconnu : les PDF numérisés et l’écriture manuscrite de Samsung Notes ne contiennent pas de texte exploitable.

## Journal de débogage

- Actif pendant les 24 premières heures après l’installation, ensuite seulement pendant une durée choisie après chaque démarrage (1 minute par défaut, jusqu’à permanent).
- Peut être activé immédiatement par le menu ⋮ ou dans les paramètres ; il reste alors actif jusqu’à ce que vous le désactiviez.
- Une tâche lancée pendant que le journal est actif est journalisée jusqu’à la fin.
- Un fichier texte UTF-8 par démarrage et par tâche, à consulter et à exporter dans le programme. Les fichiers de plus de 30 jours sont supprimés automatiquement, 100 au maximum sont conservés.
- Les journaux sont rédigés en anglais, pour que les rapports d’erreur soient identiques dans toutes les langues.

## Confidentialité

- Aucune connexion Internet, aucune publicité, aucun suivi, aucun compte.
- Les journaux contiennent les noms de dossiers, les noms des fichiers importés, les heures, le système d’exploitation et les erreurs, et restent sur votre ordinateur. Relisez un journal avant de le partager.
- Les paramètres et les journaux se trouvent dans `%APPDATA%\Folder-Factory` (Windows) ou `~/.config/folder-factory` (Linux), les fichiers temporaires dans `%LOCALAPPDATA%\Folder-Factory` ou `~/.cache/folder-factory`. La désinstallation conserve les paramètres.

## Compiler depuis les sources

Le programme et les tests demandent le JDK 25 et Maven 3.9 :

```sh
mvn package
java --enable-native-access=ALL-UNNAMED -jar target/folder-factory.jar
```

`packaging/build-packages.sh` crée sous Linux tous les paquets pour les deux systèmes et les place dans `target/release`. Les outils nécessaires sont indiqués au début du script. Les paquets Windows sont produits de la même manière ; ils ont été vérifiés avec Wine.

| Dossier | Contenu |
|---|---|
| `src/main/java` | le programme ; `FolderPlan.java` et `FolderExecutor.java` contiennent la logique des dossiers |
| `src/test/java` | les tests automatiques et l’outil qui dessine les captures d’écran |
| `packaging` | lanceur et installateur pour Windows, AppImage et paquet Debian |
| `tools` | les textes de l’interface |

## Traductions

Tous les textes de l’interface se trouvent dans `tools/strings_data.py`. Après une modification, `python3 tools/gen_strings.py` réécrit les fichiers de texte dans `src/main/resources` et vérifie la concordance des variables.

## Licence

Apache License 2.0 – voir [LICENSE](LICENSE) et [NOTICE](NOTICE). Le programme utilise Apache PDFBox et FlatLaf (tous deux sous Apache License 2.0). Les paquets contiennent aussi un environnement Java (Eclipse Temurin, GPL 2 avec exception Classpath). Détails : [THIRD-PARTY-NOTICES.txt](licenses/THIRD-PARTY-NOTICES.txt).

---

<sub>Cette page et les traductions du programme ont été réalisées avec l’aide de l’IA. Les corrections sont les bienvenues.</sub>
