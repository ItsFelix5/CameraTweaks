package cameratweaks.mixin;

import cameratweaks.*;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Shadow @Final private Minecraft minecraft;

    @WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ScrollWheelHandler;onMouseScroll(DD)Lorg/joml/Vector2i;"))
    private Vector2i onScroll(ScrollWheelHandler instance, double horizontal, double vertical, Operation<Vector2i> original) {
        Vector2i vector2i = original.call(instance, horizontal, vertical);
        if (Keybinds.zoom.enabled()) Zoom.zoom(vector2i.y > 0);
        else if (ThirdPerson.current != null && Keybinds.thirdPersonModifier.enabled()) ThirdPerson.modifyDistance(vector2i.y / 3F);
        else if (Keybinds.freecam.enabled() && !Keybinds.playerMovement.enabled()) minecraft.player.sendOverlayMessage(Component.translatable("cameratweaks.freecam.speed",
                (int) (20 * (Freecam.speed = Mth.clamp(Freecam.speed + (float) vector2i.y * 0.05F, 0.0F, 6F)))));
        else return vector2i;
        return new Vector2i(0, 0);
    }

    @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 0))
    private Object changeSensitivity(OptionInstance<Double> instance, Operation<Double> original) {
        return original.call(instance) * Math.pow(1.0 / Zoom.zoomDivisor(0F), 0.6);
    }
}
