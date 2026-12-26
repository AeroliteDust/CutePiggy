package net.cutepiggy.client;

import java.util.Arrays;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

final class PiggyModel extends EntityModel<PiggyRenderer.State> {
    private static final PigRig RIG = PigRig.load();
    private final ModelPart[] parts = new ModelPart[RIG.bones().size()];
    private final float[] offsets = new float[parts.length*9];

    PiggyModel(ModelPart root) {
        super(root);
        for (int i = 0; i < parts.length; i++) {
            var bone = RIG.bones().get(i);
            ModelPart parent = bone.parent() < 0 ? root : parts[bone.parent()];
            parts[i] = parent.getChild(bone.name());
        }
    }

    private static PartPose pose(float[] v, float[] r) {
        return PartPose.offsetAndRotation(v[0], v[1], v[2], r[0], r[1], r[2]);
    }

    static LayerDefinition layer(boolean saddle) {
        var mesh = new MeshDefinition();
        var parts = new PartDefinition[RIG.bones().size()];
        for (int i = 0; i < parts.length; i++) {
            var bone = RIG.bones().get(i);
            var parent = bone.parent() < 0 ? mesh.getRoot() : parts[bone.parent()];
            var part = parent.addOrReplaceChild(bone.name(), CubeListBuilder.create(),
                    pose(bone.pivot(), bone.rotation()));
            parts[i] = part;
            if (saddle) {
                if (bone.name().equals("body")) {
                    // Keep the game's equipment UVs and resource-pack lookup. Fit its 10x16x8
                    // saddle shell to this 14x11x16 body, with a small gap to avoid z-fighting.
                    part.addOrReplaceChild("saddle", CubeListBuilder.create().texOffs(28,8)
                            .addBox(-5f,-8f,-4f,10f,16f,8f),
                            new PartPose(0f,-.5f,0f,(float)(Math.PI/2),0f,0f,1.428f,1.018f,1.41f));
                }
                continue;
            }
            int j = 0;
            for (var box : bone.boxes()) {
                var at = box.at();
                var size = box.size();
                // Per-cube pivots matter for the four tilted smile segments.
                part.addOrReplaceChild("box_" + j++, CubeListBuilder.create()
                        .texOffs(box.uv()[0], box.uv()[1])
                        .addBox(at[0], at[1], at[2], size[0], size[1], size[2]),
                        pose(box.pivot(), box.rotation()));
            }
        }
        return LayerDefinition.create(mesh,64,64);
    }

    @Override
    public void setupAnim(PiggyRenderer.State state) {
        super.setupAnim(state);
        Arrays.fill(offsets, 0f);
        Locomotion.pose(RIG, state.motion, state.elapsed, state.ageInTicks, state.gaitPhase, state.gaitSpeed, offsets);
        for (int i = 0; i < parts.length; i++) {
            var p = parts[i];
            int j = i*9;
            p.x += offsets[j];
            p.y += offsets[j+1];
            p.z += offsets[j+2];
            p.xRot += offsets[j+3];
            p.yRot += offsets[j+4];
            p.zRot += offsets[j+5];
            p.xScale *= 1+offsets[j+6];
            p.yScale *= 1+offsets[j+7];
            p.zScale *= 1+offsets[j+8];
        }
    }
}
