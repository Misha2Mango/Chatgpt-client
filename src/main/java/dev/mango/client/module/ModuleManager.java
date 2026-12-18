package dev.mango.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    public void add(Module module) { modules.add(module); }
    public List<Module> all() { return Collections.unmodifiableList(modules); }
    public List<Module> inCategory(String category) {
        return modules.stream().filter(m -> m.category().equals(category)).toList();
    }
    public Module find(String name) {
        return modules.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }
    public void registerDefaults() {
        add(new Module("Fly", "Creative-style flight in your local world", "Movement") {
            @Override public void tick(MinecraftClient c) {
                if (c.player == null) return;
                c.player.getAbilities().allowFlying = enabled();
                if (!enabled()) c.player.getAbilities().flying = false;
                c.player.sendAbilitiesUpdate();
            }
            @Override public void onDisable(MinecraftClient c) {
                if (c.player != null) {
                    c.player.getAbilities().flying = false;
                    c.player.getAbilities().allowFlying = c.player.isCreative() || c.player.isSpectator();
                    c.player.sendAbilitiesUpdate();
                }
            }
        });
        add(new Module("Sprint", "Automatically sprint while moving", "Movement") {
            @Override public void tick(MinecraftClient c) {
                if (c.player != null && enabled() && c.player.forwardSpeed > 0.0F)
                    c.player.setSprinting(true);
            }
        });
        add(new Module("NoFall", "Prevent fall damage in local play", "Movement") {
            @Override public void tick(MinecraftClient c) {
                if (c.player != null && enabled() && c.player.fallDistance > 2.5F)
                    c.player.fallDistance = 0.0F;
            }
        });
        add(new Module("BoatFly", "Local boat movement helper (prototype)", "Movement"));
        add(new Module("Speed", "Movement speed module (prototype)", "Movement"));
        add(new Module("BoatNoClip", "Boat collision bypass (prototype)", "Movement"));
        add(new Module("Freecam", "Detached camera (prototype)", "Movement"));
        add(new Module("AutoTotem", "Automatic offhand totem (prototype)", "Combat"));
        add(new Module("CrystalMacro", "Crystal action macro (prototype)", "Combat"));
        add(new Module("FastPlace", "Faster local placement helper (prototype)", "Combat"));
        add(new Module("Fullbright", "Brighten the local world", "Render") {
            private double oldGamma;
            @Override public void onEnable(MinecraftClient c) {
                oldGamma = c.options.getGamma().getValue();
                c.options.getGamma().setValue(16.0);
            }
            @Override public void onDisable(MinecraftClient c) {
                c.options.getGamma().setValue(oldGamma);
            }
        });
        add(new Module("StorageESP", "Highlight nearby storage (prototype)", "Render"));
        add(new Module("BaseFinder", "Local-world structure scan (prototype)", "Render"));
        add(new Module("Tracers", "Draw lines to selected entities (prototype)", "Render"));
        add(new Module("Freelook", "Camera look helper (prototype)", "Render"));
        add(new Module("ViewModel", "First-person model settings (prototype)", "Render"));
        add(new Module("Particles", "Particle visual settings (prototype)", "Render"));
        add(new Module("Sky", "Sky visual settings (prototype)", "Render"));
    }
    public void tick(MinecraftClient client) {
        if (client.player == null) return;
        for (Module m : modules) {
            if (m.keyCode() != 0 && InputUtil.isKeyPressed(client.getWindow(), m.keyCode()))
                m.setEnabled(true, client);
            if (m.enabled()) m.tick(client);
        }
    }
    private static void drawBorder(DrawContext ctx, int x, int y, int width, int height, int color) {
        ctx.fill(x, y, x + width, y + 1, color);
        ctx.fill(x, y + height - 1, x + width, y + height, color);
        ctx.fill(x, y, x + 1, y + height, color);
        ctx.fill(x + width - 1, y, x + width, y + height, color);
    }

    public void renderHud(MinecraftClient client, DrawContext ctx) {
        if (client.player == null || client.options.hudHidden) return;
        int x = 8, y = 8;
        ctx.fill(x, y, x + 126, y + 22, 0xD91A1514);
        drawBorder(ctx, x, y, 126, 22, 0xFFFFA52B);
        ctx.drawTextWithShadow(client.textRenderer, "◆ Mango Client", x + 7, y + 7, 0xFFFFB43B);
        List<Module> active = modules.stream().filter(Module::enabled)
            .sorted((a,b) -> Integer.compare(b.name().length(), a.name().length())).toList();
        int yy = 34;
        for (Module m : active) {
            int w = client.textRenderer.getWidth(m.name()) + 18;
            ctx.fill(client.getWindow().getScaledWidth() - w - 8, yy,
                client.getWindow().getScaledWidth() - 8, yy + 18, 0xD91A1514);
            ctx.fill(client.getWindow().getScaledWidth() - w - 8, yy,
                client.getWindow().getScaledWidth() - w - 5, yy + 18, 0xFFFFA52B);
            ctx.drawTextWithShadow(client.textRenderer, m.name(),
                client.getWindow().getScaledWidth() - w + 1, yy + 5, 0xFFFFD06A);
            yy += 20;
        }
    }
}
