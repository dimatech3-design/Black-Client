package dev.blackclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class BlackClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderHud(drawContext));
    }

    private void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int x = 8, y = 8;
        String brand = "BLACK";
        String info = "FPS " + client.getCurrentFps()
                + "  |  " + client.player.getBlockPos().getX()
                + " " + client.player.getBlockPos().getY()
                + " " + client.player.getBlockPos().getZ();

        drawPanel(context, x, y, 150, 34);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal(brand).formatted(Formatting.WHITE, Formatting.BOLD), x + 8, y + 6, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal(info).formatted(Formatting.GRAY), x + 8, y + 19, 0xB8B8B8);

        renderEffects(context, client);
    }

    private void renderEffects(DrawContext context, MinecraftClient client) {
        int x = 8, y = 48;
        if (client.player.getStatusEffects().isEmpty()) return;
        drawPanel(context, x, y, 158, 18 + client.player.getStatusEffects().size() * 12);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("EFFECTS").formatted(Formatting.WHITE, Formatting.BOLD), x + 8, y + 6, 0xFFFFFF);
        int row = 0;
        for (var effect : client.player.getStatusEffects()) {
            String name = effect.getEffectType().value().getName().getString();
            String duration = net.minecraft.client.resource.language.I18n.translate(
                    "gui.blackclient.duration", formatTicks(effect.getDuration()));
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal(name + " " + duration).formatted(Formatting.GRAY),
                    x + 8, y + 19 + row++ * 12, 0xC8C8C8);
        }
    }

    private String formatTicks(int ticks) {
        if (ticks < 0) return "∞";
        int seconds = ticks / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private void drawPanel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x, y, x + width, y + height, 0xD9101010);
        context.fill(x, y, x + width, y + 1, 0xFF777777);
        context.fill(x, y + height - 1, x + width, y + height, 0xFF252525);
        context.fill(x, y, x + 1, y + height, 0xFF252525);
        context.fill(x + width - 1, y, x + width, y + height, 0xFF252525);
    }
}
