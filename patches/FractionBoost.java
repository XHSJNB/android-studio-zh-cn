package com.android.tools.property.ptable;

/** 放大属性名字列所占比例，让“中文（英文）”完整显示。 */
public final class FractionBoost {
    public static float boost(float v) {
        float r = v * 1.3f;
        if (r > 0.52f) {
            r = 0.52f;
        }
        if (r < 0.3f) {
            r = 0.3f;
        }
        return r;
    }

    private FractionBoost() {
    }
}



