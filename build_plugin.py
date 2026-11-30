# -*- coding: utf-8 -*-
"""把语言包资源 + 插件元数据打成一个可安装的 IntelliJ 平台插件 jar。

用法: python build_plugin.py
输出: dist/android-studio-zh-cn-<版本>.jar（版本取自 plugin.xml）
"""
import os
import re
import zipfile

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC_JAR = os.path.join(ROOT, "plugin", "lib", "zh.262.jar")
META = os.path.join(ROOT, "plugin", "META-INF")

# 必须一并打进 META-INF 的元数据与图标（svg 优先，IDE 会用它渲染插件列表图标）
META_FILES = (
    "plugin.xml",
    "pluginIcon.svg",
    "pluginIcon_dark.svg",
    "pluginIcon.png",
)


def plugin_version() -> str:
    with open(os.path.join(META, "plugin.xml"), encoding="utf-8") as fh:
        text = fh.read()
    m = re.search(r"<version>(.*?)</version>", text)
    if not m:
        raise SystemExit("plugin.xml 里没有 <version>")
    return m.group(1).strip()


def main() -> None:
    version = plugin_version()
    out = os.path.join(ROOT, "dist", f"android-studio-zh-cn-{version}.jar")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    if os.path.exists(out):
        os.remove(out)

    entries = 0
    skipped = 0
    with zipfile.ZipFile(SRC_JAR) as zin, zipfile.ZipFile(
        out, "w", zipfile.ZIP_DEFLATED, compresslevel=9
    ) as zout:
        for item in zin.infolist():
            if item.filename.upper().startswith("META-INF/"):
                skipped += 1
                continue
            data = zin.read(item.filename)
            info = zipfile.ZipInfo(item.filename, date_time=item.date_time)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            zout.writestr(info, data)
            entries += 1

        for fname in META_FILES:
            path = os.path.join(META, fname)
            if not os.path.exists(path):
                raise SystemExit(f"缺少元数据文件: {path}")
            with open(path, "rb") as fh:
                zout.writestr("META-INF/" + fname, fh.read())

    size = os.path.getsize(out)
    print(f"资源条目: {entries}  跳过 META-INF: {skipped}")
    print(f"输出: {out}  ({size/1024/1024:.2f} MB)")


if __name__ == "__main__":
    main()
