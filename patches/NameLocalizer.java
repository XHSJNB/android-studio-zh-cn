package com.android.tools.property.panel.impl.table;

import com.android.tools.property.panel.api.PropertyItem;
import com.android.tools.property.ptable.PTableItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 属性名显示为“中文（英文名）”。 */
public final class NameLocalizer {
    private static final Map<String, String> CN = new HashMap<>();
    private static final Map<String, String> TOKEN = new HashMap<>();

    static {
        // 整名精确映射（优先使用）
        put("id", "标识");
        put("text", "文字");
        put("hint", "提示文字");
        put("textSize", "文字大小");
        put("textColor", "文字颜色");
        put("textStyle", "文字样式");
        put("textAppearance", "文字外观");
        put("fontFamily", "字体");
        put("gravity", "对齐方式");
        put("layout_width", "宽度");
        put("layout_height", "高度");
        put("layout_weight", "布局权重");
        put("layout_gravity", "布局对齐");
        put("layout_margin", "外边距");
        put("layout_marginLeft", "左边距");
        put("layout_marginRight", "右边距");
        put("layout_marginTop", "上边距");
        put("layout_marginBottom", "下边距");
        put("layout_marginStart", "起始边距");
        put("layout_marginEnd", "结束边距");
        put("layout_marginHorizontal", "水平外边距");
        put("layout_marginVertical", "垂直外边距");
        put("padding", "内边距");
        put("paddingLeft", "左内边距");
        put("paddingRight", "右内边距");
        put("paddingTop", "上内边距");
        put("paddingBottom", "下内边距");
        put("paddingStart", "起始内边距");
        put("paddingEnd", "结束内边距");
        put("paddingHorizontal", "水平内边距");
        put("paddingVertical", "垂直内边距");
        put("background", "背景");
        put("backgroundTint", "背景着色");
        put("visibility", "可见性");
        put("alpha", "透明度");
        put("rotation", "旋转");
        put("rotationX", "X 轴旋转");
        put("rotationY", "Y 轴旋转");
        put("rotationZ", "Z 轴旋转");
        put("scaleX", "X 缩放");
        put("scaleY", "Y 缩放");
        put("translationX", "X 位移");
        put("translationY", "Y 位移");
        put("translationZ", "Z 位移");
        put("elevation", "阴影高度");
        put("minWidth", "最小宽度");
        put("minHeight", "最小高度");
        put("maxWidth", "最大宽度");
        put("maxHeight", "最大高度");
        put("enabled", "启用");
        put("clickable", "可点击");
        put("focusable", "可获得焦点");
        put("checked", "选中");
        put("src", "图片来源");
        put("srcCompat", "图片来源(兼容)");
        put("scaleType", "缩放方式");
        put("contentDescription", "内容描述");
        put("inputType", "输入类型");
        put("maxLength", "最大长度");
        put("lines", "行数");
        put("maxLines", "最大行数");
        put("minLines", "最小行数");
        put("singleLine", "单行");
        put("orientation", "排列方向");
        put("weightSum", "权重总和");
        put("tint", "着色");
        put("imageTint", "图片着色");
        put("progress", "进度");
        put("max", "最大值");
        put("checkedButton", "选中项");
        put("tag", "标签");
        put("style", "样式");
        put("theme", "主题");
        put("divider", "分隔线");
        put("itemIconTint", "图标着色");
        put("itemTextColor", "文字颜色");
        put("layout_constraintHorizontal_bias", "水平偏移比例");
        put("layout_constraintVertical_bias", "垂直偏移比例");
        put("layout_constraintDimensionRatio", "尺寸比例");
        put("layout_constraintHorizontal_weight", "水平权重");
        put("layout_constraintVertical_weight", "垂直权重");
        put("showText", "显示文字");
        put("splitTrack", "分割轨道");
        put("textOn", "开启时文字");
        put("textOff", "关闭时文字");
        put("thumb", "滑块");
        put("thumbTint", "滑块着色");
        put("track", "轨道");
        put("trackTint", "轨道着色");

        // 词素映射（用于组合词，如 switchTextAppearance）
        tok("switch", "开关");
        tok("text", "文字");
        tok("appearance", "外观");
        tok("min", "最小");
        tok("max", "最大");
        tok("width", "宽度");
        tok("height", "高度");
        tok("padding", "内边距");
        tok("margin", "外边距");
        tok("thumb", "滑块");
        tok("tint", "着色");
        tok("track", "轨道");
        tok("show", "显示");
        tok("split", "分割");
        tok("color", "颜色");
        tok("size", "大小");
        tok("style", "样式");
        tok("background", "背景");
        tok("image", "图片");
        tok("icon", "图标");
        tok("drawable", "图形");
        tok("checked", "选中");
        tok("enabled", "启用");
        tok("alpha", "透明度");
        tok("rotation", "旋转");
        tok("scale", "缩放");
        tok("translation", "位移");
        tok("elevation", "阴影高度");
        tok("gravity", "对齐");
        tok("layout", "布局");
        tok("constraint", "约束");
        tok("horizontal", "水平");
        tok("vertical", "垂直");
        tok("bias", "偏移");
        tok("ratio", "比例");
        tok("weight", "权重");
        tok("start", "起始");
        tok("end", "结束");
        tok("top", "顶部");
        tok("bottom", "底部");
        tok("left", "左");
        tok("right", "右");
        tok("center", "居中");
        tok("baseline", "基线");
        tok("parent", "父容器");
        tok("guide", "参考线");
        tok("barrier", "屏障");
        tok("chain", "链");
        tok("dimension", "尺寸");
        tok("font", "字体");
        tok("family", "字族");
        tok("hint", "提示");
        tok("input", "输入");
        tok("type", "类型");
        tok("line", "行");
        tok("lines", "行数");
        tok("spacing", "间距");
        tok("letter", "字距");
        tok("shadow", "阴影");
        tok("radius", "圆角");
        tok("stroke", "描边");
        tok("corner", "圆角");
        tok("progress", "进度");
        tok("indeterminate", "不确定");
        tok("button", "按钮");
        tok("item", "条目");
        tok("items", "条目");
        tok("menu", "菜单");
        tok("navigation", "导航");
        tok("toolbar", "工具栏");
        tok("title", "标题");
        tok("subtitle", "副标题");
        tok("content", "内容");
        tok("description", "描述");
        tok("src", "来源");
        tok("compat", "兼容");
        tok("adjust", "调整");
        tok("view", "视图");
        tok("bounds", "边界");
        tok("preserve", "保持");
        tok("aspect", "比例");
        tok("crop", "裁剪");
        tok("rotate", "旋转");
        tok("animation", "动画");
        tok("duration", "时长");
        tok("delay", "延迟");
        tok("transition", "过渡");
        tok("interpolator", "插值器");
        tok("state", "状态");
        tok("list", "列表");
        tok("divider", "分隔线");
        tok("selector", "选择器");
        tok("ripple", "涟漪");
        tok("foreground", "前景");
        tok("border", "边框");
        tok("dash", "虚线");
        tok("gradient", "渐变");
        tok("orientation", "方向");
        tok("mode", "模式");
        tok("repeat", "重复");
        tok("fill", "填充");
        tok("fit", "适应");
        tok("auto", "自动");
        tok("request", "请求");
        tok("focus", "焦点");
        tok("touch", "触摸");
        tok("sound", "声音");
        tok("haptic", "触感");
        tok("accessibility", "无障碍");
        tok("important", "重要");
        tok("include", "包含");
        tok("exclude", "排除");
        tok("pivot", "轴心");
        tok("distance", "距离");
        tok("on", "开启");
        tok("off", "关闭");
        tok("x", "X");
        tok("y", "Y");
        tok("z", "Z");
    }

