package cameratweaks;

import cameratweaks.config.Config;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static cameratweaks.Util.client;

public class Keybinds {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("cameratweaks", "cameratweaks"));

    public static final BetterKeybind freecam = new BetterKeybind("freecam", InputConstants.KEY_H)
            .toggle().onPress(Freecam::enable, Freecam::disable);

    public static final BetterKeybind saveFreecam = new BetterKeybind("freecam.save", InputConstants.KEY_J);

    public static final BetterKeybind playerMovement = new BetterKeybind("freecam.movement", InputConstants.KEY_J)
            .toggle().onPress(Freecam::playerMovement, Freecam::cameraMovement);

    public static final BetterKeybind zoom = new BetterKeybind("zoom", InputConstants.KEY_C).onPress(Zoom::start, Zoom::stop);

    public static final BetterKeybind thirdPersonModifier = new BetterKeybind("thirdPersonModifier", 0);

    public static final BetterKeybind freelook = new BetterKeybind("freelook", 0)
            .toggle().onPress(Freelook::start, Freelook::stop);

    public static void init() {
        new BetterKeybind("freelook.hold", 0)
                .onPress(() -> freelook.setEnabled(true), () -> freelook.setEnabled(false)).condition(()->Freelook.state != Freelook.State.THIRD_PERSON);
        configToggle("fullbright", InputConstants.KEY_Y, () -> Config.get().fullbright, value -> Config.get().fullbright = value);
        configToggle("disableFog", 0, () -> Config.get().disableFog, value -> Config.get().disableFog = value);
    }

    private static void configToggle(String translationKey, int keyCode, BooleanSupplier getter, Consumer<Boolean> setter) {
        new BetterKeybind(translationKey, keyCode) {
            @Override
            public boolean enabled() {
                return getter.getAsBoolean();
            }

            @Override
            public void setEnabled(boolean enabled) {
                setter.accept(enabled);
                Config.HANDLER.save();
            }
        }.toggle();
    }

    public static class BetterKeybind extends KeyMapping {
        private Runnable press = ()->{};
        private Runnable release = ()->{};
        private boolean toggle = false;
        private Supplier<Boolean> condition = ()->true;
        private boolean enabled = false;
        private boolean used = false;

        private BetterKeybind(String translationKey, int keyCode) {
            super("key.cameratweaks." + translationKey, keyCode, CATEGORY);
            KeyMappingHelper.registerKeyMapping(this);
        }
        
        public BetterKeybind onPress(Runnable press, Runnable release) {
            this.press = press;
            this.release = release;
            return this;
        }
        
        public BetterKeybind toggle() {
            this.toggle = true;
            return this;
        }
        
        public BetterKeybind condition(Supplier<Boolean> condition) {
            this.condition = condition;
            return this;
        }

        @Override
        public void setDown(boolean pressed) {
            if(condition.get()) {
                if (toggle) {
                    if (!pressed && isDown()) {
                        if (used) used = false;
                        else {
                            setEnabled(!enabled());
                            client.player.sendOverlayMessage(Component.translatable(getName().substring(4) + (enabled() ? ".on" : ".off")));
                        }
                    }
                } else setEnabled(pressed);
            }
            super.setDown(pressed);
        }

        public boolean enabled() {
            return this.enabled;
        }

        public void setEnabled(boolean enabled) {
            if (enabled == this.enabled) return;
            this.enabled = enabled;
            if (enabled) press.run();
            else release.run();
        }

        public void setUsed() {
            used = true;
            KeyMapping.forAllKeyMappings(KeyMappingHelper.getBoundKeyOf(this), KeyMapping -> {
                if(KeyMapping instanceof BetterKeybind betterKeybind) betterKeybind.used = true;
            });
        }
    }
}
