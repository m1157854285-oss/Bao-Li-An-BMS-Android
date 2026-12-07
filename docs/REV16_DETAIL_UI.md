# 保锂安 V6.6.6 rev16（内部版本号27）

## 页面优化
- 总览、骑行、历史、分析、设备：原生底部图标导航，继续支持左右滑动。保留原实时仪表和数据来源。
- 电池分析、单串详情、容量学习、电压恢复、温度趋势、充电与静置、能耗与续航规划：统一分组卡片、输入框、指标显示；速度和功率图表沿用现有真实数据。
- 骑行详情：里程、时间、耗电、峰值等独立指标；离线轨迹保留。
- 历史列表、充电记录、异常事件、容量记录、年度报告、日期列表：卡片与统一选择列表。最近30条/天使用卡片，全部已读取记录仍可从选择入口打开。行程对比按 A/B 并排显示。原历史查询上限保持，未创建新记录。
- 事件详情：不再直接把 JSON 放在主界面，显示事件状态、时间、电池与GPS历史快照，并提供原始记录复制。
- 协议/数据质量、故障诊断、RSSI：分组数据卡片，保留原始诊断复制；均衡及保护位未验证，显示未知。
- 车辆档案、容量和提醒阈值、主题、仪表布局、存储、旧里程迁移：统一设置卡片、输入框、开关及选择框。
- 找车：距离大字、停车数据卡片、实时相对方向图、RSSI 卡片、照片、停车备注输入框。无有效GPS/传感器时不绘制方向箭头；RSSI不代表精确距离。
- 详情和选择弹窗使用深/浅主题及统一标题，确认操作仍保留明确文字。Android系统权限、系统文件选择、高德地图外部页面不属于本应用布局。

## 版本与签名
- `applicationId io.bmsride.monitor`、桌面名称保锂安、versionName 6.6.6，versionCode 27。
- 三个 `BMS_RELEASE_*` Secrets 原样沿用；不生成新密钥。构建脚本除APK文件名外与rev15完全一致。
- 如果已安装使用这三个Secrets签名的rev15，直接覆盖安装rev16。若还在使用之前临时签名版本，可能需要首次换签时卸载（旧数据删除）。不要因构建失败而卸载现有APP。
- 可填写已安装APK的证书 SHA256（APK-signature.txt），构建不一致时停止。首次换签并接受丢弃旧数据时留空。

## GitHub 操作
1. 打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/tree/rev11-test 。确认分支rev11-test。
2. 解压 BMS666_27_update.zip，进入内部目录，选中 android、docs、tests、tools、README.md、FEATURE_STATUS.md、build-packages.sh 等内容，拖入 Add file → Upload files。不要上传ZIP本身，不要上传密钥目录。提交到rev11-test。
3. 打开 https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android/blob/rev11-test/.github/workflows/build.yml ，点击铅笔，用 BMS666_27_build.yml 全部替换。提交到rev11-test。隐藏.gitignore未上传时可保留原版配置并核对签名文件排除规则。
4. Actions → 现有APK工作流 → Run workflow → rev11-test。首次换签留空 installed_cert_sha256；已安装固定签名版可填写该版本证书指纹。三个Secrets必须保留。
5. 等任务显示绿色成功，下载 BMS-Ride20-Android-v6.6.6-r16，解压得到 BMS_Ride20_Android_v6.6.6_r16.apk。核对 APK-package.txt 为 io.bmsride.monitor / versionCode 27；APK-signature.txt 证书指纹与本地固定证书匹配。另保存完整源码产物 BMS666_27_complete_source。
6. 手机尝试覆盖安装；只有仍是旧临时签名且已确认接受删除数据时，才最后一次卸载重装。

## 验收和已知边界
- 16组Java核心测试通过，47个Java文件语法解析通过，XML/YAML解析及Shell语法检查通过。
- 此环境没有Android SDK/Gradle，未执行Android完整类型编译或手机界面验收。请以GitHub编译和实机效果为准。
- 进入每个功能，测试深色、浅色主题、滚动、返回、输入保存、无数据状态、历史选择、曲线拖动和缩放、停车方向、RSSI、蓝牙连接及GPS。检查数值与旧版一致。现有采集、数据表、存储键和算法未修改。
- 此次是原生界面改版，不代表之前80项功能全部验收，也没有接入未经验证的BMS协议字段。部分图表仍沿用既有实现；说明与警告文字正常保留。
