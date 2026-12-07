# 保锂安 V6.6.6 rev15（内部版本26）界面优化及签名说明

## 本次变更
- 总览、骑行、历史汇总、分析、设备页：原多行文字改为两列指标卡，状态、数值、辅助说明分层；新增功能入口分组，按钮统一高度与左对齐。原有深蓝主题、浅色主题、五页面导航、左右滑动保留。
- 全屏仪表数据区域可滚动；容量、单串、续航规划、充电及动力分析采用指标卡，功率时间分布采用条形进度。无数据用 —，不新增模拟数据。部分次级记录详情、设置及诊断仍是文本。
- 保持 applicationId `io.bmsride.monitor`、versionName `6.6.6`，versionCode 26。保留原数据库及设置键；未改变采集、积分或 BMS 指令。80项功能的完成范围不变。

## 先核对当前安装版证书（重要）
现在手机里的 rev11 若由未配置签名的 GitHub Actions 编译，旧脚本会临时生成 RSA 私钥，且产物没有私钥。仅 APK、签名证书及指纹不能恢复私钥。Android 必须使用原签名才能覆盖安装。
1. 打开当时 rev11 成功的 Actions 记录，下载 APK 产物，解压 `APK-signature.txt`，查找 `Signer #1 certificate SHA-256 digest:`。必须是手机当前安装的那个 APK 对应的记录。也可以用 Android SDK 的 `apksigner verify --print-certs 旧版.apk` 获取。
2. 查看仓库 Settings → Secrets and variables → Actions，是否曾配置 `BMS_PRIVATE_PEM_B64` 和 `BMS_CERT_PEM_B64`。仅核对名称，不要将密钥内容发给别人。若原私钥与证书仍在自己的电脑备份中，可用 OpenSSL 转为 PKCS12：`openssl pkcs12 -export -inkey private.pem -in certificate.pem -name bms-release -out bms-release.p12`。输入自己保存的密码。在本地对 p12 Base64 编码，将其、密码、原证书 SHA256 分别设置为三个 BMS_RELEASE secrets。必须是原始私钥和原始证书，不能重新生成证书。
3. 若原密钥已丢失，当前 rev11 无法直接覆盖。先在当前 APP 设备页导出 JSON 备份并另外截图累计里程，确认文件在外部目录。生成固定密钥后，需要最后一次卸载原 APP 并安装固定签名版，再恢复备份。若不接受卸载，请保持原 APP，不要安装签名不一致的版本。

## 一次性配置正式固定签名（仅在没有原密钥且接受首次换签时生成）
已配置过正式固定签名就复用，切勿重新生成。Windows PowerShell 执行 `keytool -help`，找不到命令可运行 `winget install --id EclipseAdoptium.Temurin.17.JDK -e`，然后重开 PowerShell。在下载合集解压目录执行 `powershell -NoProfile -ExecutionPolicy Bypass -File .\Generate-BMS-Release-Key.ps1`。脚本在用户目录生成 `BMS-release-signing`，私密备份整个目录。不要上传到仓库。
进入 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/settings/secrets/actions ，点击 New repository secret 三次，Name 为下列名称，Secret 为对应同名 .txt 文件的全部内容：
- BMS_RELEASE_KEYSTORE_B64
- BMS_RELEASE_KEYSTORE_PASSWORD
- BMS_RELEASE_CERT_SHA256

## 上传编译
1. 进入 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/tree/rev11-test 。解压 BMS666_26_update.zip，把内部文件按原目录上传并 Commit changes，不上传 ZIP 本身。不要上传任何私钥或签名目录。
2. 打开该分支 `.github/workflows/build.yml`，用 BMS666_26_build.yml 全部替换，提交。若网页遗漏 .gitignore，请手动合并更新包中的 .gitignore。
3. Actions → 原 APK 编译任务 → Run workflow → Branch: rev11-test。若要求直接覆盖当前手机版本，把第一个步骤查到的 SHA256 填入 `installed_cert_sha256` 输入框（非私钥）。签名不一致将停止构建。只有在明确接受首次换签安装时才留空；留空不代表能覆盖现有 APP。每次编译都必须配置三个正式签名 Secrets。
4. 下载成功运行的 `BMS-Ride20-Android-v6.6.6-r15` 产物，解压 APK `BMS_Ride20_Android_v6.6.6_r15.apk`，检查 `APK-signature.txt` 中的证书指纹和 `APK-package.txt`。同包名、同签名且版本号26高于当前版本，才尝试覆盖安装。签名不同不要卸载，除非已明确决定迁移数据并首次更换签名。
5. 后续升级沿用固定密钥，不更改包名，递增 versionCode。备份密钥和应用数据。

## 验证边界
16组核心 Java 测试通过；45个 Java 文件语法解析通过；XML/YAML 解析通过；临时测试密钥的匹配、不匹配及缺失密钥拦截通过。未进行 Android SDK 完整编译、手机屏幕实际排版和覆盖安装测试。所有界面调整均在实际 Java 源码中，不是仅设计稿。
