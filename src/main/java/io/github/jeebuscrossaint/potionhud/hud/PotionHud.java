package io.github.jeebuscrossaint.potionhud.hud;

import cc.polyfrost.oneconfig.config.annotations.Color;
import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.TextRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class PotionHud extends BasicHud {
    private static final transient ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    private static final transient String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final transient int ICON = 18;
    private static final transient int GAP = 2;
    private static final transient int FONT = 9;

    @Switch(name = "Icon")
    protected boolean showIcon = true;

    @Switch(name = "Name")
    protected boolean showName = true;

    @Switch(name = "Duration")
    protected boolean showDuration = true;

    @Switch(name = "Show level I", description = "Write \"Speed I\" instead of just \"Speed\".")
    protected boolean showLevelOne = false;

    @Dropdown(name = "Layout", options = {"Name above time", "One line"})
    protected int layout = 0;

    @Switch(name = "Icon on the right", description = "For when the HUD sits on the right edge.")
    protected boolean iconRight = false;

    @Dropdown(name = "Order", options = {"Longest first", "Shortest first", "Name", "As applied"})
    protected int order = 0;

    @Switch(name = "Hide ** for endless effects")
    protected boolean hideEndless = false;

    @Slider(name = "Warn below (seconds)", min = 0, max = 30, step = 1,
            description = "Duration turns the warning color and the icon blinks. 0 turns it off.")
    protected int warnSeconds = 10;

    @Slider(name = "Row spacing", min = 0, max = 10, step = 1)
    protected int spacing = 2;

    @Switch(name = "Name in the effect's color")
    protected boolean effectColorName = false;

    @Color(name = "Name color")
    protected OneColor nameColor = new OneColor(255, 255, 255);

    @Color(name = "Duration color")
    protected OneColor durationColor = new OneColor(170, 170, 170);

    @Color(name = "Warning color")
    protected OneColor warnColor = new OneColor(255, 85, 85);

    @Dropdown(name = "Text type", options = {"No Shadow", "Shadow", "Full Shadow"})
    protected int textType = 1;

    public PotionHud() {
        super(true, 5, 60);
    }

    // ---- what to draw ----

    private List<PotionEffect> effects(boolean example) {
        if (example) {
            return Arrays.asList(
                    new PotionEffect(Potion.moveSpeed.id, 2400, 1),
                    new PotionEffect(Potion.damageBoost.id, 900, 0),
                    new PotionEffect(Potion.regeneration.id, 150, 1));
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return new ArrayList<>();
        Collection<PotionEffect> active = mc.thePlayer.getActivePotionEffects();
        List<PotionEffect> list = new ArrayList<>(active);
        switch (order) {
            case 0:
                list.sort(Comparator.comparingInt(PotionEffect::getDuration).reversed());
                break;
            case 1:
                list.sort(Comparator.comparingInt(PotionEffect::getDuration));
                break;
            case 2:
                list.sort(Comparator.comparing(PotionHud::name));
                break;
            default:
                break;
        }
        return list;
    }

    private static String name(PotionEffect e) {
        return I18n.format(Potion.potionTypes[e.getPotionID()].getName());
    }

    private String title(PotionEffect e) {
        String n = name(e);
        int level = e.getAmplifier() + 1;
        if (level == 1 && !showLevelOne) return n;
        return n + " " + (level >= 1 && level <= ROMAN.length ? ROMAN[level - 1] : String.valueOf(level));
    }

    private String time(PotionEffect e) {
        if (e.getIsPotionDurationMax()) return hideEndless ? "" : "**:**";
        return Potion.getDurationString(e);
    }

    private boolean warning(PotionEffect e) {
        return warnSeconds > 0 && !e.getIsPotionDurationMax() && e.getDuration() <= warnSeconds * 20;
    }

    // ---- geometry, in unscaled pixels ----

    private boolean twoLines() {
        return layout == 0 && showName && showDuration;
    }

    private int rowHeight() {
        int text = twoLines() ? FONT * 2 + 1 : (showName || showDuration ? FONT : 0);
        return Math.max(showIcon ? ICON : 0, text);
    }

    private String oneLine(PotionEffect e) {
        String t = showDuration ? time(e) : "";
        if (!showName) return t;
        return t.isEmpty() ? title(e) : title(e) + " " + t;
    }

    private float textWidth(PotionEffect e) {
        if (twoLines()) {
            return Math.max(TextRenderer.getStringWidth(title(e)), TextRenderer.getStringWidth(time(e)));
        }
        String s = oneLine(e);
        return s.isEmpty() ? 0 : TextRenderer.getStringWidth(s);
    }

    private float contentWidth(boolean example) {
        float text = 0;
        for (PotionEffect e : effects(example)) text = Math.max(text, textWidth(e));
        float icon = showIcon ? ICON : 0;
        return icon + (icon > 0 && text > 0 ? GAP : 0) + text;
    }

    private float contentHeight(boolean example) {
        int n = effects(example).size();
        return n == 0 ? 0 : n * rowHeight() + (n - 1) * spacing;
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return contentWidth(example) * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        return contentHeight(example) * scale;
    }

    @Override
    protected boolean shouldShow() {
        if (!super.shouldShow()) return false;
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        // Always visible in OneConfig's editor so it can be placed with no effects active.
        boolean editor = screen != null && screen.getClass().getName().startsWith("cc.polyfrost.oneconfig");
        return editor || !effects(false).isEmpty();
    }

    // ---- drawing ----

    @Override
    protected void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        List<PotionEffect> list = effects(example);
        if (list.isEmpty()) return;
        float width = contentWidth(example);
        int row = rowHeight();
        boolean blinkOff = (System.currentTimeMillis() / 400) % 2 == 1;
        TextRenderer.TextType type = TextRenderer.TextType.toType(textType);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(scale, scale, 1);
        float top = 0;
        for (PotionEffect e : list) {
            Potion potion = Potion.potionTypes[e.getPotionID()];
            boolean warn = warning(e);
            float textLeft = 0;
            if (showIcon) {
                float iconX = iconRight ? width - ICON : 0;
                if (!(warn && blinkOff) && potion.hasStatusIcon()) {
                    drawIcon(potion.getStatusIconIndex(), iconX, top + (row - ICON) / 2f);
                }
                textLeft = iconRight ? 0 : ICON + GAP;
            }
            float textRight = showIcon && iconRight ? width - ICON - GAP : width;

            int nameRgb = effectColorName ? (potion.getLiquidColor() | 0xFF000000) : nameColor.getRGB();
            int timeRgb = warn ? warnColor.getRGB() : durationColor.getRGB();
            if (twoLines()) {
                float textTop = top + (row - (FONT * 2 + 1)) / 2f;
                text(title(e), textLeft, textRight, textTop, nameRgb, type);
                text(time(e), textLeft, textRight, textTop + FONT + 1, timeRgb, type);
            } else if (showName || showDuration) {
                float textTop = top + (row - FONT) / 2f;
                String t = showDuration ? time(e) : "";
                if (showName && !t.isEmpty()) {
                    // Name and time in their own colors on one line.
                    String full = title(e) + " ";
                    float lineW = TextRenderer.getStringWidth(full + t);
                    float left = iconRight ? textRight - lineW : textLeft;
                    TextRenderer.drawScaledString(full, left, textTop, nameRgb, type, 1f);
                    TextRenderer.drawScaledString(t, left + TextRenderer.getStringWidth(full), textTop, timeRgb, type, 1f);
                } else {
                    text(showName ? title(e) : t, textLeft, textRight, textTop, showName ? nameRgb : timeRgb, type);
                }
            }
            top += row + spacing;
        }
        GlStateManager.popMatrix();
    }

    /** Left-aligned normally; right-aligned against the icon when it sits on the right. */
    private void text(String s, float left, float right, float top, int rgb, TextRenderer.TextType type) {
        if (s.isEmpty()) return;
        float x = iconRight ? right - TextRenderer.getStringWidth(s) : left;
        TextRenderer.drawScaledString(s, x, top, rgb, type, 1f);
    }

    private static void drawIcon(int index, float x, float y) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(INVENTORY);
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableBlend();
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        Gui.drawModalRectWithCustomSizedTexture(0, 0, index % 8 * ICON, 198 + index / 8 * ICON, ICON, ICON, 256, 256);
        GlStateManager.popMatrix();
    }
}
