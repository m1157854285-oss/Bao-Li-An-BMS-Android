# 保锂安 V6.6.6 rev14 固定签名操作教程

内部版本号：25；包名：io.bmsride.monitor；桌面名称：保锂安。

本次只修改应用标识、签名和构建配置，保留 rev13 功能。第一次改用新密钥时，旧版如签名冲突需卸载，旧数据会删除；以后使用同一包名、同一密钥并递增 versionCode，即可覆盖升级。之前独立测试版无需卸载。

## 1. 生成正式版专用密钥（只做一次）

在 Windows PowerShell 执行 `keytool -help`。若找不到，执行 `winget install --id EclipseAdoptium.Temurin.17.JDK -e`，安装后重新打开 PowerShell。

解压 BMS666_25_download.zip，在有 Generate-BMS-Release-Key.ps1 的文件夹地址栏输入 powershell 回车，再执行：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Generate-BMS-Release-Key.ps1
```

脚本生成 `%USERPROFILE%\BMS-release-signing`，包含 bms-release.p12、certificate.der、三个 TXT。若提示目录已存在，不要重新生成密钥。使用已有备份；如从未生成成功，先核实目录内容。脚本生成约100年有效的 RSA 3072 PKCS12 密钥。不包含预生成私钥。Windows 上运行脚本尚未实测。

把整个目录私密备份到安全位置。不要将目录、p12、密码或Base64文本上传仓库或发送给任何人。只将三个 TXT 内容填入 GitHub Secrets。测试版 BMS_TEST_* 不需要删除，也不会用于本版。

## 2. 配置 GitHub Secrets（只做一次）

进入 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/settings/secrets/actions ，或仓库 Settings → Secrets and variables → Actions → Secrets。

点击 New repository secret，分别新建：

| Name | Secret 内容（打开对应文件，复制全部文本） |
|---|---|
| BMS_RELEASE_KEYSTORE_B64 | BMS_RELEASE_KEYSTORE_B64.txt |
| BMS_RELEASE_KEYSTORE_PASSWORD | BMS_RELEASE_KEYSTORE_PASSWORD.txt |
| BMS_RELEASE_CERT_SHA256 | BMS_RELEASE_CERT_SHA256.txt |

每次点 Add secret，共三条。不要填文件名、路径或引号。Secrets 只在可信工作流使用；公开仓库的其他有写入权限的人员也可能修改工作流，因此不要运行不可信的工作流。

## 3. 上传更新源码

打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/tree/rev11-test ，继续使用现有 rev11-test 分支（其名称不影响 APK 包名）。不要动 main。

解压 BMS666_25_update.zip；打开解压目录，选中内部 android、tests、docs、tools、build-packages.sh、README.md、FEATURE_STATUS.md 等文件和目录，Add file → Upload files，拖入网页，确认 Commit directly to the rev11-test branch 后 Commit changes。不要上传 ZIP 本身或密钥文件夹。

浏览器可能跳过 .gitignore，打开仓库 .gitignore 手动补充：`BMS-release-signing/`、`BMS_RELEASE_KEYSTORE_B64.txt`、`BMS_RELEASE_KEYSTORE_PASSWORD.txt`（各占一行）。

## 4. 替换 GitHub Actions 配置

打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/blob/rev11-test/.github/workflows/build.yml ，点击铅笔，全部替换为 BMS666_25_build.yml 的内容，提交到 rev11-test。

## 5. 编译 APK

Actions → 原有 Android APK 工作流 → Run workflow → 分支 rev11-test → Run workflow。新配置名称 Build Android APK v6.6.6 (rev14 fixed-sign)。左侧仍显示 main 分支旧名称也可能正常。

成功后 Artifacts 下载 BMS-Ride20-Android-v6.6.6-r14，解压得到 BMS_Ride20_Android_v6.6.6_r14.apk、APK-signature.txt、APK-package.txt、release-certificate.txt、apk-build.log。另保存 BMS666_25_complete_source。编译脚本检查密钥、证书指纹、最终APK包名及versionCode；不生成临时签名。若失败，不要卸载手机旧版，先查看 Android SDK and APK 日志。

## 6. 安装

先确认云编译成功，再尝试安装 APK。如提示原版签名冲突，且确定不需要原版数据，卸载手机上名称为“保锂安”的原版，再安装此 APK。若有“保锂安测试版”，其包名不同，可保留；不要两个 APP 同时连接 BMS。

## 7. 以后升级

保留 io.bmsride.monitor、同一份 bms-release.p12、密码、证书指纹、三个 Secrets，不再次生成密钥。后续代码递增 versionCode。可以比较两次 APK-signature.txt 的 Signer #1 certificate SHA-256 digest 是否相同。即使删除仓库，也可从私密备份恢复 Secrets。不要用旧版临时签名工作流构建正式更新。

常见错误：Missing signing secret 表示少填了 Secret；Signing certificate mismatch 表示指纹或密钥不匹配；keystore password was incorrect 表示密码错误。请核对本地备份，不要随意重新生成密钥或发送私钥。签名校验通过不代表 APK 已通过真机测试；80项功能的原实施状态不变。
