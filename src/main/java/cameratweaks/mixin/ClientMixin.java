package cameratweaks.mixin;

import cameratweaks.Freecam;
import cameratweaks.Freelook;
import cameratweaks.Keybinds;
import cameratweaks.ThirdPerson;
import cameratweaks.config.Config;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

import static cameratweaks.Util.client;

@Mixin(Minecraft.class)
public class ClientMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void tick(boolean tick, CallbackInfo ci) {
        Freecam.update(client.getDeltaTracker().getRealtimeDeltaTicks());
    }

    @WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z", ordinal = 0))
    private boolean preventPerspectiveChange(KeyMapping instance, Operation<Boolean> original) {
        return !Keybinds.freecam.enabled() && original.call(instance);
    }

    @WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;setCameraType(Lnet/minecraft/client/CameraType;)V"))
    private void cyclePerspective(Options instance, CameraType cameraType, Operation<Void> original) {
        if (ThirdPerson.current == Config.get().thirdPersons.get(0)) ThirdPerson.setCurrent(Config.get().thirdPersons.get(1));
        else if (ThirdPerson.current == Config.get().thirdPersons.get(1)) ThirdPerson.setCurrent(null);
        else ThirdPerson.setCurrent(Config.get().thirdPersons.get(0));
    }

    @WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z", ordinal = 0),
            slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;keyHotbarSlots:[Lnet/minecraft/client/KeyMapping;", opcode = Opcodes.GETFIELD)))
    private boolean activateCamera(KeyMapping instance, Operation<Boolean> original) {
        if (!original.call(instance)) return false;
        int slot = Arrays.asList(client.options.keyHotbarSlots).indexOf(instance);
        if (Keybinds.freecam.isDown()) {
            Freecam.loadCamera(slot);
            Keybinds.freecam.setUsed();
        } else if (Keybinds.saveFreecam.isDown()) {
            Freecam.saveCamera(slot);
            Keybinds.saveFreecam.setUsed();
        } else return true;
        return false;
    }

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("HEAD"))
    private void onDisconnect(CallbackInfo ci) {
        Freecam.reset();
    }

    @Inject(method = {"startUseItem", "pickBlockOrEntity"}, at = @At("HEAD"))
    private void doItemUse(CallbackInfo ci) {
        Freelook.pause();
    }

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void doAttack(CallbackInfoReturnable<Boolean> cir) {
        Freelook.pause();
    }
}
