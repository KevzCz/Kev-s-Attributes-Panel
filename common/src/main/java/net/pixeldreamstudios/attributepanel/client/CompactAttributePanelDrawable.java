package net.pixeldreamstudios.attributepanel.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.pixeldreamstudios.attributepanel.compat.AccessoriesCompat;
import net.pixeldreamstudios.attributepanel.compat.CuriosCompat;
import net.pixeldreamstudios.attributepanel.compat.EmiCompat;
import net.pixeldreamstudios.attributepanel.compat.IconLeadingCompat;
import net.pixeldreamstudios.attributepanel.compat.OriginsCompat;
import net.pixeldreamstudios.attributepanel.compat.SkillTreeCompat;
import net.pixeldreamstudios.attributepanel.compat.TieredMoreCompat;
import net.pixeldreamstudios.attributepanel.compat.TrinketsCompat;
import net.pixeldreamstudios.attributepanel.config.AttributesPanelConfig;
import net.spell_engine.api.item.set.EquipmentSet;
import org.lwjgl.glfw.GLFW;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static net.pixeldreamstudios.attributepanel.client.AttributePanelDrawable.formatModifierId;
@Environment(EnvType.CLIENT)
public class CompactAttributePanelDrawable implements Renderable, GuiEventListener, NarratableEntry {
    private final AttributePanelDrawable root;

    private static final int HEADER_AFTER_GAP = 10;
    private static final float DEFAULT_FONT_SCALE = 0.55f;
    private static final float HEADER_FONT_SCALE = 1f;
    private static final int ROW_H_TEXT = 9;
    private static final int HEADER_ICON_SIZE = 9;
    private static final int ATTR_ICON_SIZE = 9;
    private static final int TEX_ICON_SRC_PX = 16;

    private static final int DIVIDER_TEXTURE_W = 64;
    private static final int DIVIDER_TEXTURE_H = 5;
    private static final int DIVIDER_PADDING = 4;
    private static final int DIVIDER_TOTAL_H = DIVIDER_TEXTURE_H + DIVIDER_PADDING;
    private static final int BULLET_SIZE = 3;
    private static final int DEFAULT_SIDE_PADDING = 15;
    private static final int PADDING_TOP = 20;
    private static final int PADDING_BOTTOM = 6;

    private static final int SCROLLBAR_GAP = 3;
    private static final float SCROLLBAR_W = 3.15f;
    private static final int SCROLL_STEP_PX = 18;

    private static final Identifier BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/gui.png");
    private static final Identifier DIVIDER_TEXTURE = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/divider.png");
    private static final Identifier PERMA = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/perma.png");
    private static final Identifier EQUIPPED = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/equipped.png");
    private static final Identifier DD_POWER_ICON = Identifier.fromNamespaceAndPath("dungeon_difficulty", "textures/symbol/power_level.png");
    private static final Identifier FTB_QUEST_BOOK_ICON = Identifier.fromNamespaceAndPath("ftbquests", "textures/item/book.png");
    private static final Identifier INFO_ICON = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/info.png");
    private static final Identifier CHANGED = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/changed.png");
    private static final int INFO_ICON_SIZE = 12;
    private static final Identifier SCROLLBAR_TRACK = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/scrollbar_track.png");
    private static final Identifier SCROLLBAR_KNOB = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/scrollbar_knob.png");
    private static final int SCROLLBAR_TRACK_COLOR = 0x66000000;
    private static final int SCROLLBAR_KNOB_COLOR = 0xCCFFFFFF;
    private static final Identifier SEARCH_ICON = Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/gui/search.png");
    private static final int SEARCH_ICON_SIZE = 12;
    private boolean searchVisible = false;
    private boolean searchFocused = false;
    private String searchText = "";
    private static final int SEARCH_BAR_H = 14;
    private static final int SEARCH_BAR_MARGIN = 6;

    private final List<Item> items = new ArrayList<>();
    private final List<Integer> prefixHeights = new ArrayList<>();
    private static final int ICON_VALUE_GAP = 5;
    private int scrollPx = 0;
    private static final int BULLET_Y_NUDGE = -3;
    private boolean draggingBar = false;
    private int dragGrabOffset = 0;

    private static final DecimalFormatSymbols DFS = new DecimalFormatSymbols(Locale.US);
    private static final ThreadLocal<DecimalFormat> NUM_FMT = ThreadLocal.withInitial(() -> {
        DecimalFormat df = new DecimalFormat("#.###", DFS);
        df.setGroupingUsed(false);
        return df;
    });

    private boolean hoveringInfoIcon = false;
    private int globalTooltipScrollOffset = 0;
    private static final int GLOBAL_TOOLTIP_SCROLL_STEP = 10;
    private TooltipRenderData cachedTooltipData = null;

    private static final int IMPRINTS_PLATE_H = 12;
    private static final int IMPRINTS_PLATE_PAD_X = 4;
    private static final float IMPRINTS_HEADER_PLATE_SCALE = 0.8f;
    private static final int IMPRINTS_PLATE_BOTTOM_GAP = -2;
    private boolean hoveringImprintsPlate = false;
    private int imprintPlateX = 0, imprintPlateY = 0, imprintPlateW = 0, imprintPlateH = 0;
    private boolean imprintPlateVisible = false;

    private boolean imprintWindowOpen = false;
    private boolean imprintWindowPosInit = false;
    private int imprintWindowX = 0;
    private int imprintWindowY = 0;
    private int imprintWindowScroll = 0;
    private boolean draggingImprintWindow = false;
    private int imprintDragGrabX = 0;
    private int imprintDragGrabY = 0;
    private boolean hoveringImprintDragHandle = false;
    private int imprintWindowW = 0;
    private int imprintWindowH = 0;
    private static final int IMPRINT_WIN_PAD = 5;
    private static final int IMPRINT_WIN_HANDLE = 6;
    private static final int IMPRINT_WIN_SCROLL_STEP = 12;
    private int lastMouseX = 0, lastMouseY = 0;
    private List<TieredMoreCompat.ImprintState> pendingImprintTooltip = null;

    private static final int EFFECT_DESC_WRAP_W = 180;
    private static final float EFFECT_DURATION_FACTOR = 1.0f;
    private static final String[] EFFECT_DESC_SUFFIXES = {".description", ".desc"};
    private static final int HIGHLIGHT_PAD_TOP = 2;
    private static final int HIGHLIGHT_PAD_BOTTOM = 1;
    private static final long EFFECT_FLASH_MS = 1200L;
    private static final int EFFECT_FLASH_PULSES = 2;
    private final List<EffectHit> effectHits = new ArrayList<>();
    private final Set<Attribute> effectHighlightedAttrs = new HashSet<>();
    private final Set<Attribute> flashAttrs = new HashSet<>();
    private long flashStartMs = 0L;

    private record EffectHit(MobEffectInstance instance, int x0, int y0, int x1, int y1) {
        boolean contains(double mx, double my) {
            return mx >= x0 && mx <= x1 && my >= y0 && my < y1;
        }
    }

    private static class TooltipRenderData {
        List<Component> allLines;
        List<ItemStack> allIcons;
        int tooltipWidth;
        int tooltipHeight;
        int maxVisibleLines;
        int totalLines;

        TooltipRenderData(List<Component> allLines, List<ItemStack> allIcons, int tooltipWidth,
                          int tooltipHeight, int maxVisibleLines, int totalLines) {
            this.allLines = allLines;
            this.allIcons = allIcons;
            this.tooltipWidth = tooltipWidth;
            this.tooltipHeight = tooltipHeight;
            this.maxVisibleLines = maxVisibleLines;
            this.totalLines = totalLines;
        }
    }

    public CompactAttributePanelDrawable(AttributePanelDrawable root) {
        this.root = root;
    }

    private boolean isSearching() {
        return searchText != null && !searchText.isBlank();
    }

    private String fmtValue(StatEntry stat, boolean inBonusesGroup) {
        if (stat.isNaN()) {
            return inBonusesGroup ? "" : (stat.bonusCount() + " bonuses");
        }

        double v = stat.current();
        double originalValue = v;
        
        if (AttributesPanelConfig.INSTANCE.enableSmoothValueTransition) {
            v = root.getAnimationState().getDisplayValue(stat.attribute(), v);
        }
        
        if (stat.displayMode().isPercent()) {
            v = v * 100.0;
            originalValue = originalValue * 100.0;
        }
        
        if (Math.abs(v) < 1e-9) v = 0;
        
        if (AttributesPanelConfig.INSTANCE.enableSmoothValueTransition && originalValue == Math.floor(originalValue)) {
            v = Math.round(v);
        }
        
        String s = NUM_FMT.get().format(v);
        
        if (stat.displayMode().isPercent()) {
            return s + "%";
        } else if (stat.displayMode().isMultiplier()) {
            return s + "x";
        } else {
            return s;
        }
    }

    private float fontScale() {
        var cfg = AttributesPanelConfig.INSTANCE.compact;
        if (cfg != null && cfg.textScale > 0f) return cfg.textScale;
        return DEFAULT_FONT_SCALE;
    }

    private int sidePadding() {
        var cfg = AttributesPanelConfig.INSTANCE.compact;
        if (cfg != null) return cfg.sidePadding;
        return DEFAULT_SIDE_PADDING;
    }

    private int iconColW() {
        return (int) Math.ceil(ATTR_ICON_SIZE * fontScale());
    }

    private boolean isLightTextTheme() {
        var cfg = AttributesPanelConfig.INSTANCE.compact;
        return cfg != null && cfg.textTheme == AttributesPanelConfig.TextTheme.LIGHT;
    }

    private int colorBody() {
        return isLightTextTheme() ? 0x1E1E1E : 0xFFFFFF;
    }

    private int colorHeader() {
        return isLightTextTheme() ? 0x111827 : 0xFFFFFF;
    }

    private int colorMuted() {
        return isLightTextTheme() ? 0x6B7280 : 0xAAAAAA;
    }

    private int colorBullet() {
        return isLightTextTheme() ? 0x2D2D2D : 0xFFFFFF;
    }

    private int colorSearchText() {
        return isLightTextTheme() ? 0x1E1E1E : 0xFFFFFF;
    }

    private int colorSearchPlaceholder() {
        return isLightTextTheme() ? 0x888888 : 0xCCCCCC;
    }

    private int colorCaretFill() {
        return isLightTextTheme() ? 0xFF000000 : 0xFFFFFFFF;
    }

    private int colorSelectionFill() {
        return isLightTextTheme() ? 0x66333333 : 0x66FFFFFF;
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
        Font font = root.mc().font;
        lastMouseX = mouseX;
        lastMouseY = mouseY;

        int bgX = root.left() - 16;
        int bgY = root.top();
        int bgW = root.panelWidth() + 16;
        int bgH = root.panelHeight();

        AnimatedTextures.blit(ctx, BACKGROUND_TEXTURE, bgX, bgY, bgW, bgH);

        buildLayout();
        effectHits.clear();
        effectHighlightedAttrs.clear();

        int padX = sidePadding();
        int innerX = bgX + padX;
        int innerW = bgW - (padX * 2);
        int innerY = bgY + PADDING_TOP;
        int innerH = Math.max(0, bgH - (PADDING_TOP + PADDING_BOTTOM));

        int contentH = totalContentHeight();
        int maxOffset = Math.max(0, contentH - innerH);
        if (scrollPx > maxOffset) scrollPx = maxOffset;
        if (scrollPx < 0) scrollPx = 0;

        int iconsY = bgY + 9;

        int searchX = bgX + 7;
        AnimatedTextures.blit(ctx, SEARCH_ICON, searchX, iconsY, SEARCH_ICON_SIZE, SEARCH_ICON_SIZE);
        if (mouseX >= searchX && mouseX <= searchX + SEARCH_ICON_SIZE &&
                mouseY >= iconsY && mouseY <= iconsY + SEARCH_ICON_SIZE) {
            root.enqueueTooltip(List.of(Component.translatable("attributepanel.search.tooltip", "Search Attributes")),
                    List.of(ItemStack.EMPTY), mouseX, mouseY);
        }

        int infoX = bgX + bgW - INFO_ICON_SIZE - 7;
        AnimatedTextures.blit(ctx, INFO_ICON, infoX, iconsY, INFO_ICON_SIZE, INFO_ICON_SIZE);

        hoveringInfoIcon = mouseX >= infoX && mouseX <= infoX + INFO_ICON_SIZE &&
                mouseY >= iconsY && mouseY <= iconsY + INFO_ICON_SIZE;

        if (hoveringInfoIcon) {
            drawGlobalBonusTooltip(ctx, mouseX, mouseY);
        } else {
            globalTooltipScrollOffset = 0;
            cachedTooltipData = null;
        }

        List<TieredMoreCompat.ImprintState> imprints =
                TieredMoreCompat.getActiveImprints(root.mc().player);
        hoveringImprintsPlate = false;
        imprintPlateVisible = false;
        pendingImprintTooltip = imprints;
        if (!imprints.isEmpty()) {
            Component plateLabel = Component.translatable("attributepanel.message.imprints", "IMPRINTS")
                    .withStyle(ChatFormatting.BOLD);
            int plateW = IMPRINTS_PLATE_PAD_X + font.width(plateLabel) + IMPRINTS_PLATE_PAD_X;

            float headerScale = IMPRINTS_HEADER_PLATE_SCALE;
            int scaledW = Math.round(plateW * headerScale);
            int scaledH = Math.round(IMPRINTS_PLATE_H * headerScale);

            int gapStart = searchX + SEARCH_ICON_SIZE;
            int plateX = gapStart + (infoX - gapStart - scaledW) / 2;
            int plateY = bgY + bgH - scaledH - IMPRINTS_PLATE_BOTTOM_GAP;

            imprintPlateX = plateX;
            imprintPlateY = plateY;
            imprintPlateW = scaledW;
            imprintPlateH = scaledH;
            imprintPlateVisible = true;

            hoveringImprintsPlate = mouseX >= plateX && mouseX <= plateX + scaledW &&
                    mouseY >= plateY && mouseY <= plateY + scaledH;

            int headerFill = 0xFF000000 | (imprints.get(0).plateColorRgb() & 0xFFFFFF);

            ctx.pose().pushMatrix();
            ctx.pose().translate(plateX, plateY);
            ctx.pose().scale(headerScale, headerScale);

            drawImprintPlate(ctx, 0, 0, plateW, IMPRINTS_PLATE_H, plateLabel,
                    headerFill, 1.0f, false);
            ctx.pose().popMatrix();
        } else {
            imprintWindowOpen = false;
            draggingImprintWindow = false;
        }

        if (searchVisible) {
            int barW = bgW;
            int barH = SEARCH_BAR_H;
            int barX = bgX;
            int barY = bgY - barH - SEARCH_BAR_MARGIN;

            ctx.fill(barX, barY, barX + barW, barY + barH, 0xCC000000);
            ctx.fill(barX, barY, barX + barW, barY + 1, 0xFFAAAAAA);
            ctx.fill(barX, barY + barH - 1, barX + barW, barY + barH, 0xFFAAAAAA);
            ctx.fill(barX, barY, barX + 1, barY + barH, 0xFFAAAAAA);
            ctx.fill(barX + barW - 1, barY, barX + barW, barY + barH, 0xFFAAAAAA);

            font = root.mc().font;
            int textX = barX + 6;
            int textY = barY + (barH - font.lineHeight) / 2;
            int visibleW = Math.max(1, barW - 12);

            int caretClamped = Math.max(0, Math.min(caret, searchText.length()));
            if (searchText.isEmpty()) textScrollPx = 0;

            int textW = font.width(searchText);
            int caretPx = font.width(searchText.substring(0, caretClamped));
            int maxScroll = Math.max(0, textW - visibleW);

            if (caretPx - textScrollPx > visibleW) textScrollPx = caretPx - visibleW;
            if (caretPx - textScrollPx < 0) textScrollPx = caretPx;
            if (textScrollPx < 0) textScrollPx = 0;
            if (textScrollPx > maxScroll) textScrollPx = maxScroll;

            String toShow = searchText.isBlank() ? "Search…" : searchText;
            int color = searchText.isBlank() ? colorSearchPlaceholder() : colorSearchText();

            ctx.enableScissor(barX + 1, barY + 1, barX + barW - 1, barY + barH - 1);

            if (!searchText.isBlank() && hasSelection()) {
                int a = Math.min(selA(), searchText.length());
                int b = Math.min(selB(), searchText.length());
                if (a != b) {
                    int beforeW = font.width(searchText.substring(0, a));
                    int selW = font.width(searchText.substring(a, b));
                    int sx0 = textX + beforeW - textScrollPx;
                    int sx1 = sx0 + selW;
                    ctx.fill(sx0, barY + 3, sx1, barY + barH - 3, colorSelectionFill());
                }
            }

            int drawX = textX - textScrollPx;
            ctx.drawString(font, toShow, drawX, textY, ValueColorHelper.textColor(color), false);

            if (searchFocused) {
                int caretDrawX = textX + caretPx - textScrollPx;
                ctx.fill(caretDrawX, barY + 3, caretDrawX + 1, barY + barH - 3, colorCaretFill());
            }

            ctx.disableScissor();
        }

        if (items.isEmpty()) {
            drawEmptyState(ctx, font, innerX, innerW, innerY);
            return;
        }

        ctx.enableScissor(innerX, innerY, innerX + innerW, innerY + innerH);

        int idx = firstVisibleIndex(scrollPx);
        int y = innerY - (scrollPx - prefixAt(idx)) + (isSearching() ? 5 : 0);

        while (idx < items.size()) {
            Item it = items.get(idx);
            if (y + it.height > innerY + innerH) break;

            switch (it.type) {
                case DIVIDER -> drawDivider(ctx, innerX, innerW, y);
                case HEADER -> drawHeader(ctx, font, innerX, innerW, y, it.header);
                case EFFECT -> {
                    int hitY0 = Math.max(rowHitTop(y), innerY);
                    int hitY1 = rowHitTop(y) + ROW_H_TEXT;
                    effectHits.add(new EffectHit(it.effect, innerX, hitY0, innerX + innerW, hitY1));

                    boolean isHovered = isRowHovered(mouseX, mouseY, innerX, innerW, y);

                    if (isHovered) {
                        drawStatHoverEffect(ctx, innerX, innerW, y);
                        collectEffectAttributes(it.effect, effectHighlightedAttrs);
                    }

                    drawEffect(ctx, font, innerX, innerW, y, it.effect);

                    if (isHovered) {
                        showEffectTooltip(font, it.effect, mouseX, mouseY);
                    }
                }
                case STAT -> {
                    boolean isHovered = isRowHovered(mouseX, mouseY, innerX, innerW, y);
                    Attribute rowAttr = it.stat.stat.attribute().value();
                    boolean effectLinked = effectHighlightedAttrs.contains(rowAttr);
                    float flash = flashStrength(rowAttr);

                    if (effectLinked || (isHovered && AttributesPanelConfig.INSTANCE.compact.statHoverEffect)) {
                        drawStatHoverEffect(ctx, innerX, innerW, y);
                    }
                    if (flash > 0f) {
                        drawRowFlash(ctx, innerX, innerW, y, flash);
                    }
                    
                    drawStat(ctx, font, innerX, y, it.stat);

                    if (isHovered) {
                        handleStatHover(font, innerX, y, it.stat, mouseX, mouseY);
                    }
                }
            }

            y += it.height;
            idx++;
        }

        ctx.disableScissor();

        drawScrollbar(ctx, bgX, bgY, bgW, innerY, innerH, contentH);
    }

