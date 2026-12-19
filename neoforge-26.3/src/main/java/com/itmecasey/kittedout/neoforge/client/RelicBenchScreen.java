package com.itmecasey.kittedout.neoforge.client;

import com.itmecasey.barelycore.api.client.Canvas;
import com.itmecasey.barelycore.api.client.screen.CoreContainerScreen;
import com.itmecasey.barelycore.api.client.widget.TextButton;
import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import com.itmecasey.barelycore.api.theme.Theme.Color;
import com.itmecasey.kittedout.api.KittedOutApi;
import com.itmecasey.kittedout.api.RelicUpgradeDefinition;
import com.itmecasey.kittedout.neoforge.KittedOutConfig;
import com.itmecasey.kittedout.neoforge.KittedOutPayloads;
import com.itmecasey.kittedout.neoforge.RelicBenchMenu;
import com.itmecasey.kittedout.neoforge.RelicItem;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Barely Core screen for the Relic Bench workstation. */
public class RelicBenchScreen extends CoreContainerScreen<RelicBenchMenu> {
    public RelicBenchScreen(RelicBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, RelicBenchMenu.WIDTH, RelicBenchMenu.HEIGHT);
    }

    @Override
    protected void initWidgets() {
        int left = panelLeft();
        int top = panelTop();
        addRenderableWidget(new TextButton(left + 44, top + 58, 44,
                Component.translatable("gui.kittedout.bench.apply"),
                () -> BarelyCorePayloads.sendToServer(new KittedOutPayloads.BenchAction(menu.pos(), KittedOutPayloads.BenchAction.ACTION_APPLY))));
        addRenderableWidget(new TextButton(left + 94, top + 58, 44,
                Component.translatable("gui.kittedout.bench.toggle"),
                () -> BarelyCorePayloads.sendToServer(new KittedOutPayloads.BenchAction(menu.pos(), KittedOutPayloads.BenchAction.ACTION_TOGGLE))));
    }

    @Override
    protected void drawLabels(Canvas canvas, int mouseX, int mouseY) {
        canvas.text(title, 8, 6, canvas.color(Color.TEXT));
        canvas.text(Component.translatable("gui.kittedout.bench.relic"), 38, 22, canvas.color(Color.TEXT_MUTED));
        canvas.text(Component.translatable("gui.kittedout.bench.reagent"), 106, 22, canvas.color(Color.TEXT_MUTED));

        ItemStack stack = menu.relicStack();
        if (stack.getItem() instanceof RelicItem relic) {
            int tier = RelicItem.getTier(stack);
            boolean on = RelicItem.isEnabled(stack);
            Component state = Component.translatable(on ? "screen.kittedout.gear_settings.on" : "screen.kittedout.gear_settings.off");
            canvas.text(Component.translatable("gui.kittedout.bench.status", tier, state), 68, 39,
                    on ? canvas.color(Color.TEXT) : canvas.color(Color.TEXT_MUTED));
            if (relic.kind().hasCharges()) {
                canvas.text(Component.translatable("gui.kittedout.bench.charges",
                        RelicItem.getCharges(stack), KittedOutConfig.charmMaxCharges()), 68, 49, canvas.color(Color.TEXT));
            } else if (relic.kind().hasEnergy()) {
                canvas.text(Component.translatable("gui.kittedout.bench.energy", RelicItem.getEnergy(stack)),
                        64, 49, canvas.color(Color.TEXT));
            } else {
                String id = BuiltInRegistries.ITEM.getKey(relic).toString();
                Optional<RelicUpgradeDefinition> next = KittedOutApi.nextUpgrade(id, tier);
                if (next.isPresent()) {
                    canvas.text(Component.translatable("gui.kittedout.bench.xp", next.get().xpCost()),
                            72, 49, canvas.color(Color.TEXT_MUTED));
                }
            }
        }
    }
}
