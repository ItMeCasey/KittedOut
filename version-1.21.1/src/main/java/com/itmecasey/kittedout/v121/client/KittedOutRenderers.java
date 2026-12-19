package com.itmecasey.kittedout.v121.client;

import com.itmecasey.kitted.api.client.AccessoryRendererRegistry;
import com.itmecasey.kitted.api.client.IAccessoryRenderer;
import com.itmecasey.kittedout.v121.KittedOutContent;
import com.itmecasey.kittedout.v121.RelicKind;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Registers Kitted 3D accessory anchor renderers for visible slots on MC 1.21.1. */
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
        public void render(ItemStack stack, ResourceLocation slotId, int index, PoseStack poseStack,
                           MultiBufferSource buffers, int lightCoords, LivingEntity wearer,
                           HumanoidModel<?> model, float partialTick) {
            poseStack.pushPose();
            switch (kind.slot()) {
                case "wrist" -> model.rightArm.translateAndRotate(poseStack);
                default -> model.body.translateAndRotate(poseStack);
            }
            poseStack.popPose();
        }
    }
}
