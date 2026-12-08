package cameratweaks.mixin;

import cameratweaks.config.Config;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public class LightmapTextureManagerMixin {
    @Shadow
    private boolean needsUpdate;

    @Unique
    private boolean wasFullbright;

    @Unique
    private boolean wasNightVision;

    @Inject(method = "extract", at = @At("HEAD"))
    private void updateOnToggle(CallbackInfo ci) {
        if (wasFullbright == Config.get().fullbright && wasNightVision == Config.get().nightVisionFullbright) return;
        wasFullbright = Config.get().fullbright;
        wasNightVision = Config.get().nightVisionFullbright;
        needsUpdate = true;
    }

    @WrapOperation(method = "extract", at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 0))
    private float updateGamma(Double instance, Operation<Float> original) {
        if (Config.get().fullbright && !Config.get().nightVisionFullbright) return 1250;
        return original.call(instance);
    }

    @WrapOperation(method = "extract", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/LightmapRenderState;nightVisionEffectIntensity:F", opcode = Opcodes.PUTFIELD))
    private void putFloat(LightmapRenderState instance, float value, Operation<Void> original) {
        original.call(instance, Config.get().fullbright && Config.get().nightVisionFullbright?1F:value);
    }
}
