package dev.mango.client.module;

import net.minecraft.client.MinecraftClient;
import java.util.Locale;

public class Module {
    private final String name, description, category;
    private boolean enabled;
    private int keyCode;

    public Module(String name, String description, String category) {
        this.name = name; this.description = description; this.category = category;
    }
    public String name() { return name; }
    public String description() { return description; }
    public String category() { return category; }
    public boolean enabled() { return enabled; }
    public int keyCode() { return keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }
    public void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (enabled) onEnable(client); else onDisable(client);
    }
    public void setEnabled(boolean value, MinecraftClient client) {
        if (enabled != value) toggle(client);
    }
    public void tick(MinecraftClient client) {}
    public void onEnable(MinecraftClient client) {}
    public void onDisable(MinecraftClient client) {}
    public String id() { return name.toLowerCase(Locale.ROOT).replace(" ", ""); }
}
