package cameratweaks.mixin;

import cameratweaks.Freelook;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Constants;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void rotateHand(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci) {
        if (Freelook.state.active()) {
            poseStack.rotate(new Quaternionf().rotationAxis((Freelook.yaw - state.viewYRot) * Constants.DEG_TO_RAD,
                    new Vector3f(0f, 1f, 0f).rotateX(Freelook.pitch * Constants.DEG_TO_RAD)));
            poseStack.rotate(new Quaternionf().rotationX((Freelook.pitch - state.viewXRot) * Constants.DEG_TO_RAD));
        }
    }
}
