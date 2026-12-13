# 保锂安 V6.6.6 rev21（versionCode 32）

基于用户提供的 rev20 完整源码。历史骑行详情改用高德官方免 Key 网页嵌入接口，在应用内部 WebView 查看区域道路地图及电动车、自行车、步行规划；保留真实离线 GPS 轨迹。网页规划不是实际骑行路线。旧高德 Android SDK、Key 设置、SHA-1 申请流程不再使用。地图需联网，网页可用性和手机交互待真机验证。

- [rev21 地图使用及更新教程](docs/REV21_AMAP_WEB.md)
- [固定签名说明](docs/FIXED_SIGNING.md)
- [历史功能清单及本次变更](FEATURE_STATUS.md)
- `bash tests/run.sh`：20 个核心 Java 测试类（另有两个历史停用测试占位文件）
- `bash build-packages.sh check-signing`：验证固定签名，需已有三个 Secrets

应用包名 io.bmsride.monitor、版本名 6.6.6、应用名称保锂安不变；内部版本号32。未执行完整 Android SDK 编译及真机地图测试。
