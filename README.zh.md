# 工具箱 · 给自己做安卓 app 的起点

[English](README.md)

一个只装在你自己手机上的安卓 app 的起点：一个外壳（首页、设置）装几个小工具，不上应用商店。给想用 AI 编程工具给自己做点小东西、但没写过安卓的人。不要服务器；第一步不需要任何账号，可选的自动更新要一个免费的 GitHub 账号。

只适用于安卓手机。iPhone 用不了。

<p>
<img src="docs/screenshots/home-zh.png" width="200" alt="首页">
<img src="docs/screenshots/counter-zh.png" width="200" alt="计数器">
<img src="docs/screenshots/settings-zh.png" width="200" alt="设置">
<img src="docs/screenshots/home-dark-zh.png" width="200" alt="首页（深色）">
</p>

*首页截图里有两个工具。「喝水」是照着 [AGENTS.md](AGENTS.md) 加出来的例子，仓库里只有「计数器」。*

## 里面有什么

- **外壳**：首页列出所有工具，设置页显示版本。浅色、深色跟随手机。手机语言是中文时显示中文，其他语言一律显示英文。
- **示例工具「计数器」**：一个大数字，点一下加一，存在手机上，重启后还在。它也是新工具的模板：复制一份改一改就是你自己的工具。
- **自动更新（可选，第二步）**：发一个新版本，手机上的 app 会提示「有新版本」，点一下就装。
- **[AGENTS.md](AGENTS.md)**：给 AI 编程工具看的说明。把仓库交给 AI，说「帮我加一个记录喝水的工具」，它照着做就行。

每个工具是 `android/` 下一个单独的模块（`feature-*`），工具之间互相看不到，改一个工具不用动别的工具的代码。

## 第一步：装到自己的手机上

免费。要一台电脑（Mac、Windows、Linux 都行）和一根能传数据的 USB 线。第一次大约半小时（估计，没有实际计时），多半时间在下载。

### 用 Android Studio（推荐）

1. 从 <https://developer.android.com/studio> 下载安装 Android Studio，打开后按向导装好默认的组件。
2. 下载这个仓库：页面上方 **Code → Download ZIP** 解压，或者 `git clone`。
3. Android Studio 里点 **Open**，选仓库里的 **`android`** 文件夹（不是仓库根目录）。等右下角的同步跑完，第一次要下载不少东西。
4. 手机上打开 USB 调试：**设置 → 关于手机**，连点「版本号」7 次，打开开发者选项；再到 **设置 → 系统 → 开发者选项**，打开「USB 调试」。不同牌子的手机菜单位置略有不同。
5. 用 USB 线连上电脑，手机上弹出「允许 USB 调试吗？」时点「允许」。
6. Android Studio 顶部选中你的手机，点绿色的 ▶（Run）。手机上会出现「工具箱」，点开 → 计数器 → 点数字。

没有安卓手机也可以先在电脑上的模拟器里试：Android Studio 的 **Device Manager** 里建一个虚拟手机，再点 ▶。

### 用命令行

