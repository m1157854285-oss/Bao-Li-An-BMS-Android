# 保锂安 V6.6.6 rev23（versionCode 34）

基于 rev22 完整源码：移除分析页面及底部入口，适配总览/骑行/历史/设备四页。去掉异常/充电/健康记录专用 CSV 导出，保留记录、查询、骑行 CSV、日志 CSV 及 JSON 备份。原异常声音通知已具备，保留原通知渠道及阈值。重做桌面小组件，支持紧凑/展开尺寸、进度条、监测状态及采样时间。高德免 Key 一键地图及历史轨迹逻辑不变。

- [rev23 变更、更新与验收](docs/REV23_WIDGET_UI.md)
- [rev22 地图说明](docs/REV22_DIRECT_AMAP.md)
- [固定签名说明](docs/FIXED_SIGNING.md)
- [历史功能清单及本次变更](FEATURE_STATUS.md)
- `bash tests/run.sh`：22个核心测试类（另有2个历史停用测试占位）
- `bash build-packages.sh check-signing`：验证固定签名，需已有三个 Secrets

包名 io.bmsride.monitor、版本名 6.6.6、应用名称保锂安不变；内部版本号34。未完成 Android 全量编译、签名 APK 与真机测试。
