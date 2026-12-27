package combomacro;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ComboScreen extends Screen {
    private int editRow = -1, editSlot; // slot 4 = trigger

    public ComboScreen() {
        super(Component.literal("Combo Macro"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 159;
        for (int r = 0; r < Config.ROWS; r++) {
            Config.Row row = ComboMacro.config.rows[r];
            int y = 30 + r * 24;
            for (int s = 0; s < 4; s++) keyButton(r, s, row.keys[s], left + s * 50, y, 42);
            addRenderableWidget(new Delay(left + 196, y, row));
            keyButton(r, 4, row.trigger, left + 260, y, 40);
            final int index = r;
            addRenderableWidget(Button.builder(Component.literal("\u21bb"), b -> {
                ComboMacro.config.rows[index] = new Config.Row();
                editRow = -1;
                rebuildWidgets();
            }).bounds(left + 302, y, 16, 20).build());
        }
    }

    private void keyButton(int r, int s, String key, int x, int y, int w) {
        Component label = Component.literal("add");
        if (r == editRow && s == editSlot) label = Component.literal("...");
        else if (!key.isEmpty()) label = InputConstants.getKey(key).getDisplayName();
        addRenderableWidget(Button.builder(label, b -> {
            editRow = r;
            editSlot = s;
            rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    private void assign(String key) {
        Config.Row row = ComboMacro.config.rows[editRow];
        if (editSlot == 4) row.trigger = key;
        else row.keys[editSlot] = key;
        editRow = -1;
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (editRow < 0) return super.keyPressed(event);
        assign(event.key() == GLFW.GLFW_KEY_ESCAPE ? "" : InputConstants.getKey(event).getName());
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (editRow < 0) return super.mouseClicked(event, doubleClick);
        assign(InputConstants.Type.MOUSE.getOrCreate(event.button()).getName());
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Keys 1-4  |  Delay  |  Trigger  |  Reset", width / 2, 14, 0xFFFFFFFF);
        g.drawCenteredString(font, "Click a box, then press a key. Esc = clear", width / 2, 180, 0xFFAAAAAA);
    }

    @Override
    public void removed() {
        ComboMacro.config.save();
    }

    private static class Delay extends AbstractSliderButton {
        private final Config.Row row;

        Delay(int x, int y, Config.Row row) {
            super(x, y, 60, 20, Component.empty(), (row.delayTicks - 1) / 39.0);
            this.row = row;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(String.format("%.2fs", row.delayTicks * 0.05)));
        }

        @Override
        protected void applyValue() {
            row.delayTicks = 1 + (int) Math.round(value * 39); // 0.05s - 2.00s
        }
    }
}
