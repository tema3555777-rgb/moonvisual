package dev.moonvisual.mixin;

import dev.moonvisual.MoonVisualClient;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.Properties.class)
public class TimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void moonvisual$time(CallbackInfoReturnable<Long> cir) {
        var module = MoonVisualClient.MODULES.time;
        if (module.isEnabled()) cir.setReturnValue(module.time());
    }
}
