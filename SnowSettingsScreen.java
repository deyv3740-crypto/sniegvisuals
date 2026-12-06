package pl.xmas.snow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.EnumMap;
import java.util.Map;

public class SnowSettingsScreen extends Screen {
    private final Screen parent;
    private ButtonWidget toggleButton;
    private final Map<SnowConfig.Density, ButtonWidget> densityButtons = new EnumMap<>(SnowConfig.Density.class);

    public SnowSettingsScreen(Screen parent) {
        super(Text.translatable("screen.xmassnow.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 40;

        this.toggleButton = this.addDrawableChild(ButtonWidget.builder(Text.empty(), button -> {
            SnowConfig.enabled = !SnowConfig.enabled;
            SnowConfig.save();
            this.refresh();
        }).dimensions(cx - 100, y, 200, 20).build());

        int buttonWidth = 64;
        int gap = 4;
        int startX = cx - (3 * buttonWidth + 2 * gap) / 2;
        int index = 0;
        for (SnowConfig.Density density : SnowConfig.Density.values()) {
            ButtonWidget button = ButtonWidget.builder(Text.translatable(density.translationKey), b -> {
                SnowConfig.density = density;
                SnowConfig.save();
                this.refresh();
            }).dimensions(startX + index * (buttonWidth + gap), y + 40, buttonWidth, 20).build();
            this.densityButtons.put(density, this.addDrawableChild(button));
            index++;
        }

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> this.close())
                .dimensions(cx - 100, y + 76, 200, 20).build());

        this.refresh();
    }

    private void refresh() {
        this.toggleButton.setMessage(Text.translatable(
                SnowConfig.enabled ? "screen.xmassnow.on" : "screen.xmassnow.off"));
        for (Map.Entry<SnowConfig.Density, ButtonWidget> entry : this.densityButtons.entrySet()) {
            Text label = Text.translatable(entry.getKey().translationKey);
            if (entry.getKey() == SnowConfig.density) {
                label = Text.translatable(entry.getKey().translationKey).formatted(Formatting.GOLD, Formatting.BOLD);
            }
            entry.getValue().setMessage(label);
        }
    }

    // lekkie przyciemnienie bez rozmycia - platki dalej widac za oknem
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x30000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int y = this.height / 2 - 40;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, y - 24, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("screen.xmassnow.amount"), cx, y + 28, 0xB0B0B0);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // ten sam klawisz, ktory otwiera okno, tez je zamyka
        if (XmasSnowClient.openGuiKey.matchesKey(keyCode, scanCode)) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        // gra leci dalej, wiec snieg spada na zywo podczas zmiany ustawien
        return false;
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
