package org.conspiracraft.entities.types;

import org.conspiracraft.entities.Entity;
import org.joml.Matrix4f;
import org.joml.Vector2i;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class EntityType {
    public int id;
    public String name;
    public Vector2i atlasOffset = null;
    public float size = 1.f;
    public Vector3f scale = new Vector3f(1);
    public boolean vulnerable = false;
    public EntityType() {}
    public EntityType(String name) {this.id = EntityTypes.entityTypeMap.size(); this.name = name;}
    public Entity createEntity(Vector3d pos, Matrix4f matrix, float scaleOffset) {
        return new Entity(this, pos, matrix, scaleOffset);
    }
    public EntityType atlasOffset(int x, int y) {
        atlasOffset = new Vector2i(x, y);
        return this;
    }
    public EntityType setScale(float x, float y, float z) {
        scale.set(x, y, z);
        return this;
    }
    public Vector3f getScale() {
        return new Vector3f(scale);
    }
    public EntityType vulnerable() {
        this.vulnerable = true;
        return this;
    }
}
