package dev.moonvisual.mixin;

import dev.moonvisual.MoonVisualClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightmapTextureManager.class)
public class LightmapMixin {
    // require = 0: if the call is absent the game still starts, only Full Bright stays off.
    @Redirect(method = "update", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/dimension/DimensionType;ambientLight()F"))
    private float moonvisual$ambient(DimensionType dimension) {
        return MoonVisualClient.MODULES.fullBright.apply(dimension.ambientLight());
    }
}
