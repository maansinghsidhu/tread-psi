# 隐私政策 — TreadPsi

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, United Kingdom  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**软件包 ID：** `com.northfield.treadpsi`

## 1. 核心离线优先隐私承诺
TreadPsi 的胎压计算器、齿寸踏频矩阵以及热熔蜡链条里程计均设计为 100% 离线运行。
- **零广告与零第三方分析 SDK**：TreadPsi 不包含任何广告 SDK、行为追踪器或遥测信标。
- **零敏感运行时权限**：TreadPsi 不请求位置、联系人、麦克风、相机或广泛的存储权限。在为可选的 Pro AI 轮胎胎侧扫描器导入照片时，TreadPsi 使用 Android 的零权限照片选择器，确保您仅授予对所选单张图片的访问权限。

## 2. 存储在您设备上的本地数据
您的单车档案、骑手/车重、车圈与轮胎几何形状、传动系统齿数、链条打蜡日志和偏好设置均本地存储在设备上的 Room SQLite 数据库和 Jetpack DataStore 中。您可以随时在应用内将数据导出为 CSV 或 JSON 备份，或删除单车和日志。

## 3. 可选的 Pro 服务
如果您选择使用可选的 TreadPsi Pro 功能：
- **Google Play Billing**：订阅和买断解锁均由 Google Play 直接处理。TreadPsi 绝不会看到或存储支付卡号。
- **AI 轮胎胎侧与传动系统扫描器 (Pro)**：选定的照片会直接发送至 Firebase AI Logic (`gemini-2.5-flash`)，仅用于将轮胎和传动系统规格提取到您当前的单车档案中。
- **可选云同步 (Pro)**：如果您在设置中选择通过 Google Credential Manager 登录，您的车库档案和打蜡日志将在传输过程中加密，并存储在专属于您的用户 ID (`/users/{uid}/...`) 的租户隔离 Cloud Firestore 数据库（`fleet-03-maani` / `tread-psi`）中。您可以随时退出登录或停止同步。

## 4. 数据删除与支持
如需请求删除可选的云同步记录或咨询任何隐私问题，请联系 **maanindersinghsidhu@gmail.com** 或致信 Northfield Software LTD, 89 Queens Head Road, Birmingham, UK。
