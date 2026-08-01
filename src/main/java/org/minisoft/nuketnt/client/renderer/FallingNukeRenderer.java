package org.minisoft.nuketnt.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.minisoft.nuketnt.entity.FallingNukeEntity;

class FallingNukeRenderState extends EntityRenderState {}

public class FallingNukeRenderer extends EntityRenderer<FallingNukeEntity, FallingNukeRenderState> {

    public FallingNukeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public FallingNukeRenderState createRenderState() {
        return new FallingNukeRenderState();
    }

    @Override
    public void extractRenderState(FallingNukeEntity entity, FallingNukeRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
    }

    @Override
    public void submit(FallingNukeRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // 空实现 —— 什么都不画，核弹完全隐形
        super.submit(state, poseStack, submitNodeCollector, camera);
    }


}