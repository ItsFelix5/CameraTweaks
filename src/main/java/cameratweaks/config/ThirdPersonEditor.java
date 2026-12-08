package cameratweaks.config;

import cameratweaks.ThirdPerson;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionGroup;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class ThirdPersonEditor {
    private static final List<ThirdPerson> pending = new ArrayList<>();
    private static final Map<ThirdPerson, List<Option<?>>> options = new HashMap<>();
    private static Runnable refresh;
    private static Runnable changed;

    static void open() {
        options.clear();
        restore();
    }

    public static List<OptionGroup> groups(Runnable refresh, Runnable changed) {
        ThirdPersonEditor.refresh = refresh;
        ThirdPersonEditor.changed = changed;
        List<OptionGroup> groups = new ArrayList<>();
        for (int i = 0; i < pending.size(); i++) {
            groups.add(OptionGroup.createBuilder()
                    .name(Component.translatable("cameratweaks.options.thirdperson." + (i == 0 ? "back" : i == 1 ? "front" : "custom"), i - 1))
                    .options(options(i))
                    .build());
        }
        return groups;
    }

    private static List<Option<?>> options(int i) {
        return options.computeIfAbsent(pending.get(i), thirdPerson -> {
            List<Option<?>> created = thirdPerson.createOptions(i);
            created.forEach(option -> option.addEventListener((_, _) -> changed.run()));
            return created;
        });
    }

    public static Stream<Option<?>> allOptions() {
        Stream.Builder<Option<?>> all = Stream.builder();
        for (int i = 0; i < pending.size(); i++) options(i).forEach(all);
        return all.build();
    }

    public static boolean listChanged() {
        return !pending.equals(Config.get().thirdPersons);
    }

    static void add() {
        pending.add(new ThirdPerson());
        update();
    }

    public static void remove(int i) {
        pending.remove(i);
        update();
    }

    public static void reset() {
        pending.subList(2, pending.size()).clear();
        allOptions().forEach(Option::requestSetDefault);
        update();
    }

    public static void undo() {
        options.values().forEach(list -> list.forEach(Option::forgetPendingValue));
        restore();
        update();
    }

    public static void apply(Consumer<Option<?>> consumer) {
        ThirdPerson current = ThirdPerson.current;
        if (current != null && (!pending.contains(current) || options.get(current).stream().anyMatch(Option::changed))) ThirdPerson.setCurrent(null);
        allOptions().forEach(consumer);
    }

    static void save() {
        Config.get().thirdPersons = List.copyOf(pending);
    }

    private static void restore() {
        pending.clear();
        pending.addAll(Config.get().thirdPersons);
    }

    private static void update() {
        refresh.run();
        changed.run();
    }
}
