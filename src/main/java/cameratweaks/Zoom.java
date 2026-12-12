package cameratweaks;

import cameratweaks.config.Config;
import cameratweaks.config.TransitionType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import static cameratweaks.Util.client;

public class Zoom {
    private static final Util.Lerped initial = new Util.Lerped();
    private static final Util.Lerped scroll = new Util.Lerped();
    private static int zoom = Config.get().defaultZoom;

    private static TransitionType transition() {
        return Keybinds.zoom.enabled() ? Config.get().zoomTransition : Config.get().zoomTransition.opposite();
    }

    public static void start() {
        if (!Config.get().rememberZoom) zoom = Config.get().defaultZoom;
        scroll.tick(zoom / 100F);
        if (Config.get().cinematicZoom) client.options.smoothCamera = true;
        if (transition().hasInverse()) initial.modify(transition()::inverse);
    }

    public static void stop() {
        if (Config.get().cinematicZoom) client.options.smoothCamera = false;
        if (transition().hasInverse()) initial.modify(transition()::inverse);
    }

    public static void zoom(boolean in) {
        zoom = Math.clamp(zoom + (in ? 1 : -1) * Math.max(1, zoom / 3), 1, 100);
        client.player.sendOverlayMessage(Component.translatable("cameratweaks.zoom.set", zoom));
    }

    public static void tick() {
        boolean zooming = Keybinds.zoom.enabled();
        initial.approach(zooming ? 1F : 0F, zooming ? Config.get().zoomInSpeed * 3F : Config.get().zoomOutSpeed * 3F);
        scroll.approach(zoom / 100F, Config.get().zoomScrollSpeed * 3F);
    }

    public static float zoomDivisor(float tickDelta) {
        return Mth.lerp(scroll.get(tickDelta), 0F, 100F) * transition().apply(initial.get(tickDelta)) + 1F;
    }
}
