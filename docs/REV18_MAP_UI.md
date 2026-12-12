# 保锂安 V6.6.6 rev18（内部版本号29）

## 本次修改

1. 骑行：重置里程/能耗按钮下方增加24dp独立间隔，骑行数据统计框整体下移；重置与记录逻辑不变。
2. 历史：骑行详情中的轨迹卡改为GPS轨迹地图（320dp），使用原历史记录的WGS84经纬度、轨迹中断标记，画出蓝色轨迹、绿色起点、红色终点。默认离线；点击“加载 / 重试在线道路地图”并确认后显示 OpenStreetMap 在线道路/地名底图。支持单指拖动、双指缩放、＋/−和全程复位；在线失败时保留轨迹，允许重试或切换仅离线轨迹。历史末点导航原入口保留。无坐标的旧记录不能凭空生成地图轨迹。不会进行道路匹配，不会修改原GPS轨迹。
3. 设备：移除“存储与维护”卡及其子入口（智能结束/充电目标/备份、旧版总里程迁移、数据存储管理、蓝牙信号诊断）。保留“多电池与数据管理”卡，去掉“当前电池：unassigned”（及其所有当前电池显示）、“该电池累计里程”卡、故障诊断入口。保留个性化与提醒、JSON备份与恢复、CSV导出、基本设备连接、容量设置和车辆/主题/仪表布局。

此版删除的是指定页面功能界面及入口，不主动关闭既有后台设置，不删除旧数据库、里程或设置。rev17删除的13个功能框不恢复，分析页仍是原空状态。

## 地图说明

OpenStreetMap 标准栅格瓦片服务（HTTPS），无需申请API密钥。需网络，地图详细程度与当地OSM数据和网络可达性有关；国内部分地区可能不如高德详细或无法访问。仅在用户确认后请求可视区域瓦片，服务方可能获知IP和浏览区域；不上传完整行程或电池数据。应用显示版权归属、识别性User-Agent，按服务响应有效期缓存瓦片（无有效期时默认7天），缓存上限约48MB；不预下载离线地图。退出历史详情后不再发起请求，已经在途请求可能结束后才释放。离线轨迹可独立显示，不依赖底图。服务政策 https://operations.osmfoundation.org/policies/tiles/ ，版权 https://www.openstreetmap.org/copyright 。公开服务无可用性保证；大量用户部署需另选地图供应商。

## GitHub 编译

1. 下载并解压 BMS666_29_update.zip，将内部 android、docs、tests、tools、README.md、FEATURE_STATUS.md、build-packages.sh 等上传至 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/tree/rev11-test 。不上传 ZIP 本身或签名文件夹。确认 Commit directly to the rev11-test branch 后提交。
2. 打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/blob/rev11-test/.github/workflows/build.yml ，点击铅笔，用 BMS666_29_build.yml 全部替换并提交至 rev11-test。
3. Actions → 原APK工作流 → Run workflow → 选择 rev11-test。可选 installed_cert_sha256 填上一固定签名APK证书 SHA-256，以严格比对覆盖条件；留空仍强制核对现有三个固定签名 Secrets。无需重新设置密钥。开始编译。
4. 成功后下载 BMS-Ride20-Android-v6.6.6-r18，解压获得 BMS_Ride20_Android_v6.6.6_r18.apk。核对 APK-package.txt（包名 io.bmsride.monitor，versionCode 29）和 APK-signature.txt（与已装固定签名版一致）。同时下载 BMS666_29_complete_source 备份。
5. 相同签名且版本号更高的APK直接覆盖安装；不要卸载已有数据。如果仍出现签名冲突，先检查证书，不要删除旧版。

## 验证状态及验收建议

已执行17组核心Java测试（含地图投影15项检查）、50个Java文件的JDK语法解析、XML/YAML/Shell语法检查、指定UI删除和地图入口静态核查。对比旧版确认监测服务、采集引擎、数据库类及签名逻辑不变（签名脚本仅更改APK文件名）。未在此环境执行Android完整SDK类型编译或真机测试。建议在手机检查重置按钮及滚动布局，历史地图加载/缩放/拖动/全程复位，断网及无轨迹旧记录，设备页剩余备份功能，BLE/GPS、里程保留和覆盖安装。
