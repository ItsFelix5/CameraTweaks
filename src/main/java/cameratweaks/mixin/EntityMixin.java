package cameratweaks.mixin;

import cameratweaks.Freecam;
import cameratweaks.Freelook;
import cameratweaks.Keybinds;
import cameratweaks.Util;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import static cameratweaks.Util.client;
import static cameratweaks.Util.input;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    public abstract @Nullable LivingEntity getControllingPassenger();

    @Shadow
    public abstract void setYRot(float f);

    @WrapMethod(method = "turn")
    private void changeLookDirection(double cursorDeltaX, double cursorDeltaY, Operation<Void> original) {
        if (!((Object) this instanceof LocalPlayer player))
            original.call(cursorDeltaX, cursorDeltaY);
        else if (Keybinds.freecam.enabled() && !Keybinds.playerMovement.enabled())
            Freecam.turn(cursorDeltaX, cursorDeltaY);
        else if (Freelook.state == Freelook.State.FREELOOKING || Freelook.state == Freelook.State.THIRD_PERSON) {
            Freelook.turn(cursorDeltaX, cursorDeltaY);
            if (Freelook.state != Freelook.State.THIRD_PERSON) return;
            if (player.isFallFlying()) original.call(cursorDeltaX, cursorDeltaY);
            else {
                Freelook.pitch = Math.clamp(Freelook.pitch, -90, 90);
                if (Util.isMoving()) player.setXRot(Freelook.pitch * (input.keyPresses.backward() ? -1 : 1));
            }
        } else {
            original.call(cursorDeltaX, cursorDeltaY);
            if (Freelook.state == Freelook.State.ANIMATING) Freelook.animate(client.getCameraEntity());
        }
    }

    @WrapOperation(method = "moveRelative", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getInputVector(Lnet/minecraft/world/phys/Vec3;FF)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 movementInputToVelocity(Vec3 movementInput, float speed, float yaw, Operation<Vec3> original) {
        boolean isFree = Freelook.state == Freelook.State.THIRD_PERSON && (this.getControllingPassenger() instanceof LocalPlayer || (Object) this instanceof LocalPlayer);
        if (!isFree) return original.call(movementInput, speed, yaw);
        Vec3 rotated = original.call(movementInput, speed, Freelook.yaw);
        if (rotated.horizontalDistanceSqr() > 0) setYRot((float) Math.toDegrees(Math.atan2(rotated.z, rotated.x)) - 90);
        return rotated;
    }
}
