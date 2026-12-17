package net.liukrast.hns.util;

import net.minecraft.util.Mth;

public final class AMth {
    private AMth() {}

    public static float sec(float x, float from, float to) {
        return Mth.clamp((x - from) / (to - from), 0, 1);
    }

    public static float sinIO(float x) {
        return (1 - Mth.cos(x * Mth.PI)) / 2;
    }

    public static float polO(float x, int power) {
        return 1 - (float) Math.pow(1 - x, power);
    }

    public static float bouO(float x, float bounciness, int bounces) {
        float time = Mth.clamp(x, 0, 1);
        if (time >= 1) return 1;

        float decay = Mth.clamp(bounciness, 0, 0.99f);
        if (decay == 0 || bounces <= 0) return time * time;

        float total = 1;
        float width = decay;
        for (int i = 0; i < bounces; i++) {
            total += 2 * width;
            width *= decay;
        }

        float left = time * total;
        if (left < 1) return left * left;
        left -= 1;

        width = decay;
        for (int i = 0; i < bounces; i++) {
            float duration = 2 * width;
            if (left < duration) {
                float centered = left / width - 1;
                return 1 - width * width * (1 - centered * centered);
            }
            left -= duration;
            width *= decay;
        }
        return 1;
    }
}
