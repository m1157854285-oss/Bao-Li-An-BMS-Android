# 保锂安 V6.6.6 rev18（versionCode 29）

在 rev17 精简版基础上，增加骑行统计卡上方24dp间隔；历史详情新增可选在线道路地图及原始GPS轨迹叠加；设备页删除指定卡片与条目。原基础仪表、五页导航、历史、BLE、GPS、总里程、备份和固定签名保持不变。

- [更新与编译教程](docs/REV18_MAP_UI.md)
- [固定签名说明](docs/FIXED_SIGNING.md)
- [历史功能清单](FEATURE_STATUS.md)
- `bash tests/run.sh`：17组核心Java测试（含地图投影）
- `bash build-packages.sh check-signing`：验证固定签名，需现有三个 Secrets

地图采用 OpenStreetMap 标准在线瓦片，点击加载前需确认；地图服务可见请求区域和 IP，不上传完整行程。只请求可见瓦片、不预下载，缓存遵守响应有效期；无网或服务不可达保留离线轨迹。中国部分地区覆盖或可达性可能有限，不是高德地图。见 https://operations.osmfoundation.org/policies/tiles/ 。

原包名 io.bmsride.monitor、应用名保锂安、版本名6.6.6不变。不要重新生成密钥。相同固定签名的已安装版本可直接覆盖升级。核心测试和JDK语法检查已通过，未执行完整Android SDK编译或真机测试。
