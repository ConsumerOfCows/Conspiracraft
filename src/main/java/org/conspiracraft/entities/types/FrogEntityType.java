package org.conspiracraft.entities.types;

import org.conspiracraft.entities.Entity;
import org.conspiracraft.entities.FrogEntity;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class FrogEntityType extends ComplexEntityType {
    public FrogEntityType(String name) {
        super(name);
    }
    @Override
    public Entity createEntity(Vector3d pos, Matrix4f matrix, float scaleOffset) {
        return new FrogEntity(this, pos, matrix, scaleOffset);
    }
}