    private static void put(String en, String cn) {
        CN.put(en, cn);
    }

    private static void tok(String en, String cn) {
        TOKEN.put(en, cn);
    }

    public static String display(PTableItem item) {
        if (item == null) {
            return "";
        }
        String name;
        try {
            name = item.getName();
        } catch (Throwable t) {
            return "";
        }
        return localize(name);
    }

    public static String displayP(PropertyItem item) {
        return display(item);
    }

    private static String localize(String name) {
        if (name == null) {
            return "";
        }
        String cn = CN.get(name);
        if (cn == null) {
            cn = compose(name);
        }
        if (cn == null) {
            return name;
        }
        return cn + "(" + name + ")";
    }

    /** 按词素拼中文；有任何词素不认识就返回 null。 */
    private static String compose(String name) {
        List<String> parts = split(name);
        if (parts == null || parts.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            String t = TOKEN.get(p.toLowerCase());
            if (t == null) {
                return null;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(t);
        }
        return sb.toString();
    }

    /** 把 switchTextAppearance / layout_margin 这类名字切成词素。 */
    private static List<String> split(String name) {
        List<String> out = new ArrayList<>();
        for (String seg : name.split("[_:]")) {
            if (seg.isEmpty()) {
                continue;
            }
            int start = 0;
            for (int i = 1; i < seg.length(); i++) {
                char c = seg.charAt(i);
                if (Character.isUpperCase(c) && (Character.isLowerCase(seg.charAt(i - 1)) || Character.isDigit(seg.charAt(i - 1)))) {
                    out.add(seg.substring(start, i));
                    start = i;
                } else if (Character.isDigit(c) && !Character.isDigit(seg.charAt(i - 1))) {
                    out.add(seg.substring(start, i));
                    start = i;
                }
            }
            out.add(seg.substring(start));
        }
        return out;
    }

    private NameLocalizer() {
    }
}

