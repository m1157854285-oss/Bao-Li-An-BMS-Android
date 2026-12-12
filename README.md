# 保锂安 V6.6.6 rev17（versionCode 28）

基于 rev16 按用户指定精简三个页面的13个功能框及其全部子入口，删除这些框的构建与专用 UI 刷新代码。底部五页面导航保留，分析页面仅显示“暂无分析项目”。历史、设备页面、基础仪表、原有续航数值、充电状态、骑行统计、全屏骑行仪表及行程保存保持原样。

原包名 `io.bmsride.monitor`、应用名称“保锂安”、版本名称 6.6.6 不变。沿用三个 `BMS_RELEASE_*` Secrets，不需要重新生成密钥。不修改监测、数据库、存储键和算法；不会主动清除旧数据。若已安装同一固定签名版，直接覆盖升级；不同签名不能覆盖。

- [本次精简清单及操作教程](docs/REV17_SIMPLIFIED_UI.md)
- [固定签名说明](docs/FIXED_SIGNING.md)
- [此前80项实施记录及本版范围](FEATURE_STATUS.md)
- `bash tests/run.sh`：16组核心 Java 测试
- `bash build-packages.sh check-signing`：验证固定签名（需正确的三个签名环境变量）

本地核心测试、源码语法检查及 XML/YAML/Shell 检查通过。未执行完整 Android SDK 编译或真机验收。不要将密钥、密码或签名文件夹上传到公开仓库。
