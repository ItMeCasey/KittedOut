package com.itmecasey.kittedout.neoforge.client;

import com.itmecasey.kitted.api.client.AccessoryRendererRegistry;
import com.itmecasey.kitted.api.client.IAccessoryRenderer;
import com.itmecasey.kittedout.neoforge.KittedOutContent;
import com.itmecasey.kittedout.neoforge.RelicKind;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.HumanoidModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Registers Kitted 3D accessory renderers for all visible slots (back, cape, belt, neck, wrist).
 */
public final class KittedOutRenderers {
    private KittedOutRenderers() {
    }

    public static void registerAll() {
        for (RelicKind kind : RelicKind.values()) {
            switch (kind.slot()) {
                case "back", "cape", "belt", "neck", "wrist" ->
                        AccessoryRendererRegistry.register(KittedOutContent.getRelic(kind), new BodyAnchorRenderer(kind));
                default -> {
                }
            }
        }
    }

    private record BodyAnchorRenderer(RelicKind kind) implements IAccessoryRenderer {
        @Override
        public void submit(ItemStack stack, Identifier slotId, int index, PoseStack poseStack,
                           SubmitNodeCollector collector, int lightCoords, HumanoidRenderState state,
                           HumanoidModel<?> model) {
            poseStack.pushPose();
            switch (kind.slot()) {
                case "wrist" -> model.rightArm.translateAndRotate(poseStack);
                default -> model.body.translateAndRotate(poseStack);
            }
            poseStack.popPose();
        }
    }
}
