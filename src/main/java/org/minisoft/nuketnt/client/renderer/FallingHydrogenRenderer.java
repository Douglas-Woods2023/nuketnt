package org.minisoft.nuketnt.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.minisoft.nuketnt.entity.FallingHydrogenEntity;

class FallingHydrogenRenderState extends EntityRenderState {}

public class FallingHydrogenRenderer extends EntityRenderer<FallingHydrogenEntity, FallingHydrogenRenderState> {

    public FallingHydrogenRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public FallingHydrogenRenderState createRenderState() {
        return new FallingHydrogenRenderState();
    }

    @Override
    public void extractRenderState(FallingHydrogenEntity entity, FallingHydrogenRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
    }

    @Override
    public void submit(FallingHydrogenRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // 氢弹下落时完全隐形（和原子弹一样，看不见更致命）
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}