package org.conspiracraft.entities.types;

import org.conspiracraft.entities.Entity;
import org.conspiracraft.entities.ZombieEntity;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class ZombieEntityType extends ComplexEntityType {
    public ZombieEntityType(String name) {
        super(name);
    }
    @Override
    public Entity createEntity(Vector3d pos, Matrix4f matrix, float scaleOffset) {
        return new ZombieEntity(this, pos, matrix, scaleOffset);
    }
}
