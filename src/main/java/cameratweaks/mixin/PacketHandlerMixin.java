package cameratweaks.mixin;

import cameratweaks.Keybinds;
import cameratweaks.config.Config;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static cameratweaks.Util.client;

@Mixin(ClientPacketListener.class)
public class PacketHandlerMixin {
    @Inject(method = "handleRespawn", at = @At("HEAD"))
    private void onPlayerRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
        if (!client.isSameThread()) return;
        Keybinds.freecam.setEnabled(false);
    }

    @Inject(method = "handleSetHealth", at = @At("HEAD"))
    private void onHealth(ClientboundSetHealthPacket packet, CallbackInfo ci) {
        if (!client.isSameThread() || client.player == null) return;
        if (Config.get().disableFreecamOnDamage && packet.getHealth() < client.player.getHealth()) Keybinds.freecam.setEnabled(false);
    }
}
