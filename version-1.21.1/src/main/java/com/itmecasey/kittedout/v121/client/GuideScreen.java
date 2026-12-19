package com.itmecasey.kittedout.v121.client;

import com.itmecasey.barelycore.api.client.Canvas;
import com.itmecasey.barelycore.api.client.screen.CoreContainerScreen;
import com.itmecasey.barelycore.api.client.widget.GlyphButton;
import com.itmecasey.barelycore.api.client.widget.TextButton;
import com.itmecasey.barelycore.api.gui.Glyph;
import com.itmecasey.barelycore.api.theme.Theme.Color;
import com.itmecasey.kittedout.ModInfo;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Kitted Out Guide book following the Barely Core book standard (336x228, sidebar chapters, locked recipe slots). */
public class GuideScreen extends CoreContainerScreen<GuideMenu> {
    private static final int WIDTH = 336;
    private static final int HEIGHT = 228;
    private static final int SIDE = 98;
    private static final int ACCENT = 0xFF2EC4D6;
    static final int RECIPE_Y = 56;
    static final int BODY_X = SIDE + 10;
    static final int BODY_WIDTH = WIDTH - BODY_X - 10;

    record Page(String key, ItemStack result, String[] cells) {
    }

    record Chapter(String key, ItemStack icon, List<Page> pages) {
    }

    private List<Chapter> chapters;
    private int chapterIdx;
    private int pageIdx;
    private GlyphButton prevBtn;
    private GlyphButton nextBtn;

    public GuideScreen() {
        super(new GuideMenu(), Minecraft.getInstance().player.getInventory(),
                Component.translatable("item.kittedout.guide_book"), WIDTH, HEIGHT);
    }

