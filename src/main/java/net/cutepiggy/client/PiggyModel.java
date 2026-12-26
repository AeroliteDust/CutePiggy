package net.cutepiggy.client;

import java.util.Arrays;
import net.cutepiggy.entity.CutePiggyEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

final class PiggyModel extends HierarchicalModel<CutePiggyEntity> {
    private final ModelPart root;
    private float partialTick;
    private static final PigRig RIG = PigRig.load();
    private final ModelPart[] parts = new ModelPart[RIG.bones().size()];
    private final float[] offsets = new float[parts.length*9];

    PiggyModel(ModelPart root, boolean saddle) {
        this.root = root;
        for (int i = 0; i < parts.length; i++) {
            var bone = RIG.bones().get(i);
            ModelPart parent = bone.parent() < 0 ? root : parts[bone.parent()];
            parts[i] = parent.getChild(bone.name());
            if (saddle && bone.name().equals("body")) {
                // 1.21.1 PartPose stores no scale. Set it once on this rigid child,
                // outside the animated parts array so bone resets do not erase it.
                ModelPart shell = parts[i].getChild("saddle");
                shell.xScale = 1.428f;
                shell.yScale = 1.018f;
                shell.zScale = 1.41f;
            }
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void prepareMobModel(CutePiggyEntity pig, float limbSwing, float swingAmount, float partialTick) {
        super.prepareMobModel(pig, limbSwing, swingAmount, partialTick);
        this.partialTick = partialTick;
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
                            PartPose.offsetAndRotation(0f,-.5f,0f,(float)(Math.PI/2),0f,0f));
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
        return LayerDefinition.create(mesh, 64, saddle ? 32 : 64);
    }

    @Override
    public void setupAnim(CutePiggyEntity pig, float limbSwing, float swingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // This model is reused across pigs. The main and saddle pass sample the same clock.
        Arrays.fill(offsets, 0f);
        var frame = PiggyRenderer.frame(pig, partialTick);
        Locomotion.pose(RIG, frame.motion(), frame.elapsed(), ageInTicks,
                pig.gaitPhase(partialTick), pig.gaitSpeed(partialTick), offsets);
        for (int i = 0; i < parts.length; i++) {
            var p = parts[i];
            p.resetPose();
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
