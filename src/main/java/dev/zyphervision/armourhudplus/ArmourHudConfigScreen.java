package dev.zyphervision.armourhudplus;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ArmourHudConfigScreen extends Screen {
    private final Screen parent;

    public ArmourHudConfigScreen() {
        this(null);
    }

    public ArmourHudConfigScreen(Screen parent) {
        super(Text.literal("ArmourHud+ Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = height / 4;

        addDrawableChild(ButtonWidget.builder(enabledText(), button -> {
            ArmourHudConfig.enabled = !ArmourHudConfig.enabled;
            button.setMessage(enabledText());
            ArmourHudConfig.save();
        }).dimensions(centerX - 100, top, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(colorsText(), button -> {
            ArmourHudConfig.useDurabilityColors = !ArmourHudConfig.useDurabilityColors;
            button.setMessage(colorsText());
            ArmourHudConfig.save();
        }).dimensions(centerX - 100, top + 28, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(modeText(), button -> {
            ArmourHudConfig.displayMode = switch (ArmourHudConfig.displayMode) {
                case NUMERICAL -> ArmourHudConfig.DisplayMode.PERCENTAGE;
                case PERCENTAGE -> ArmourHudConfig.DisplayMode.BAR;
                case BAR -> ArmourHudConfig.DisplayMode.NUMERICAL;
            };
            button.setMessage(modeText());
            ArmourHudConfig.save();
        }).dimensions(centerX - 100, top + 56, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(centerX - 100, top + 94, 200, 20).build());
    }

    private static Text enabledText() {
        return Text.literal("HUD: " + (ArmourHudConfig.enabled ? "ON" : "OFF"));
    }

    private static Text colorsText() {
        return Text.literal("Durability colours: "
                + (ArmourHudConfig.useDurabilityColors ? "ON" : "OFF"));
    }

    private static Text modeText() {
        String label = switch (ArmourHudConfig.displayMode) {
            case NUMERICAL -> "Numerical";
            case PERCENTAGE -> "Percentage";
            case BAR -> "Bar";
        };
        return Text.literal("Display: " + label);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title,
                width / 2, height / 4 - 25, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Press O in-game to open these settings"),
                width / 2, height / 4 + 125, 0xFFAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ArmourHudConfig.save();
        if (client != null) client.setScreen(parent);
    }
}