    public void renderImprintWindowLate(GuiGraphics ctx) {
        drawPendingImprintTooltip(ctx);
    }

    private void drawPendingImprintTooltip(GuiGraphics ctx) {
        if (imprintWindowOpen && pendingImprintTooltip != null && !pendingImprintTooltip.isEmpty()) {
            drawImprintWindow(ctx, pendingImprintTooltip, lastMouseX, lastMouseY);
        }
    }

    private void drawEmptyState(GuiGraphics ctx, Font font, int innerX, int innerW, int innerY) {
        String msg = isSearching()
                ? "No attributes match \"" + searchText + "\""
                : "No attributes";

        int wrapWidth = Math.max(1, innerW - 8);
        int x = innerX + 4;
        int y = innerY + 7;

        Component component = Component.literal(msg);
        List<FormattedCharSequence> lines = font.split(component, wrapWidth);

        for (FormattedCharSequence line : lines) {
            ctx.drawString(font, line, x, y, ValueColorHelper.textColor(colorMuted()), true);
            y += font.lineHeight + 2;
        }
    }

    private Identifier resolveAttrIcon(Identifier attrId, AttributesPanelConfig.CompactSettings cfg) {
        if (attrId == null || cfg == null) return null;

        for (var headerDef : cfg.headers) {
            if (headerDef == null || headerDef.attributes == null) continue;

            for (var spec : headerDef.attributes) {
                if (spec == null || spec.id == null || spec.id.isBlank()) continue;

                Identifier icon = tryIdentifier(spec.icon);
                if (icon == null) continue;

                if (spec.id.contains("*")) {
                    if (globToPattern(spec.id).matcher(attrId.toString()).matches()) {
                        return icon;
                    }
                } else {
                    Identifier id = tryIdentifier(spec.id);
                    if (id != null && id.equals(attrId)) {
                        return icon;
                    }
                }
            }
        }
        return null;
    }

    private void handleStatHover(Font font, int innerX, int y, StatRow row, int mouseX, int mouseY) {
        String rawName = row.stat.name().getString();
        NameSplit split = splitLeadingIcon(rawName);

        final int iconLeft = innerX;
        final int rowY0 = rowHitTop(y), rowY1 = rowY0 + ROW_H_TEXT - 1;

        float fs = fontScale();
        int iconW = iconColW();

        root.getAnimationState().stopGlow(row.stat.attribute());

        if (row.inBonusesGroup) {
            String bonusText = split.cleanName + " (" + row.stat.bonusCount() + " bonus" +
                    (row.stat.bonusCount() == 1 ? "" : "es") + ")";

            int nameLeft = iconLeft + iconW + ICON_VALUE_GAP;

            int cleanNameW = (int) Math.ceil(font.width(split.cleanName) * fs);
            int spaceW = (int) Math.ceil(font.width(" ") * fs);
            int openParenW = (int) Math.ceil(font.width("(") * fs);

            int valuePartLeft = nameLeft + cleanNameW + spaceW + openParenW;

            String bonusCountText = row.stat.bonusCount() + " bonus" + (row.stat.bonusCount() == 1 ? "" : "es") + ")";
            int valuePartW = (int) Math.ceil(font.width(bonusCountText) * fs);

            int iconX0 = iconLeft, iconX1 = iconLeft + iconW;
            int nameX0 = nameLeft, nameX1 = nameLeft + cleanNameW;
            int valueX0 = valuePartLeft, valueX1 = valuePartLeft + valuePartW;

            boolean overIcon = mouseX >= iconX0 && mouseX <= iconX1 && mouseY >= rowY0 && mouseY <= rowY1;
            boolean overName = mouseX >= nameX0 && mouseX <= nameX1 && mouseY >= rowY0 && mouseY <= rowY1;
            boolean overValue = mouseX >= valueX0 && mouseX <= valueX1 && mouseY >= rowY0 && mouseY <= rowY1;

            if (overIcon || overName) {
                showDescriptionTooltip(row.stat, mouseX, mouseY);
            } else if (overValue) {
                showCalculationTooltip(row.stat, mouseX, mouseY);
            }
        } else {
            String valueStr = fmtValue(row.stat, row.inBonusesGroup);

            final int valueLeft = iconLeft + iconW + ICON_VALUE_GAP;

            int valueW = (int) Math.ceil(font.width(valueStr) * fs);
            int spaceW = (int) Math.ceil(font.width(" ") * fs);
            int nameW = (int) Math.ceil(font.width(split.cleanName) * fs);
            int nameLeft = valueLeft + valueW + spaceW;

            int iconX0 = iconLeft, iconX1 = iconLeft + iconW;
            int valueX0 = valueLeft, valueX1 = valueLeft + valueW;
            int nameX0 = nameLeft, nameX1 = nameLeft + nameW;

            boolean overIcon = mouseX >= iconX0 && mouseX <= iconX1 && mouseY >= rowY0 && mouseY <= rowY1;
            boolean overValue = mouseX >= valueX0 && mouseX <= valueX1 && mouseY >= rowY0 && mouseY <= rowY1;
            boolean overName = mouseX >= nameX0 && mouseX <= nameX1 && mouseY >= rowY0 && mouseY <= rowY1;

            if (overIcon || overName) {
                showDescriptionTooltip(row.stat, mouseX, mouseY);
            } else if (overValue) {
                showCalculationTooltip(row.stat, mouseX, mouseY);
            }
        }
    }

    private void showDescriptionTooltip(StatEntry stat, int mouseX, int mouseY) {
        var tip = AttributeDescriptionProvider.getTooltip(stat.attribute().value());
        root.enqueueTooltip(tip.lines(), tip.icons(), mouseX, mouseY);
    }
    private ItemStack findItemWithEquipmentBonus(AttributeModifier mod, Holder<Attribute> attr) {
        Player player = root.mc().player;
        if (player == null) return ItemStack.EMPTY;

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            if (matchesEquipmentBonus(stack, mod, attr)) {
                return stack;
            }
        }

        if (AccessoriesCompat.isLoaded()) {
            for (var source : AccessoriesCompat.getAccessoryModifierSources(player)) {
                if (source.modifier().id().equals(mod.id()) &&
                        source.attribute().equals(attr) &&
                        source.modifier().operation() == mod.operation() &&
                        Math.abs(source.modifier().amount() - mod.amount()) < 0.0001) {
                    return source.stack();
                }
            }

            for (ItemStack stack : AccessoriesCompat.getAllEquippedAccessories(player)) {
                if (stackProvidesModifier(stack, mod, attr)) {
                    return stack;
                }
            }
        }

        if (TrinketsCompat.isLoaded()) {
            for (var source : TrinketsCompat.getTrinketModifierSources(player)) {
                if (source.modifier().id().equals(mod.id()) &&
                        source.attribute().equals(attr) &&
                        source.modifier().operation() == mod.operation() &&
                        Math.abs(source.modifier().amount() - mod.amount()) < 0.0001) {
                    return source.stack();
                }
            }

            for (ItemStack stack : TrinketsCompat.getAllEquippedTrinkets(player)) {
                if (stackProvidesModifier(stack, mod, attr)) {
                    return stack;
                }
            }
        }

        if (CuriosCompat.isLoaded()) {
            for (var source : CuriosCompat.getCurioModifierSources(player)) {
                if (source.modifier().id().equals(mod.id()) &&
                        source.attribute().equals(attr) &&
                        source.modifier().operation() == mod.operation() &&
                        Math.abs(source.modifier().amount() - mod.amount()) < 0.0001) {
                    return source.stack();
                }
            }

            for (ItemStack stack : CuriosCompat.getAllEquippedCurios(player)) {
                if (stackProvidesModifier(stack, mod, attr)) {
                    return stack;
                }
            }
        }

