package com.mobnamehider.mixin;
import com.mobnamehider.config.Config;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void mobnamehider$hideLabel(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Config cfg = Config.get();
        if (!cfg.enabled || cfg.hidden.isEmpty() || !(entity instanceof LivingEntity living)) return;
        if (!(living instanceof PlayerEntity) && !living.hasCustomName()) return;
        Text display = living.getDisplayName();
        String raw = display == null ? "" : display.getString();
        if (cfg.coveredBy(raw) != null) cir.setReturnValue(false);
    }
}
