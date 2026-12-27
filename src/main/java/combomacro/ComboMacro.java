package combomacro;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class ComboMacro implements ClientModInitializer {
    public static Config config;
    private final boolean[] wasDown = new boolean[Config.ROWS];
    private final List<InputConstants.Key> queue = new ArrayList<>();
    private InputConstants.Key held;
    private int delay, wait;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("combomacro", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combomacro.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new ComboScreen());
            tick(mc);
        });
    }

    private void tick(Minecraft mc) {
        release();
        boolean playing = mc.player != null && mc.screen == null;
        if (!playing) queue.clear();

        for (int i = 0; i < Config.ROWS; i++) {
            Config.Row row = config.rows[i];
            boolean down = isDown(mc, row.trigger);
            if (playing && down && !wasDown[i] && queue.isEmpty()) {
                for (String k : row.keys)
                    if (!k.isEmpty()) queue.add(InputConstants.getKey(k));
                delay = row.delayTicks;
                wait = 0;
            }
            wasDown[i] = down;
        }

        if (wait > 0) {
            wait--;
        } else if (!queue.isEmpty()) {
            held = queue.remove(0);
            KeyMapping.set(held, true);
            KeyMapping.click(held);
            wait = delay - 1;
        }
    }

    private void release() {
        if (held != null) {
            KeyMapping.set(held, false);
            held = null;
        }
    }

    private static boolean isDown(Minecraft mc, String name) {
        if (name.isEmpty()) return false;
        InputConstants.Key key = InputConstants.getKey(name);
        long window = mc.getWindow().handle();
        if (key.getType() == InputConstants.Type.MOUSE)
            return GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
        return GLFW.glfwGetKey(window, key.getValue()) == GLFW.GLFW_PRESS;
    }
}
