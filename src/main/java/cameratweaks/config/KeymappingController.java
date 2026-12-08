package cameratweaks.config;

import com.mojang.blaze3d.platform.InputConstants;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public record KeymappingController(Option<Integer> option) implements Controller<Integer> {
    @Override
    public Component formatValue() {
        InputConstants.Key key = option.pendingValue() == -1 ? InputConstants.UNKNOWN : InputConstants.Type.KEYBOARD.getOrCreate(option.pendingValue());
        return key.getDisplayName();
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
        return new KeyBindingWidget(this, screen, widgetDimension);
    }

    public static class KeyBindingWidget extends ControllerWidget<KeymappingController> {
        private boolean listening = false;

        public KeyBindingWidget(KeymappingController control, YACLScreen screen, Dimension<Integer> dim) {
            super(control, screen, dim);
        }

        @Override
        protected int getHoveredControlWidth() {
            return getUnhoveredControlWidth();
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (!isMouseOver(event.x(), event.y()) || !isAvailable())
                return false;

            listening = !listening;
            return true;
        }

        @Override
        public boolean keyPressed(@NonNull KeyEvent event) {
            if (listening) {
                listening = false;
                if (!event.isEscape()) control.option().requestSet(event.key());
                return true;
            }
            if (!isFocused() || !isAvailable() || !event.isSelection()) return false;
            listening = true;
            return true;
        }

        @Override
        protected Component getValueText() {
            listening &= isFocused();
            if(listening) return Component.literal("> ")
                    .append(control.formatValue().copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
                    .append(" <")
                    .withStyle(ChatFormatting.YELLOW);
            return control.formatValue();
        }
    }
}
