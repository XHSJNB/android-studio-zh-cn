# -*- coding: utf-8 -*-
"""把语言包资源 + 插件元数据打成一个可安装的 IntelliJ 平台插件 jar。

用法: python build_plugin.py
输出: dist/android-studio-zh-cn-1.0.0.jar
"""
import os
import zipfile

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC_JAR = os.path.join(ROOT, "plugin", "lib", "zh.262.jar")
META = os.path.join(ROOT, "plugin", "META-INF")
OUT = os.path.join(ROOT, "dist", "android-studio-zh-cn-1.0.0.jar")


def matches_cjk(name: str) -> bool:
    """判断文件名是否包含中日韩字符（保留给后续资源筛选使用）。"""
    return any("\u4e00" <= ch <= "\u9fff" for ch in name)


def main() -> None:
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    if os.path.exists(OUT):
        os.remove(OUT)

    entries = 0
    skipped = 0
    with zipfile.ZipFile(SRC_JAR) as zin, zipfile.ZipFile(
        OUT, "w", zipfile.ZIP_DEFLATED, compresslevel=9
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

        for fname in ("plugin.xml", "pluginIcon.png", "pluginIcon@2x.png"):
            path = os.path.join(META, fname)
            with open(path, "rb") as fh:
                zout.writestr("META-INF/" + fname, fh.read())

    size = os.path.getsize(OUT)
    print(f"资源条目: {entries}  跳过 META-INF: {skipped}")
    print(f"输出: {OUT}  ({size/1024/1024:.2f} MB)")


if __name__ == "__main__":
    main()
