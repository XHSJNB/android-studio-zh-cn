# Android Studio 小花汉化

把 Android Studio 2026.2（Rabbit，build `262.*`）的中文界面补齐到官方语言包没覆盖的地方，并附带把设计器（Designer）
内部文字汉化的补丁脚本。

官方简体语言包最高只到 242，2026.2 装上后会大面积回落英文。本项目以官方 `242.152` 简体包为基础，用官方
`2026.2` 繁体包做"繁转简 + 术语校正"补齐：新增 192 个资源、补齐 7628 个 key、替换 744 处"值为英文"的条目。

![属性面板效果](docs/screenshot.png)

## 两种汉化，两层机制

| 层级 | 内容 | 由谁提供 |
| --- | --- | --- |
| 语言包层 | 菜单、设置、对话框、检查提示、项目同步提示、Gradle 脚本节点等 | 本插件「Android Studio 小花汉化」（纯资源，可正常安装卸载） |
| 设计器层 | 组件面板条目、组件树、属性面板分组与**属性行名**（`宽度(layout_width)`）、约束面板行 | `patches/` 脚本（改写 IDE 自带 jar 的 class 常量池） |

第二层之所以不能放进插件：那些文字硬编码在 `android.jar` / `design-tools.jar` 的 class 常量池里，普通插件
（只挂 classpath 资源）覆盖不到，只能在安装目录里改。脚本会做备份，可随时还原。

## 安装

1. 下载 `dist/android-studio-zh-cn-1.0.1.jar`。
2. Android Studio → `Settings/Preferences` → `Plugins` → 齿轮菜单 → `Install Plugin from Disk…`，选择该 jar，
   重启 IDE。
3. 若之前装过官方中文语言包，请先卸载它（两个插件都声明 `zh-CN`，同时存在会冲突）。
4. 确认语言：`Settings` → `Appearance & Behavior` → `System Settings` → `Language and Region`，选中文。

## 设计器汉化补丁（可选）

在 `patches/` 目录，按 `patches/README.md` 的步骤执行。核心是：

```powershell
# 先关掉 Android Studio
Get-Process studio64 | Stop-Process
# 需要管理员权限写入安装目录
```

补丁内容：

- `NameLocalizer.java`：属性名映射（精确表 + 词素组合表），输出「中文(英文名)」；
- `FractionBoost.java`：把属性名列宽比例由 40% 提到约 52%，让中文名和英文括号同时显示；
- `Transform6.java` / `Transform7.java`：ASM 改写器，负责把 `PropertyItem.getName()` 等调用点替换成汉化方法；
- `patch_constraint2.py`：改写 `WidgetItemKt` 常量池，让约束行显示「起始 → 起始端」等中文；
- `clsutil.py`、`build_final2.py`：常量池解析与重打包工具。

## 目录结构

```
android-studio-zh-cn/
├─ build_plugin.py          # 打包插件（资源 + META-INF → dist/*.jar）
├─ dist/                    # 可安装插件产物
├─ plugin/
│  ├─ META-INF/plugin.xml   # 插件元数据（id / 名称 / 兼容版本 / 语言包声明）
│  ├─ META-INF/pluginIcon*.png
│  └─ lib/zh.262.jar        # 语言包资源（构建输入）
├─ patches/                 # 设计器常量池汉化脚本
└─ docs/                    # 截图等
```

重新打包：

```powershell
python build_plugin.py
```

## 兼容性

- 目标：Android Studio 2026.2（`AI-262.*`），`until-build="262.*"`；IntelliJ IDEA 2026.2 同 build 也可用。
- 升级到 2026.3 后语言包大概率仍能加载，但设计器补丁会失效（class 结构变了），需要重新适配。

## 说明与边界

- 插件内语言包衍生自 JetBrains 官方语言包（Apache-2.0 / 官方插件条款），本项目只做补全与再翻译，非官方发布。
- 少数超长属性名在默认面板宽度下英文部分会被省略号截断，横向拖宽属性面板即可看全。
- `Running Devices` 这类工具窗 id 参与内部注册，强行改名会导致工具窗消失，故保留英文。

## License

MIT（脚本与插件封装部分）；语言包资源版权归 JetBrains 所有，见 `LICENSE`。