要 JDK 17 或更新的版本，和 [Android 命令行工具](https://developer.android.com/studio#command-line-tools-only)（装好 `platforms;android-37.1`、`build-tools`、`platform-tools`）。在 `android/local.properties` 里写一行 `sdk.dir=<Android SDK 的路径>`（或者设环境变量 `ANDROID_HOME`），手机按上面第 4、5 步连好，然后：

```
cd android
./gradlew installDebug
```

装了 Android Studio、但没单独装 Java 的话，终端可能报「Unable to locate a Java Runtime」或「JAVA_HOME is not set」。Android Studio 里自带一份 Java，在仓库根目录跑下面这一行，它会找到那份 Java 再编译：

```
. scripts/find-java.sh && (cd android && ./gradlew installDebug)
```

它会在 Android Studio 常见的安装位置里找。在 Mac 上试过；Windows（Git Bash）和 Linux 的位置还没试过。

### 注意

- 目前只在安卓模拟器（Android 16）上试过，还没在真手机上试过。
- 这一步装的版本用的是这台电脑上 Android SDK 自带的调试签名。换一台电脑，或者做第二步换成自己的签名，都要先在手机上卸载一次，计数之类的数据会跟着没掉（安卓自带的备份有时能恢复回来，别指望它）。
- 想先改名的话，看下面「改名」，最好在正式用之前改。

## 加一个自己的工具

最省事的做法：用 Claude Code、Codex、Cursor 之类的 AI 编程工具打开这个仓库，说「照 AGENTS.md 加一个 XX 工具」。它会复制计数器模块、改名、登记到首页，然后编译。

自己动手的话，步骤在 [AGENTS.md 的「Add a tool」](AGENTS.md#add-a-tool)：复制 `android/feature-counter`，把复制出来的那份里的 `counter` 全换成新工具的名字，写上新工具的文字，再在三个地方各加一行（`settings.gradle.kts`、`app/build.gradle.kts`、`Tools.kt`）。

加好以后装到手机上：在 Android Studio 里再点一次 **▶ Run**，或者跑 `./gradlew installDebug`。会直接覆盖旧版本，数据还在。

## 改名

- **app 在手机上的名字**：`android/app/src/main/res/values/strings.xml`（英文）和 `values-zh/strings.xml`（中文）里的 `app_name`。
- **app 的身份（applicationId）**：`android/app/build.gradle.kts` 里的 `applicationId = "com.example.toolbox"`。改成你自己的，比如 `io.github.你的用户名.toolbox`（只用小写字母、数字、点）。代码里的包名 `com.example.toolbox` 可以不动。
  - 要在正式用之前改：改了以后手机会把它当成另一个 app，旧的那个和它的数据还在，要自己删。
  - 用自己的名字，以后谷歌要求登记包名时（见下面「谷歌的开发者验证」）不会和别人撞。

## 第二步（可选）：自动更新

**开始之前：** 第二步要换成你自己的签名。安卓不允许用新签名覆盖第一步装的 app，所以要先卸载第一步的那个，里面的数据（比如计数）会跟着没掉。最好趁 app 里还没有要紧的东西时就做第二步。

做完以后，改完代码跑一个命令，手机上的 app 就会提示「有新版本」，点「更新」，系统确认一次就装好，不用再连线。全程免费。

### 它怎么工作

- `scripts/release.sh` 编译一个用你的签名打包的安装包（APK），算出它的 sha256 校验值，连同版本号写进 `update.json`，两个文件一起传到你 GitHub 仓库的 Releases。
- app 每次回到前台时（最多一小时一次）读 `update.json`。有更新的版本就在首页和设置里显示「有新版本」。
- 点「更新」：下载 APK，校验值对不上就删掉、不装；对得上才交给安卓的安装程序，由系统弹窗让你确认。安卓自己还会检查：新安装包的签名必须和手机上这个 app 的签名一样，否则拒绝覆盖安装。

所以这里不需要服务器，也不需要登录。代价是：**安装包和 `update.json` 是公开的**，知道链接的人都能下载你的 app。所以不要把密码、令牌之类的东西写进 app。想让代码保持私有，可以另建一个公开的空仓库，只用来放 Releases（见下面第 3 步）。

下面的脚本在 Mac、Linux 的终端里直接跑；Windows 上请用装 [Git](https://git-scm.com/) 时附带的 Git Bash。脚本会自己找 Android Studio 自带的 Java。脚本只在 Mac 上试过，没在 Windows、Linux 上试过。

### 1. 做自己的签名文件

```
scripts/make-key.sh
```

它在 `~/toolbox-key/release.jks` 生成签名文件，在 `android/keystore.properties` 写下密码。两个文件都不会进 git。

**马上把这两个文件备份**到你信得过的地方（密码管理器、U 盘、私人网盘）。丢了签名文件，手机上已经装的 app 就再也没法更新，只能卸载重装，数据跟着没掉。没有任何人能帮你找回来。

### 2. 把你这份放到 GitHub 上

1. 注册一个 GitHub 账号（免费）。装 [Git](https://git-scm.com/downloads) 和 GitHub 的命令行工具 [gh](https://cli.github.com/)，运行 `gh auth login` 登录。
2. 告诉 Git 你的名字和提交用的邮箱。公开仓库里谁都能看到这个邮箱，所以用 GitHub 给你的隐私邮箱：在 GitHub 的 **Settings → Emails** 里能找到，以 `@users.noreply.github.com` 结尾。不设的话，Git 可能会悄悄用你电脑的用户名和机器名。

   ```
   git config --global user.name "你的名字"
   git config --global user.email "12345678+you@users.noreply.github.com"
   ```

3. 把文件夹变成 Git 仓库，在 GitHub 上建一个新的公开仓库（这里叫 `my-toolbox`）并推上去。在解压出来、里面有 `README.md` 的那个文件夹里运行：

   ```
   git init -b main
   git add .
   git commit -m "My toolbox"
   gh repo create my-toolbox --public --source=. --push
   ```

   签名文件和密码文件不会被提交：`.gitignore` 已经把它们排除了。提交前可以用 `git status` 看一眼。

   如果第一步用的是 `git clone` 而不是 ZIP，先运行 `git remote remove origin`，再只运行最后一行。

### 3. 告诉 app 去哪里找更新

编辑 `android/gradle.properties`：

```
updateUrl=https://github.com/<你的用户名>/<仓库名>/releases/latest/download/update.json
```

代码想保持私有的话：仓库设成私有，另建一个公开的空仓库（比如 `<仓库名>-releases`），上面这行写那个公开仓库的名字。`release.sh` 会把文件传到 `updateUrl` 里写的那个仓库。

不用 GitHub 也可以：`updateUrl` 写任何一个 `https://` 开头、能直接下载的地址，`release.sh` 生成的两个文件放在同一个目录下就行。

### 4. 用连线装一次

先在手机上卸载第一步装的那个（见上面「开始之前」）。然后：

```
cd android
./gradlew installRelease
```

这一版知道去哪里找更新。以后就不用连线了。

### 5. 发新版本

```
scripts/release.sh "Bigger number on the counter"
git commit -am "Release 1.1"
git push
```

脚本会把版本号加一，跑单元测试，编译，上传。引号里的话会显示在 app 的「有新版本」下面（也会显示在公开的 Releases 页面上）。想先看看会生成什么、不上传：`DRY_RUN=1 scripts/release.sh "…"`，文件在 `dist/`。

### 6. 手机上第一次更新

1. 打开 app，首页出现「有新版本」。刚发布完如果没出现，到「设置」里点「检查」。
2. 第一次会显示「允许安装」：点它，系统打开「安装未知应用」的设置页，把开关打开，返回。
3. 点「更新」，系统问「要更新此应用吗？」，点「更新」。
4. 多半会弹出 Play 保护机制，因为它没见过这个 app（没有上架）。弹窗有两种：一种是建议扫描（英文界面写 App scan recommended），点 Scan app 让它扫描，或者点 More details 再点 Install without scanning；另一种说已拦截（App blocked），点 More details，再点 Install anyway。中文手机上这些按钮显示的是对应的中文，各品牌手机的说法也不完全一样。
5. 装好后 app 会关掉，再打开就是新版本，数据还在。

## 谷歌的开发者验证

（2026 年 12 月 30 日按谷歌官方页面整理，以后可能会变，请以官方页面为准。）

- 谷歌要求「经过认证的安卓设备」（装有 Google Play 服务的普通手机基本都是）上的 app 由验证过身份的开发者登记包名。第一轮已经在 **2026 年 9 月 30 日**于**巴西、印尼、新加坡、泰国**生效，管的是从参与的应用商店（Google Play、三星、小米、OPPO、vivo、荣耀等）装的 app。谷歌说 **2027 年**推广到全球，还没给具体日期。（[官方说明](https://developer.android.com/developer-verification)，[2026-03 博客，2026-09-29 更新](https://android-developers.googleblog.com/2026/03/android-developer-verification-rolling-out-to-all-developers.html)）
- 像这个 app 这样自己装的，目前还不在范围内。官方 FAQ 写着，从其他商店分发或用户自己旁加载（sideload）的 app 「暂时不受这些新要求影响」。（[FAQ](https://developer.android.com/developer-verification/guides/faq)）
- 用 USB 线 / adb 装（第一步的做法）**不需要验证**，FAQ 原话：「Apps installed using ADB won't require verification.」
- 个人自用有**免费**的路：
  - 「有限分发账号」（limited distribution account）：免费，不用交身份证件，最多分发给 50 台明确授权过的设备；要一个开了两步验证的 Google 账号、一个 Google 付款资料和联系邮箱。（[有限分发账号](https://developer.android.com/developer-verification/guides/limited-distribution)）
  - 手机用户这边还有一个「高级流程」（advanced flow）：一次性设置（开开发者模式、重启、等一天、再用指纹或密码确认）以后，可以安装未验证开发者的 app。（[FAQ](https://developer.android.com/developer-verification/guides/faq)）
- 对第二步的影响：FAQ 还写着，未登记的 app 只有在打开了高级流程或用 ADB 时才能安装或更新（原话：「Unregistered apps can only be installed or updated when the advanced flow is enabled or by using ADB.」）。等规则推到你所在的地方、也管到旁加载的 app 时，app 内更新就需要把包名登记上（免费账号就够），或者在手机上打开高级流程。第一步用 USB 装不受影响。官方页面没说第一轮到现在执行得怎么样。所以前面建议把 `applicationId` 改成你自己的名字。

## 常见问题

- **终端报「Unable to locate a Java Runtime」或「JAVA_HOME is not set」**：先在仓库根目录、同一个终端里运行 `. scripts/find-java.sh`，它会找到 Android Studio 自带的 Java。见上面「用命令行」。
- **编译失败，说找不到 SDK**：命令行方式要有 `android/local.properties` 里的 `sdk.dir`，或者环境变量 `ANDROID_HOME`。用 Android Studio 打开一次 `android` 文件夹，它会自己写好。
- **装不上，说签名不一致（INSTALL_FAILED_UPDATE_INCOMPATIBLE）**：手机上已经有一个用别的签名装的同名 app。卸载它再装，数据会没掉。
- **更新时说校验值对不上**：`update.json` 和 APK 不是同一次 `release.sh` 生成的。重新跑一次 `release.sh`。

## 许可证

[MIT](LICENSE)。随便用、随便改。用到的库（Jetpack Compose、Material 图标、Gradle wrapper）都是 Apache 2.0 许可证。
