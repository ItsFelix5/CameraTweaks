package cameratweaks.mixin;

import cameratweaks.config.ThirdPersonEditor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;
import java.util.function.Function;

@Mixin(value = YACLScreen.class, remap = false)
public abstract class YACLScreenMixin implements Runnable {
    @Shadow private boolean pendingChanges;
    @Shadow protected abstract void onOptionChanged(Option<?> option);

    @Shadow @Final public TabManager tabManager;

    @WrapOperation(method = "onOptionChanged", at = @At(value = "INVOKE", target = "Ldev/isxander/yacl3/api/utils/OptionUtils;consumeOptions(Ldev/isxander/yacl3/api/YetAnotherConfigLib;Ljava/util/function/Function;)V", ordinal = 0))
    private void onOptionChanged(YetAnotherConfigLib yacl, Function<Option<?>, Boolean> func, Operation<Void> original) {
        if(ThirdPersonEditor.listChanged()) pendingChanges = true;
        else if(ThirdPersonEditor.allOptions().noneMatch(func::apply)) original.call(yacl, func);
    }

    @WrapOperation(method = "finishOrSave", at = @At(value = "INVOKE", target = "Ldev/isxander/yacl3/api/utils/OptionUtils;forEachOptions(Ldev/isxander/yacl3/api/YetAnotherConfigLib;" +
            "Ljava/util/function/Consumer;)V", ordinal = 0))
    private void finishOrSave(YetAnotherConfigLib yacl, Consumer<Option<?>> consumer, Operation<Void> original) {
        ThirdPersonEditor.apply(consumer);
        original.call(yacl, consumer);
    }

    @WrapOperation(method = "cancelOrReset", at = @At(value = "INVOKE", target = "Ldev/isxander/yacl3/api/utils/OptionUtils;forEachOptions(Ldev/isxander/yacl3/api/YetAnotherConfigLib;" +
            "Ljava/util/function/Consumer;)V", ordinal = 1))
    private void reset(YetAnotherConfigLib yacl, Consumer<Option<?>> consumer, Operation<Void> original) {
        // Resetting deletes the custom third persons, so only do that while they are visible
        if(tabManager.getCurrentTab() instanceof YACLScreen.CategoryTab tab && tab.getTabTitle().equals(Component.translatable("cameratweaks.options.thirdperson")))
            ThirdPersonEditor.reset();
        original.call(yacl, consumer);
    }

    @WrapOperation(method = "undo", at = @At(value = "INVOKE", target = "Ldev/isxander/yacl3/api/utils/OptionUtils;forEachOptions(Ldev/isxander/yacl3/api/YetAnotherConfigLib;" +
            "Ljava/util/function/Consumer;)V"))
    private void undo(YetAnotherConfigLib yacl, Consumer<Option<?>> consumer, Operation<Void> original) {
        ThirdPersonEditor.undo();
        original.call(yacl, consumer);
    }

    @Override
    public void run() {
        onOptionChanged(null);
    }
}
