# 保锂安 V6.6.6 rev19（versionCode 30）

基于 rev18，电芯柱图分行加粗、柱顶三位小数电压；仪表布局支持排序、保存、默认恢复；清理已废弃功能的入口及后台任务。保留基础监测、里程、历史地图、历史、提醒和固定签名。旧数据不主动清空。分析页仍为空状态。

- [新版更新及编译教程](docs/REV19_CHART_ORDER_CLEANUP.md)
- [固定签名说明](docs/FIXED_SIGNING.md)
- [rev18 地图说明](docs/REV18_MAP_UI.md)
- [历史功能清单及本次变更](FEATURE_STATUS.md)
- `bash tests/run.sh`：17组核心 Java 测试（含柱图刻度和仪表排序）
- `bash build-packages.sh check-signing`：验证固定签名，需已有三个 Secrets

应用包名 io.bmsride.monitor、版本名6.6.6、应用名称保锂安不变；内部版本号30，继续使用原固定签名。未运行完整Android SDK编译或手机实机测试。
