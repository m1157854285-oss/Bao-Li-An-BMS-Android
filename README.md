# 保锂安 V6.6.6 rev22（versionCode 33）

基于 rev21 完整源码。历史列表“详情与道路地图”直接打开免 Key 高德网页，普通行程默认电动车规划；复杂行程优先全程区域图，可按真实采样点分段规划并切换原始GPS。按所点行程ID取数据，在线/离线共享坐标解析和断点；不改写已保存的历史。网页规划不是实际骑行轨迹。应用内取消二次确认，联网入口前提示数据发送范围，保留纯离线详情入口。

- [rev22 变更、更新教程及验收](docs/REV22_DIRECT_AMAP.md)
- [rev21 地图历史说明](docs/REV21_AMAP_WEB.md)
- [固定签名说明](docs/FIXED_SIGNING.md)
- [历史功能清单及本次变更](FEATURE_STATUS.md)
- `bash tests/run.sh`：21个核心测试类（另有两个历史停用测试占位）
- `bash build-packages.sh check-signing`：验证固定签名，需已有三个 Secrets

应用包名 io.bmsride.monitor、版本名 6.6.6、应用名称保锂安不变；内部版本号33。未执行完整 Android SDK 编译及真机地图测试。
