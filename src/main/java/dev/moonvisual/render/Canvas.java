package dev.moonvisual.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Colored, depth-tested geometry in world coordinates. Valid for one frame only. */
public final class Canvas {
    private final VertexConsumer buffer;
    private final Matrix4f matrix;
    private final Vec3d camera;
    public final Vec3d right, up;
    public final float tickDelta;

    public Canvas(WorldRenderContext context) {
        Camera cam = context.camera();
        buffer = context.consumers().getBuffer(RenderLayer.getDebugQuads());
        matrix = context.matrixStack().peek().getPositionMatrix();
        camera = cam.getPos();
        right = vec(new Vector3f(1, 0, 0).rotate(cam.getRotation()));
        up = vec(new Vector3f(0, 1, 0).rotate(cam.getRotation()));
        tickDelta = context.tickCounter().getTickDelta(false);
    }
    private static Vec3d vec(Vector3f v) { return new Vec3d(v.x, v.y, v.z); }

    private void vertex(Vec3d p, int color) {
        buffer.vertex(matrix, (float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z)).color(color);
    }
    public void quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        vertex(a, color); vertex(b, color); vertex(c, color); vertex(d, color);
    }
    public void triangle(Vec3d a, Vec3d b, Vec3d c, int color) { quad(a, b, c, c, color); }

    /** Thin camera-facing line. */
    public void line(Vec3d a, Vec3d b, double width, int color) {
        Vec3d side = b.subtract(a).crossProduct(camera.subtract(a)).normalize().multiply(width / 2);
        quad(a.add(side), b.add(side), b.subtract(side), a.subtract(side), color);
    }
    public static int alpha(int color, float factor) {
        int a = Math.max(0, Math.min(255, Math.round((color >>> 24) * factor)));
        return (a << 24) | (color & 0xFFFFFF);
    }
}
