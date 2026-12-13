# 保锂安 V6.6.6 rev21（内部版本号32）——高德免 Key 网页地图

## 一、本次改动

以用户上传的 BMS666_31_download.zip 内完整 rev20 工程为基线。

- 历史 → 骑行详情 → 高德网页地图 · 区域地图及路线规划（免Key），应用内部全屏页面，默认显示历史骑行区域道路地图。可切换电动车、自行车、步行规划，网页若加载失败可重试或交由浏览器打开。网页提供的道路/卫星图切换及交互以高德实际服务和手机 WebView 为准。
- 使用高德官方免 Key 嵌入地图 URI，不依赖高德 SDK、JSAPI Key、Web 服务 Key，不需要注册开发者账号或配置 SHA-1。移除旧 Key 设置页面和 Gradle SDK 依赖；以前保存在本机的旧 Key 不再读取或使用。原三项 GitHub 签名 Secrets 与地图 Key 无关，仍要保留。
- 区域地图按历史有效 GPS 点计算中心和缩放范围；规划使用第一个及最后一个有效点，**是高德重新算出的路线，不是历史实测轨迹**。不上传完整路径、不修改原 GPS 数据，不在道路底图上伪造历史轨迹。原离线轨迹保留拖动、缩放、全程复位及断点。无有效点不打开网页；只有一个有效点或起终点相距不足10米时禁止规划，仍可看区域地图及原始环线轨迹。
- 本地 GPS 以 WGS84 保存；显示用坐标对国内大致范围做近似 GCJ-02 转换（矩形范围启发式，边界、海外及具体位置可能不准确），不回写历史数据。实际位置与路线以高德显示和道路情况核对。未接入导航 SDK 或实时导航功能。历史末点原有独立高德 APP 导航入口保留并标注为可选，网页地图和规划不依赖已安装高德 APP。
- WebView 启用网页必需的 JavaScript/DOM 存储，关闭文件访问、内容访问、混合内容、自动弹窗和网页实时定位权限；顶层仅允许 HTTPS 高德域名，不主动唤起其他应用。首次进入页面先征求同意，默认只在同意后向高德发起请求。区域中心/起终点坐标将发送给高德，网页可能处理 IP、设备及网络信息。拒绝或断网时仍可看离线轨迹。外部浏览器由用户选择。
- 保留 rev20 原应用包名 `io.bmsride.monitor`、名称保锂安、固定签名机制、所有既有非地图功能与历史数据结构。versionCode 31 → 32。没有改变 BMS 协议、蓝牙、GPS 记录、累计里程、能耗算法、数据库、备份及仪表布局。

## 二、更新操作（原来的 GitHub 编译方法）

1. 下载并解压 `BMS666_32_update.zip`。进入 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/tree/rev11-test 。选择 Add file → Upload files，把 ZIP 内的 android、docs、tests、tools 等目录及根文件按原目录上传覆盖，提交到 rev11-test。不要上传 ZIP 本身、签名私钥或密钥文件。
2. 打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/blob/rev11-test/.github/workflows/build.yml ，点击编辑，将内容全部替换为 `BMS666_32_build.yml` 的内容，提交。原三个 Secrets `BMS_RELEASE_KEYSTORE_B64`、`BMS_RELEASE_KEYSTORE_PASSWORD`、`BMS_RELEASE_CERT_SHA256` 保持原值，不重新生成签名。
3. 进入 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/actions ，选择新版 Build Android APK v6.6.6 (rev21 AMap web no-key fixed-sign) → Run workflow → rev11-test。可选填原 APK 证书的 SHA-256（不是 SHA-1）；不确定时留空，原固定证书指纹检查仍有效。
4. 编译成功后下载 `BMS-Ride20-Android-v6.6.6-r21`，解压得到 `BMS_Ride20_Android_v6.6.6_r21.apk` 和 `APK-signature.txt`。核对签名 SHA-256 与原 APK 一致，确认版本号32、包名不变后直接覆盖安装。完整源码 Actions 工件名称为 `BMS666_32_complete_source`。
5. 建议先用原 APP 的数据备份功能保存记录；安装时如果出现签名冲突，请不要卸载，先核对证书。不要为了更新丢失历史数据。如果手机当前版本号已高于32，则不能保证覆盖安装。

## 三、手机使用方法

保锂安 → 历史 → 任意有有效 GPS 的骑行记录 → 骑行详情 → 高德网页地图 · 区域地图及路线规划（免Key）。阅读隐私说明并选择同意，默认加载区域地图；上方可选择电动车 / 自行车 / 步行。实际 GPS 路线仍在骑行详情的离线轨迹中，返回即可查看。起终点相同的绕圈骑行看真实离线轨迹，不把规划结果当成原行程。

如果地图白屏：确认联网，点击加载/重试，更新系统 Android System WebView（或手机系统浏览器），或者点击浏览器打开。如果高德页面/网络无法访问，离线 GPS 仍可查看。没有 GPS 记录的旧行程无法补造路线。官方嵌入页按 PC 样式在移动端打开，触摸手势和缩放体验取决于网页与手机，不能保证与原生 SDK 相同。地图服务可能调整，海外覆盖和规划需实测。若对外发布，请完善应用隐私政策并遵守高德嵌入服务条款。

## 四、官方依据

- https://lbs.amap.com/api/uri-api/guide/embedded-map/summarize （官方明确无需申请 Key）
- https://lbs.amap.com/api/uri-api/guide/embedded-map/map-view （区域道路地图）
- https://lbs.amap.com/api/uri-api/guide/embedded-map/embedded-route （type=ride、ride_type=elebike 或 bike、type=walk）
- https://lbs.amap.com/pages/privacy/ （高德开放平台隐私政策）

## 五、测试及交付边界

运行了 `bash tests/run.sh`：20 个核心 Java 测试类通过，其中新地图模块有30项检查（15个 URL 参数及15个轨迹/坐标/边界检查）；未运行两个历史停用的占位测试。Java 文件语法解析、XML/YAML 和 shell 语法检查，见 tests/。原签名检查及打包逻辑仅修改 APK 文件名；工作流沿用原签名 Secrets，未接触用户的私钥。当前环境没有完整 Android SDK/Gradle 和实际签名密钥，因此本次交付是完整 Android 源码及覆盖更新包，不是编译签名后的 APK。完整 Android 编译、实际证书一致性、WebView 在线地图、路线结果、手机缩放交互及覆盖安装后的数据保留须在 GitHub Actions 和真机验收。

建议验收：正常两点行程、无 GPS 记录、单点、环线、长途/断点、断网重试、拒绝联网、横竖屏、浏览器备用、覆盖安装后里程及历史数据。确认规划里程不会写入实测里程统计。
