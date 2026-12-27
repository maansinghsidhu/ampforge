# AmpForge (`com.northfield.ampforge`)

**AmpForge** 是一款专为商业电工、预算员和检查员量身定制的离线优先专业电气工程助手。严格按照美国国家电气规范（**NEC 2023 & 2026**）标准构建，AmpForge 通过高对比度工业蓝图界面和交互式截面导管排布画布，消除了繁琐的查表和键盘 clutter。

---

## 🌟 核心功能

1. **确定性 NEC 第 9 章引擎**：混合导体截面填充率（3 根或以上导线为 40%，2 根为 31%，1 根为 53%）的精确计算，参考表 1、表 4、表 5、表 8 和附录 C。
2. **实时卡阻比（Jam-Ratio）危险警报**：立即检测并标记线槽卡阻比（$D/d$ 在 2.8 到 3.2 之间）。
3. **环境温度与束线降容**：根据 NEC 表 310.15 进行温度和束线校正系数计算。
4. **精密馈线电压降计算器**：利用第 9 章表 9 针对 PVC、EMT 和刚性钢线槽中铜和铝导体的精确阻抗参数（$R\cos\theta + X\sin\theta$），进行单相和三相 AC/DC 电压降计算。
5. **交互式导管排布画布 (`Canvas`)**：线槽壁内 THHN/XHHW 导线圆的按比例截面渲染。
6. **原生 Android 超能力**：用于一键检查导管填充的快速设置磁贴（Quick Settings Tile）以及显示固定线槽状态的 Glance 主屏幕小组件。
7. **双阶梯商业化与隐私**：
   - **免费版**：100% 离线可用，无登录墙，无广告，完整的 NEC 导管与电压降计算器。
   - **Pro 版**：Firebase AI Logic 配电盘明细表提取、客户/检查员专属 PDF 报表以及安全的多设备 Cloud Firestore 同步。

---

## 📋 NEC 规范涵盖摘要

| NEC 章节 / 表 | 范围与工程标准 |
|--------------------|--------------------------------|
| **第 9 章 表 1** | 填充导体的导管和管材截面的最大百分比（1 根 53%，2 根 31%，3 根及以上 40%）。 |
| **第 9 章 表 4** | EMT、IMC、RMC 和 PVC 线槽的尺寸及填充百分比。 |
| **第 9 章 表 5** | 绝缘导体和固定装置导线尺寸（THHN、THWN-2、XHHW-2）。 |
| **第 9 章 表 8** | 导体特性（裸铜/铝及涂层铜/铝在 75°C 下的直流电阻）。 |
| **第 9 章 表 9** | 线槽中 600V 电缆的交流电阻和电抗。 |
| **表 310.15(C)(1)** | 线槽或电缆中超过三根载流导体的调整系数。 |

---

## 🛠️ 构建与贡献命令

AmpForge 基于 **Kotlin、Jetpack Compose、Material 3 和 Room** 构建，目标 SDK 为 `compileSdk 35` 和 `minSdk 26`。

- **运行 JVM 单元测试与 Robolectric 测试**：
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **构建 FOSS 调试版 APK**：
  ```bash
  ./gradlew assembleFossDebug
  ```
- **构建 Google Play 发布版 AAB**：
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 隐私保障

AmpForge 要求**零敏感运行时权限**。所有本地导管计算和 Room 数据库工作表均严格保留在您的设备本地。云端备份和 Firebase AI 功能在设置中完全采用自愿加入（Opt-in）机制。

---

## 📄 许可证

采用 **Apache License 2.0** 许可证授权。Copyright © 2026 Northfield Software LTD. 详见 [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE)。
