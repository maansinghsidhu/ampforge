# 隐私政策 — AmpForge

**生效日期：** 2026 年 12 月 27 日  
**开发者：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** `maanindersinghsidhu@gmail.com`  
**应用程序 ID：** `com.northfield.ampforge`

---

## 1. 本地优先的隐私架构

AmpForge 是一款专为 NEC 2023 及 NEC 2026 导管填充和馈线电压降计算而设计的**离线优先**电气工程助手：

- **无强制账户：** 所有核心计算器、自定义导线预设、CSV/工程量导出以及 Room 数据库归档均可在您的设备上本地运行，无需创建账户。
- **无行为广告或追踪器：** AmpForge 包含零广告 SDK、零第三方广告网络以及零跨应用追踪。
- **无敏感运行时权限：** AmpForge 不会请求位置、联系人、麦克风、通话记录或持续后台传感器权限。

---

## 2. 可选功能与数据处理

### A. 可选班组云端同步（Google 登录与 Cloud Firestore）
如果您选择通过**设置 & 班组云端同步**登录：
- 身份验证使用 **Google Credential Manager** 和 **Firebase Authentication**（租户隔离的 Identity Platform 工作空间 `ampforge-xeet9`）。
- 您显式同步的导管作业、馈线走向和预设存储在 Cloud Firestore（`ampforge` 数据库）中的私有用户路径下。
- **应用内删除：** 您可以随时使用设置中的**删除云端账户 & 已同步数据**永久删除云端记录和 Firebase Auth 账户。此设备上的本地 Room 数据库文件将保持不变，除非您卸载应用程序或清除应用存储。

### B. 可选 AI 配电盘 & 规格提取器（Firebase AI Logic）
当您点击**提取并审核 NEC 2026** 时：
- 仅将您显式附加的配电盘明细表文本和可选预算表照片传输至 **Firebase AI Logic**（`gemini-2.5-flash`），以解析线规、线槽尺寸和 NEC 降容备注。
- 如果处于离线状态或未配置，AmpForge 将立即回退到设备上的本地确定性解析器，产生零网络调用。

### C. Google Play 计费
应用内订阅（`ampforge_pro_monthly`、`ampforge_pro_yearly`）和永久买断（`ampforge_pro_lifetime`）均由 **Google Play** 独家处理。Northfield Software LTD 绝不会接收或存储您的支付卡或银行账户详细信息。

---

## 3. 数据保留与联系方式

本地施工现场记录保留在您的设备上，由您掌控。云端同步记录将保留，直到您在设置中将其删除或通过 `maanindersinghsidhu@gmail.com` 联系我们以获取支持。
