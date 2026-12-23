<p align="center">
  <img src="docs/icon.png" width="112" alt="Folder Factory 应用图标">
</p>

<h1 align="center">Folder Factory Desktop</h1>

<p align="center">
  <b>在 Windows 和 Linux 上用简单的行列表创建完整的文件夹树</b><br>
  离线 · 最多五级 · 十一种语言 · 免费开源
</p>

<p align="center">
  <a href="LICENSE"><img alt="许可证：Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10 和 11（64 位）" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="版本 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="无需连接互联网" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <b>中文</b> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Folder Factory 把列表变成文件夹：一行就是一个文件夹。输入名称或从文件导入，添加会在每个主文件夹中创建的子文件夹，最多可到五级，应用会在你选择的文件夹中创建全部内容。已有的文件夹会被重复使用并补全，不会覆盖或删除任何内容。

这是 Android 应用 [Folder Factory](../../../Folder-Factory) 的桌面版，功能和版本号相同。Windows 版和 Linux 版使用同一份源代码，因此行为一致。

**下载：** Windows 和 Linux 的文件位于[发布页面](../../releases/latest)。需要 Windows 10 或 11（64 位），或 64 位 Linux 发行版（x86-64，glibc 2.17 或更高版本）。

| | |
|---|---|
| <img src="docs/screenshots/zh/1-main.png" alt="主窗口"> | <img src="docs/screenshots/zh/2-destinations.png" alt="为更深的层级选择目标位置"> |
| 主窗口 | 为更深的层级选择目标位置 |
| <img src="docs/screenshots/zh/3-progress.png" alt="进度"> | <img src="docs/screenshots/zh/4-settings.png" alt="设置"> |
| 进度 | 设置 |

## 功能

- **主文件夹**可来自输入的文字或导入的文件：TXT（UTF-8、UTF-16 或 ANSI）、DOCX、带文本层的 PDF、含键入文字的 Samsung Notes SDOCX。
- **最多五级**：在每个主文件夹中创建子文件夹，另外还有三个更深的层级。在每个更深的层级上，可以把新文件夹限制在上一级的选定位置；不选择时会在所有位置创建。
- **不会丢失任何内容**：已有的文件夹会被重复使用，只补充缺少的文件夹，因此任务可以直接再运行一次。绝不会覆盖或删除文件和文件夹。
- **启动前检查名称**：按照操作系统的规则检查，避免任务中途失败。
- **为桌面而设计**：把文件拖到列表上，把目标文件夹拖到窗口中，用 Ctrl+Z 撤销，用 Ctrl+Enter 启动。
- **进度**显示百分比、数量、已用时间和预计剩余时间；在 Windows 上，任务栏按钮也会显示进度。
- **后台处理**：关闭窗口后，任务会在通知区域继续进行（如果桌面没有通知区域，则最小化窗口）。完成前电脑不会进入睡眠状态，完成后会发出通知。
- **11 种界面语言**：英语、德语、中文（简体）、印地语、西班牙语、法语、阿拉伯语、孟加拉语、葡萄牙语、俄语和乌尔都语。阿拉伯语和乌尔都语从右向左显示。
- 会自动关闭的**调试日志**（见下文）。

## 安装

| 文件 | 适用于 |
|---|---|
| `Folder-Factory-Desktop-v4.0-Windows-Setup.exe` | Windows，仅为当前用户安装，无需管理员权限 |
| `Folder-Factory-Desktop-v4.0-Windows-portable.zip` | 免安装的 Windows 版：解压后运行 `Folder Factory.exe`。设置保存在旁边的 `data` 文件夹中 |
| `Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage` | 所有 Linux 发行版 |
| `Folder-Factory-Desktop-v4.0-Linux-amd64.deb` | Debian、Ubuntu、Linux Mint 及其衍生版 |

**Windows：** 这些文件没有代码签名，因此首次启动时 SmartScreen 会显示警告（“更多信息”→“仍要运行”）。

**AppImage：** 将文件设为可执行并启动：

```sh
chmod +x Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
./Folder-Factory-Desktop-v4.0-Linux-x86_64.AppImage
```

**Debian 软件包：** 安装后，程序会出现在应用程序菜单中：

