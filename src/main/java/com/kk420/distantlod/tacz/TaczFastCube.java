package com.kk420.distantlod.tacz;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import com.tacz.guns.client.model.bedrock.BedrockVertex;
import net.minecraft.util.FastColor;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * TaCZ (Timeless and Classics Zero) compatibility.
 * Same vertex output as TaCZ's BedrockCubeBox/BedrockCubePerFace.compile, but:
 *  - no per-vertex Vector4f / per-face Vector3f allocations (the matrix math is done inline),
 *  - the colour is packed once per cube instead of once per vertex,
 *  - faces TaCZ marks as empty (all four corners are the same shared point) are skipped;
 *    they are zero-area quads and never visible.
 */
public final class TaczFastCube {
    private TaczFastCube() {}

    public static void compile(BedrockPolygon[] polygons, PoseStack.Pose pose, VertexConsumer consumer,
                               int light, int overlay, float red, float green, float blue, float alpha) {
        Matrix4f m = pose.pose();
        Matrix3f n = pose.normal();
        final float m00 = m.m00(), m01 = m.m01(), m02 = m.m02();
        final float m10 = m.m10(), m11 = m.m11(), m12 = m.m12();
        final float m20 = m.m20(), m21 = m.m21(), m22 = m.m22();
        final float m30 = m.m30(), m31 = m.m31(), m32 = m.m32();
        final float n00 = n.m00(), n01 = n.m01(), n02 = n.m02();
        final float n10 = n.m10(), n11 = n.m11(), n12 = n.m12();
        final float n20 = n.m20(), n21 = n.m21(), n22 = n.m22();
        final int color = FastColor.ARGB32.colorFromFloat(alpha, red, green, blue);

        for (BedrockPolygon polygon : polygons) {
            BedrockVertex[] vs = polygon.vertices;
            if (vs.length == 4 && vs[0].pos == vs[1].pos && vs[1].pos == vs[2].pos && vs[2].pos == vs[3].pos) {
                continue; // TaCZ "empty" face: four copies of one point
            }
            Vector3f pn = polygon.normal;
            float nx = n00 * pn.x + n10 * pn.y + n20 * pn.z;
            float ny = n01 * pn.x + n11 * pn.y + n21 * pn.z;
            float nz = n02 * pn.x + n12 * pn.y + n22 * pn.z;

            for (BedrockVertex v : vs) {
                float x = v.pos.x / 16.0F;
                float y = v.pos.y / 16.0F;
                float z = v.pos.z / 16.0F;
                consumer.addVertex(
                        m00 * x + m10 * y + m20 * z + m30,
                        m01 * x + m11 * y + m21 * z + m31,
                        m02 * x + m12 * y + m22 * z + m32,
                        color, v.u, v.v, overlay, light, nx, ny, nz);
            }
        }
    }
}
