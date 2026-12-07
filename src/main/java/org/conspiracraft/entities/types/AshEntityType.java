package org.conspiracraft.entities.types;

import org.conspiracraft.entities.AshEntity;
import org.conspiracraft.entities.Entity;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class AshEntityType extends EntityType {
    public AshEntityType(String name) {
        super(name);
    }
    @Override
    public Entity createEntity(Vector3d pos, Matrix4f matrix, float scaleOffset) {
        return new AshEntity(this, pos, matrix, scaleOffset);
    }
}
