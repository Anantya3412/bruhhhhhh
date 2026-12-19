package dev.zyphervision.armourhudplus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ArmourHudPlusClient implements ClientModInitializer {
    private static KeyBinding openSettingsKey;

    @Override
    public void onInitializeClient() {
        ArmourHudConfig.load();

        openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armourhudplus.open_settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                KeyBinding.Category.create(Identifier.of("armourhudplus", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettingsKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ArmourHudConfigScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderArmorHud(drawContext));
    }

    private static void renderArmorHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ArmourHudConfig.enabled || client.player == null || client.options.hudHidden) {
            return;
        }

        ItemStack[] armor = {
                client.player.getEquippedStack(EquipmentSlot.HEAD),
                client.player.getEquippedStack(EquipmentSlot.CHEST),
                client.player.getEquippedStack(EquipmentSlot.LEGS),
                client.player.getEquippedStack(EquipmentSlot.FEET)
        };

        // Four separate vanilla-hotbar-style slots, arranged horizontally.
        int slotSize = 28;
        int gap = 10;
        int totalWidth = (slotSize * 4) + (gap * 3);
        int startX = Math.max(8, (context.getScaledWindowWidth() / 2) - 355);
        int slotY = context.getScaledWindowHeight() - 31;
        int textY = slotY - 15;

        for (int i = 0; i < armor.length; i++) {
            ItemStack stack = armor[i];
            int slotX = startX + i * (slotSize + gap);

            // Draw the vanilla slot GUI sprite so resource packs can replace its appearance.
            context.drawGuiTexture(
                    net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED,
                    Identifier.ofVanilla("container/slot"),
                    slotX, slotY, slotSize, slotSize
            );

            if (stack.isEmpty()) {
                continue;
            }

            int remaining = stack.isDamageable()
                    ? Math.max(0, stack.getMaxDamage() - stack.getDamage())
                    : -1;
            int max = stack.isDamageable() ? stack.getMaxDamage() : 0;
            float ratio = max > 0 ? (float) remaining / (float) max : 1.0f;

            int color = ArmourHudConfig.useDurabilityColors
                    ? (ratio <= 0.10f ? 0xFFFF5555
                    : ratio <= 0.25f ? 0xFFFFAA00 : 0xFF55FF55)
                    : ArmourHudConfig.textColor;

            if (ArmourHudConfig.displayMode == ArmourHudConfig.DisplayMode.NUMERICAL) {
                String value = remaining < 0 ? "∞" : Integer.toString(remaining);
                drawCentered(context, client, value, slotX + slotSize / 2, textY, color);
            } else if (ArmourHudConfig.displayMode == ArmourHudConfig.DisplayMode.PERCENTAGE) {
                String value = remaining < 0 ? "100%" : Math.round(ratio * 100.0f) + "%";
                drawCentered(context, client, value, slotX + slotSize / 2, textY, color);
            } else {
                int barWidth = slotSize - 6;
                int barX = slotX + 3;
                int barY = textY + 5;
                context.fill(barX, barY, barX + barWidth, barY + 3, 0xAA222222);
                int fillWidth = Math.round(barWidth * ratio);
                if (fillWidth > 0) {
                    context.fill(barX, barY, barX + fillWidth, barY + 3, color);
                }
            }

            context.drawItem(stack, slotX + 6, slotY + 6);
        }
    }

    private static void drawCentered(DrawContext context, MinecraftClient client,
                                     String value, int centerX, int y, int color) {
        int width = client.textRenderer.getWidth(value);
        context.drawTextWithShadow(client.textRenderer, Text.literal(value),
                centerX - width / 2, y, color);
    }
}
