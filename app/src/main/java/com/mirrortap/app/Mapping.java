package com.mirrortap.app;

/**
 * 上下屏映射的唯一实现，服务和校准界面共用，保证「预览」和「实际落点」永远一致。
 *
 * 坐标一律用 0~1 的比例（y / 屏幕高度）。
 * 输入/输出区域由调用方显式给出：上半区从「状态栏下沿」开始算，状态栏不参与比例。
 */
public final class Mapping {

    private Mapping() {
    }

    /**
     * @param y          输入点（0~1，整屏坐标）
     * @param inTop      输入半区的顶（0~1）
     * @param inBottom   输入半区的底（0~1）
     * @param outTop     输出半区的顶（0~1）
     * @param outBottom  输出半区的底（0~1）
     * @param split      分隔线（0~1）
     * @param offsetMode true = 同样相对位置；false = 对称镜像
     * @param gain       输出半区的缩放（1.0 为原样）
     * @param offset     整体偏移（0~1，正数往下）
     * @return 落点（0~1）
     */
    public static float map(float y, float inTop, float inBottom, float outTop, float outBottom,
                            float split, boolean offsetMode, float gain, float offset) {
        float base;
        if (offsetMode) {
            float inH = Math.max(0.0001f, inBottom - inTop);
            float outH = Math.max(0.0001f, outBottom - outTop);
            float t = (y - inTop) / inH;
            t = Math.max(0f, Math.min(1f, t));
            base = outTop + t * outH;
        } else {
            base = 2f * split - y;
        }

        float mapped = outTop + (base - outTop) * gain + offset;
        float min = Math.min(outTop, outBottom) + 0.001f;
        float max = Math.max(outTop, outBottom) - 0.001f;
        return Math.max(min, Math.min(max, mapped));
    }

    /** 上半区的顶（状态栏占比），供界面/服务保持一致的几何。 */
    public static float inTopFor(boolean down, float split, float statusPct) {
        return down ? statusPct : split;
    }

    public static float inBottomFor(boolean down, float split) {
        return down ? split : 1f;
    }

    public static float outTopFor(boolean down, float split, float statusPct) {
        return down ? split : statusPct;
    }

    public static float outBottomFor(boolean down, float split) {
        return down ? 1f : split;
    }
}
