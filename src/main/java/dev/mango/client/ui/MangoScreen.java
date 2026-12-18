package dev.mango.client.ui;

import dev.mango.client.MangoClient;
import dev.mango.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public final class MangoScreen extends Screen {
    private String tab = "Movement";
    private static final String[] TABS = {"Movement", "Combat", "Render", "Binds"};
    private int panelX, panelY;

    public MangoScreen() { super(Text.literal("Mango Client")); }

    @Override protected void init() {
        panelX = (width - 400) / 2;
        panelY = (height - 250) / 2;
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(panelX, panelY, panelX + 400, panelY + 250, 0xF0181412);
        drawBorder(ctx, panelX, panelY, 400, 250, 0xFFFFA52B);
        ctx.drawTextWithShadow(textRenderer, "Mango Client", panelX + 14, panelY + 12, 0xFFFFB52E);
        int tx = panelX + 14;
        for (String t : TABS) {
            int color = tab.equals(t) ? 0xFFFFB43B : 0xFFB7AAA0;
            ctx.drawTextWithShadow(textRenderer, t, tx, panelY + 38, color);
            tx += 94;
        }
        if (!tab.equals("Binds")) {
            List<Module> list = MangoClient.MODULES.inCategory(tab);
            int y = panelY + 62;
            for (Module m : list) {
                boolean hover = mouseX >= panelX + 12 && mouseX <= panelX + 388
                    && mouseY >= y && mouseY <= y + 25;
                int bg = m.enabled() ? 0xFF49301D : (hover ? 0xFF302723 : 0xFF241E1B);
                ctx.fill(panelX + 12, y, panelX + 388, y + 25, bg);
                drawBorder(ctx, panelX + 12, y, 376, 25, m.enabled() ? 0xFFFFA52B : 0xFF51443C);
                ctx.drawTextWithShadow(textRenderer, m.name(), panelX + 20, y + 4,
                    m.enabled() ? 0xFFFFC15A : 0xFFE8DED5);
                ctx.drawText(textRenderer, m.description(), panelX + 20, y + 14, 0xFFB5A79D, false);
                y += 29;
            }
        } else {
            ctx.drawTextWithShadow(textRenderer, "Keybinds are assigned in the next settings pass",
                panelX + 14, panelY + 70, 0xFFB7AAA0);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button == 0) {
            int tx = panelX + 14;
            for (String t : TABS) {
                if (mouseX >= tx - 3 && mouseX <= tx + 78 && mouseY >= panelY + 32 && mouseY <= panelY + 54) {
                    tab = t; return true;
                }
                tx += 94;
            }
            if (!tab.equals("Binds")) {
                int y = panelY + 62;
                for (Module m : MangoClient.MODULES.inCategory(tab)) {
                    if (mouseX >= panelX + 12 && mouseX <= panelX + 388 && mouseY >= y && mouseY <= y + 25) {
                        m.toggle(client); return true;
                    }
                    y += 29;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private static void drawBorder(DrawContext ctx, int x, int y, int width, int height, int color) {
        ctx.fill(x, y, x + width, y + 1, color);
        ctx.fill(x, y + height - 1, x + width, y + height, color);
        ctx.fill(x, y, x + 1, y + height, color);
        ctx.fill(x + width - 1, y, x + width, y + height, color);
    }

    @Override public boolean shouldPause() { return false; }
}