```sh
sudo apt install ./Folder-Factory-Desktop-v4.0-Linux-amd64.deb
```

无需安装 Java，软件包已自带。如有需要，可用同一版本中的 `SHA256SUMS.txt` 校验下载的文件。首次启动时选择语言，之后可在**设置**中更改。

## 使用方法

1. 输入主文件夹，每行一个，或点击 **导入文件（.txt、.docx、.pdf、.sdocx）** 导入。
2. 可选：输入子文件夹；它们会在每个主文件夹中创建。
3. 如需更深的层级，展开 **子文件夹下的文件夹** 及后续部分。 **选择目标位置** 可限定新文件夹的创建位置。
4. 点击 **选择目标文件夹** 。
5. 点击 **创建文件夹** 。处理期间可以关闭窗口并选择 **后台继续** 。 **打开目标文件夹** 可查看结果。

列表会保留到下次启动； **全部重置** 会将其清空。命令行中给出的文件夹会成为目标文件夹，列表文件会填入主文件夹。

## 限制

- 导入文件最大 20 MB，每个任务最多 100,000 个文件夹，文件夹名称最多 240 个字符，且不能包含斜杠或控制字符。
- Windows 还不允许 `< > : " | ? *`、以点结尾的名称以及 `CON`、`NUL` 等保留名称。在 Linux 上，名称最多占 255 个字节，约为 127 个西里尔字母或 85 个汉字。
- 只读取文本，不做识别：扫描的 PDF 和 Samsung Notes 中的手写内容不含可用文本。

## 调试日志

- 安装后的前 24 小时内开启，之后仅在每次启动后的设定时段内开启（默认 1 分钟，最长可设为始终）。
- 可通过 ⋮ 菜单或在设置中立即开启，此后会一直保持开启，直到您将其关闭。
- 在日志开启时开始的任务会一直记录到结束。
- 每次启动和每个任务各生成一个 UTF-8 文本文件，可在程序中查看和导出。超过 30 天的文件会自动删除，最多保留 100 个。
- 日志使用英语书写，以便各种语言的错误报告保持一致。

## 隐私

- 不连接互联网，没有广告、跟踪或账户。
- 日志包含文件夹名称、导入文件的名称、时间、操作系统和错误，并且只保留在您的电脑上。分享日志前请先查看其内容。
- 设置和日志位于 `%APPDATA%\Folder-Factory`（Windows）或 `~/.config/folder-factory`（Linux），临时文件位于 `%LOCALAPPDATA%\Folder-Factory` 或 `~/.cache/folder-factory`。卸载程序时会保留设置。

## 从源代码构建

程序和测试需要 JDK 25 和 Maven 3.9：

```sh
mvn package
java --enable-native-access=ALL-UNNAMED -jar target/folder-factory.jar
```

`packaging/build-packages.sh` 可在 Linux 上构建两个系统的所有软件包，并放入 `target/release`。所需工具列在脚本开头。Windows 软件包也以这种方式生成，并已用 Wine 检查。

| 文件夹 | 内容 |
|---|---|
| `src/main/java` | 程序；文件夹逻辑位于 `FolderPlan.java` 和 `FolderExecutor.java` |
| `src/test/java` | 自动测试以及绘制截图的工具 |
| `packaging` | Windows 启动器和安装程序、AppImage 和 Debian 软件包 |
| `tools` | 界面文本 |

## 翻译

所有界面文本都在 `tools/strings_data.py` 中。修改后运行 `python3 tools/gen_strings.py`，它会重新写入 `src/main/resources` 中的文本文件，并检查占位符是否一致。

## 许可证

Apache License 2.0，参见 [LICENSE](LICENSE) 和 [NOTICE](NOTICE)。程序使用 Apache PDFBox 和 FlatLaf（均为 Apache License 2.0）。软件包还包含 Java 运行环境（Eclipse Temurin，GPL 2 附带 Classpath 例外）。详情见 [THIRD-PARTY-NOTICES.txt](licenses/THIRD-PARTY-NOTICES.txt)。

---

<sub>本页面和程序的翻译是在 AI 协助下完成的。欢迎指正。</sub>
