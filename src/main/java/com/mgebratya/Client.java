package com.mgebratya;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = MgeMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Client {
    private static final ModelLayerLocation FURRY =
            new ModelLayerLocation(new ResourceLocation(MgeMod.ID, "furry"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(FURRY, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
            PartDefinition head = mesh.getRoot().getChild("head");
            head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(0, 32)
                    .addBox(-4f, -11f, -1f, 3, 3, 1), PartPose.ZERO);
            head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 32)
                    .addBox(1f, -11f, -1f, 3, 3, 1), PartPose.ZERO);
            head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(16, 32)
                    .addBox(-2f, -3f, -6f, 4, 3, 2), PartPose.ZERO);
            mesh.getRoot().getChild("body").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 32)
                    .addBox(-2f, -1f, 0f, 4, 4, 10), PartPose.offsetAndRotation(0f, 10f, 2f, -0.5f, 0f, 0f));
            return LayerDefinition.create(mesh, 64, 64);
        });
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        for (var type : MgeMod.MOBS) {
            e.registerEntityRenderer(type.get(), ctx -> new Renderer(ctx, type == MgeMod.FURRY));
        }
    }

    private static class Renderer extends HumanoidMobRenderer<Brother, HumanoidModel<Brother>> {
        private final boolean furry;

        Renderer(EntityRendererProvider.Context ctx, boolean furry) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(furry ? FURRY : ModelLayers.PLAYER)), 0.5f);
            this.furry = furry;
        }

        @Override
        protected void scale(Brother mob, PoseStack pose, float partial) {
            if (!furry) pose.scale(1.2f, 1.05f, 1.2f);
        }

        @Override
        public ResourceLocation getTextureLocation(Brother mob) {
            String name = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()).getPath();
            return new ResourceLocation(MgeMod.ID, "textures/entity/" + name + ".png");
        }
    }
}
