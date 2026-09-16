// B O A T
package cameratweaks.mixin;

import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItems.class)
public class FirstPersonHandsAndItemsMixin {
    @Shadow private float mainHandHeight;
    @Shadow private float offHandHeight;

    @Shadow private ItemStack mainHandItem;
    @Shadow private ItemStack offHandItem;

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"))
    private void updateHeldItems(LocalPlayer player, CallbackInfo ci) {
        if (!player.isHandsBusy()) return;

        ItemStack mainStack = player.getMainHandItem();
        if (mainStack != ItemStack.EMPTY) {
            float g = this.mainHandItem != mainStack ? 0.0F : 1.0F;
            this.mainHandHeight += Mth.clamp(g - this.mainHandHeight, -0.4F, 0.4F) + 0.4F;
        }

        ItemStack offStack = player.getOffhandItem();
        if (offStack != ItemStack.EMPTY) {
            float h = this.offHandItem != offStack ? 0.0F : 1.0F;
            this.offHandHeight += Mth.clamp(h - this.offHandHeight, -0.4F, 0.4F) + 0.4F;
        }
    }
}