    private static ItemStack stack(String id) {
        if (id == null || id.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ResourceLocation ident = ResourceLocation.parse(id.contains(":") ? id : ModInfo.ID + ":" + id);
        return new ItemStack(BuiltInRegistries.ITEM.get(ident));
    }

    private static Page text(String key) {
        return new Page(key, null, null);
    }

    private static Page recipe(String resultId, String... cells) {
        return new Page("recipe", stack(resultId), cells);
    }

    private static List<Chapter> buildChapters() {
        return List.of(
                new Chapter("start", stack("guide_book"), List.of(
                        text("start_1"),
                        text("start_2")
                )),
                new Chapter("rings", stack("skybound_ring"), List.of(
                        text("magnet_ring"),
                        text("skybound_ring")
                )),
                new Chapter("neck", stack("tidecaller_amulet"), List.of(
                        text("tidecaller_amulet"),
                        text("emberward_pendant")
                )),
                new Chapter("back", stack("boost_pack"), List.of(
                        text("glider_wing"),
                        text("boost_pack")
                )),
                new Chapter("belt", stack("stride_belt"), List.of(
                        text("stride_belt"),
                        text("miners_belt")
                )),
                new Chapter("wrist", stack("climbing_claws"), List.of(
                        text("brawlers_bracer"),
                        text("climbing_claws")
                )),
                new Chapter("charm", stack("undying_charm"), List.of(
                        text("undying_charm"),
                        text("void_anchor_charm")
                )),
                new Chapter("cape", stack("featherfall_cloak"), List.of(
                        text("featherfall_cloak"),
                        text("phantom_cloak")
                )),
                new Chapter("bench", stack("relic_bench"), List.of(
                        text("bench_1"),
                        text("bench_2"),
                        recipe("relic_bench",
                                "minecraft:amethyst_shard", "minecraft:gold_ingot", "minecraft:amethyst_shard",
                                "minecraft:dark_oak_planks", "minecraft:crying_obsidian", "minecraft:dark_oak_planks",
                                "minecraft:polished_deepslate", "minecraft:polished_deepslate", "minecraft:polished_deepslate")
                )),
                new Chapter("recipes", stack("magnet_ring"), List.of(
                        recipe("guide_book",
                                "minecraft:book", "minecraft:amethyst_shard", "",
                                "", "", "",
                                "", "", ""),
                        recipe("magnet_ring",
                                "minecraft:redstone", "minecraft:iron_ingot", "minecraft:lapis_lazuli",
                                "minecraft:iron_ingot", "", "minecraft:iron_ingot",
                                "", "minecraft:iron_ingot", ""),
                        recipe("skybound_ring",
                                "minecraft:feather", "minecraft:nether_star", "minecraft:feather",
                                "minecraft:gold_ingot", "minecraft:elytra", "minecraft:gold_ingot",
                                "", "minecraft:gold_ingot", "")
                ))
        );
    }

    @Override
    protected void initWidgets() {
        chapters = buildChapters();
        int left = panelLeft();
        int top = panelTop();
        int y = top + 22;
        for (int i = 0; i < chapters.size(); i++) {
            final int idx = i;
            Chapter ch = chapters.get(i);
            addRenderableWidget(new TextButton(left + 6, y, SIDE - 12,
                    Component.translatable("book.kittedout.chapter." + ch.key),
                    () -> {
                        chapterIdx = idx;
                        pageIdx = 0;
                        syncRecipe();
                    }));
            y += 19;
        }
        prevBtn = addRenderableWidget(GlyphButton.plain(left + BODY_X + 60, top + HEIGHT - 22, 16,
                Glyph.CHEVRON_LEFT, () -> false, () -> stepPage(-1), Component.translatable("book.kittedout.prev")));
        nextBtn = addRenderableWidget(GlyphButton.plain(left + WIDTH - 84, top + HEIGHT - 22, 16,
                Glyph.CHEVRON_RIGHT, () -> false, () -> stepPage(1), Component.translatable("book.kittedout.next")));
        syncRecipe();
    }

    private void stepPage(int delta) {
        Chapter ch = chapters.get(chapterIdx);
        int next = pageIdx + delta;
        if (next >= 0 && next < ch.pages.size()) {
            pageIdx = next;
        } else if (delta > 0 && chapterIdx + 1 < chapters.size()) {
            chapterIdx++;
            pageIdx = 0;
        } else if (delta < 0 && chapterIdx > 0) {
            chapterIdx--;
            pageIdx = chapters.get(chapterIdx).pages.size() - 1;
        }
        syncRecipe();
    }

    private void syncRecipe() {
        Page p = chapters.get(chapterIdx).pages.get(pageIdx);
        if (p.result != null && p.cells != null) {
            ItemStack[] stacks = new ItemStack[9];
            for (int i = 0; i < 9; i++) {
                stacks[i] = (i < p.cells.length) ? stack(p.cells[i]) : ItemStack.EMPTY;
            }
            menu.showRecipe(stacks, p.result);
        } else {
            menu.clearRecipe();
        }
        if (prevBtn != null) {
            prevBtn.active = !(chapterIdx == 0 && pageIdx == 0);
        }
        if (nextBtn != null) {
            nextBtn.active = !(chapterIdx == chapters.size() - 1 && pageIdx == chapters.get(chapterIdx).pages.size() - 1);
        }
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int buttonNum, ClickType input) {
        // Locked display-only slots
    }

    @Override
    protected void drawLabels(Canvas canvas, int mouseX, int mouseY) {
        canvas.text(title, 8, 6, canvas.color(Color.TEXT));
        Chapter ch = chapters.get(chapterIdx);
        Page p = ch.pages.get(pageIdx);
        Component pageTitle = p.result != null
                ? p.result.getHoverName()
                : Component.translatable("book.kittedout." + p.key + ".title");
        canvas.text(pageTitle, BODY_X, 24, canvas.color(Color.TEXT));
        canvas.fill(BODY_X, 36, WIDTH - 10, 37, canvas.color(Color.TEXT_MUTED));

        if (p.result == null) {
            String body = Component.translatable("book.kittedout." + p.key).getString();
            var lines = font.split(Component.literal(body), BODY_WIDTH);
            int ty = 44;
            for (var line : lines) {
                canvas.raw().drawString(canvas.font(), line, BODY_X, ty, canvas.color(Color.TEXT), false);
                ty += 11;
            }
        } else {
            canvas.text(Component.literal("->"), BODY_X + 86, RECIPE_Y + 22, canvas.color(Color.TEXT));
        }

        String counter = (pageIdx + 1) + " / " + ch.pages.size();
        canvas.text(Component.literal(counter), BODY_X + 94, HEIGHT - 18, canvas.color(Color.TEXT_MUTED));
    }
}
