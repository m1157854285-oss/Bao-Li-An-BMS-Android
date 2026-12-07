# 保锂安 Android V6.6.6 rev11（内部版本 22）

本工程从用户上传的 GitHub main 压缩包（rev6 / versionCode17）实际合并而来，完整项目无需再执行 rev7 / rev10 的 apply.py。应用 ID `io.bmsride.monitor` 不变；保留既有 LK8625/LR365 白名单读指令、动态串数、GPS、里程存储和启动图标。

本版是 **集成测试版**，不是声称80项全部验收通过的正式版。详见 `FEATURE_STATUS.md` 的80项逐条状态。未提供经过 Android SDK 编译的 APK；纯 Java 测试、Java 语法解析及 ZIP 检查通过，尚需 GitHub 云构建与真机测试。均衡、保护位及循环次数候选字段需 LR365 实测核对，不能编造。

## GitHub 网页编译步骤

1. 下载并解压完整源码（或更新包），不要直接上传 ZIP。建议先下载当前仓库备份。现有 `main` 上已有手动触发 workflow 时，可先建 `rev11-test` 分支。
2. 在仓库根目录 Code → Add file → Upload files 上传解压后的 `android`、`tests`、`docs` 目录和 `build-packages.sh`、`README.md`、`FEATURE_STATUS.md`。保持路径完整，覆盖同名文件。不必删除仓库。若浏览器不上传目录，请从电脑浏览器操作。
3. 打开 `.github/workflows/build.yml`，点击编辑，把独立 `BMS22_build.yml` 内容完整替换，提交至同一分支。新文件如果不存在，使用 Add file → Create new file 并指定该路径。
4. Actions → 对应 Android APK workflow → Run workflow → 选择刚才提交的分支 → Run workflow。若在测试分支看不到新任务名，选择默认分支已存在的同路径 workflow；若默认分支没有 workflow_dispatch，则需要先在默认分支启用。
5. 成功后进入运行记录的 Artifacts，下载 `BMS-Ride20-Android-v6.6.6-r11`，解压得到 `BMS_Ride20_Android_v6.6.6_r11.apk`。还可下载 `BMS666_22_complete_source` 备份完整工程。
6. 失败时查看 Core Java tests 或 Android SDK and APK 的第一条实际错误；若存在 `apk-build.log`，将其上传供排查。Report APK build result 的红叉只是汇总状态。

## 签名及旧数据保护

原版打包脚本在没有固定密钥的云 runner 上生成临时自签证书。本版保留原 release APK 签名方式，并新增可选仓库 Secrets：`BMS_PRIVATE_PEM_B64`（私钥 PEM 的 base64）和 `BMS_CERT_PEM_B64`（证书 PEM 的 base64）。两者须对应同一密钥，必须由用户自己保存；不要提交私钥到仓库，不要在聊天或截图中公开。可使用原来签名私钥/证书（如果有）配置，以保持已安装 APK 的签名一致。如果没有原密钥，新的固定签名只能保证以后使用同一密钥生成的 APK 之间可覆盖升级，无法匹配此前随机签名。

如果安装时出现签名冲突，不要直接卸载旧版。优先使用旧版已有备份功能导出数据；rev6 没有可用导出时，无法保证非 root 设备上恢复私有里程。新版本数据库保留旧版 `bms` SharedPreferences 中的 `total_km_bits`，前提是能够覆盖安装而不是卸载。内部自动备份仍可能随卸载丢失，请另行导出到用户目录。

## 本地核心测试

`bash tests/run.sh`（JDK 17+，不需 Android SDK）。完整构建另需 Gradle 8.9、Android SDK 35 和 build-tools 35.0.0。构建：`bash build-packages.sh android`。

## 使用提示

* 设备设置里填写当前电池真实标称容量、充电器铭牌目标电压、电价；输入框示例不是 BMS 实测值。SOH、循环估算需有效样本才显示。
* 高德地图步行导航使用已保存 WGS84 坐标（调用参数 dev=1），需安装高德并核对实际导航落点。离线轨迹不含道路底图；指南针依赖传感器及磁场校准；蓝牙信号不是距离。
* 默认自动 GPS 关闭，自动行程结束关闭；手动开启后才能用相应功能。停车点是推测的最后可信位置，不是远程定位防盗。
* Android 16 后台权限、锁屏和小组件刷新依赖系统；手动强制停止后不会继续采集。当前 targetSdk34 / compileSdk35，保持原工程，未经 API36 适配验收。
* 纯 Java 核心测试使用合成样本，不代表真机数据准确。全部新原生界面、DB与BLE集成还需通过编译和实际使用测试。
