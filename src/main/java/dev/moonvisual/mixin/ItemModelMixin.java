package dev.moonvisual.mixin;

import dev.moonvisual.MoonVisualClient;
import java.util.function.Function;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemModelManager.class)
public class ItemModelMixin {
    // require = 0: if the call changes, the game still starts and only sword skins stay off.
    @SuppressWarnings("unchecked")
    @Redirect(require = 0,
            method = "update(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;I)V",
            at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
    private Object moonvisual$skin(Function<Object, Object> getter, Object id, ItemRenderState state, ItemStack stack,
                                   ModelTransformationMode mode, World world, LivingEntity entity, int seed) {
        return getter.apply(MoonVisualClient.MODULES.swordSkins.model(id, stack));
    }
}
