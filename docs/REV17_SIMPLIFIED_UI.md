# 保锂安 V6.6.6 rev17（内部版本号28）

## 精简范围（共13框）

| 页面 | 已删除的功能框及其下全部显示和按钮 |
|---|---|
| 总览 | 电池进阶状态；电池健康状态 · 实时检查；智能续航分析 |
| 骑行 | 动力与返程规划；我的车辆 · 停车找车；GPS 定位诊断 |
| 分析 | 电池专项分析；骑行动力与能耗；数据与协议；数据质量 · 实时来源；电池能量 · 粗略估算；动力与能耗 · 实时；协议能力与长期分析 |

- 删除功能框的创建及专用刷新逻辑，不是单纯隐藏标题或折叠。
- 分析页已没有其他功能框，保留原五页面导航，仅显示“暂无分析项目”，不新增功能。
- 总览基础电池仪表、电芯数字/柱状切换、基础预计续航、充电状态和充电历史继续保留。
- 骑行基础GPS速度、累计/单次里程、最高速度、耗电、续航、骑行时间、GPS精度、GPS开关、全屏骑行仪表、结束保存行程及骑行统计继续保留。
- 历史、设备页面的独立功能入口保持原样，例如历史轨迹末点导航、设备故障诊断及数据导出。底层监测、数据采集、算法、数据库、设置与历史数据均未删除。此版按页面精简，不是全局删除所有关联功能或停止后台采集。

## 版本与签名

`applicationId io.bmsride.monitor`、应用名称保锂安、versionName 6.6.6，versionCode 28。固定签名脚本仅更换 APK 输出文件名，签名方式完全不变。继续使用现有三个 Secrets：`BMS_RELEASE_KEYSTORE_B64`、`BMS_RELEASE_KEYSTORE_PASSWORD`、`BMS_RELEASE_CERT_SHA256`。不要重新生成密钥或上传密钥目录。

## GitHub 操作

1. 打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/tree/rev11-test ，确认当前分支 `rev11-test`。
2. 解压 `BMS666_28_update.zip`（不是上传ZIP本身），将解压后的 android、docs、tests、tools、README.md、FEATURE_STATUS.md、build-packages.sh 等内部文件和文件夹拖入 Add file → Upload files。确认底部为 `Commit directly to the rev11-test branch`，点击 Commit changes。隐藏 .gitignore 若未上传可沿用原固定签名版的配置。
3. 打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/blob/rev11-test/.github/workflows/build.yml ，点击铅笔，将全部内容替换为 `BMS666_28_build.yml` 的内容，提交到 `rev11-test`。
4. 进入 Actions → 现有 APK 编译工作流 → Run workflow → 选择 rev11-test。可选的 `installed_cert_sha256` 可填写已安装 APK 的证书 SHA256（之前 APK-signature.txt 中的证书 SHA-256 digest），用于严格验证覆盖安装条件；不填写时仍强制验证固定 Secrets 证书。点击 Run workflow。
5. 等任务绿色成功，下载 `BMS-Ride20-Android-v6.6.6-r17`，解压获得 `BMS_Ride20_Android_v6.6.6_r17.apk`。核对 `APK-package.txt` 的包名与 versionCode 28，检查 `APK-signature.txt` 与已安装固定签名版一致。另下载 `BMS666_28_complete_source` 备份。
6. 如果已安装同一固定签名的 rev15/rev16，直接覆盖安装，不卸载。若系统仍提示签名冲突，先检查 APK 证书，不要卸载已有数据的版本。

## 验收

- 16组核心 Java 测试通过；47个 Java 文件（含16个测试）语法解析通过。
- 13个指定标题已从原生 Java 界面源码中移除；基础功能和保留入口静态核查通过；XML/YAML/Shell 检查通过。
- 未在本环境执行完整 Android SDK 类型编译和真机测试。需在 GitHub 编译后检查三个页面的精简效果、蓝牙连接、GPS、历史记录、主题切换与覆盖安装。
