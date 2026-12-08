package cameratweaks;

import cameratweaks.config.KeymappingController;
import com.google.common.collect.ImmutableList;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.client.CameraType;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static cameratweaks.Util.client;

public class ThirdPerson {
    public static float distanceOffset = 0F;
    public static @Nullable ThirdPerson current;

    @SerialEntry(required = false)
    public boolean enabled = true;
    @SerialEntry(required = false)
    public int keyCode = -1;
    @SerialEntry
    public float xOffset = 4.0F;
    @SerialEntry
    public float yOffset = 0.0F;
    @SerialEntry
    public float zOffset = 0.0F;
    @SerialEntry
    public float pitch = 0.0F;
    @SerialEntry
    public float yaw = 0.0F;
    @SerialEntry
    public boolean changedFov = false;
    @SerialEntry
    public int fov;
    @SerialEntry
    public boolean rotatePlayer = true;
    @SerialEntry
    public boolean invert = false;
    @SerialEntry
    public boolean collision = true;

    public static void setCurrent(ThirdPerson thirdPerson) {
        if(thirdPerson == current) return;
        distanceOffset = 0.0F;
        if(thirdPerson == null || !thirdPerson.enabled) {
            client.options.setCameraType(CameraType.FIRST_PERSON);
            client.gameRenderer.checkEntityPostEffect(client.getCameraEntity());
            thirdPerson = null;
        } else {
            client.options.setCameraType(thirdPerson.invert?CameraType.THIRD_PERSON_FRONT:CameraType.THIRD_PERSON_BACK);
            client.gameRenderer.checkEntityPostEffect(null);
        }
        if(current != null && !current.rotatePlayer) {
            Keybinds.freelook.setEnabled(false);
            Freelook.state = Freelook.State.INACTIVE;
        }
        if(thirdPerson != null && !thirdPerson.rotatePlayer && Freelook.state != Freelook.State.FREELOOKING) {
            Freelook.state = Freelook.State.THIRD_PERSON;
            Freelook.enable();
        }
        current = thirdPerson;
    }

    public static void modifyDistance(float amount) {
        distanceOffset += amount;
        client.player.sendOverlayMessage(Component.translatable("cameratweaks.thirdperson.distance", Math.round(current.xOffset + distanceOffset)));
    }

    public List<Option<?>> createOptions(int i) {
        ImmutableList.Builder<Option<?>> builder = ImmutableList.builder();
        if(i == 1) builder.add(Option.<Boolean>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.enabled"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.enabled.description")))
                .binding(true, ()->enabled, key->enabled = key)
                .controller(BooleanControllerBuilder::create)
                .build());

        if(i > 1) builder.add(Option.<Integer>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.key"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.key.description")))
                .binding(-1, ()->keyCode, key->keyCode = key)
                .customController(KeymappingController::new)
                .build());

        builder.add(Option.<Float>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.x"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.x.description")))
                .binding(4.0F, ()->xOffset, val->xOffset = val)
                .controller(o-> FloatSliderControllerBuilder.create(o).range(-25F, 50.0F).step(0.5F))
                .build());
        builder.add(Option.<Float>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.y"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.y.description")))
                .binding(0.0F, ()->yOffset, val->yOffset = val)
                .controller(o->FloatSliderControllerBuilder.create(o).range(-10F, 10F).step(0.25F))
                .build());
        builder.add(Option.<Float>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.z"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.z.description")))
                .binding(0.0F, ()->zOffset, val->zOffset = val)
                .controller(o->FloatSliderControllerBuilder.create(o).range(-10F, 10F).step(0.25F))
                .build());

        builder.add(Option.<Float>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.pitch"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.pitch.description")))
                .binding(0.0F, ()->pitch, val->pitch = val)
                .controller(o->FloatSliderControllerBuilder.create(o).range(-90F, 90F).step(1F))
                .build());
        builder.add(Option.<Float>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.yaw"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.yaw.description")))
                .binding(0.0F, ()->yaw, val->yaw = val)
                .controller(o->FloatSliderControllerBuilder.create(o).range(-180F, 180F).step(1F))
                .build());

        builder.add(Option.<Integer>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.fov"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.fov.description")))
                .binding(client.options.fov().get(), ()->changedFov?fov:client.options.fov().get(), val->{fov = val; changedFov = fov != client.options.fov().get();})
                .controller(o-> IntegerSliderControllerBuilder.create(o).range(10, 135).step(1))
                .build());

        builder.add(Option.<Boolean>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.rotatePlayer"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.rotatePlayer.description")))
                .binding(true, ()->rotatePlayer, val->rotatePlayer = val)
                .controller(BooleanControllerBuilder::create)
                .build());

        builder.add(Option.<Boolean>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.invert"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.invert.description")))
                .binding(i == 1, ()->invert, val->invert = val)
                .controller(BooleanControllerBuilder::create)
                .build());
        builder.add(Option.<Boolean>createBuilder()
                .name(Component.translatable("cameratweaks.options.thirdperson.collision"))
                .description(OptionDescription.of(Component.translatable("cameratweaks.options.thirdperson.collision.description")))
                .binding(true, ()->collision, val->collision = val)
                .controller(BooleanControllerBuilder::create)
                .build());
        return builder.build();
    }
}
