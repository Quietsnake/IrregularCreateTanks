package com.irregulartanks.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client-side fix for Create's fluid tank lid sprites. The
 * {@code fluid_tank_top_connected} and {@code fluid_tank_inner_connected}
 * textures ship with incomplete lid coverage; after the sprite is loaded
 * this mixin copies the existing lid tiles into the missing quadrants so
 * the lids render fully.
 */
@Mixin(SpriteContents.class)
class TankSpriteMixin {

    private static final String NAMESPACE = "create";
    private static final String TOP_CONNECTED = "block/fluid_tank_top_connected";
    private static final String INNER_CONNECTED = "block/fluid_tank_inner_connected";

    @Inject(method = "<init>", at = @At("RETURN"))
    private void irregularTanks$completeLids(ResourceLocation name, FrameSize frame,
                                             NativeImage image, ResourceMetadata metadata, CallbackInfo ci) {
        if (!name.getNamespace().equals(NAMESPACE)) {
            return;
        }
        if (!name.getPath().equals(TOP_CONNECTED) && !name.getPath().equals(INNER_CONNECTED)) {
            return;
        }
        if (image.getWidth() != image.getHeight() || image.getWidth() % 8 != 0) {
            return;
        }
        int tile = image.getWidth() / 4;
        int half = tile / 2;
        int last = 3 * tile;
        for (int y = 0; y < last; y += tile) {
            if (image.getPixelRGBA(half, y + half) >>> 24 != 0) {
                continue;
            }
            image.copyRect(image, tile, y, 0, y, half, tile, false, false);
            image.copyRect(image, last + half, y, half, y, half, tile, false, false);
        }
        for (int x = tile; x <= last; x += tile) {
            if (image.getPixelRGBA(x + half, last + half) >>> 24 != 0) {
                continue;
            }
            image.copyRect(image, x, 0, x, last, tile, half, false, false);
            image.copyRect(image, x, last - half, x, last + half, tile, half, false, false);
        }
    }
}