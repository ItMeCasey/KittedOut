package com.itmecasey.kittedout.v121.client;

import com.itmecasey.barelycore.api.client.Canvas;
import com.itmecasey.barelycore.api.client.Panels;
import com.itmecasey.barelycore.api.client.screen.CoreScreen;
import com.itmecasey.barelycore.api.client.widget.SlideSwitch;
import com.itmecasey.barelycore.api.client.widget.TextButton;
import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import com.itmecasey.barelycore.api.theme.Theme.Color;
import com.itmecasey.kitted.api.AccessoryHelper;
import com.itmecasey.kittedout.v121.KittedOutConfig;
import com.itmecasey.kittedout.v121.KittedOutPayloads;
import com.itmecasey.kittedout.v121.RelicItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Barely Core screen opened via keybind showing all equipped Kitted gear and allowing
 * the player to toggle and inspect settings for each worn relic.
 */
public class GearSettingsScreen extends CoreScreen {
    private static final int WIDTH = 184;
    private static final int HEIGHT = 216;
    private static final int ROW_H = 24;
    private static final int MAX_VISIBLE = 7;

    private static final List<ResourceLocation> KITTED_SLOTS = List.of(
            ResourceLocation.fromNamespaceAndPath("kitted", "ring"),
            ResourceLocation.fromNamespaceAndPath("kitted", "neck"),
            ResourceLocation.fromNamespaceAndPath("kitted", "back"),
            ResourceLocation.fromNamespaceAndPath("kitted", "belt"),
            ResourceLocation.fromNamespaceAndPath("kitted", "wrist"),
            ResourceLocation.fromNamespaceAndPath("kitted", "charm"),
            ResourceLocation.fromNamespaceAndPath("kitted", "cape")
    );

    private record Entry(ResourceLocation slotId, int slotIndex, ItemStack stack) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public GearSettingsScreen() {
        super(Component.translatable("screen.kittedout.gear_settings"), WIDTH, HEIGHT);
    }

    @Override
    protected void initWidgets() {
        entries.clear();
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            for (ResourceLocation slotId : KITTED_SLOTS) {
                List<ItemStack> equipped = AccessoryHelper.getEquipped(player, slotId);
                for (int i = 0; i < equipped.size(); i++) {
                    ItemStack stack = equipped.get(i);
                    if (!stack.isEmpty()) {
                        entries.add(new Entry(slotId, i, stack));
                    }
                }
            }
        }

        int left = panelLeft();
        int top = panelTop();
        int rowTop = top + 24;
        int count = Math.min(entries.size(), MAX_VISIBLE);
        for (int i = 0; i < count; i++) {
            Entry entry = entries.get(i);
            int y = rowTop + i * ROW_H;
            if (entry.stack().getItem() instanceof RelicItem) {
                addRenderableWidget(new SlideSwitch(
                        left + WIDTH - SlideSwitch.WIDTH - 10,
                        y + 6,
                        () -> RelicItem.isEnabled(entry.stack()),
                        () -> {
                            RelicItem.setEnabled(entry.stack(), !RelicItem.isEnabled(entry.stack()));
                            BarelyCorePayloads.sendToServer(new KittedOutPayloads.GearToggle(entry.slotId(), entry.slotIndex()));
                        },
                        Component.empty()));
            }
        }

        addRenderableWidget(new TextButton(left + (WIDTH - 64) / 2, top + HEIGHT - 22, 64,
                Component.translatable("gui.done"), this::onClose));
    }

    @Override
    protected void drawBackground(Canvas canvas, int mouseX, int mouseY, float partialTick) {
        super.drawBackground(canvas, mouseX, mouseY, partialTick);
        int left = panelLeft();
        int top = panelTop();
        if (entries.isEmpty()) {
            Component empty = Component.translatable("screen.kittedout.gear_settings.empty");
            int textW = font.width(empty);
            canvas.text(empty, left + (WIDTH - textW) / 2, top + HEIGHT / 2 - 4, canvas.color(Color.TEXT_MUTED));
            return;
        }

        int rowTop = top + 24;
        int count = Math.min(entries.size(), MAX_VISIBLE);
        for (int i = 0; i < count; i++) {
            Entry entry = entries.get(i);
            int y = rowTop + i * ROW_H;
            Panels.slot(canvas, left + 9, y + 2);
            canvas.item(entry.stack(), left + 10, y + 3);
            canvas.text(entry.stack().getHoverName(), left + 32, y + 2, canvas.color(Color.TEXT));
            Component slotName = Component.translatable("kitted.slot." + entry.slotId().getNamespace() + "." + entry.slotId().getPath());
            Component subtitle;
            if (entry.stack().getItem() instanceof RelicItem relic) {
                int tier = RelicItem.getTier(entry.stack());
                if (relic.kind().hasCharges()) {
                    subtitle = Component.translatable("screen.kittedout.gear_settings.charges",
                            slotName, tier, RelicItem.getCharges(entry.stack()), KittedOutConfig.charmMaxCharges());
                } else if (relic.kind().hasEnergy()) {
                    subtitle = Component.translatable("screen.kittedout.gear_settings.energy",
                            slotName, tier, RelicItem.getEnergy(entry.stack()));
                } else {
                    subtitle = Component.translatable("screen.kittedout.gear_settings.tier", slotName, tier);
                }
            } else {
                subtitle = slotName;
            }
            canvas.text(subtitle, left + 32, y + 12, canvas.color(Color.TEXT_MUTED));
        }
    }
}
