# 工具箱 · 给自己做安卓 app 的起点

[English](README.md)

一个只装在你自己手机上的安卓 app 的起点：一个外壳（首页、设置）装几个小工具，不上应用商店。给想用 AI 编程工具给自己做点小东西、但没写过安卓的人。在电脑上编译，发到你自己的 GitHub 页面上；手机用浏览器从那里下载安装，以后 app 自己更新。不用插线，不用应用商店，不用服务器。

- **要准备的**：
  - 一台电脑（Mac、Windows、Linux 都行）
  - 一部安卓手机
  - 一个能在你电脑上运行命令的 AI agent，比如 Claude Code、Codex、Cursor（也可以自己敲命令）
  - 一个免费的 [GitHub](https://github.com) 账号
- **时间**：主要花在下载上，一共约 1 GB（选装 Android Studio 的话更多）。我们在一台网速很快的 Mac 上实测，AI agent 从零到做出签好名的 app 大约 6 分钟，不算只能你自己做的部分；一般的网络会更久。之后发布一次不到 1 分钟，手机浏览器安装大约 4 分钟，第一次更新大约 3 分钟。
- **只适用于安卓手机。** iPhone 用不了。

<p>
<img src="docs/screenshots/home-zh.png" width="200" alt="首页">
<img src="docs/screenshots/counter-zh.png" width="200" alt="计数器">
<img src="docs/screenshots/settings-zh.png" width="200" alt="设置">
<img src="docs/screenshots/home-dark-zh.png" width="200" alt="首页（深色）">
</p>

*首页截图里有两个工具。「喝水」是照着 [AGENTS.md](AGENTS.md) 加出来的例子，仓库里只有「计数器」。*

## 从这里开始：把这句话交给你的 AI agent

```text
Read the README and AGENTS.md in https://github.com/yizhouyu/toolbox-starter and set it up for me. Install whatever is missing. Add a tool that tracks how much water I drink, then publish the app to a new repo on my GitHub called my-toolbox.
```

（意思是：读这个仓库的 README 和 AGENTS.md，替我装好；缺什么装什么；加一个记录喝水量的工具，然后把 app 发布到我 GitHub 上一个新仓库 my-toolbox。）

它会装好缺的东西（Java 和安卓命令行工具，不装 Android Studio），加上工具，发布 app。有五件事要你自己来，到时它会停下来问你：

1. 回答是否同意 [Android SDK 许可协议](https://developer.android.com/studio/terms)：谷歌给编译安卓 app 的免费工具定的使用条款。
2. 登录 GitHub，免费账号就够。
3. 选代码公开还是私有。不管选哪个，安装包本身都必须公开，手机才能下载。
4. 备份它生成的两个签名相关文件（[第 3 步](#3-做自己的签名文件)）。它会等你存好再继续。
5. 在手机上安装 app（[第 6 步](#6-装到手机上你自己)）。

想自己动手写代码？也可以用 [Android Studio](https://developer.android.com/studio)，但不是必需的。完整步骤在下面。

## 里面有什么

- **外壳**：首页列出所有工具，设置页显示版本。浅色、深色跟随手机。手机语言是中文时显示中文，其他语言一律显示英文。
- **示例工具「计数器」**：一个大数字，点一下加一，存在手机上，重启后还在。它也是新工具的模板：复制一份改一改就是你自己的工具。
- **不插线更新**：发一个新版本，手机上的 app 会提示「有新版本」，点一下就装。
- **[AGENTS.md](AGENTS.md)**：给 AI 编程工具看的说明。把仓库交给 AI，说「帮我加一个记录喝水的工具」，它照着做就行。下面大部分步骤它也能替你跑。

每个工具是 `android/` 下一个单独的模块（`feature-*`），工具之间互相看不到，改一个工具不用动别的工具的代码。

## 装到手机上

标着 **（你自己）** 的步骤要你本人来：AI 不能替你登录、替你保管备份，也不能在你手机上点。其他步骤可以自己敲，也可以把给出的那句话交给 AI 编程工具。目前只在安卓模拟器（Android 16）上试过，还没在真手机上试过。

### 1. 装好缺的东西

- **Java 和 Android SDK**，编译 app 要用的两样东西。AI agent 可以[不装 Android Studio](#不装-android-studio) 就把它们装好。**（你自己）** 它必须先问你是否同意 Android SDK 许可协议。
- [Git](https://git-scm.com/downloads)。Windows 上它会带一个 **Git Bash**，下面的命令都在 Git Bash 里运行。
- GitHub 的命令行工具 [gh](https://cli.github.com/)。**（你自己）** 没有 GitHub 账号就先在 [GitHub](https://github.com) 注册一个（免费），然后在终端里运行 `gh auth login`，它会通过浏览器登录。

交给 AI 的话，对它说：**「Install what this project needs, following AGENTS.md.」**

**可选：[Android Studio](https://developer.android.com/studio)**，适合想自己写代码，或者想用[插 USB 线的装法](#另一种装法用-usb-线)的人。它自带 Java 和 SDK。装好后打开一次，按向导用默认设置走完，然后关掉，脚本会自己找到这两样东西。

### 2. 在 GitHub 上放一份你自己的

下载这个仓库（页面上方 **Code → Download ZIP**）并解压。在解压出来、里面有 `README.md` 的那个文件夹里打开终端：Mac 上在「终端」里输入 `cd `（后面带一个空格），把文件夹拖进窗口，按回车；Windows 上在文件夹里点右键，选 **Open Git Bash here**。然后运行：

```
git config --global user.name "你的名字"
git config --global user.email "$(gh api user --jq '"\(.id)+\(.login)@users.noreply.github.com"')"
git init -b main
git add .
git commit -m "My toolbox"
gh repo create my-toolbox --public --source=. --push
```

- 第二行把提交用的邮箱设成 GitHub 给你的隐私邮箱（以 `@users.noreply.github.com` 结尾），因为公开仓库里谁都能看到这个邮箱。不设的话，Git 可能会悄悄用你电脑的用户名和机器名。
- 最后一行在 GitHub 上新建一个仓库（这里叫 `my-toolbox`），把文件夹传上去。
- **公开还是私有？** 用 `--public`，谁都能看到你的代码。想保持私有，就不要运行最后一行，改照[代码保持私有](#代码保持私有)做。只有安装包必须公开，不然手机没法下载。
- 用的是 `git clone` 而不是 ZIP？先运行 `git remote remove origin`。

交给 AI 的话（先自己跑完 `gh auth login`），对它说：**「Put this folder on my GitHub as a new repo called my-toolbox, following AGENTS.md.」** 它会问你要公开还是私有。

### 3. 做自己的签名文件

安卓只在新版本和手机上那个 app 签名相同时才允许更新。做一次就好：

```
scripts/make-key.sh
```

它在 `~/toolbox-key/release.jks` 生成签名文件，在 `android/keystore.properties` 写下密码。`.gitignore` 会让两个文件都不进 git。

**（你自己）马上把这两个文件备份**到你信得过的地方（密码管理器、U 盘、私人网盘）。丢了签名文件，手机上已经装的 app 就再也没法更新，只能卸载重装，数据跟着没掉。没有任何人能帮你找回来。交给 AI 的话，它必须告诉你这两个文件在哪里，等你说存好了再发布。

### 4. 告诉 app 去哪里找更新

编辑 `android/gradle.properties`，填上你的 GitHub 用户名和仓库名：

```
updateUrl=https://github.com/<你的用户名>/my-toolbox/releases/latest/download/update.json
```

忘了填的话，第 5 步会停下来，并把你这个仓库该填的那一行打印出来。

第 3、4 步交给 AI 的话，对它说：**「Make my signing key and set updateUrl for my GitHub repo, following the README.」**

想改 app 的名字或 ID？现在改，在第 5 步之前：见[改名](#改名)。

### 5. 发布

```
scripts/release.sh "First version"
git commit -am "Release 1.1"
git push
```

脚本会把版本号加一（1.0 → 1.1），跑单元测试，用你的签名编译，然后传到你仓库的 **Releases** 页面，连同一个给 app 读的小文件 `update.json`。引号里的话会显示在 app 的「有新版本」下面（也会显示在公开的 Releases 页面上）。中途出错的话，版本号会改回去，修好再跑一次就行。第一次还要下载编译用的东西，可能要好几分钟（没有计时）。想先看看会生成什么、不上传：`DRY_RUN=1 scripts/release.sh "…"`，文件在 `dist/`。

交给 AI 的话，对它说：**「Publish a new version with the note 'First version'.」**

### 6. 装到手机上（你自己）

在手机的 Chrome 里（其他浏览器大同小异）：

1. 打开 `github.com/<你的用户名>/my-toolbox/releases/latest`。`release.sh` 最后也会打印这个地址。
2. 在 **Assets** 下面点 `toolbox-1.1.apk`。Chrome 会下载（大约 9 MB），提示 **File downloaded**（已下载）。点 **Open**（打开），再在列表里点这个文件。
3. 第一次会说「For your security, your phone currently isn't allowed to install unknown apps from this source.」（出于安全考虑，目前不允许安装来自此来源的未知应用）。点 **Settings**（设置），打开「Allow from this source」（允许来自此来源的应用），然后返回。再点一次这个文件，它不会自己接着装。
4. 「Do you want to install this app?」（要安装此应用吗？）点 **Install**（安装）。
5. Play 保护机制会弹出来，因为它没见过这个 app（没有上架）：**App scan recommended**（建议扫描）。点 **More details**（更多详情），再点 **Install without scanning**（不扫描直接安装）。（要是点了 **Scan app**（扫描），可能会像我们实测时那样，最后显示 **Harmful app blocked**（已拦截有害应用）；点 **More details → Install anyway**（仍然安装）照样能装上。）
6. 「App installed.」（已安装）点 **Open**（打开）。手机上就有「工具箱」了。

也就是说你允许了两件事：Chrome 可以安装应用（只问一次），以及让 Play 保护机制放行这个 app。

括号里的中文是对应的意思；中文手机上按钮显示的是中文，各品牌说法不完全一样。我们只在英文界面的模拟器上试过。

### 7. 加工具、发布、更新

1. 加一个工具。交给 AI 的话，对它说：**「Add a tool that tracks how much water I drink, following AGENTS.md.」**（换成你想要的工具；详见[加一个自己的工具](#加一个自己的工具)。）
2. 照第 5 步发布：`scripts/release.sh "Water tool"`，再 commit、push。或者对 AI 说：**「Publish a new version with the note 'Water tool'.」**
3. **（你自己）** 在手机上：
   1. 打开 app，首页出现「有新版本 1.2」。app 最多一小时查一次，所以刚发布完要到「设置」里点「检查」。
   2. 第一次按钮显示「允许安装」：点它，给「工具箱」打开「Allow from this source」（允许来自此来源的应用），返回。按钮变成「更新」。
   3. 点「更新」，系统问「Do you want to update this app?」（要更新此应用吗？），点 **Update**（更新）。
   4. Play 保护机制又会弹出「App scan recommended」：和安装时一样，**More details → Install without scanning**。（实测时点 **Scan app** 最后显示 **Harmful app blocked**，点 **More details → Install anyway** 能装上。）
   5. 装好后 app 会关掉，再打开就是新版本，数据还在。

   从第二次更新起不用再做第 2 步。（我们只实测了第一次更新。）

以后就是这样循环：改一点，发布，在手机上点「更新」。

## 加一个自己的工具

最省事的做法：用 AI 编程工具打开这个仓库，说「照 AGENTS.md 加一个 XX 工具」。它会复制计数器模块、改名、登记到首页，并确认能编译。然后照第 5 步发布，在手机上更新。

自己动手的话，步骤在 [AGENTS.md 的「Add a tool」](AGENTS.md#add-a-tool)：复制 `android/feature-counter`，把复制出来的那份里的 `counter` 全换成新工具的名字，写上新工具的文字，再在三个地方各加一行（`settings.gradle.kts`、`app/build.gradle.kts`、`Tools.kt`）。

## 改名

- **app 在手机上的名字**：`android/app/src/main/res/values/strings.xml`（英文）和 `values-zh/strings.xml`（中文）里的 `app_name`。
- **app 的身份（applicationId）**：`android/app/build.gradle.kts` 里的 `applicationId = "com.example.toolbox"`。改成你自己的，比如 `io.github.你的用户名.toolbox`（只用小写字母、数字、点）。代码里的包名 `com.example.toolbox` 可以不动。
  - 要在第一次发布（第 5 步）之前改：以后再改，手机会把它当成另一个 app，旧的那个和它的数据还在，要自己删。
  - 用自己的名字，以后谷歌要求登记包名时（见下面「谷歌的开发者验证」）不会和别人撞。

## 更新是怎么工作的

- `scripts/release.sh` 编译一个用你的签名打包的安装包（APK），算出它的 sha256 校验值，连同版本号写进 `update.json`，两个文件一起传到你 GitHub 仓库的 Releases。
- app 每次回到前台时（最多一小时一次）读 `update.json`。有更新的版本就在首页和设置里显示「有新版本」。
- 点「更新」：下载 APK，校验值对不上就删掉、不装；对得上才交给安卓的安装程序，由系统弹窗让你确认。安卓自己还会检查：新安装包的签名必须和手机上这个 app 的签名一样，否则拒绝覆盖安装。

所以这里不需要服务器，也不需要登录。代价是：**安装包和 `update.json` 是公开的**，知道链接的人都能下载你的 app。所以不要把密码、令牌之类的东西写进 app。

### 代码保持私有

用两个仓库：一个私有的放代码，一个公开的只放安装包和 `update.json`。[第 2 步](#2-在-github-上放一份你自己的)里不运行最后一行，改成运行：

```
gh repo create my-toolbox --private --source=. --push
gh repo create my-toolbox-releases --public --add-readme
```

（加 `--add-readme` 是因为 GitHub 不能在空仓库里发布 release。）第 4 步的 `updateUrl` 写第二个仓库：

```
updateUrl=https://github.com/<你的用户名>/my-toolbox-releases/releases/latest/download/update.json
```

`release.sh` 会把文件传到 `updateUrl` 里写的那个仓库，手机也从那里下载：第 6 步打开的是 `github.com/<你的用户名>/my-toolbox-releases/releases/latest`。安装包仍然是公开的，知道链接的人都能下载。

### 不用 GitHub

`updateUrl` 写任何一个 `https://` 开头、能直接下载的地址都行。跑 `release.sh`，把它在 `dist/` 里生成的两个文件放进那个目录（脚本会告诉你放哪里）。

## 另一种装法：用 USB 线

适合还没弄 GitHub 时先试试，或者做工具时快速测试。要 Android Studio 和一根能传数据的 USB 线。

1. Android Studio 里点 **Open**，选仓库里的 **`android`** 文件夹（不是仓库根目录）。等右下角的同步跑完。
2. 手机上打开 USB 调试：**设置 → 关于手机**，连点「版本号」7 次，打开开发者选项；再到 **设置 → 系统 → 开发者选项**，打开「USB 调试」。不同牌子的手机菜单位置略有不同。
3. 用 USB 线连上电脑，手机上弹出「允许 USB 调试吗？」时点「允许」。
4. Android Studio 顶部选中你的手机，点绿色的 ▶（Run）。手机上会出现「工具箱」。

没有安卓手机也可以先在电脑上的模拟器里试：Android Studio 的 **Device Manager** 里建一个虚拟手机，再点 ▶。改了代码以后再点一次 **▶ Run**，会直接覆盖旧版本，数据还在。

不用 Android Studio、在终端里装：在仓库根目录运行 `. scripts/find-java.sh && (cd android && ./gradlew installDebug)`。（`find-java.sh` 会找到 Android Studio 自带的 Java。只在 Mac 上试过，没在 Windows、Linux 上试过。）

**之后要改用不插线的装法：** 在做签名文件（第 3 步）*之前*用 ▶ Run 装的 app，用的是这台电脑上临时的调试签名（换一台电脑编译也一样）。安卓不允许用你自己签名的版本覆盖它，所以要先在手机上卸载，里面的数据（比如计数）会跟着没掉（安卓自带的备份有时能恢复回来，别指望它）。最好趁 app 里还没有要紧的东西时就换。做了签名文件以后，▶ Run 也会用它，两种装法就能互相覆盖。

## 谷歌的开发者验证

（2026 年 12 月 30 日按谷歌官方页面整理，以后可能会变，请以官方页面为准。）

- 谷歌要求「经过认证的安卓设备」（装有 Google Play 服务的普通手机基本都是）上的 app 由验证过身份的开发者登记包名。第一轮已经在 **2026 年 9 月 30 日**于**巴西、印尼、新加坡、泰国**生效，管的是从参与的应用商店（Google Play、三星、小米、OPPO、vivo、荣耀等）装的 app。谷歌说 **2027 年**推广到全球，还没给具体日期。（[官方说明](https://developer.android.com/developer-verification)，[2026-03 博客，2026-09-29 更新](https://android-developers.googleblog.com/2026/03/android-developer-verification-rolling-out-to-all-developers.html)）
- 像这个 app 这样自己装的，目前还不在范围内。官方 FAQ 写着，从其他商店分发或用户自己旁加载（sideload）的 app 「暂时不受这些新要求影响」。（[FAQ](https://developer.android.com/developer-verification/guides/faq)）
- 用 USB 线 / adb 装（[另一种装法](#另一种装法用-usb-线)）**不需要验证**，FAQ 原话：「Apps installed using ADB won't require verification.」
- 个人自用有**免费**的路：
  - 「有限分发账号」（limited distribution account）：免费，不用交身份证件，最多分发给 50 台明确授权过的设备；要一个开了两步验证的 Google 账号、一个 Google 付款资料和联系邮箱。（[有限分发账号](https://developer.android.com/developer-verification/guides/limited-distribution)）
  - 手机用户这边还有一个「高级流程」（advanced flow）：一次性设置（开开发者模式、重启、等一天、再用指纹或密码确认）以后，可以安装未验证开发者的 app。（[FAQ](https://developer.android.com/developer-verification/guides/faq)）
- 对这里的影响：FAQ 还写着，未登记的 app 只有在打开了高级流程或用 ADB 时才能安装或更新（原话：「Unregistered apps can only be installed or updated when the advanced flow is enabled or by using ADB.」）。等规则推到你所在的地方、也管到旁加载的 app 时，用浏览器安装和 app 内更新就需要把包名登记上（免费账号就够），或者在手机上打开高级流程。用 USB 线装不受影响。官方页面没说第一轮到现在执行得怎么样。所以前面建议把 `applicationId` 改成你自己的名字。

## 不装 Android Studio

只在 Apple 芯片的 Mac 上实测过；Windows 和 Linux 的文件夹是通常的位置，没有试过。不需要管理员密码，也不用设 `ANDROID_HOME`。

1. **Java。** 装一个 JDK，17 或更新的版本；我们实测用的是 [Temurin 21](https://adoptium.net/temurin/releases/?version=21)。Mac 上把 `.tar.gz` 解压到 `~/Library/Java/JavaVirtualMachines/`，系统会自己找到。Windows 和 Linux 上把 `JAVA_HOME` 设成 JDK 的文件夹。
2. **许可协议（你自己）。** 先读 [Android SDK 许可协议](https://developer.android.com/studio/terms)。谷歌要求同意以后才能下载第 3 步的工具，而第 4 步的命令不会问你，直接就记下「已同意」。所以 AI agent 做这两步之前，必须先问你并得到你的同意。
3. **安卓命令行工具。** 从[谷歌的页面](https://developer.android.com/studio#command-line-tools-only)下载。SDK 要放在下面这个文件夹，编译时会去那里找：

   | | `<sdk>` |
   |---|---|
   | Mac | `~/Library/Android/sdk` |
   | Linux | `~/Android/Sdk` |
   | Windows | `%LOCALAPPDATA%\Android\Sdk` |

   压缩包里只有一个文件夹 `cmdline-tools`。把它里面的东西移到 `<sdk>/cmdline-tools/latest/`，也就是要有 `<sdk>/cmdline-tools/latest/bin/sdkmanager`。放在别处，`sdkmanager` 会报「Could not determine SDK root」。
4. **SDK 的包。** 这条命令不会问你，直接就替你接受许可协议：

   ```
   <sdk>/cmdline-tools/latest/bin/sdkmanager "platforms;android-37.1" "build-tools;36.0.0"
   ```

   不要用 `sdkmanager --licenses`：现在的版本里它什么都不会接受，接着编译会失败，又叫你再运行它。

其余的东西第一次编译时会自己下载。

## 常见问题

- **终端报「Unable to locate a Java Runtime」或「JAVA_HOME is not set」**：照[不装 Android Studio](#不装-android-studio) 装一个 JDK。用 Android Studio 的话，脚本会在常见安装位置找它自带的 Java；你的装在别处的话，把 `JAVA_HOME` 设成它的 `jbr` 文件夹。自己跑 `./gradlew` 时，前面加上 `. scripts/find-java.sh && `，见[另一种装法](#另一种装法用-usb-线)。
- **编译失败，说找不到 SDK**：编译时会去[不装 Android Studio](#不装-android-studio) 里列的文件夹找，Android Studio 默认也把 SDK 放在那里。你的在别处的话，设环境变量 `ANDROID_HOME`，或者在 `android/local.properties` 里写 `sdk.dir=<路径>`。
- **编译报「some licences have not been accepted」，让你运行 `sdkmanager --licenses`**：这条命令在现在的版本里已经不起作用。改为安装[不装 Android Studio](#不装-android-studio) 第 4 步里的两个包。
- **装不上，提示无法安装或 INSTALL_FAILED_UPDATE_INCOMPATIBLE**：手机上已经有一个用别的签名装的同名 app。卸载它再装，数据会没掉。
- **更新时说校验值对不上**：`update.json` 和 APK 不是同一次 `release.sh` 生成的。重新跑一次 `release.sh`。
- **app 里没出现新版本**：到「设置」里点「检查」。刚发布完，GitHub 有时要等一分钟。

## 许可证

[MIT](LICENSE)。随便用、随便改。用到的库（Jetpack Compose、Material 图标、Gradle wrapper）都是 Apache 2.0 许可证。
