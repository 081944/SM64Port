# SM64Port (Android)

基于 `AloUltraExt/sm64ex-alo` 维护的 Android 移植版（`com.sm64port.alo`），采用单仓库 Fork 结构以便长期同步上游更新。

## 仓库分支与远程规范

- `upstream`：`https://github.com/AloUltraExt/sm64ex-alo.git`（已禁用直接 push，仅用于同步上游）
- `origin`：你自己的 GitHub Fork 仓库
- `master`：保持与 `upstream/master` 同步，不直接提交个人修改
- `android-port`：长期维护的开发主分支（包含引擎适配修改与 `android/` 工程）

### 首次关联你自己的 GitHub Fork

在 GitHub 上 Fork `AloUltraExt/sm64ex-alo` 后，在仓库根目录执行：

```powershell
git remote add origin <你的Fork仓库URL>
git push -u origin master
git push -u origin android-port
```

建议在 GitHub 仓库 Settings → Default branch 中将默认分支切换为 `android-port`。

### 日常同步上游更新

```powershell
git fetch upstream
git checkout master
git merge --ff-only upstream/master
git push origin master

git checkout android-port
git merge master   # 或 git rebase master
```

## 构建与运行准备（未纳入 Git 的本地文件）

以下文件因版权或体积极大已被 `.gitignore` 排除，在新环境拉取代码后需自行准备：

1. **ROM 文件**：将合法获取的 `baserom.cn.z64`（或其他区域 ROM）放到仓库根目录。
2. **SDL2 依赖**：下载 SDL2（如 2.0.12）至 `platform/android/SDL/`，确保存在：
   - `platform/android/SDL/include`
   - `platform/android/SDL/java`（`android/app/build.gradle` 直接引用此目录）
3. **编译原生库与资源包**：
   - 在根目录构建 `cn_android` 目标，生成 `build/cn_android/libmain.so` 与 `build/cn_android/res/base.zip`。
   - 将原生 `.so`（`libmain.so`、`libSDL2.so`、`libhidapi.so`、`libc++_shared.so`）放入 `android/app/src/main/jniLibs/arm64-v8a/`。
   - 如需内置资源包，将 `base.zip` 放入 `android/app/src/main/assets/base.zip`（运行时会自动解压到 `/sdcard/Games/SuperMario64/res/base.zip`）。
4. **打包 APK**：
   ```powershell
   cd android
   .\gradlew.bat assembleRelease
   ```
