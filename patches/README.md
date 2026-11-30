# 设计器汉化补丁（常量池改写）

Android Studio 的设计器（Designer / Preview 面板）里有大量文字不在 `messages/*.properties`，而是硬编码在
`plugins/android/lib/android.jar`、`plugins/design-tools/lib/design-tools.jar` 的 class 常量池里。
普通语言包插件覆盖不到，只能直接改 jar。

本目录给出可复现的脚本与源码。**每一步都会先备份原 jar（*.orig）**。

## 前置

- Android Studio 装在 `C:\Program Files\Android\Android Studio`（其他路径自行改脚本）
- `jbr\bin\javac.exe`、`jbr\bin\java.exe` 可用（AS 自带 JDK）
- Python 3
- 写安装目录需要管理员权限；执行前必须退出 Android Studio

## 步骤

1. 备份并提取待改 jar

```powershell
$AS = 'C:\Program Files\Android\Android Studio'
Copy-Item "$AS\plugins\android\lib\android.jar" "$AS\plugins\android\lib\android.jar.orig" -Force
Copy-Item "$AS\plugins\design-tools\lib\design-tools.jar" "$AS\plugins\design-tools\lib\design-tools.jar.orig" -Force
```

2. 编译汉化辅助类（`NameLocalizer`、`FractionBoost`），classpath 指向待改 jar

```powershell
& "$AS\jbr\bin\javac.exe" -encoding UTF-8 -cp "$AS\plugins\android\lib\android.jar" `
  -d work\classes NameLocalizer.java FractionBoost.java
```

3. 用 `Transform6.java` / `Transform7.java`（依赖 AS 自带的 `lib\intellij.libraries.asm.jar`）把以下调用点替换成
   `NameLocalizer`：

   - `com.android.tools.property.panel.impl.ui.PropertiesPage#addCustomEditor`：`PropertyItem.getName()` → `displayP()`
   - `com.android.tools.property.panel.impl.table.DefaultNameComponent#setUpItem`：`PTableItem.getName()` → `display()`
   - `com.android.tools.property.panel.impl.table.DefaultPTableCellRenderer`：`getName()` → `display()`
   - `com.android.tools.property.ptable.ColumnFraction#getValue` 的 `freturn` 前插入 `FractionBoost.boost()`

   然后把 `work\classes` 里的两个辅助类写回 jar（同名条目要"跳过旧条目、末尾追加"，否则会重复 entry）。

4. 约束面板行名（`起始 → 起始端` 等）在 `design-tools.jar` 的
   `com.android.tools.idea.uibuilder.handlers.constraint.WidgetItemKt` 常量池：

```powershell
python patch_constraint2.py <design-tools.jar> <输出.jar>
```

注意：必须用 `patch_constraint2.py`（顺序复制常量池全部条目）。早期 `patch_constraint.py` 只回抄 UTF8 条目，
会产生 `Bad tag (0)` 的坏 jar。

5. 关掉 IDE 再替换，重启

```powershell
Get-Process studio64 | Stop-Process
Copy-Item work\android-patched.jar "$AS\plugins\android\lib\android.jar" -Force
Copy-Item work\design-tools-patched.jar "$AS\plugins\design-tools\lib\design-tools.jar" -Force
```

## 已知坑

- 字符串替换必须精确匹配，做子串替换会污染 `propertyRotationX`、`getRotationX` 这类标识符。
- 改组件面板 `layout_palette.xml` 时，自闭合条目要把 `title` 插在 `/>` 之前，否则整份 XML 失效、面板空白。
- 替换 jar 前 IDE 必须完全退出，否则文件被占用。
- 替换 `design-tools.jar` 会触发 Gradle 重新 Sync（1–8 分钟），属正常现象。
- 验证效果时别按 `Shift+F12`，它会重置工具窗布局（属性面板宽度回 310）。
