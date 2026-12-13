# 保锂安 V6.6.6 rev20（内部版本号31）——高德历史骑行地图

> 历史版本说明：rev21 已替换为免 Key 网页地图，请使用 [rev21 新教程](REV21_AMAP_WEB.md)。

## 更新内容

- 历史 → 骑行详情 → 高德地图 · 查看完整骑行路线，在保锂安内部打开全屏地图页面；不调用高德导航 APP 来重新规划路线。
- 接入官方 Android 3D 地图 SDK，Maven Central 固定依赖 `com.amap.api:3dmap-location-search:11.3.100_loc11.3.101_sea9.8.1`。移除 OpenStreetMap 联网瓦片请求代码，保留原有不联网的轨迹预览、缩放、拖动和全程复位。
- 使用实际历史 GPS WGS84 经纬度，仅在显示时调用高德 CoordinateConverter 进行适用区域的坐标转换。保留断点，不用道路规划结果替代实测轨迹。绿色起点、红色终点、蓝色线路、缩放和全程按钮。
- Key 在手机内输入并保存在独立私有设置中，不写入源码、GitHub、备份或日志。地图需联网，首次打开每次页面实例先告知隐私并获得同意；不主动启用高德定位、搜索、导航及轨迹上传接口。详细道路离线地图下载未接入。
- 维持 rev19 的数据结构、固定签名、包名和既有功能。versionCode 30 → 31。SDK 引入后 APK 体积可能显著增加。

## 一、按原来的方法编译

1. 解压 BMS666_31_update.zip，将内部 android、docs、tests、tools 等内容上传到 GitHub 的 rev11-test 分支。不要上传签名文件夹，也不要上传 ZIP 本身。
2. 提交后打开该分支 `.github/workflows/build.yml`，替换成 BMS666_31_build.yml 的完整内容。继续使用此前配置好的 BMS_RELEASE_KEYSTORE_B64、BMS_RELEASE_KEYSTORE_PASSWORD、BMS_RELEASE_CERT_SHA256。不要重新生成签名。
3. Actions → 原 APK 工作流 → Run workflow → rev11-test；如需严格核对，可选填上一版 APK-signature.txt 中的 Signer #1 certificate SHA-256 digest（不是 SHA-1）。
4. 编译成功后下载 BMS-Ride20-Android-v6.6.6-r20，解压 BMS_Ride20_Android_v6.6.6_r20.apk 和 APK-signature.txt。确认仍为同一个固定证书，再直接覆盖安装。源代码备份 BMS666_31_complete_source 可另存。
5. 如果提示签名冲突，不要卸载，先检查原签名。此前固定签名版本可使用同一密钥和包名升级。

## 二、第一次配置高德 Key（不用改 GitHub Secrets）

1. 手机打开保锂安 → 历史 → 有 GPS 轨迹的骑行详情 → 高德地图 · 查看完整骑行路线。
2. Key 设置页显示当前真实包名 `io.bmsride.monitor` 和签名 SHA-1，点击复制 SHA-1。也可从已编译 APK 的 APK-signature.txt 查找 `Signer #1 certificate SHA-1 digest`，若未带冒号，可按每两个十六进制字符一组添加冒号。不要使用 SHA-256 替代 SHA-1，也不要发送私钥。
3. 打开 https://console.amap.com/ 注册/登录，按平台要求完成实名认证、应用合规等手续。创建应用“保锂安”，点击添加 Key；平台选 Android平台SDK（不是 Web服务或 JavaScript API）。包名填 `io.bmsride.monitor`，发布版 SHA-1 填上一步的实际值；如控制台要求调试版 SHA-1，只有正式包时可尝试填写同一证书值，若平台不接受则按控制台提示处理。以后保持固定签名，通常不用重复申请。
4. 将生成的 Android SDK Key 复制到手机保锂安 Key 设置输入框，保存，阅读并同意地图隐私说明，联网加载。不要将 Key 上传到公开仓库或发给别人。切换 Key 后如仍鉴权失败，完全退出 APP 再打开。
5. 点击全程可复位路线视野；双指缩放、拖动查看道路和地名；返回即可查看原本不联网的离线轨迹。历史导航功能仍保留。

## 三、白屏排查

- 确认是 Android SDK Key，包名和 SHA-1 正确，并且高德控制台的应用状态、服务授权、额度、合规审核正常。
- 高德地图需要可访问的网络，地图覆盖和海外权限因地区而异。高德海外详细矢量地图可能需要单独申请。这里不保证所有地区可用，也未提供城市离线地图包。
- 如果历史记录没有 GPS 点，任何地图都不能还原未采集的轨迹；需要开启本机记录轨迹、在有有效 GPS 时骑行并结束保存。
- 未经用户同意不会初始化地图。SDK 可能处理设备/网络/位置相关信息，详见隐私政策。若对外分发应用，开发者需完善实际隐私政策及公开网址、平台合规审核，不能只凭本示例说明认定已完成合规。
- 道路底图空白时可返回历史详情查看离线轨迹。旧 OSM 瓦片缓存未主动清除，Android 可按需管理。

## 官方资料
- https://lbs.amap.com/api/android-sdk/guide/create-project/get-key
- https://developer.amap.com/api/android-sdk/guide/create-project/dev-attention
- https://lbs.amap.com/pages/privacy/
- https://central.sonatype.com/artifact/com.amap.api/3dmap-location-search

## 实际验证范围
`bash tests/run.sh` 18个测试类通过（包含新增 HistoryRouteTest）；58个 Java 文件通过 JDK 语法解析；XML、YAML 解析及 shell 语法通过。本地无 Gradle/Android SDK，Maven DNS 不可达，未下载/编译真实 SDK，未进行 Android 16 真机测试、地图授权或在线底图验证。完整 APK 由 GitHub Actions 编译后再验证。源代码内没有实际 Key 或签名私钥。
