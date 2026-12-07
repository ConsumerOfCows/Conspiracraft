package org.conspiracraft.entities.types;

import org.conspiracraft.entities.Entity;
import org.conspiracraft.entities.FireballEntity;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class FireballEntityType extends EntityType {
    public FireballEntityType(String name) {
        super(name);
    }
    @Override
    public Entity createEntity(Vector3d pos, Matrix4f matrix, float scaleOffset) {
        return new FireballEntity(this, pos, matrix, scaleOffset);
    }
}