        return ItemStack.EMPTY;
    }

    private boolean stackProvidesModifier(ItemStack stack, AttributeModifier mod, Holder<Attribute> attr) {
        var component = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (component != null) {
            for (var entry : component.modifiers()) {
                if (entry.attribute().equals(attr) &&
                        entry.modifier().operation() == mod.operation() &&
                        Math.abs(entry.modifier().amount() - mod.amount()) < 0.0001) {
                    return true;
                }
            }
        }

        var defaultMods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (var entry : defaultMods.modifiers()) {
            if (entry.attribute().equals(attr) &&
                    entry.modifier().operation() == mod.operation() &&
                    Math.abs(entry.modifier().amount() - mod.amount()) < 0.0001) {
                return true;
            }
        }

        return false;
    }

    private boolean matchesModifierToItem(ItemStack stack, AttributeModifier mod) {
        Identifier modId = mod.id();
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());

        if (itemId == null) return false;

        if (modId.equals(itemId)) return true;

        String modPath = modId.toString();
        String itemPath = itemId.toString();
        return modPath.startsWith(itemPath);
    }

    private boolean matchesEquipmentBonus(ItemStack stack, AttributeModifier mod, Holder<Attribute> attr) {
        if (matchesModifierToItem(stack, mod)) {
            return true;
        }

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            final boolean[] found = {false};

            stack.forEachModifier(slot, (attrHolder, attrMod) -> {
                if (attrHolder.equals(attr) &&
                        attrMod.operation() == mod.operation() &&
                        Math.abs(attrMod.amount() - mod.amount()) < 0.0001) {
                    found[0] = true;
                }
            });

            if (found[0]) return true;
        }

        return false;
    }
    private void showCalculationTooltip(StatEntry stat, int mouseX, int mouseY) {
        var client = root.mc();
        var player = client.player;
        if (player == null) return;

        boolean shiftDown = GLFW.glfwGetKey(
                client.getWindow().handle(),
                client.options.keyShift.getDefaultKey().getValue()
        ) == GLFW.GLFW_PRESS;

        AttributeInstance instance = player.getAttribute(stat.attribute());
        if (instance == null) return;

        List<Component> lines = new ArrayList<>();
        List<ItemStack> icons = new ArrayList<>();
        List<Identifier> texIcons = new ArrayList<>();

        Identifier attrId = BuiltInRegistries.ATTRIBUTE.getKey(stat.attribute().value());
        String idStr = attrId == null ?  "" : attrId.toString();
        boolean isBase100Percent = AttributesPanelConfig.INSTANCE.percentAttributesBase100.contains(idStr);

        double rawBase = instance.getBaseValue();
        double rawFinal = instance.getValue();

        boolean isNaN = Double.isNaN(rawBase) || Double.isNaN(rawFinal);

        Function<Double, String> fmtPct = (d) -> {
            if (Math.abs(d - Math.round(d)) < 0.01) {
                return String.format("%d%%", (int) Math.round(d));
            }
            return String.format("%.2f%%", d);
        };

        if (!isNaN) {
            if (isBase100Percent) {
                if (Math.abs(rawBase) < 0.001) {
                    lines.add(Component.translatable("attributepanel.tooltip.base", fmtPct.apply(0.0)));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                    lines.add(Component.translatable("attributepanel.tooltip.final", fmtPct.apply(rawFinal * 100)));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                } else {
                    double percentChange = ((rawFinal - rawBase) / rawBase) * 100;
                    lines.add(Component.translatable("attributepanel.tooltip.base", String.format("%s (%.2f)", fmtPct.apply(0.0), rawBase)));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                    lines.add(Component.translatable("attributepanel.tooltip.final", String.format("%s (%.2f)", fmtPct.apply(percentChange), rawFinal)));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                }
            } else {
                lines.add(Component.translatable("attributepanel.tooltip.base", String.format("%.2f", rawBase)));
                icons.add(ItemStack.EMPTY);
                texIcons.add(null);
                lines.add(Component.translatable("attributepanel.tooltip.final", String.format("%.2f", rawFinal)));
                icons.add(ItemStack.EMPTY);
                texIcons.add(null);
            }
        }

        double flat = 0.0, multBase = 0.0, multTotal = 0.0;
        double puffFlat = 0.0, puffBase = 0.0, puffTotal = 0.0;
        boolean hasPuffish = false;
        List<Double> flatParts = new ArrayList<>();
        List<Double> baseMultParts = new ArrayList<>();
        List<Double> totalMultParts = new ArrayList<>();

        var unmatchedAccessorySources = new ArrayList<Object>();
        if (AccessoriesCompat.isLoaded()) {
            unmatchedAccessorySources.addAll(AccessoriesCompat.getAccessoryModifierSources(player));
        }
        if (TrinketsCompat.isLoaded()) {
            unmatchedAccessorySources.addAll(TrinketsCompat.getTrinketModifierSources(player));
        }
        if (CuriosCompat.isLoaded()) {
            unmatchedAccessorySources.addAll(CuriosCompat.getCurioModifierSources(player));
        }

        boolean hasAnyModifiers = !instance.getModifiers().isEmpty();

        if (!instance.getModifiers().isEmpty()) {
            if (!lines.isEmpty()) {
                lines.add(Component.empty());
                icons.add(ItemStack.EMPTY);
                texIcons.add(null);
            }
            lines.add(Component.translatable("attributepanel.message.modifiers").withStyle(ChatFormatting.YELLOW));
            icons.add(ItemStack.EMPTY);
            texIcons.add(null);

            for (AttributeModifier mod : instance.getModifiers()) {
                var rawId = mod.id();

                if (rawId.getNamespace().equals("tiered")) {
                    String fullPath = rawId.getPath();
                    String[] parts = fullPath.split("/");
                    if (parts.length >= 3 && parts[parts.length - 1].contains("_")) {
                        rawId = Identifier.fromNamespaceAndPath("tiered", parts[parts.length - 1]);
                    }
                }

                if (SkillTreeCompat.isSkillTreeModifier(rawId)) {
                    hasPuffish = true;
                    switch (mod.operation()) {
                        case ADD_VALUE -> puffFlat += mod.amount();
                        case ADD_MULTIPLIED_BASE -> puffBase += mod.amount();
                        case ADD_MULTIPLIED_TOTAL -> puffTotal += mod.amount();
                    }
                    continue;
                }

                String opText;
                ChatFormatting color;
                switch (mod.operation()) {
                    case ADD_VALUE -> {
                        double v = mod.amount();
                        flat += v;
                        flatParts.add(v);
                        color = v >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
                        opText = (v >= 0 ? "+" : "") + String.format("%.2f", v);
                    }
                    case ADD_MULTIPLIED_BASE -> {
                        double v = mod.amount();
                        multBase += v;
                        baseMultParts.add(v);
                        int p = (int) Math.round(v * 100);
                        color = p >= 0 ?  ChatFormatting.GREEN : ChatFormatting.RED;
                        opText = (p >= 0 ? "+" : "") + p + "% Base";
                    }
                    case ADD_MULTIPLIED_TOTAL -> {
                        double v = mod.amount();
                        multTotal += v;
                        totalMultParts.add(v);
                        int p = (int) Math.round(v * 100);
                        color = p >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
                        opText = (p >= 0 ? "+" : "") + p + "% Total";
                    }
                    default -> {
                        color = ChatFormatting.GRAY;
                        opText = "?   ";
                    }
                }

                String fullPath = rawId.getPath();
                String[] idParts = fullPath.split("\\.", 2);
                Identifier modId = Identifier.fromNamespaceAndPath(rawId.getNamespace(), idParts[0]);
                String customName = (idParts.length > 1) ? idParts[1] :  null;
                boolean usedCustomName = false;

                Component displayName = Component.literal(formatModifierId(modId));
                ItemStack iconStack = ItemStack.EMPTY;
                Identifier texIcon = null;
                boolean foundSource = false;

                if (rawId.getNamespace().equals("texture")) {
                    String[] texParts = fullPath.split("\\.");
                    if (texParts.length >= 4) {
                        String textureNamespace = texParts[0];
                        StringBuilder texPathBuilder = new StringBuilder("textures");

                        for (int i = 1; i < texParts.length - 1; i++) {
                            texPathBuilder.append("/").append(texParts[i]);
                        }
                        texPathBuilder.append(".png");

                        String customNameFromPath = texParts[texParts.length - 1];
                        texIcon = Identifier.fromNamespaceAndPath(textureNamespace, texPathBuilder.toString());

                        String pretty = Arrays.stream(customNameFromPath.split("_"))
                                .map(s -> s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1).toLowerCase(Locale.ROOT))
                                .collect(Collectors.joining(" "));
                        displayName = Component.literal(pretty).withStyle(ChatFormatting.LIGHT_PURPLE);
                        usedCustomName = true;
                        foundSource = true;
                    }
                }

                Component enchDisplayName = null;
                ItemStack enchIconStack = ItemStack.EMPTY;
                boolean enchantParsed = false;

                String path = rawId.getPath();
                String lowerPath = path == null ? "" : path.toLowerCase(Locale.ROOT);
                if (lowerPath.startsWith("enchantment.") || lowerPath.startsWith("enchantment/") || lowerPath.contains("enchantment")) {
                    String possible = path;
                    int idxDot = path.indexOf('.');
                    int idxSlash = path.indexOf('/');
                    if (idxDot >= 0 && path.startsWith("enchantment.")) {
                        possible = path.substring("enchantment.".length());
                    } else if (idxSlash >= 0 && path.startsWith("enchantment/")) {
                        possible = path.substring("enchantment/".length());
                    } else {
                        if (path.startsWith("enchantment")) {
                            int sep = Math.max(path.indexOf('.'), path.indexOf('/'));
                            if (sep >= 0 && sep + 1 < path.length()) possible = path.substring(sep + 1);
                        }
                    }

                    int stop = possible.length();
                    int s1 = possible.indexOf('/');
                    int s2 = possible.indexOf('.');
                    if (s1 >= 0) stop = Math.min(stop, s1);
                    if (s2 >= 0) stop = Math.min(stop, s2);
                    String enchKey = (stop > 0 && stop <= possible.length()) ? possible.substring(0, stop) : possible;

                    if (enchKey != null && !enchKey.isBlank()) {
                        try {
                            Identifier enchId = Identifier.fromNamespaceAndPath(rawId.getNamespace(), enchKey);

                            if (root.mc().player != null && root.mc().player.level() != null) {
                                var drm = root.mc().player.level().registryAccess();
                                Registry<Enchantment> enchantmentRegistry = drm.lookupOrThrow(Registries.ENCHANTMENT);

                                ResourceKey<Enchantment> enchantKey = ResourceKey.create(Registries.ENCHANTMENT, enchId);
                                var entryOpt = enchantmentRegistry.get(enchantKey);

                                if (entryOpt.isPresent()) {
                                    var enchEntry = entryOpt.get();
                                    int lvl = Math.max(1, (int) Math.round(Math.abs(mod.amount())));
                                    enchIconStack = new ItemStack(Items.ENCHANTED_BOOK);
                                var mut = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                                mut.set(enchEntry, lvl);
                                enchIconStack.set(DataComponents.STORED_ENCHANTMENTS, mut.toImmutable());

                                    enchDisplayName = Enchantment.getFullname(enchEntry, lvl).copy().withStyle(ChatFormatting.AQUA);
                                    enchantParsed = true;
                                }
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }

                if (foundSource) {
                    lines.add(displayName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                    icons.add(iconStack);
                    texIcons.add(texIcon);
                    continue;
                }

                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack stack = player.getItemBySlot(slot);
                    if (stack.isEmpty()) continue;

                    final boolean[] matched = {false};

                    var comp = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
                    if (comp != null) {
                        for (var entry : comp.modifiers()) {
                            if (entry.slot().test(slot) &&
                                    entry.modifier().id().equals(mod.id()) &&
                                    entry.attribute().equals(stat.attribute())) {
                                matched[0] = true;
                                break;
                            }
                        }
                    }

                    if (!matched[0]) {
                        var defaultMods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
                        for (var entry : defaultMods.modifiers()) {
                            if (entry.slot().test(slot) &&
                                    entry.modifier().id().equals(mod.id()) &&
                                    entry.attribute().equals(stat.attribute())) {
                                matched[0] = true;
                                break;
                            }
                        }
                    }

                    if (matched[0]) {
                        iconStack = stack;
                        try {
                            if (!usedCustomName) displayName = stack.getHoverName().copy();
                        } catch (Exception ignored) {
                        }
                        foundSource = true;
                        break;
                    }
                }

                if (!foundSource) {
                    ItemStack equipBonusStack = findItemWithEquipmentBonus(mod, stat.attribute());
                    if (!equipBonusStack.isEmpty()) {
                        iconStack = equipBonusStack;
                        try {
                            displayName = equipBonusStack.getHoverName().copy().withStyle(equipBonusStack.getRarity().color());
                        } catch (Exception e) {
                            displayName = Component.literal(formatModifierId(modId)).withStyle(ChatFormatting.GRAY);
                        }
                        foundSource = true;
                    }
                }

                if (!foundSource && enchantParsed) {
                    Component useName = enchDisplayName != null ? enchDisplayName : displayName;
                    ItemStack useIcon = !enchIconStack.isEmpty() ? enchIconStack : iconStack;

                    lines.add(useName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                    icons.add(useIcon);
                    texIcons.add(null);
                    foundSource = true;
                    continue;
                }

                if (!foundSource && !"dungeon_difficulty".equals(rawId.getNamespace()) && !"morequesttypes".equals(rawId.getNamespace())) {
                    if (BuiltInRegistries.ITEM.containsKey(modId)) {
                        net.minecraft.world.item.Item item = BuiltInRegistries.ITEM.get(modId).orElseThrow().value();
                        iconStack = new ItemStack(item);
                        displayName = iconStack.getHoverName().copy().withStyle(iconStack.getRarity().color());
                        foundSource = true;
                    }

                    if (!foundSource) {
                        String[] pathParts = rawId.getPath().split("\\.", 2)[0].split("/");
                        if (pathParts.length > 0) {
                            Identifier guess = Identifier.fromNamespaceAndPath(rawId.getNamespace(), pathParts[pathParts.length - 1]);
                            if (BuiltInRegistries.ITEM.containsKey(guess)) {
                                net.minecraft.world.item.Item item = BuiltInRegistries.ITEM.get(guess).orElseThrow().value();
                                iconStack = new ItemStack(item);
                                displayName = iconStack.getHoverName().copy().withStyle(iconStack.getRarity().color());
                                foundSource = true;
                            }
                        }
                    }

                    if (!foundSource) {
                        for (EquipmentSlot slot : EquipmentSlot.values()) {
                            ItemStack stack = player.getItemBySlot(slot);
                            if (stack.isEmpty()) continue;

                            Identifier stackId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                            if (stackId != null && stackId.equals(modId)) {
                                iconStack = stack;
                                displayName = stack.getHoverName().copy().withStyle(stack.getRarity().color());
                                foundSource = true;
                                break;
                            }
                        }
                    }
                }
                if (!foundSource) {
                    try {
                        String rawPath = rawId.getPath().toLowerCase(Locale.ROOT);
                        if (rawPath.contains("set_bonus")) {
                            List<EquipmentSet.SourcedItemStack> sourced = new ArrayList<>();

                            for (EquipmentSlot slot :  EquipmentSlot.values()) {
                                ItemStack s = player.getItemBySlot(slot);
                                if (s != null && !s.isEmpty()) {
                                    sourced.add(new EquipmentSet.SourcedItemStack(s, slot.getName()));
                                }
                            }

                            if (TrinketsCompat.isLoaded()) {
                                try {
                                    for (var src : TrinketsCompat.getTrinketModifierSources(player)) {
                                        sourced.add(new EquipmentSet.SourcedItemStack(src.stack(), "trinket"));
                                    }
                                } catch (Exception ignored) {}
                            }

                            if (CuriosCompat.isLoaded()) {
                                try {
                                    for (var src : CuriosCompat.getCurioModifierSources(player)) {
                                        sourced.add(new EquipmentSet.SourcedItemStack(src.stack(), "curio"));
                                    }
                                } catch (Exception ignored) {}
                            }

                            var results = EquipmentSet.collectFrom(sourced, player.level());

                            for (var res : results) {
                                var setEntry = res.set();
                                if (setEntry.unwrapKey().isPresent()) {
                                    Identifier setId = setEntry.unwrapKey().get().identifier();
                                    if (setId.getNamespace().equals(rawId.getNamespace())) {
                                        List<ItemStack> setItems = res.items();
                                        if (setItems != null && !setItems.isEmpty()) {
                                            int idx = (int) ((System.currentTimeMillis() / 1000L) % setItems.size());
                                            ItemStack chosen = setItems.get(idx);
                                            iconStack = chosen;

                                            Component setNameText;
                                            try {
                                                String tkey = EquipmentSet.translationKey(setEntry);
                                                setNameText = Component.translatable(tkey);
                                                if (setNameText.getString().equals(tkey)) {
                                                    String rawDefName = setEntry.value().name();
                                                    if (rawDefName != null && !rawDefName.isBlank()) {
                                                        setNameText = Component.literal(rawDefName);
                                                    } else {
                                                        setNameText = Component.literal(setId.getPath());
                                                    }
                                                }
                                            } catch (Exception e) {
                                                String rawDefName = "";
                                                try {
                                                    rawDefName = setEntry.value().name();
                                                } catch (Exception ignored) {}
                                                if (rawDefName != null && !rawDefName.isBlank()) {
                                                    setNameText = Component.literal(rawDefName);
                                                } else {
                                                    setNameText = Component.literal(setId.getPath());
                                                }
                                            }

                                            displayName = setNameText.copy().withStyle(ChatFormatting.AQUA)
                                                    .append(Component.literal(" Set").withStyle(ChatFormatting.AQUA));

                                            foundSource = true;
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                }
                Optional<OriginsCompat.Source> originSource = foundSource ? Optional.empty() : OriginsCompat.findSource(player, rawId);
                if (originSource.isPresent()) {
                    displayName = originSource.get().name().copy().withStyle(ChatFormatting.LIGHT_PURPLE);
                    iconStack = originSource.get().icon();
                    foundSource = true;
                } else if (customName != null && !customName.isBlank() && !"dungeon_difficulty".equals(rawId.getNamespace()) && !"morequesttypes".equals(rawId.getNamespace())) {
                    Set<String> ignoredArmorNames = Set.of("helmet", "chestplate", "leggings", "boots");
                    if (!ignoredArmorNames.contains(customName.toLowerCase(Locale.ROOT))) {
                        String pretty = Arrays.stream(customName.split("_"))
                                .map(s -> s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1).toLowerCase(Locale.ROOT))
                                .collect(Collectors.joining(" "));
                        displayName = Component.literal(pretty).withStyle(ChatFormatting.LIGHT_PURPLE);
                        usedCustomName = true;
                    }
                }

                if (!foundSource) {
                    for (var it = unmatchedAccessorySources.iterator(); it.hasNext(); ) {
                        var source = it.next();

                        ItemStack sourceStack = null;
                        AttributeModifier sourceMod = null;
                        Holder<Attribute> sourceAttr = null;

                        if (source instanceof AccessoriesCompat.AccessoryModifierSource accessory) {
                            sourceStack = accessory.stack();
                            sourceMod = accessory.modifier();
                            sourceAttr = accessory.attribute();
                        } else if (source instanceof TrinketsCompat.TrinketModifierSource trinket) {
                            sourceStack = trinket.stack();
                            sourceMod = trinket.modifier();
                            sourceAttr = trinket.attribute();
                        } else if (source instanceof CuriosCompat.CurioModifierSource curio) {
                            sourceStack = curio.stack();
                            sourceMod = curio.modifier();
                            sourceAttr = curio.attribute();
                        }

                        if (sourceMod != null && sourceAttr != null &&
                                sourceMod.id().equals(mod.id()) &&
                                sourceAttr.equals(stat.attribute()) &&
                                sourceMod.operation() == mod.operation() &&
                                Math.abs(sourceMod.amount() - mod.amount()) < 0.0001) {

                            iconStack = sourceStack;
                            try {
                                displayName = iconStack.getHoverName().copy().withStyle(iconStack.getRarity().color());
                            } catch (Exception e) {
                                displayName = Component.literal("Unknown Accessory").withStyle(ChatFormatting.GRAY);
                            }
                            foundSource = true;
                            it.remove();
                            break;
                        }
                    }
                }

                if (!foundSource) {
                    for (var se : player.getActiveEffects()) {
                        var effect = se.getEffect().value();
                        int amp = se.getAmplifier();
                        Map<Attribute, AttributeModifier> map = new HashMap<>();
                        effect.createModifiers(amp, (attribute, modifier) -> map.put(attribute.value(), modifier));
                        if (map.containsKey(stat.attribute().value())) {
                            AttributeModifier pm = map.get(stat.attribute().value());
                            if (pm.operation() == mod.operation() && Math.abs(pm.amount() - mod.amount()) < 0.0001) {
                                displayName = Component.translatable(effect.getDescriptionId());
                                iconStack = root.createColoredPotionItem(effect);
                                foundSource = true;
                                break;
                            }
                        }
                    }
                }

                if ("dungeon_difficulty".equals(rawId.getNamespace())) {
                    displayName = Component.literal("Power Boost").withStyle(ChatFormatting.AQUA);
                    lines.add(displayName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(DD_POWER_ICON);
                    continue;
                }

                if ("morequesttypes".equals(rawId.getNamespace())) {
                    displayName = Component.literal("Quest Reward").withStyle(ChatFormatting.AQUA);
                    lines.add(displayName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(FTB_QUEST_BOOK_ICON);
                    continue;
                }
                if ("reskillable".equals(rawId.getNamespace())) {
                    String[] skillNames = {"mining", "gathering", "attack", "defense", "building", "farming", "agility", "magic"};
                    String skillName = null;

                    for (String skill : skillNames) {
                        if (path.equals(skill)) {
                            skillName = skill;
                            break;
                        }
                    }

                    if (skillName != null) {
                        String prettySkill = skillName.substring(0, 1).toUpperCase(Locale.ROOT) + skillName.substring(1).toLowerCase(Locale.ROOT);
                        displayName = Component.literal(prettySkill + " Skill").withStyle(ChatFormatting.AQUA);

                        try {
                            Identifier iconLocation = Identifier.fromNamespaceAndPath("kevs_attributes_panel",
                                    "textures/reskillable_compat/" + skillName + ".png");
                            lines.add(displayName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(iconLocation);
                            continue;
                        } catch (Exception ignored) {
                        }
                    }

                    if (path.equals("health_bonus")) {
                        displayName = Component.literal("Total Level Bonus").withStyle(ChatFormatting.AQUA);
                        lines.add(displayName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                        icons.add(ItemStack.EMPTY);
                        texIcons.add(Identifier.fromNamespaceAndPath("kevs_attributes_panel", "textures/reskillable_compat/health_bonus.png"));
                        continue;
                    }
                }
                if ("apotheosis".equals(rawId.getNamespace())) {
                    String apothPath = rawId.getPath();

                    String prettyName = null;

                    if (apothPath.contains("_modifier_apothic_attributes")) {
                        String beforeModifier = apothPath.split("_modifier_apothic_attributes")[0];

                        int lastSlash = beforeModifier.lastIndexOf('/');
                        if (lastSlash >= 0) {
                            beforeModifier = beforeModifier.substring(lastSlash + 1);
                        }

                        prettyName = Arrays.stream(beforeModifier.split("_"))
                                .filter(s -> !s.isBlank())
                                .map(s -> s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1).toLowerCase(Locale.ROOT))
                                .collect(Collectors.joining(" "));
                    }

                    if (prettyName != null) {
                        displayName = Component.literal(prettyName).withStyle(ChatFormatting.LIGHT_PURPLE);
                        lines.add(displayName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                        icons.add(ItemStack.EMPTY);

                        try {
                            texIcon = Identifier.fromNamespaceAndPath("apotheosis", "textures/items/sigils/socketing.png");
                            texIcons.add(texIcon);
                        } catch (Exception e) {
                            texIcons.add(null);
                        }

                        continue;
                    }
                }
                boolean printedCustom = false;

                if (rawId.getNamespace().equals("rpg-systems")) {
                    String p = rawId.getPath();
                    if (p.startsWith("title/")) {
                        String[] seg = p.split("/");

                        boolean perma = seg.length > 1 && "perma".equals(seg[1]);
                        String titlePathSlug;

                        if (perma) {
                            titlePathSlug = (seg.length >= 4) ? seg[3] : "unknown";
                        } else {
                            titlePathSlug = (seg.length >= 3) ? seg[2] : "unknown";
                        }

                        String prettyTitle = Arrays.stream(titlePathSlug.split("_"))
                                .filter(s -> !s.isBlank())
                                .map(s -> s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1).toLowerCase(Locale.ROOT))
                                .collect(Collectors.joining(" "));

                        MutableComponent line = Component.literal(prettyTitle).withStyle(ChatFormatting.GOLD)
                                .append(Component.literal(" ").append(Component.literal(opText).withStyle(color)));

                        lines.add(line);
                        icons.add(ItemStack.EMPTY);
                        texIcons.add(perma ?  PERMA :  EQUIPPED);

                        printedCustom = true;
                    }
                }

                if (printedCustom) {
                    continue;
                } else if (rawId.getNamespace().equals("tiered")) {
                    String[] pp = rawId.getPath().split("_");
                    String tier = pp.length > 0 ? (pp[0].substring(0, 1).toUpperCase() + pp[0].substring(1).toLowerCase()) : "Tiered";
                    lines.add(Component.literal(tier + " Bonus: ").withStyle(ChatFormatting.AQUA)
                            .append(Component.literal(opText).withStyle(ChatFormatting.GREEN)));
                    icons.add(new ItemStack(Items.ANVIL));
                    texIcons.add(null);
                } else {
                    lines.add(displayName.copy().append(" ").append(Component.literal(opText).withStyle(color)));
                    icons.add(iconStack);
                    texIcons.add(texIcon);
                }
            }

            if (hasPuffish) {
                lines.add(Component.translatable("attributepanel.tooltip.skill_tree_bonus").withStyle(ChatFormatting.AQUA));
                icons.add(ItemStack.EMPTY);
                texIcons.add(null);
                if (puffFlat != 0.0) {
                    lines.add(Component.literal(String.format("- %+,.2f", puffFlat)).withStyle(ChatFormatting.GREEN));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                }
                if (puffBase != 0.0) {
                    lines.add(Component.literal(String.format("- %+d%% Base", (int) (puffBase * 100))).withStyle(ChatFormatting.GREEN));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                }
                if (puffTotal != 0.0) {
                    lines.add(Component.literal(String.format("- %+d%% Total", (int) (puffTotal * 100))).withStyle(ChatFormatting.GREEN));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                }
            }
        }

        if (!hasAnyModifiers) {
            lines.add(Component.literal("None").withStyle(ChatFormatting.GRAY));
            icons.add(ItemStack.EMPTY);
            texIcons.add(null);
        }

        if (!isNaN) {
            boolean hasChanges = Math.abs(rawFinal - rawBase) > 0.001;

            if (hasChanges) {
                lines.add(Component.empty());
                icons.add(ItemStack.EMPTY);
                texIcons.add(null);
                if (shiftDown) {
                    lines.add(Component.translatable("attributepanel.tooltip.calculated").withStyle(ChatFormatting.DARK_GRAY));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);

                    if (isBase100Percent) {
                        if (Math.abs(rawBase) < 0.001) {
                            if (!flatParts.isEmpty()) {
                                String sum = flatParts.stream()
                                        .map(v -> fmtPct.apply(v * 100))
                                        .reduce((a, b) -> a + " + " + b)
                                        .orElse(fmtPct.apply(0.0));
                                lines.add(Component.literal(String.format("⟶ %s + (%s) = %s",
                                        fmtPct.apply(0.0), sum, fmtPct.apply(rawFinal * 100))).withStyle(ChatFormatting.GRAY));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                            }
                            lines.add(Component.literal("= " + fmtPct.apply(rawFinal * 100)).withStyle(ChatFormatting.GREEN));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);
                        } else {
                            double basePlusAdd = rawBase + flat;
                            double afterBaseMult = (multBase != 0.0) ? basePlusAdd * (1.0 + multBase) : basePlusAdd;
                            double finalValue = (multTotal != 0.0) ? afterBaseMult * (1.0 + multTotal) : afterBaseMult;

                            lines.add(Component.literal(String.format("Base: %.2f (%s)", rawBase, fmtPct.apply(0.0))).withStyle(ChatFormatting.GRAY));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);

                            if (!flatParts.isEmpty()) {
                                String sum = flatParts.stream().map(v -> String.format("%.2f", v)).reduce((a, b) -> a + " + " + b).orElse("0.00");
                                double pct = ((basePlusAdd - rawBase) / rawBase) * 100;
                                lines.add(Component.literal(String.format("⟶ %.2f + (%s) = %.2f (%s)",
                                        rawBase, sum, basePlusAdd, fmtPct.apply(pct))).withStyle(ChatFormatting.GRAY));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                            }

                            if (!baseMultParts.isEmpty()) {
                                String sum = baseMultParts.stream().map(v -> String.format("%.2f", v)).reduce((a, b) -> a + " + " + b).orElse("0.00");
                                double pct = ((afterBaseMult - rawBase) / rawBase) * 100;
                                lines.add(Component.literal(String.format("⟶ %.2f × (1.00 + %s) = %.2f (%s)",
                                        basePlusAdd, sum, afterBaseMult, fmtPct.apply(pct))).withStyle(ChatFormatting.GRAY));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                            }

                            if (!totalMultParts.isEmpty()) {
                                String sum = totalMultParts.stream().map(v -> String.format("%.2f", v)).reduce((a, b) -> a + " + " + b).orElse("0.00");
                                double pct = ((finalValue - rawBase) / rawBase) * 100;
                                lines.add(Component.literal(String.format("⟶ %.2f × (1.00 + %s) = %.2f (%s)",
                                        afterBaseMult, sum, finalValue, fmtPct.apply(pct))).withStyle(ChatFormatting.GRAY));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                            }

                            double finalPct = ((rawFinal - rawBase) / rawBase) * 100;
                            lines.add(Component.literal(String.format("= %.2f (%s)", rawFinal, fmtPct.apply(finalPct))).withStyle(ChatFormatting.GREEN));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);
                        }
                    } else {
                        double base = rawBase;
                        double basePlusAdd = base + flat;
                        double afterBaseMult = (multBase != 0.0) ? basePlusAdd * (1.0 + multBase) : basePlusAdd;
                        double finalValue = (multTotal != 0.0) ? afterBaseMult * (1.0 + multTotal) : afterBaseMult;

                        if (!flatParts.isEmpty()) {
                            String sum = flatParts.stream().map(v -> String.format("%.2f", v)).reduce((a, b) -> a + " + " + b).orElse("0.00");
                            lines.add(Component.literal(String.format("⟶ %.2f + (%s) = %.2f", base, sum, basePlusAdd)).withStyle(ChatFormatting.GRAY));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);
                        } else {
                            lines.add(Component.literal(String.format("= %.2f", base)).withStyle(ChatFormatting.GRAY));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);
                        }

                        if (!baseMultParts.isEmpty()) {
                            String sum = baseMultParts.stream().map(v -> String.format("%.2f", v)).reduce((a, b) -> a + " + " + b).orElse("0.00");
                            lines.add(Component.literal(String.format("⟶ %.2f × (1.00 + %s) = %.2f", basePlusAdd, sum, afterBaseMult)).withStyle(ChatFormatting.GRAY));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);
                        }

                        if (!totalMultParts.isEmpty()) {
                            String sum = totalMultParts.stream().map(v -> String.format("%.2f", v)).reduce((a, b) -> a + " + " + b).orElse("0.00");
                            lines.add(Component.literal(String.format("⟶ %.2f × (1.00 + %s) = %.2f", afterBaseMult, sum, finalValue)).withStyle(ChatFormatting.GRAY));
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);
                        }

                        lines.add(Component.literal("= " + String.format("%.2f", finalValue)).withStyle(ChatFormatting.GREEN));
                        icons.add(ItemStack.EMPTY);
                        texIcons.add(null);

                        double actualFinal = rawFinal;
                        double delta = actualFinal - finalValue;
                        if (Math.abs(delta) > 0.001 && finalValue > 0.001) {
                            double pct = Math.abs(delta) / finalValue;
                            lines.add(Component.empty());
                            icons.add(ItemStack.EMPTY);
                            texIcons.add(null);
                            if (delta > 0) {
                                lines.add(Component.translatable("attributepanel.tooltip.indirect_bonus", String.format("%.2f", delta)).withStyle(ChatFormatting.DARK_GREEN));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                                lines.add(Component.literal(String.format("⟶ %.2f × (1.00 + %.2f) = %.2f", finalValue, pct, actualFinal)).withStyle(ChatFormatting.GRAY));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                            } else {
                                lines.add(Component.translatable("attributepanel.tooltip.indirect_decrease", String.format("%.2f", -delta)).withStyle(ChatFormatting.RED));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                                lines.add(Component.literal(String.format("⟶ %.2f × (1.00 - %.2f) = %.2f", finalValue, pct, actualFinal)).withStyle(ChatFormatting.GRAY));
                                icons.add(ItemStack.EMPTY);
                                texIcons.add(null);
                            }
                        }
                    }
                } else {
                    lines.add(Component.translatable("attributepanel.tooltip.hold_shift").withStyle(ChatFormatting.GRAY));
                    icons.add(ItemStack.EMPTY);
                    texIcons.add(null);
                }
            }
        }

        root.enqueueTooltipRich(lines, icons, texIcons, mouseX, mouseY);
    }
    private MobEffectInstance getEffectInstanceAt(double mouseX, double mouseY) {
        for (EffectHit hit : effectHits) {
            if (hit.contains(mouseX, mouseY)) return hit.instance();
        }
        return null;
    }

    public MobEffect getEffectAt(double mouseX, double mouseY) {
        MobEffectInstance instance = getEffectInstanceAt(mouseX, mouseY);
        return instance == null ? null : instance.getEffect().value();
    }

    private boolean handleEffectClick(double mouseX, double mouseY, int button) {
        MobEffectInstance instance = getEffectInstanceAt(mouseX, mouseY);
        if (instance == null) return false;
        return switch (button) {
            case GLFW.GLFW_MOUSE_BUTTON_LEFT -> EmiCompat.showEffectRecipes(instance.getEffect().value());
            case GLFW.GLFW_MOUSE_BUTTON_RIGHT -> jumpToEffectAttribute(instance);
            default -> false;
        };
    }

    private int firstLinkedStatIndex(Set<Attribute> linked) {
        if (linked.isEmpty()) return -1;
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            if (it.type == ItemType.STAT && linked.contains(it.stat.stat.attribute().value())) return i;
        }
        return -1;
    }

    private boolean jumpToEffectAttribute(MobEffectInstance instance) {
        Set<Attribute> linked = new HashSet<>();
        collectEffectAttributes(instance, linked);

        int target = firstLinkedStatIndex(linked);
        if (target < 0) return false;

        int innerH = Math.max(0, root.panelHeight() - (PADDING_TOP + PADDING_BOTTOM));
        int maxOffset = Math.max(0, totalContentHeight() - innerH);
        int centered = prefixAt(target) - (innerH - ROW_H_TEXT) / 2;
        scrollPx = Math.max(0, Math.min(centered, maxOffset));

        flashAttrs.clear();
        flashAttrs.addAll(linked);
        flashStartMs = System.currentTimeMillis();
        return true;
    }

    private float flashStrength(Attribute attr) {
        if (flashAttrs.isEmpty() || !flashAttrs.contains(attr)) return 0f;
        long elapsed = System.currentTimeMillis() - flashStartMs;
        if (elapsed >= EFFECT_FLASH_MS) {
            flashAttrs.clear();
            return 0f;
        }
        float t = (float) elapsed / EFFECT_FLASH_MS;
        return (1f - t) * Math.abs((float) Math.cos(Math.PI * EFFECT_FLASH_PULSES * t));
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) return handleEffectClick(mouseX, mouseY, button);
        if (button != 0) return false;

        if (imprintWindowOpen) {
            int handleX = imprintWindowX + imprintWindowW - IMPRINT_WIN_HANDLE - 3;
            int handleY = imprintWindowY + 3;
            if (mouseX >= handleX && mouseX <= handleX + IMPRINT_WIN_HANDLE &&
                    mouseY >= handleY && mouseY <= handleY + IMPRINT_WIN_HANDLE) {
                draggingImprintWindow = true;
                imprintDragGrabX = (int) (mouseX - imprintWindowX);
                imprintDragGrabY = (int) (mouseY - imprintWindowY);
                return true;
            }
            if (mouseX >= imprintWindowX && mouseX <= imprintWindowX + imprintWindowW &&
                    mouseY >= imprintWindowY && mouseY <= imprintWindowY + imprintWindowH) {
                return true;
            }
        }

        if (imprintPlateVisible &&
                mouseX >= imprintPlateX && mouseX <= imprintPlateX + imprintPlateW &&
                mouseY >= imprintPlateY && mouseY <= imprintPlateY + imprintPlateH) {
            imprintWindowOpen = !imprintWindowOpen;
            return true;
        }

        int bgX = root.left() - 16;
        int bgY = root.top();
        int bgW = root.panelWidth() + 16;

        int iconsY = bgY + 9;
        int searchX = bgX + 7;
        if (mouseX >= searchX && mouseX <= searchX + SEARCH_ICON_SIZE &&
                mouseY >= iconsY && mouseY <= iconsY + SEARCH_ICON_SIZE) {
            searchVisible = !searchVisible;
            setFocused(searchVisible);
            return true;
        }

        if (searchVisible) {
            int barW = bgW;
            int barH = SEARCH_BAR_H;
            int barX = bgX;
            int barY = bgY - barH - SEARCH_BAR_MARGIN;

            if (mouseX >= barX && mouseX <= barX + barW &&
                    mouseY >= barY && mouseY <= barY + barH) {
                setFocused(true);
                return true;
            } else {
                setFocused(false);
            }
        }

        if (handleEffectClick(mouseX, mouseY, button)) return true;

        BarGeom g = computeBarGeom();
        if (!g.visible) return false;

        int left = (int) Math.floor(g.x);
        int right = (int) Math.ceil(g.x + g.w);

        if (mouseX >= left && mouseX <= right && mouseY >= g.y && mouseY <= g.y + g.h) {
            if (mouseY >= g.knobY && mouseY <= g.knobY + g.knobH) {
                draggingBar = true;
                dragGrabOffset = (int) (mouseY - g.knobY);
                return true;
            } else {
                int desired = (int) mouseY - g.y - g.knobH / 2;
                scrollPx = offsetFromBarPosition(desired, g);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
        char chr = event.codepointAsString().isEmpty() ? 0 : event.codepointAsString().charAt(0);
        int modifiers = event.modifiers();
        if (!searchVisible || !searchFocused) return false;
        if (chr == '\n' || chr == '\r') return true;
        if (chr >= 32 && chr != 127) {
            replaceSelectionWith(String.valueOf(chr));            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int keyCode = event.key();
        int scanCode = event.scancode();
        int modifiers = event.modifiers();
        if (!searchVisible || !searchFocused) return false;

        boolean ctrl = PanelKeys.hasControlDown();
        boolean shift = PanelKeys.hasShiftDown();

        if (keyCode == GLFW.GLFW_KEY_A && ctrl) {
            selectAll();
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_V && ctrl) {
            String clip = root.mc().keyboardHandler.getClipboard();
            if (clip != null && !clip.isEmpty()) {
                replaceSelectionWith(clip);
                scrollPx = 0;
                return true;
            }
        }

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && ctrl) {
            if (hasSelection()) {
                replaceSelectionWith("");
            } else {
                int a = prevWord(caret);
                if (a != caret) {
                    searchText = searchText.substring(0, a) + searchText.substring(caret);
                    caret = a;
                    clearSelection();
                }
            }
            clampCaret();
            scrollPx = 0;
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_DELETE && ctrl) {
            if (hasSelection()) {
                replaceSelectionWith("");
            } else {
                int b = nextWord(caret);
                if (b != caret) {
                    searchText = searchText.substring(0, caret) + searchText.substring(b);
                    clearSelection();
                }
            }
            clampCaret();
            scrollPx = 0;
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (hasSelection()) {
                replaceSelectionWith("");
            } else if (caret > 0 && !searchText.isEmpty()) {
                searchText = searchText.substring(0, caret - 1) + searchText.substring(caret);
                caret--;
                clearSelection();
            }
            clampCaret();
            scrollPx = 0;
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_DELETE) {
            if (hasSelection()) {
                replaceSelectionWith("");
            } else if (caret < searchText.length()) {
                searchText = searchText.substring(0, caret) + searchText.substring(caret + 1);
            }
            clampCaret();
            clearSelection();
            scrollPx = 0;
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            int newPos = ctrl ? prevWord(caret) : Math.max(0, caret - 1);
            moveCaretTo(newPos, shift);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            int newPos = ctrl ? nextWord(caret) : Math.min(searchText.length(), caret + 1);
            moveCaretTo(newPos, shift);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_HOME) {
            moveCaretTo(0, shift);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_END) {
            moveCaretTo(searchText.length(), shift);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (!searchText.isEmpty()) {
                searchText = "";
                caret = 0;
                clearSelection();
                scrollPx = 0;
            } else {
                searchVisible = false;
                setFocused(false);
            }
            return true;
        }

        return keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER;
    }

    private int caret = 0;
    private int textScrollPx = 0;

    private int selStart = -1;
    private int selEnd = -1;

    private boolean hasSelection() {
        return selStart >= 0 && selEnd >= 0 && selStart != selEnd;
    }

    private void clearSelection() {
        selStart = selEnd = -1;
    }

    private void selectAll() {
        selStart = 0;
        selEnd = searchText.length();
        caret = searchText.length();
    }

    private int selA() {
        return Math.min(selStart, selEnd);
    }

    private int selB() {
        return Math.max(selStart, selEnd);
    }

    private void clampCaret() {
        caret = Math.max(0, Math.min(caret, searchText.length()));
    }

    private void moveCaretTo(int pos, boolean extend) {
        caret = Math.max(0, Math.min(pos, searchText.length()));
        if (extend) {
            if (!hasSelection()) {
                selStart = caret;
                selEnd = caret;
            }
            selEnd = caret;
        } else {
            clearSelection();
        }
    }

    private void replaceSelectionWith(String insert) {
        if (hasSelection()) {
            int a = selA(), b = selB();
            searchText = searchText.substring(0, a) + insert + searchText.substring(b);
            caret = a + insert.length();
            clearSelection();
        } else {
            searchText = searchText.substring(0, caret) + insert + searchText.substring(caret);
            caret += insert.length();
        }
        scrollPx = 0;
    }

    private int prevWord(int from) {
        int i = Math.max(0, Math.min(from, searchText.length()));
        while (i > 0 && searchText.charAt(i - 1) == ' ') i--;
        while (i > 0 && searchText.charAt(i - 1) != ' ') i--;
        return i;
    }

    private int nextWord(int from) {
        int n = searchText.length();
        int i = Math.max(0, Math.min(from, n));
        while (i < n && searchText.charAt(i) != ' ') i++;
        while (i < n && searchText.charAt(i) == ' ') i++;
        return i;
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == 0 && draggingImprintWindow) {
            draggingImprintWindow = false;
            return true;
        }
        if (button == 0 && draggingBar) {
            draggingBar = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (draggingImprintWindow && button == 0) {
            imprintWindowX = (int) (mouseX - imprintDragGrabX);
            imprintWindowY = (int) (mouseY - imprintDragGrabY);
            return true;
        }
        if (!draggingBar || button != 0) return false;
        BarGeom g = computeBarGeom();
        if (!g.visible) return false;

        int desired = (int) (mouseY - g.y - dragGrabOffset);
        scrollPx = offsetFromBarPosition(desired, g);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (imprintWindowOpen &&
                mouseX >= imprintWindowX && mouseX <= imprintWindowX + imprintWindowW &&
                mouseY >= imprintWindowY && mouseY <= imprintWindowY + imprintWindowH) {
            int deltaPx = (verticalAmount > 0) ? -IMPRINT_WIN_SCROLL_STEP : IMPRINT_WIN_SCROLL_STEP;
            imprintWindowScroll += deltaPx;
            if (imprintWindowScroll < 0) imprintWindowScroll = 0;
            return true;
        }

        int bgX = root.left() - 16;
        int bgY = root.top();
        int bgW = root.panelWidth() + 16;
        int bgH = root.panelHeight();

        int iconsY = bgY + 9;
        int infoX = bgX + bgW - INFO_ICON_SIZE - 7;

        if (hoveringInfoIcon && mouseX >= infoX && mouseX <= infoX + INFO_ICON_SIZE &&
                mouseY >= iconsY && mouseY <= iconsY + INFO_ICON_SIZE) {
            int deltaPx = (verticalAmount > 0) ? -GLOBAL_TOOLTIP_SCROLL_STEP : GLOBAL_TOOLTIP_SCROLL_STEP;
            globalTooltipScrollOffset += deltaPx;
            if (globalTooltipScrollOffset < 0) globalTooltipScrollOffset = 0;
            return true;
        }

        int innerH = Math.max(0, bgH - (PADDING_TOP + PADDING_BOTTOM));

        BarGeom g = computeBarGeom();

        int left = (int) Math.floor(g.x);
        int right = (int) Math.ceil(g.x + g.w);

        boolean insidePanel =
                mouseX >= bgX && mouseX <= bgX + bgW &&
                        mouseY >= bgY && mouseY <= bgY + bgH;

        boolean insideBar = g.visible &&
                mouseX >= left && mouseX <= right &&
                mouseY >= g.y && mouseY <= g.y + g.h;

        if (!insidePanel && !insideBar) return false;

        int contentH = totalContentHeight();
        int maxOffset = Math.max(0, contentH - innerH);
        int deltaPx = (verticalAmount > 0) ? -SCROLL_STEP_PX : SCROLL_STEP_PX;

        int next = Math.max(0, Math.min(scrollPx + deltaPx, maxOffset));
        boolean changed = next != scrollPx;
        scrollPx = next;
        return changed;
    }

    private void buildLayout() {
        items.clear();
        prefixHeights.clear();

        List<StatEntry> stats = root.getCachedStats();
        if (stats.isEmpty()) return;

        if (AttributesPanelConfig.INSTANCE.compact == null) {
            AttributesPanelConfig.INSTANCE.compact = AttributesPanelConfig.CompactSettings.defaultPreset();
        }

        var cfg = AttributesPanelConfig.INSTANCE.compact;

        if (isSearching()) {
            String q = searchText.trim().toLowerCase(Locale.ROOT);

            AttributesPanelConfig.CompactSettings finalCfg = cfg;
            List<Pattern> searchBlacklist = compilePatterns(cfg.globalBlacklist);
            stats = stats.stream()
                    .filter(se -> !matchesAny(searchBlacklist, BuiltInRegistries.ATTRIBUTE.getKey(se.attribute().value())))
                    .filter(se -> {
                        String name = se.name().getString().toLowerCase(Locale.ROOT);
                        Identifier id = BuiltInRegistries.ATTRIBUTE.getKey(se.attribute().value());
                        String idStr = (id == null) ? "" : id.toString().toLowerCase(Locale.ROOT);
                        return name.contains(q) || idStr.contains(q);
                    })
                    .sorted(
                            Comparator
                                    .comparingInt((StatEntry se) -> orderScore(
                                            BuiltInRegistries.ATTRIBUTE.getKey(se.attribute().value()), finalCfg))
                                    .thenComparing(se -> se.name().getString())
                    )
                    .collect(Collectors.toList());

            for (var se : stats) {
                Identifier attrId = BuiltInRegistries.ATTRIBUTE.getKey(se.attribute().value());
                Identifier icon = resolveAttrIcon(attrId, cfg);

                if (se.isNaN()) {
                    boolean hasChanges = hasModifiers(se);
                    if (icon == null && hasChanges) {
                        icon = CHANGED;
                    }
                    items.add(icon != null ? Item.statBonus(se, icon) : Item.statBonusBullet(se));
                } else {
                    if (icon == null && hasModifiers(se)) {
                        icon = CHANGED;
                    }
                    items.add(icon != null ? Item.stat(se, icon) : Item.statBullet(se));
                }
            }

            int acc = 0;
            for (Item it : items) {
                prefixHeights.add(acc);
                acc += it.height;
            }
            return;
        }

        if (stats.isEmpty()) return;

        Map<Identifier, StatEntry> byId = new HashMap<>();
        for (StatEntry s : stats) {
            Identifier id = BuiltInRegistries.ATTRIBUTE.getKey(s.attribute().value());
            if (id != null) byId.put(id, s);
        }

        cfg = AttributesPanelConfig.INSTANCE.compact;
        if (cfg == null) {
            cfg = AttributesPanelConfig.CompactSettings.defaultPreset();
        }
        List<Pattern> globalBlacklist = compilePatterns(cfg.globalBlacklist);
        Set<Identifier> assigned = new HashSet<>();

        boolean firstSection = true;

        if (cfg.showEffectsHeader) {
            List<MobEffectInstance> effects = activeEffects();
            if (!effects.isEmpty()) {
                firstSection = false;

                HeaderLayout effectsHeader = new HeaderLayout();
                effectsHeader.headerText = (cfg.effectsHeaderName == null || cfg.effectsHeaderName.isBlank())
                        ? Component.translatable("attributepanel.effects.header").getString()
                        : cfg.effectsHeaderName;
                effectsHeader.headerIcon = tryIdentifier(cfg.effectsHeaderIcon);
                effectsHeader.perAttrIcon = Collections.emptyMap();
                effectsHeader.stats = Collections.emptyList();

                items.add(Item.header(effectsHeader));
                for (MobEffectInstance instance : effects) {
                    items.add(Item.effect(instance));
                }
            }
        }

        for (var headerDef : cfg.headers) {
            HeaderLayout headerLayout = resolveHeader(headerDef, byId, globalBlacklist, assigned);

            if (headerLayout.stats.isEmpty()) {
                continue;
            }

            if (!firstSection) items.add(Item.divider());
            firstSection = false;

            items.add(Item.header(headerLayout));
            for (var se : headerLayout.stats) {
                Identifier icon = headerLayout.iconFor(se);
                if (icon == null && hasModifiers(se)) {
                    icon = CHANGED;
                }
                items.add(Item.stat(se, icon));
            }
        }

        List<StatEntry> remaining = byId.entrySet().stream()
                .filter(e -> !assigned.contains(e.getKey()))
                .map(Map.Entry::getValue)
                .filter(se -> !matchesAny(globalBlacklist, BuiltInRegistries.ATTRIBUTE.getKey(se.attribute().value())))
                .sorted(Comparator.comparing(se -> se.name().getString()))
                .collect(Collectors.toList());

        List<StatEntry> bonuses = remaining.stream()
                .filter(StatEntry::isNaN)
                .collect(Collectors.toList());

        List<StatEntry> normal = remaining.stream()
                .filter(se -> !se.isNaN())
                .collect(Collectors.toList());

        if (!bonuses.isEmpty() && !cfg.disableBonusesHeader) {
            if (!firstSection) items.add(Item.divider());
            firstSection = false;

            HeaderLayout bonusHeader = new HeaderLayout();
            bonusHeader.headerText = (cfg.bonusesHeaderName == null || cfg.bonusesHeaderName.isBlank())
                    ? "Bonuses"
                    : cfg.bonusesHeaderName;
            bonusHeader.headerIcon = tryIdentifier(cfg.bonusesHeaderIcon);
            bonusHeader.perAttrIcon = Collections.emptyMap();
            bonusHeader.stats = Collections.emptyList();

            items.add(Item.header(bonusHeader));
            for (var se : bonuses) {
                Identifier attrId = BuiltInRegistries.ATTRIBUTE.getKey(se.attribute().value());
                Identifier icon = resolveAttrIcon(attrId, cfg);
                boolean hasChanges = hasModifiers(se);

                if (icon == null && hasChanges) {
                    icon = CHANGED;
                }

                items.add(icon != null ? Item.statBonus(se, icon) : Item.statBonusBullet(se));
            }
        }

        if (!normal.isEmpty() && !cfg.disableOtherHeader) {
            if (!firstSection) items.add(Item.divider());

            HeaderLayout other = new HeaderLayout();
            other.headerText = (cfg.otherHeaderName == null || cfg.otherHeaderName.isBlank()) ? "Other" : cfg.otherHeaderName;
            other.headerIcon = tryIdentifier(cfg.otherHeaderIcon);
            other.perAttrIcon = Collections.emptyMap();
            other.stats = normal;

            items.add(Item.header(other));
            for (var se : normal) {
                Identifier id = BuiltInRegistries.ATTRIBUTE.getKey(se.attribute().value());
                Identifier icon = resolveAttrIcon(id, cfg);

                if (icon == null && hasModifiers(se)) {
                    icon = CHANGED;
                }

                if (icon != null) {
                    items.add(Item.stat(se, icon));
                } else {
                    items.add(Item.statBullet(se));
                }
            }
        }

        int acc = 0;
        for (Item it : items) {
            prefixHeights.add(acc);
            acc += it.height;
        }
    }

    private boolean hasModifiers(StatEntry stat) {
        var client = root.mc();
        var player = client.player;
        if (player == null) return false;

        AttributeInstance instance = player.getAttribute(stat.attribute());
        if (instance == null) return false;

        return !instance.getModifiers().isEmpty();
    }

    public boolean wantsKeys() {
        return searchVisible && searchFocused;
    }

    public boolean handleCharTyped(char c, int mods) {
        return this.charTyped(new net.minecraft.client.input.CharacterEvent(c, mods));
    }

    public boolean handleKeyPressed(int key, int sc, int mods) {
        return this.keyPressed(new net.minecraft.client.input.KeyEvent(key, sc, mods));
    }

    private static class HeaderLayout {
        String headerText;
        Identifier headerIcon;
        List<StatEntry> stats = new ArrayList<>();
        Map<Identifier, Identifier> perAttrIcon = new HashMap<>();

        Identifier iconFor(StatEntry s) {
            Identifier id = BuiltInRegistries.ATTRIBUTE.getKey(s.attribute().value());
            return id != null ? perAttrIcon.get(id) : null;
        }
    }

    private HeaderLayout resolveHeader(AttributesPanelConfig.HeaderDef def,
                                       Map<Identifier, StatEntry> byId,
                                       List<Pattern> globalBlacklist,
                                       Set<Identifier> assigned) {
        HeaderLayout out = new HeaderLayout();

        parseHeaderLabel(def.header, out);

        List<Pattern> localBlacklist = compilePatterns(def.blacklist);
        Set<Identifier> addedHere = new HashSet<>();

        if (def.attributes != null) {
            for (var spec : def.attributes) {
                if (spec == null || spec.id == null || spec.id.isBlank()) continue;

                Identifier iconId = tryIdentifier(spec.icon);

                if (spec.id.contains("*")) {
                    Pattern pat = globToPattern(spec.id);

                    List<Map.Entry<Identifier, StatEntry>> matches = byId.entrySet().stream()
                            .filter(e -> !assigned.contains(e.getKey()))
                            .filter(e -> !addedHere.contains(e.getKey()))
                            .filter(e -> !matchesAny(globalBlacklist, e.getKey()))
                            .filter(e -> !matchesAny(localBlacklist, e.getKey()))
                            .filter(e -> pat.matcher(e.getKey().toString()).matches())
                            .sorted(Comparator.comparing(e -> e.getValue().name().getString()))
                            .collect(Collectors.toList());

                    for (var e : matches) {
                        out.stats.add(e.getValue());
                        addedHere.add(e.getKey());
                        assigned.add(e.getKey());
                        if (iconId != null) out.perAttrIcon.put(e.getKey(), iconId);
                    }
                } else {
                    Identifier id = tryIdentifier(spec.id);
                    if (id != null && byId.containsKey(id)) {
                        if (!assigned.contains(id)
                                && !matchesAny(globalBlacklist, id)
                                && !matchesAny(localBlacklist, id)) {
                            out.stats.add(byId.get(id));
                            addedHere.add(id);
                            assigned.add(id);
                            if (iconId != null) out.perAttrIcon.put(id, iconId);
                        }
                    }
                }
            }
        }

        return out;
    }

    private int orderScore(Identifier id, AttributesPanelConfig.CompactSettings cfg) {
        if (id == null || cfg == null || cfg.headers == null) return Integer.MAX_VALUE;

        int hIdx = 0;
        for (var def : cfg.headers) {
            if (def == null || def.attributes == null) {
                hIdx++;
                continue;
            }
            int sIdx = 0;
            for (var spec : def.attributes) {
                if (spec == null || spec.id == null || spec.id.isBlank()) {
                    sIdx++;
                    continue;
                }

                if (spec.id.contains("*")) {
                    Pattern p = globToPattern(spec.id);
                    if (p.matcher(id.toString()).matches()) {
                        return hIdx * 10000 + sIdx * 100;
                    }
                } else {
                    Identifier exact = tryIdentifier(spec.id);
                    if (exact != null && exact.equals(id)) {
                        return hIdx * 10000 + sIdx * 100;
                    }
                }
                sIdx++;
            }
            hIdx++;
        }
        return Integer.MAX_VALUE - 1;
    }

    private static boolean matchesAny(List<Pattern> patterns, Identifier id) {
        if (id == null || patterns == null) return false;
        String s = id.toString();
        for (Pattern p : patterns) {
            if (p.matcher(s).matches()) return true;
        }
        return false;
    }

    private static List<Pattern> compilePatterns(List<String> globs) {
        List<Pattern> out = new ArrayList<>();
        if (globs == null) return out;
        for (String g : globs) {
            if (g == null || g.isBlank()) continue;
            out.add(globToPattern(g));
        }
        return out;
    }

    private static Pattern globToPattern(String glob) {
        String escaped = Pattern.quote(glob).replace("\\*", ".*");
        return Pattern.compile("^" + escaped + "$");
    }

    private static Identifier tryIdentifier(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return Identifier.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private void parseHeaderLabel(String header, HeaderLayout out) {
        if (header == null) {
            out.headerText = null;
            out.headerIcon = null;
            return;
        }
        String h = header.trim();
        int lb = h.indexOf('[');
        int rb = h.indexOf(']');
        if (lb >= 0 && rb > lb) {
            String before = h.substring(0, lb).trim();
            String inside = h.substring(lb + 1, rb).trim();
            out.headerText = before.isEmpty() ? null : before;
            out.headerIcon = tryIdentifier(inside);
        } else {
            if (h.startsWith("[") && h.endsWith("]") && h.length() > 2) {
                String inside = h.substring(1, h.length() - 1).trim();
                out.headerText = null;
                out.headerIcon = tryIdentifier(inside);
            } else {
                out.headerText = h.isBlank() ? null : h;
                out.headerIcon = null;
            }
        }
    }

    private void drawDivider(GuiGraphics ctx, int innerX, int innerW, int y) {
        int center = innerX + innerW / 2;
        int dividerX = center - (DIVIDER_TEXTURE_W / 2);
        dividerX = Math.max(innerX, Math.min(dividerX, innerX + innerW - DIVIDER_TEXTURE_W));
        int dividerY = y + (DIVIDER_TOTAL_H - DIVIDER_TEXTURE_H) / 2;
        AnimatedTextures.blit(ctx, DIVIDER_TEXTURE, dividerX, dividerY, DIVIDER_TEXTURE_W, DIVIDER_TEXTURE_H);
    }

    private void drawHeader(GuiGraphics ctx, Font font, int innerX, int innerW, int y, HeaderLayout header) {
        Minecraft mc = Minecraft.getInstance();
        var rm = mc.getResourceManager();

        boolean haveText = header.headerText != null && !header.headerText.isBlank();

        boolean iconRequested = header.headerIcon != null;
        boolean iconAvailable = false;
        if (iconRequested) {
            iconAvailable = rm.getResource(header.headerIcon).isPresent();
        }

        final String missingMarker = "[cant find texture]";

        int textW = haveText ? (int) Math.ceil(font.width(header.headerText) * HEADER_FONT_SCALE) : 0;
        int iconW = iconAvailable ? (HEADER_ICON_SIZE + 3) : 0;

        int missingW = 0;
        int missingGap = 0;
        if (iconRequested && !iconAvailable) {
            if (haveText) {
                missingGap = 6;
                missingW = (int) Math.ceil(font.width(missingMarker) * HEADER_FONT_SCALE);
            } else {
                missingW = (int) Math.ceil(font.width(missingMarker) * HEADER_FONT_SCALE);
            }
        }

        int totalW;
        if (iconAvailable) {
            totalW = iconW + textW;
        } else if (iconRequested) {
            totalW = (haveText ? textW + missingGap + missingW : missingW);
        } else {
            totalW = textW;
        }

        int startX = innerX + Math.max(0, (innerW - totalW) / 2);
        int x = startX;

        if (iconAvailable) {
            AnimatedTextures.blit(ctx, header.headerIcon, x, y, HEADER_ICON_SIZE, HEADER_ICON_SIZE);
            x += HEADER_ICON_SIZE + 3;
        }

        if (haveText) {
            ctx.pose().pushMatrix();
            ctx.pose().scale(HEADER_FONT_SCALE, HEADER_FONT_SCALE);
            int drawX = (int) (x / HEADER_FONT_SCALE);
            int drawY = (int) (y / HEADER_FONT_SCALE);
            ctx.drawString(font, header.headerText, drawX, drawY, ValueColorHelper.textColor(colorHeader()), true);
            ctx.pose().popMatrix();
            x += (int) Math.ceil(font.width(header.headerText) * HEADER_FONT_SCALE);
        }

        if (iconRequested && !iconAvailable) {
            if (haveText) x += missingGap;
            ctx.pose().pushMatrix();
            ctx.pose().scale(HEADER_FONT_SCALE, HEADER_FONT_SCALE);
            int drawX = (int) (x / HEADER_FONT_SCALE);
            int drawY = (int) (y / HEADER_FONT_SCALE);
            ctx.drawString(font, missingMarker, drawX, drawY, ValueColorHelper.textColor(colorMuted()), true);
            ctx.pose().popMatrix();
        }
    }

    private void drawStatHoverEffect(GuiGraphics ctx, int innerX, int innerW, int y) {
        drawStatHoverEffect(ctx, innerX, innerW, y, 1f);
    }

    private void drawStatHoverEffect(GuiGraphics ctx, int innerX, int innerW, int y, float strength) {
        int textH = (int) Math.ceil(root.mc().font.lineHeight * fontScale());
        int boxH = Math.min(textH + HIGHLIGHT_PAD_TOP + HIGHLIGHT_PAD_BOTTOM, ROW_H_TEXT - 1);

        int x0 = innerX - 1;
        int x1 = innerX + innerW + 1;
        int y0 = y - HIGHLIGHT_PAD_TOP;
        int y1 = y0 + boxH;

        ctx.fillGradient(x0, y0, x1, y1, scaleAlpha(0x20FFAA00, strength), scaleAlpha(0x10FFAA00, strength));

        ctx.fill(x0, y0, x1, y0 + 1, scaleAlpha(0x60FFD700, strength));
        ctx.fill(x0, y1 - 1, x1, y1, scaleAlpha(0x40FFD700, strength));

        ctx.fillGradient(x0, y0, x0 + 1, y1, scaleAlpha(0x50FFAA00, strength), scaleAlpha(0x20FFAA00, strength));
        ctx.fillGradient(x1 - 1, y0, x1, y1, scaleAlpha(0x50FFAA00, strength), scaleAlpha(0x20FFAA00, strength));
    }

    private static int rowHitTop(int y) {
        return y - HIGHLIGHT_PAD_TOP;
    }

    private static boolean isRowHovered(int mouseX, int mouseY, int innerX, int innerW, int y) {
        int top = rowHitTop(y);
        return mouseX >= innerX && mouseX <= innerX + innerW && mouseY >= top && mouseY < top + ROW_H_TEXT;
    }

    private void drawRowFlash(GuiGraphics ctx, int innerX, int innerW, int y, float strength) {
        int textH = (int) Math.ceil(root.mc().font.lineHeight * fontScale());
        int boxH = Math.min(textH + HIGHLIGHT_PAD_TOP + HIGHLIGHT_PAD_BOTTOM, ROW_H_TEXT - 1);

        int x0 = innerX - 1;
        int x1 = innerX + innerW + 1;
        int y0 = y - HIGHLIGHT_PAD_TOP;
        int y1 = y0 + boxH;

        ctx.fill(x0, y0, x1, y1, scaleAlpha(0x70FFF2B0, strength));
        ctx.fill(x0, y0, x1, y0 + 1, scaleAlpha(0xFFFFE680, strength));
        ctx.fill(x0, y1 - 1, x1, y1, scaleAlpha(0xFFFFE680, strength));
        ctx.fill(x0, y0, x0 + 1, y1, scaleAlpha(0xFFFFE680, strength));
        ctx.fill(x1 - 1, y0, x1, y1, scaleAlpha(0xFFFFE680, strength));
    }

    private static int scaleAlpha(int argb, float strength) {
        int alpha = Math.round(((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, strength)));
        return (alpha << 24) | (argb & 0xFFFFFF);
    }

    private void drawStat(GuiGraphics ctx, Font font, int innerX, int y, StatRow statRow) {
        String rawName = statRow.stat.name().getString();
        String translationKey = Component.translatable(statRow.stat.attribute().value().getDescriptionId()).getString();

        IconLeadingCompat.IconSplit split = IconLeadingCompat.extractIconWithFallback(rawName, translationKey);

        final int iconLeft = innerX;
        float fs = fontScale();

        float glowIntensity = root.getAnimationState().getGlowIntensity(statRow.stat.attribute());
        boolean hasGlow = glowIntensity > 0.01f && AttributesPanelConfig.INSTANCE.enableGlowEffects;

        if (statRow.inBonusesGroup) {
            int glyphW = (int) Math.ceil(font.width(split.leadingIcon) * fs);
            int drawXpx = iconLeft + Math.max(0, (iconColW() - glyphW) / 2);

            if (split.hasIcon()) {
                ctx.pose().pushMatrix();
                ctx.pose().scale(fs, fs);
                int drawX = (int) (drawXpx / fs);
                int drawY = (int) (y / fs);
                ctx.drawString(font, split.leadingIcon, drawX, drawY, ValueColorHelper.textColor(0xFFFFFF), true);
                ctx.pose().popMatrix();
            } else if (statRow.icon != null) {
                float s = fs * (ATTR_ICON_SIZE / (float) TEX_ICON_SRC_PX);
                int iconDrawW = Math.round(ATTR_ICON_SIZE * fs);
                int drawXpx2 = iconLeft + Math.max(0, (iconColW() - iconDrawW) / 2);

                ctx.pose().pushMatrix();
                ctx.pose().scale(s, s);
                int drawX = (int) Math.floor(drawXpx2 / s);
                int drawY = (int) Math.floor((y - 1) / s);
                AnimatedTextures.blit(ctx, statRow.icon, drawX, drawY, TEX_ICON_SRC_PX, TEX_ICON_SRC_PX);
                ctx.pose().popMatrix();
            } else if (statRow.bullet) {
                int bx = iconLeft + Math.max(0, (iconColW() - BULLET_SIZE) / 2);
                int by = y + Math.max(0, (ROW_H_TEXT - BULLET_SIZE) / 2) + BULLET_Y_NUDGE;
                ctx.fill(bx, by, bx + BULLET_SIZE, by + BULLET_SIZE, 0xFF000000 | colorBullet());
            }

            int nameLeft = iconLeft + iconColW() + ICON_VALUE_GAP;
            String bonusText = split.cleanName + " (" + statRow.stat.bonusCount() + " bonus" +
                    (statRow.stat.bonusCount() == 1 ? "" : "es") + ")";

            ctx.pose().pushMatrix();
            ctx.pose().scale(fs, fs);
            int nDrawX = (int) (nameLeft / fs);
            int drawY = (int) (y / fs);
            ctx.drawString(font, bonusText, nDrawX, drawY, ValueColorHelper.textColor(colorBody()), true);
            ctx.pose().popMatrix();
        } else {
            final int valueLeft = iconLeft + iconColW() + ICON_VALUE_GAP;

            if (split.hasIcon()) {
                int glyphW = (int) Math.ceil(font.width(split.leadingIcon) * fs);
                int drawXpx = iconLeft + Math.max(0, (iconColW() - glyphW) / 2);

                ctx.pose().pushMatrix();
                ctx.pose().scale(fs, fs);
                int drawX = (int) (drawXpx / fs);
                int drawY = (int) (y / fs);
                ctx.drawString(font, split.leadingIcon, drawX, drawY, ValueColorHelper.textColor(0xFFFFFF), true);
                ctx.pose().popMatrix();

            } else if (statRow.icon != null) {
                float s = fs * (ATTR_ICON_SIZE / (float) TEX_ICON_SRC_PX);
                int iconDrawW = Math.round(ATTR_ICON_SIZE * fs);
                int drawXpx = iconLeft + Math.max(0, (iconColW() - iconDrawW) / 2);

                ctx.pose().pushMatrix();
                ctx.pose().scale(s, s);
                int drawX = (int) Math.floor(drawXpx / s);
                int drawY = (int) Math.floor((y - 1) / s);
                AnimatedTextures.blit(ctx, statRow.icon, drawX, drawY, TEX_ICON_SRC_PX, TEX_ICON_SRC_PX);
                ctx.pose().popMatrix();
            } else if (statRow.bullet) {
                int bx = iconLeft + Math.max(0, (iconColW() - BULLET_SIZE) / 2);
                int by = y + Math.max(0, (ROW_H_TEXT - BULLET_SIZE) / 2) + BULLET_Y_NUDGE;
                ctx.fill(bx, by, bx + BULLET_SIZE, by + BULLET_SIZE, 0xFF000000 | colorBullet());
            }

            String valueStr = fmtValue(statRow.stat, statRow.inBonusesGroup);

            int valueColor = ValueColorHelper.getValueColor(statRow.stat);
            valueColor = ValueColorHelper.applyLightTheme(valueColor, isLightTextTheme());

            int valueW = (int) Math.ceil(font.width(valueStr) * fs);
            int spaceW = (int) Math.ceil(font.width(" ") * fs);
            int nameLeft = valueLeft + valueW + spaceW;

            if (hasGlow) {
                int glowPaddingX = 2;
                int glowPaddingY = 1;
                int rowH = (int) Math.ceil(font.lineHeight * fs);
                int glowAlpha = (int) (glowIntensity * 60);
                int glowColor = 0xFFFFFF | (glowAlpha << 24);
                ctx.fill(valueLeft - glowPaddingX, y - glowPaddingY, 
                         valueLeft + valueW + glowPaddingX, y + rowH + glowPaddingY, glowColor);
            }

            ctx.pose().pushMatrix();
            ctx.pose().scale(fs, fs);

            int vDrawX = (int) (valueLeft / fs);
            int drawY = (int) (y / fs);
            ctx.drawString(font, valueStr, vDrawX, drawY, ValueColorHelper.textColor(valueColor), true);

            int nDrawX = (int) (nameLeft / fs);
            ctx.drawString(font, split.cleanName, nDrawX, drawY, ValueColorHelper.textColor(colorBody()), true);

            ctx.pose().popMatrix();
        }
    }

    private List<MobEffectInstance> activeEffects() {
        Player player = root.mc().player;
        if (player == null) return Collections.emptyList();

        List<MobEffectInstance> effects = new ArrayList<>(player.getActiveEffects());
        Collections.sort(effects);
        return effects;
    }

    private Component effectDisplayName(MobEffectInstance instance) {
        MutableComponent name = instance.getEffect().value().getDisplayName().copy();
        if (instance.getAmplifier() > 0) {
            name.append(" " + toRomanNumeral(instance.getAmplifier() + 1));
        }
        return name;
    }

    private Component effectDuration(MobEffectInstance instance) {
        var level = root.mc().level;
        float tickRate = level != null ? level.tickRateManager().tickrate() : SharedConstants.TICKS_PER_SECOND;
        return MobEffectUtil.formatDuration(instance, EFFECT_DURATION_FACTOR, tickRate);
    }

    private void collectEffectAttributes(MobEffectInstance instance, Set<Attribute> out) {
        instance.getEffect().value().createModifiers(instance.getAmplifier(), (attr, mod) -> out.add(attr.value()));
    }

    private void drawEffect(GuiGraphics ctx, Font font, int innerX, int innerW, int y, MobEffectInstance instance) {
        float fs = fontScale();

        int iconDrawW = Math.round(ATTR_ICON_SIZE * fs);
        int iconX = innerX + Math.max(0, (iconColW() - iconDrawW) / 2);
        Identifier effectSpriteId = Identifier.withDefaultNamespace("mob_effect/" +
                net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value()).getPath());
        ctx.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, effectSpriteId, iconX, y - 1, iconDrawW, iconDrawW);

        String duration = effectDuration(instance).getString();
        int durationW = (int) Math.ceil(font.width(duration) * fs);
        int spaceW = (int) Math.ceil(font.width(" ") * fs);
        int nameLeft = innerX + iconColW() + ICON_VALUE_GAP;
        int durationLeft = innerX + innerW - durationW;
        int maxNameW = Math.max(0, durationLeft - spaceW - nameLeft);
        String name = font.plainSubstrByWidth(effectDisplayName(instance).getString(), (int) (maxNameW / fs));

        ctx.pose().pushMatrix();
        ctx.pose().scale(fs, fs);
        int drawY = (int) (y / fs);
        ctx.drawString(font, name, (int) (nameLeft / fs), drawY, ValueColorHelper.textColor(colorBody()), true);
        ctx.drawString(font, duration, (int) (durationLeft / fs), drawY, ValueColorHelper.textColor(colorMuted()), true);
        ctx.pose().popMatrix();
    }

    private void showEffectTooltip(Font font, MobEffectInstance instance, int mouseX, int mouseY) {
        MobEffect effect = instance.getEffect().value();
        List<Component> lines = new ArrayList<>();

        lines.add(effectDisplayName(instance).copy().withStyle(effect.getCategory().getTooltipFormatting()));
        lines.add(Component.translatable("attributepanel.effects.duration", effectDuration(instance))
                .withStyle(ChatFormatting.GRAY));

        String descKey = effectDescriptionKey(effect);
        if (descKey != null) {
            lines.add(Component.empty());
            for (FormattedText part : font.getSplitter().splitLines(Component.translatable(descKey), EFFECT_DESC_WRAP_W, Style.EMPTY)) {
                lines.add(Component.literal(part.getString()).withStyle(ChatFormatting.GRAY));
            }
        }

        List<Component> modifierLines = new ArrayList<>();
        instance.getEffect().value().createModifiers(instance.getAmplifier(), (attr, mod) -> modifierLines.add(formatEffectModifier(attr, mod)));
        if (!modifierLines.isEmpty()) {
            lines.add(Component.empty());
            lines.add(Component.translatable("attributepanel.message.modifiers").withStyle(ChatFormatting.YELLOW));
            lines.addAll(modifierLines);
        }

        List<Component> hintLines = new ArrayList<>();
        if (EmiCompat.hasEffectEntry(effect)) {
            hintLines.add(Component.translatable("attributepanel.effects.emi_hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        Set<Attribute> linked = new HashSet<>();
        collectEffectAttributes(instance, linked);
        if (firstLinkedStatIndex(linked) >= 0) {
            hintLines.add(Component.translatable("attributepanel.effects.jump_hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (!hintLines.isEmpty()) {
            lines.add(Component.empty());
            lines.addAll(hintLines);
        }

        root.enqueueTooltip(lines, new ArrayList<>(Collections.nCopies(lines.size(), ItemStack.EMPTY)), mouseX, mouseY);
    }

    private static String effectDescriptionKey(MobEffect effect) {
        Language language = Language.getInstance();
        for (String suffix : EFFECT_DESC_SUFFIXES) {
            String key = effect.getDescriptionId() + suffix;
            if (language.has(key)) return key;
        }
        return null;
    }

    private static Component formatEffectModifier(Holder<Attribute> attr, AttributeModifier mod) {
        double amount = mod.amount();
        double shown = mod.operation() == AttributeModifier.Operation.ADD_VALUE ? amount : amount * 100.0;
        String key = (amount >= 0 ? "attribute.modifier.plus." : "attribute.modifier.take.") + mod.operation().id();
        return Component.translatable(key,
                        ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(Math.abs(shown)),
                        Component.translatable(attr.value().getDescriptionId()))
                .withStyle(attr.value().getStyle(amount >= 0));
    }

    private static final class NameSplit {
        final String cleanName;
        final String leadingIcon;

        NameSplit(String cleanName, String leadingIcon) {
            this.cleanName = cleanName;
            this.leadingIcon = leadingIcon;
        }
    }

    private static boolean isIconGlyph(int cp) {
        return isBMPPUA(cp) || isCJKCompat(cp) || isPlanePUA(cp);
    }

    private static boolean isBMPPUA(int cp) {
        return cp >= 0xE000 && cp <= 0xF8FF;
    }

    private static boolean isCJKCompat(int cp) {
        return cp >= 0xF900 && cp <= 0xFAFF;
    }

    private static boolean isPlanePUA(int cp) {
        return (cp >= 0xF0000 && cp <= 0xFFFFD) || (cp >= 0x100000 && cp <= 0x10FFFD);
    }

    private static NameSplit splitLeadingIcon(String s) {
        if (s == null) return new NameSplit("", null);

        String noCodes = stripSectionCodes(s);

        StringBuilder clean = new StringBuilder(noCodes.length());
        String leadingIcon = null;
        boolean tookIcon = false;

        for (int i = 0; i < noCodes.length(); ) {
            int cp = noCodes.codePointAt(i);
            int len = Character.charCount(cp);

            if (isIconGlyph(cp)) {
                if (!tookIcon) leadingIcon = new String(Character.toChars(cp));
                tookIcon = true;
                i += len;
                while (i < noCodes.length()) {
                    int cp2 = noCodes.codePointAt(i);
                    if (Character.isWhitespace(cp2)) i += Character.charCount(cp2);
                    else break;
                }
                continue;
            }

            clean.appendCodePoint(cp);
            i += len;
        }

        return new NameSplit(clean.toString().stripLeading(), leadingIcon);
    }

    private static String stripSectionCodes(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); ) {
            char ch = s.charAt(i);
            if (ch == '§') {
                if (i + 1 < s.length() && (s.charAt(i + 1) == 'x' || s.charAt(i + 1) == 'X')) {
                    i += 2;
                    for (int k = 0; k < 6 && i + 1 < s.length(); k++) {
                        if (s.charAt(i) == '§') i += 2;
                        else break;
                    }
                } else {
                    i = Math.min(i + 2, s.length());
                }
                continue;
            }
            int cp = s.codePointAt(i);
            out.appendCodePoint(cp);
            i += Character.charCount(cp);
        }
        return out.toString();
    }

    private int totalContentHeight() {
        if (items.isEmpty()) return 0;
        int last = prefixHeights.get(prefixHeights.size() - 1);
        return last + items.get(items.size() - 1).height;
    }

    private int prefixAt(int index) {
        if (index <= 0) return 0;
        if (index >= prefixHeights.size()) return totalContentHeight();
        return prefixHeights.get(index);
    }

    private int firstVisibleIndex(int offsetPx) {
        int lo = 0, hi = Math.max(0, prefixHeights.size() - 1);
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (prefixHeights.get(mid) <= offsetPx) lo = mid;
            else hi = mid - 1;
        }
        if (lo >= items.size()) lo = Math.max(0, items.size() - 1);
        if (!prefixHeights.isEmpty() && prefixHeights.get(lo) > offsetPx) return 0;
        return lo;
    }

    private void drawScrollbar(GuiGraphics ctx, int bgX, int bgY, int bgW, int innerY, int innerH, int contentH) {
        BarGeom g = computeBarGeom(bgX, bgY, bgW, innerY, innerH, contentH);
        if (!g.visible) return;

        int left = (int) Math.floor(g.x);
        int right = (int) Math.ceil(g.x + g.w);

        drawScrollbarPart(ctx, SCROLLBAR_TRACK, left, g.y, right - left, g.h, SCROLLBAR_TRACK_COLOR);
        drawScrollbarPart(ctx, SCROLLBAR_KNOB, left, g.knobY, right - left, g.knobH, SCROLLBAR_KNOB_COLOR);
    }

    private static void drawScrollbarPart(GuiGraphics ctx, Identifier texture, int x, int y, int width, int height, int fallbackColor) {
        if (!AnimatedTextures.exists(texture)) {
            ctx.fill(x, y, x + width, y + height, fallbackColor);
            return;
        }
        AnimatedTextures.blitScaled(ctx, texture, x, y, width, height);
    }

    private BarGeom computeBarGeom() {
        int bgX = root.left() - 16;
        int bgY = root.top();
        int bgW = root.panelWidth() + 16;
        int bgH = root.panelHeight();

        int innerY = bgY + PADDING_TOP;
        int innerH = Math.max(0, bgH - (PADDING_TOP + PADDING_BOTTOM));
        int contentH = totalContentHeight();

        return computeBarGeom(bgX, bgY, bgW, innerY, innerH, contentH);
    }

    private BarGeom computeBarGeom(int bgX, int bgY, int bgW, int innerY, int innerH, int contentH) {
        BarGeom g = new BarGeom();
        g.x = (bgX + bgW + SCROLLBAR_GAP) - 6.3f;
        g.y = innerY - 8;
        g.w = SCROLLBAR_W;
        g.h = Math.max(1, innerH);

        if (contentH <= innerH || contentH <= 0) {
            g.visible = false;
            return g;
        }
        g.visible = true;

        g.knobH = Math.max(8, (int) (g.h * (innerH / (float) contentH)));
        int maxOffsetPx = contentH - innerH;
        int offsetPx = Math.max(0, Math.min(scrollPx, maxOffsetPx));
        float pos = (maxOffsetPx <= 0) ? 0f : (offsetPx / (float) maxOffsetPx);
        g.knobY = g.y + (int) ((g.h - g.knobH) * pos);
        g.maxOffsetPx = maxOffsetPx;
        return g;
    }

    private int offsetFromBarPosition(int desiredKnobTop, BarGeom g) {
        int track = Math.max(1, g.h - g.knobH);
        int clampedTop = Math.max(0, Math.min(desiredKnobTop, track));
        float ratio = clampedTop / (float) track;
        return Math.round(ratio * g.maxOffsetPx);
    }

    private static final class BarGeom {
        float x, w;
        int y, h;
        int knobY, knobH;
        int maxOffsetPx;
        boolean visible;
    }

    private enum ItemType {
        DIVIDER, HEADER, STAT, EFFECT
    }

    private static class Item {
        final ItemType type;
        final int height;
        HeaderLayout header;
        StatRow stat;
        MobEffectInstance effect;

        private Item(ItemType t, int height) {
            this.type = t;
            this.height = height;
        }

        static Item divider() {
            return new Item(ItemType.DIVIDER, DIVIDER_TOTAL_H);
        }

        static Item header(HeaderLayout h) {
            Item it = new Item(ItemType.HEADER, ROW_H_TEXT + HEADER_AFTER_GAP);
            it.header = h;
            return it;
        }

        static Item stat(StatEntry se, Identifier icon) {
            Item it = new Item(ItemType.STAT, ROW_H_TEXT);
            it.stat = new StatRow(se, icon, icon == null, false);
            return it;
        }

        static Item statBullet(StatEntry se) {
            Item it = new Item(ItemType.STAT, ROW_H_TEXT);
            it.stat = new StatRow(se, null, true, false);
            return it;
        }

        static Item statBonus(StatEntry se, Identifier icon) {
            Item it = new Item(ItemType.STAT, ROW_H_TEXT);
            it.stat = new StatRow(se, icon, icon == null, true);
            return it;
        }

        static Item statBonusBullet(StatEntry se) {
            Item it = new Item(ItemType.STAT, ROW_H_TEXT);
            it.stat = new StatRow(se, null, true, true);
            return it;
        }

        static Item effect(MobEffectInstance instance) {
            Item it = new Item(ItemType.EFFECT, ROW_H_TEXT);
            it.effect = instance;
            return it;
        }
    }

    private static class StatRow {
        final StatEntry stat;
        final Identifier icon;
        final boolean bullet;
        final boolean inBonusesGroup;

        StatRow(StatEntry se, Identifier icon) {
            this(se, icon, false, false);
        }

        StatRow(StatEntry se, Identifier icon, boolean bullet, boolean inBonusesGroup) {
            this.stat = se;
            this.icon = icon;
            this.bullet = bullet;
            this.inBonusesGroup = inBonusesGroup;
        }
    }
    private void drawImprintPlate(GuiGraphics ctx, int x, int y, int w, int h, Component label,
                                  int fill, float cooldownFill, boolean active) {
        if (active) {
            float pulse = 0.5f + 0.5f * (float) Math.sin((System.currentTimeMillis() % 1400L) / 1400.0 * Math.PI * 2);
            fill = plateLighten(fill, 0.10f + pulse * 0.18f);
        }
        int top = plateLighten(fill, 0.18f);
        int bottom = plateDarken(fill, 0.12f);
        int border = plateDarken(fill, 0.45f);
        int shadow = 0x55000000;

        ctx.fill(x + 2, y + h, x + w, y + h + 1, shadow);
        ctx.fill(x + w, y + 2, x + w + 1, y + h, shadow);

        ctx.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, top, bottom);
        ctx.fillGradient(x, y + 2, x + 1, y + h - 2, top, bottom);
        ctx.fillGradient(x + w - 1, y + 2, x + w, y + h - 2, top, bottom);

        ctx.fill(x + 1, y, x + w - 1, y + 1, border);
        ctx.fill(x + 1, y + h - 1, x + w - 1, y + h, border);
        ctx.fill(x, y + 2, x + 1, y + h - 2, border);
        ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, border);

        ctx.fill(x + 2, y + 1, x + w - 2, y + 2, plateLighten(fill, 0.35f));

        if ((fill & 0xFFFFFF) != 0x444444) {
            drawPlateShine(ctx, x + 1, y + 1, w - 2, h - 2);
        }

        if (active) {
            float pulse = 0.5f + 0.5f * (float) Math.sin((System.currentTimeMillis() % 1400L) / 1400.0 * Math.PI * 2);
            int a = (int) (90 + pulse * 120) & 0xFF;
            int glow = (a << 24) | (fill & 0xFFFFFF);
            ctx.fill(x, y - 1, x + w, y, glow);
            ctx.fill(x, y + h, x + w, y + h + 1, glow);
            ctx.fill(x - 1, y, x, y + h, glow);
            ctx.fill(x + w, y, x + w + 1, y + h, glow);
        }

        if (cooldownFill < 1f) {
            float clamped = Math.max(0f, Math.min(1f, cooldownFill));
            int filledPx = (int) (clamped * (w - 2));
            int overlayX = x + 1 + filledPx;
            int overlayW = (w - 2) - filledPx;
            if (overlayW > 0) {
                ctx.fill(overlayX, y + 1, overlayX + overlayW, y + h - 1, 0xAA000000);
            }
        }

        Font font = root.mc().font;
        int textColor = cooldownFill >= 1f ? 0xFFFFFFFF : lerpArgb(0xFF888888, 0xFFFFFFFF, cooldownFill);
        int textY = y + (h - font.lineHeight) / 2 + 1;
        ctx.drawString(font, label, x + IMPRINTS_PLATE_PAD_X, textY, ValueColorHelper.textColor(textColor), true);
    }

    private static int plateLighten(int argb, float amt) {
        int a = (argb >> 24) & 0xFF;
        int r = plateClamp((int) (((argb >> 16) & 0xFF) + 255 * amt));
        int g = plateClamp((int) (((argb >> 8) & 0xFF) + 255 * amt));
        int b = plateClamp((int) ((argb & 0xFF) + 255 * amt));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int plateDarken(int argb, float amt) {
        int a = (argb >> 24) & 0xFF;
        int r = (int) (((argb >> 16) & 0xFF) * (1 - amt));
        int g = (int) (((argb >> 8) & 0xFF) * (1 - amt));
        int b = (int) ((argb & 0xFF) * (1 - amt));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int plateClamp(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }

    private static void drawPlateShine(GuiGraphics ctx, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return;
        float shinePos = (float) ((System.currentTimeMillis() % 2200L) / 2200.0);
        float bandHalf = 0.22f;
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < h; dy++) {
                float diagPos = ((float) dx / w + (float) dy / h) * 0.5f;
                float dist = Math.abs(diagPos - shinePos);
                if (dist < bandHalf) {
                    float intensity = (1.0f - dist / bandHalf) * 0.5f;
                    int alpha = (int) (intensity * 255) & 0xFF;
                    if (alpha <= 0) continue;
                    int color = (alpha << 24) | 0xFFFFFF;
                    ctx.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, color);
                }
            }
        }
    }

    private static int lerpArgb(int a, int b, float t) {
        int aa = (a >> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int ra = aa + (int) ((ba - aa) * t);
        int rr = ar + (int) ((br - ar) * t);
        int rg = ag + (int) ((bg - ag) * t);
        int rb = ab + (int) ((bb - ab) * t);
        return (ra << 24) | (rr << 16) | (rg << 8) | rb;
    }

    private static final int IMPRINT_WIN_MAX_CONTENT_H = 120;

    private void drawImprintWindow(GuiGraphics ctx, List<TieredMoreCompat.ImprintState> imprints,
                                   int mouseX, int mouseY) {
        Font font = root.mc().font;

        int rowH = IMPRINTS_PLATE_H + 2;
        int pad = IMPRINT_WIN_PAD;
        int titleH = font.lineHeight + 4;
        int plateTextGap = 4;

        Component header = Component.translatable("attributepanel.message.imprints", "IMPRINTS")
                .withStyle(ChatFormatting.GOLD);

        int contentW = font.width(header) + IMPRINT_WIN_HANDLE + 6;
        for (TieredMoreCompat.ImprintState imp : imprints) {
            int plateW = IMPRINTS_PLATE_PAD_X + font.width(Component.translatable(imp.plateNameKey()))
                    + IMPRINTS_PLATE_PAD_X;
            int valueW = font.width(imprintValueText(imp));
            contentW = Math.max(contentW, plateW + plateTextGap + valueW);
        }

        int titleGap = 2;

        int fullContentH = imprints.size() * rowH;
        int viewH = Math.min(fullContentH, IMPRINT_WIN_MAX_CONTENT_H);
        boolean scrollable = fullContentH > viewH;

        int winW = contentW + pad * 2 + (scrollable ? 4 : 0);
        int winH = titleH + titleGap + viewH + pad;

        int screenW = root.mc().getWindow().getGuiScaledWidth();
        int screenH = root.mc().getWindow().getGuiScaledHeight();

        if (!imprintWindowPosInit) {
            if (imprintPlateVisible) {
                imprintWindowX = imprintPlateX;
                imprintWindowY = imprintPlateY - winH - 2;
            } else {
                imprintWindowX = (screenW - winW) / 2;
                imprintWindowY = (screenH - winH) / 2;
            }
            imprintWindowPosInit = true;
        }

        imprintWindowX = Math.max(2, Math.min(imprintWindowX, screenW - winW - 2));
        imprintWindowY = Math.max(2, Math.min(imprintWindowY, screenH - winH - 2));

        int winX = imprintWindowX;
        int winY = imprintWindowY;
        imprintWindowW = winW;
        imprintWindowH = winH;


        int maxScroll = Math.max(0, fullContentH - viewH);
        if (imprintWindowScroll > maxScroll) imprintWindowScroll = maxScroll;
        if (imprintWindowScroll < 0) imprintWindowScroll = 0;


        int handleX = winX + winW - IMPRINT_WIN_HANDLE - 3;
        int handleY = winY + 3;
        hoveringImprintDragHandle = mouseX >= handleX && mouseX <= handleX + IMPRINT_WIN_HANDLE &&
                mouseY >= handleY && mouseY <= handleY + IMPRINT_WIN_HANDLE;

        ctx.pose().pushMatrix();
        ctx.pose().translate(0f, 0f);


        ctx.fill(winX - 1, winY - 1, winX + winW + 1, winY + winH + 1, 0xF0100010);
        ctx.fill(winX, winY, winX + winW, winY + winH, 0xF0100010);
        ctx.renderOutline(winX, winY, winW, winH, 0x66FFFFFF);

        ctx.fill(winX, winY, winX + winW, winY + titleH, 0x33FFFFFF);
        ctx.drawString(font, header, winX + pad, winY + 3, 0xFFFFD700, false);

        int gripColor = (hoveringImprintDragHandle || draggingImprintWindow) ? 0xFFFFE066 : 0xFF888888;
        for (int i = 0; i < 3; i++) {
            int gy = handleY + i * 2;
            ctx.fill(handleX, gy, handleX + IMPRINT_WIN_HANDLE, gy + 1, gripColor);
        }

        int contentX = winX + pad;
        int contentTop = winY + titleH + titleGap;
        int contentBottom = contentTop + viewH;
        ctx.enableScissor(winX, contentTop, winX + winW, contentBottom);

        int cy = contentTop - imprintWindowScroll;
        for (TieredMoreCompat.ImprintState imp : imprints) {
            Component name = Component.translatable(imp.plateNameKey());
            int plateW = IMPRINTS_PLATE_PAD_X + font.width(name) + IMPRINTS_PLATE_PAD_X;
            int fill = 0xFF000000 | (imp.plateColorRgb() & 0xFFFFFF);

            if (cy + rowH >= contentTop && cy <= contentBottom) {
                drawImprintPlate(ctx, contentX, cy, plateW, IMPRINTS_PLATE_H, name,
                        fill, imp.cooldownFill(), imp.active());

                Component value = imprintValueText(imp);
                int valueY = cy + (IMPRINTS_PLATE_H - font.lineHeight) / 2 + 1;
                ctx.drawString(font, value, contentX + plateW + plateTextGap, valueY, 0xFFBBBBBB, true);
            }
            cy += rowH;
        }
        ctx.disableScissor();

        if (scrollable) {
            int sbX = winX + winW - 3;
            int trackTop = contentTop;
            int trackH = viewH;
            ctx.fill(sbX, trackTop, sbX + 2, trackTop + trackH, 0x55000000);
            float knobH = Math.max(8, trackH * (viewH / (float) fullContentH));
            float knobY = trackTop + (trackH - knobH) * (imprintWindowScroll / (float) maxScroll);
            ctx.fill(sbX, (int) knobY, sbX + 2, (int) (knobY + knobH), 0xCCFFFFFF);
        }

        ctx.pose().popMatrix();
    }

    private Component imprintValueText(TieredMoreCompat.ImprintState imp) {
        StringBuilder sb = new StringBuilder();
        if (imp.stacks() > 1) sb.append("x").append(imp.stacks()).append("  ");
        String display = imp.valueDisplay();
        if (!"none".equals(display)) {
            if (imp.max() > 0f) {
                sb.append(formatImprintValue(imp.current(), display))
                        .append(" / ")
                        .append(formatImprintValue(imp.max(), display));
            } else {
                sb.append(formatImprintValue(imp.current(), display));
            }
        }
        return Component.literal(sb.toString());
    }

    private static String formatImprintValue(float value, String display) {
        if ("percent".equals(display)) {
            return Math.round(value * 100) + "%";
        }
        if ("seconds".equals(display)) {
            return trimFloat(value / 20f) + "s";
        }
        if ("amp_level".equals(display)) {
            return toRomanNumeral(Math.round(value) + 1);
        }
        return trimFloat(value);
    }

    private static final String[] ROMAN_NUMERALS =
            {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    private static String toRomanNumeral(int n) {
        if (n >= 0 && n < ROMAN_NUMERALS.length) return ROMAN_NUMERALS[n];
        return Integer.toString(n);
    }

    private static String trimFloat(float v) {
        if (v == Math.rint(v)) return Integer.toString((int) v);
        return NUM_FMT.get().format(v);
    }

    private void drawGlobalBonusTooltip(GuiGraphics ctx, int mouseX, int mouseY) {
        Player player = root.mc().player;
        if (player == null) return;

        if (cachedTooltipData == null) {
            Map<String, Double> flatMap = new TreeMap<>();
            Map<String, Double> baseMultMap = new TreeMap<>();
            Map<String, Double> totalMultMap = new TreeMap<>();

            for (Holder<Attribute> entry : BuiltInRegistries.ATTRIBUTE.listElements().toList()) {
                Attribute attr = entry.value();
                AttributeInstance instance = player.getAttribute(entry);
                if (instance == null || instance.getModifiers().isEmpty()) continue;

                String attrName = Component.translatable(attr.getDescriptionId()).getString();

                for (AttributeModifier mod : instance.getModifiers()) {
                    double value = mod.amount();
                    if (Math.abs(value) < 0.0001) continue;

                    switch (mod.operation()) {
                        case ADD_VALUE -> flatMap.merge(attrName, value, Double::sum);
                        case ADD_MULTIPLIED_BASE -> baseMultMap.merge(attrName, value, Double::sum);
                        case ADD_MULTIPLIED_TOTAL -> totalMultMap.merge(attrName, value, Double:: sum);
                    }
                }
            }

            List<Component> allLines = new ArrayList<>();
            List<ItemStack> allIcons = new ArrayList<>();

            allLines.add(Component.translatable("attributepanel.message.bonuses").withStyle(ChatFormatting.GOLD));
            allIcons.add(ItemStack.EMPTY);

            boolean addedAny = false;

            for (String attr : flatMap.keySet()) {
                double value = flatMap.get(attr);
                allLines.add(Component.literal(String.format("- %s: %+,.2f", attr, value)).withStyle(ChatFormatting.GREEN));
                allIcons.add(ItemStack.EMPTY);
                addedAny = true;
            }
            for (String attr : baseMultMap.keySet()) {
                double value = baseMultMap.get(attr);
                allLines.add(Component.literal(String.format("- %s: %+d%% Base", attr, (int) (value * 100))).withStyle(ChatFormatting.GREEN));
                allIcons.add(ItemStack.EMPTY);
                addedAny = true;
            }
            for (String attr : totalMultMap.keySet()) {
                double value = totalMultMap.get(attr);
                allLines.add(Component.literal(String.format("- %s: %+d%% Total", attr, (int) (value * 100))).withStyle(ChatFormatting.GREEN));
                allIcons.add(ItemStack.EMPTY);
                addedAny = true;
            }

            if (!addedAny) {
                allLines.add(Component.literal("No active modifiers").withStyle(ChatFormatting.GRAY));
                allIcons.add(ItemStack.EMPTY);
            }

            Font font = root.mc().font;
            int screenHeight = root.mc().getWindow().getGuiScaledHeight();
            int lineHeight = font.lineHeight + 2;

            int maxWidth = 0;
            for (Component line : allLines) {
                int w = font.width(line);
                if (w > maxWidth) maxWidth = w;
            }

            int tooltipWidth = maxWidth + 16;
            int maxVisibleLines = Math.min(20, (screenHeight - mouseY - 20) / lineHeight);
            int tooltipHeight = Math.min(allLines.size(), maxVisibleLines) * lineHeight;

            cachedTooltipData = new TooltipRenderData(allLines, allIcons, tooltipWidth, tooltipHeight, maxVisibleLines, allLines.size());
        }

        Font font = root.mc().font;
        int lineHeight = font.lineHeight + 2;

        if (cachedTooltipData.totalLines <= cachedTooltipData.maxVisibleLines) {
            globalTooltipScrollOffset = 0;
            root.enqueueTooltip(cachedTooltipData.allLines, cachedTooltipData.allIcons, mouseX, mouseY);
        } else {
            int maxScroll = Math.max(0, (cachedTooltipData.totalLines - cachedTooltipData.maxVisibleLines) * lineHeight);
            if (globalTooltipScrollOffset > maxScroll) globalTooltipScrollOffset = maxScroll;
            if (globalTooltipScrollOffset < 0) globalTooltipScrollOffset = 0;

            int startLine = globalTooltipScrollOffset / lineHeight;
            int endLine = Math.min(cachedTooltipData.totalLines, startLine + cachedTooltipData.maxVisibleLines);

            List<Component> visibleLines = new ArrayList<>();
            List<ItemStack> visibleIcons = new ArrayList<>(cachedTooltipData.allIcons.subList(startLine, endLine));

            int paddingNeeded = cachedTooltipData.tooltipWidth;
            for (int i = startLine; i < endLine; i++) {
                Component line = cachedTooltipData.allLines.get(i);
                int currentWidth = font.width(line);
                int neededPadding = paddingNeeded - currentWidth - 16;

                if (neededPadding > 0) {
                    int spaces = neededPadding / font.width(" ") + 1;
                    String padding = " ".repeat(spaces);
                    MutableComponent paddedLine = line.copy().append(Component.literal(padding));
                    visibleLines.add(paddedLine);
                } else {
                    visibleLines.add(line);
                }
            }

            root.enqueueTooltip(visibleLines, visibleIcons, mouseX, mouseY);

            int tooltipX = mouseX + 12;
            int tooltipY = mouseY - 12;

            int contentHeight = cachedTooltipData.totalLines * lineHeight;
            int visibleHeight = cachedTooltipData.tooltipHeight;

            if (contentHeight > visibleHeight) {
                float scrollbarH = visibleHeight;
                float knobH = Math.max(20, scrollbarH * (visibleHeight / (float) contentHeight));
                float scrollRatio = globalTooltipScrollOffset / (float) maxScroll;
                float knobY = tooltipY + (scrollbarH - knobH) * scrollRatio;

                int scrollbarX = tooltipX + cachedTooltipData.tooltipWidth + 2;

                ctx.fill(scrollbarX, tooltipY, scrollbarX + 3, tooltipY + (int) scrollbarH, 0x66000000);
                ctx.fill(scrollbarX, (int) knobY, scrollbarX + 3, (int) (knobY + knobH), 0xCCFFFFFF);
            }
        }
    }
    private boolean hasFocus = false;

    @Override
    public void setFocused(boolean focused) {
        this.hasFocus = focused;
        this.searchFocused = focused && searchVisible;
        if (this.searchFocused) {
            caret = searchText.length();
            clearSelection();
        }
    }

    @Override
    public boolean isFocused() {
        return hasFocus;
    }

    @Override
    public NarratableEntry.NarrationPriority narrationPriority() {
        return NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput builder) {
    }
}