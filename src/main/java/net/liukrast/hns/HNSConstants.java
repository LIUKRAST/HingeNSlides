package net.liukrast.hns;

import net.minecraft.resources.ResourceLocation;

public final class HNSConstants {
    public static final String MOD_ID = "hinge_n_slides";

    private HNSConstants() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
