package dev.moonvisual.mixin;

import dev.moonvisual.MoonVisualClient;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WeatherMixin {
    @Inject(method = {"getRainGradient", "getThunderGradient"}, at = @At("HEAD"), cancellable = true)
    private void moonvisual$weather(float delta, CallbackInfoReturnable<Float> cir) {
        var module = MoonVisualClient.MODULES.weather;
        if (((World) (Object) this).isClient && module.isEnabled()) cir.setReturnValue(module.rain());
    }
}
