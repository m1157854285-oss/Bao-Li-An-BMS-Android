# 保锂安 V6.6.6 rev15（versionCode 26）

本版基于 rev13 完整工程，恢复原版包名 `io.bmsride.monitor`、桌面名称“保锂安”，采用固定签名。之前的功能代码及里程迁移入口保留。**首次换签名时，若旧版提示签名冲突，且已确认不需要旧数据，卸载旧版后安装新版；以后固定密钥不变即可覆盖升级。** 独立测试版 `io.bmsride.monitor.test` 不受影响。

- [固定签名与 GitHub 操作教程](docs/FIXED_SIGNING.md)
- [80项功能实施状态](FEATURE_STATUS.md)
- 原核心测试：`bash tests/run.sh`
- 签名检查：`bash build-packages.sh check-signing`（需三个正式签名环境变量）

本版优化新增功能的原生数据卡片、仪表、分组菜单和部分详情图表；采集、存储及功能范围保持原样。Android SDK 完整构建及真机安装仍需验证。不得将密钥、密码、Base64 内容上传到仓库。
