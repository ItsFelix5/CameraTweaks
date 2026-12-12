package cameratweaks.mixin;

import cameratweaks.Keybinds;
import cameratweaks.config.Config;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static cameratweaks.Util.client;

@Mixin(ClientPacketListener.class)
public class PacketHandlerMixin {
    @Inject(method = "handleRespawn", at = @At("HEAD"))
    private void onPlayerRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
        Keybinds.freecam.setEnabled(false);
    }

    @Inject(method = "handleDamageEvent", at = @At("HEAD"))
    private void onDamage(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        if (Config.get().disableFreecamOnDamage && packet.entityId() == client.player.getId()) Keybinds.freecam.setEnabled(false);
    }
}
