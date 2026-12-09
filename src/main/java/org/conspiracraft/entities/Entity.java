package org.conspiracraft.entities;

import org.conspiracraft.Main;
import org.conspiracraft.audio.AudioController;
import org.conspiracraft.audio.BlockSFX;
import org.conspiracraft.audio.Source;
import org.conspiracraft.blocks.Material;
import org.conspiracraft.blocks.Materials;
import org.conspiracraft.blocks.types.BlockTypes;
import org.conspiracraft.effects.Particle;
import org.conspiracraft.entities.types.EntityType;
import org.conspiracraft.entities.types.EntityTypes;
import org.conspiracraft.graphics.textures.Textures;
import org.conspiracraft.physics.AABB;
import org.conspiracraft.utils.Utils;
import org.joml.*;

import java.lang.Math;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.conspiracraft.graphics.Renderer.*;
import static org.conspiracraft.graphics.Renderer.warpOffset;
import static org.conspiracraft.world.World.*;
import static org.lwjgl.vulkan.EXTExtendedDynamicState3.vkCmdSetPolygonModeEXT;
import static org.lwjgl.vulkan.VK10.VK_POLYGON_MODE_FILL;
import static org.lwjgl.vulkan.VK10.VK_POLYGON_MODE_LINE;

public class Entity {
    public static int dataLength = 26; //excludes this int
    public EntityType type;
    public Matrix4f matrix;
    public Vector3d pos;
    public Vector3d vel;
    public Vector3f dir;
    public Random rand;
    public boolean prevOnSolid = true;
    public boolean bobbingDir = true;
    public double prevBobbing = 0d;
    public double bobbing = 0d;
    public float bobbingScale = 0.f;
    public float dynamicSpeed = 0.f;
    public float dynamicSpeedOld = 0.f;

    public AABB aabb;
    public Entity(EntityType type, Vector3d pos, Matrix4f matrix, float scaleOffset) {
        this.type = type;
        this.matrix = matrix;
        if (scaleOffset != Float.MAX_VALUE) {
            this.matrix.scale(this.type.size + scaleOffset);
        }
        this.pos = pos;
        Vector3f scale = type.getScale();
        scale.mul(matrix.getScale(new Vector3f()));
        bobbingScale = scale.y() * -0.05f;
        scale.div(2);
        aabb = new AABB(pos.x()-scale.x(), pos.x()+scale.x(), pos.y()-scale.y(), pos.y()+scale.y(), pos.z()-scale.z(), pos.z()+scale.z());
        vel = new Vector3d();
        dir = new Vector3f();
        rand = new Random();
    }

    public boolean hostile() {return EntityTags.hostile.tagged.contains(type.id);}
    public boolean playerCollidesWith() {return true;}
    public static Entity load(int i, int[] data) {
        EntityType entityType = EntityTypes.entityTypeMap.get(data[i++]);
        Vector3d pos = new Vector3d(data[i++]+(0.000000001d*data[i++]), data[i++]+(0.000000001d*data[i++]), data[i++]+(0.000000001d*data[i++]));
        float[] matrixData = new float[16];
        for (int cI = 0; cI < 16; cI++) {
            matrixData[cI] = data[i++]/1000f;
        }
        Matrix4f newMatrix = new Matrix4f().set(matrixData);
        Entity entity = entityType.createEntity(pos, newMatrix, Float.MAX_VALUE);
        entity.vel.set(data[i++], data[i++], data[i++]).div(1000);
        return entity;
    }
    public int[] getData() { //needs to save pos
        int[] data = new int[dataLength+1];
        int offset = 0;
        data[offset++] = dataLength;
        data[offset++] = EntityTypes.getId(type);
        data[offset++] = (int)pos.x();
        data[offset++] = (int)((pos.x()%1)*1000000000);
        data[offset++] = (int)pos.y();
        data[offset++] = (int)((pos.y()%1)*1000000000);
        data[offset++] = (int)pos.z();
        data[offset++] = (int)((pos.z()%1)*1000000000);
        float[] matrixData = new float[16];
        matrix.get(matrixData);
        for (int cI = 0; cI < 16; cI++) {
            data[offset++] = (int)(matrixData[cI]*1000);
        }
        data[offset++] = (int) (vel.x()*1000);
        data[offset++] = (int) (vel.y()*1000);
        data[offset++] = (int) (vel.z()*1000);
        return data;
    }

    public Vector3d prevPos = new Vector3d();
    public boolean tick() {
        return false;
    }
    public boolean baseTick() {
        if (hp <= 0) {return true;}
        prevPos.set(pos);
        prevBobbing = bobbing;
        return false;
    }
    public void baseTickEnd(Vector3f scale, Matrix4f newMatrix) {
        if (newMatrix.isFinite()) {matrix.set(newMatrix);}
        Vector3f scaledScale = new Vector3f(scale).mul(type.getScale());
        pos.set(aabb.xMin+(scaledScale.x()*0.5f), aabb.yMin+(scaledScale.y()*0.5f), aabb.zMin+(scaledScale.z()*0.5f));
        dynamicSpeedOld = dynamicSpeed;
        dynamicSpeed = (float) Math.clamp((vel.length() - 0.1f) * 4, 0, 1);
    }

    public int hp = 20;
    public long prevHurt = 0;
    public void hurt(int dmg, Vector3f knockback) {
        if (type.vulnerable) {
            prevHurt = Main.currentTick;
            hp -= dmg;
            vel.add(knockback);
            hurtFX();
        }
    }
    public void hurtFX() {}

    public void stepFx(Random rand, int blockOn) {
        BlockSFX stepSFX = BlockTypes.blockTypes[blockOn >> 16].blockProperties.blockSFX;
        if (stepSFX != null && stepSFX.stepIds.length > 0) {
            Source stepSource = new Source(new Vector3f(pos), (stepSFX.stepGain + ((stepSFX.stepGain * rand.nextFloat()) / 3))*0.5f, stepSFX.stepPitch + ((stepSFX.stepPitch * rand.nextFloat()) / 3), 0, 0);
            AudioController.disposableSources.add(stepSource);
            stepSource.setVel(new Vector3f(vel));
            stepSource.play((stepSFX.stepIds[stepSFX.stepIds.length == 1 ? 0 : rand.nextInt(stepSFX.stepIds.length - 1)]), true);
        }
    }

    public void addParticle(Vector3d particlePos, int blockOn) {
        Particle particle = new Particle(new Vector3d(particlePos), new Matrix4f().scale(0.075f + (float) (0.1f * Math.random())));
        particle.vel.set((float) (Math.random() - 0.5f) / 4, (float) (Math.random()) / 15, (float) (Math.random() - 0.5f) / 4);
        particle.tex = Textures.materials;
        Material[] mats = BlockTypes.blockTypes[blockOn >> 16].materialsArr;
        int id = mats[(int) (Math.random()*mats.length)].id()*3;
        particle.texOffset.set((id* Materials.materialWidth)%Textures.materials.width, Materials.materialHeight*(id/(Textures.materials.width/Materials.materialWidth)));
        effects.addLast(particle);
    }

    public void draw() {
        drawBase();
    }
    public void drawBase() {
        pushUBO.updateTex(Textures.entities);
        pushUBO.updateAtlasOffset(type.atlasOffset);
        pushUBO.updateSize(new Vector2i(EntityTypes.entityTexWidth));
        Matrix4f interpolatedMatrix = new Matrix4f(matrix);
        Vector3d interpolatedPos = Utils.getInterpolatedVec(prevPos, pos);
        interpolatedMatrix.setTranslation((float) (interpolatedPos.x()-warpOffset.x()), (float) (interpolatedPos.y()-warpOffset.y()), (float) (interpolatedPos.z()-warpOffset.z()));
        drawCube(interpolatedMatrix, new Vector4f(0.95f, 0.95f, 0.95f, 1.f));
        drawDebug();
    }
    public static final AtomicBoolean showDebug = new AtomicBoolean(false);
    public void drawDebug() {
        if (showDebug.get()) {
            vkCmdSetPolygonModeEXT(currentCmdBuffer, VK_POLYGON_MODE_LINE);
            pushUBO.updateTex(null);
            Matrix4f interpolatedMatrix = new Matrix4f();
            Vector3d interpolatedPos = new Vector3d(aabb.xMin, aabb.yMin, aabb.zMin);
            interpolatedMatrix.setTranslation((float) (interpolatedPos.x() - warpOffset.x()), (float) (interpolatedPos.y() - warpOffset.y()), (float) (interpolatedPos.z() - warpOffset.z()));
            interpolatedMatrix.scale((float) (aabb.xMax - aabb.xMin), (float) (aabb.yMax - aabb.yMin), (float) (aabb.zMax - aabb.zMin));
            drawCubeUncentered(interpolatedMatrix, new Vector4f(0.95f, 0.95f, 0.95f, 1.f));
            vkCmdSetPolygonModeEXT(currentCmdBuffer, VK_POLYGON_MODE_FILL);
        }
    }
    public Vector4f getColor() {
        return Main.currentTick-prevHurt < 8 ? new Vector4f(2.f, 0.5f, 0.5f, 1.f) : new Vector4f(1.f);
    }
}
