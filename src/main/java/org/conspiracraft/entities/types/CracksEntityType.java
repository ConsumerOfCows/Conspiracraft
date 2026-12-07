package org.conspiracraft.entities.types;

import org.conspiracraft.entities.CracksEntity;
import org.conspiracraft.entities.Entity;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class CracksEntityType extends EntityType {
    public CracksEntityType(String name) {
        super(name);
    }
    @Override
    public Entity createEntity(Vector3d pos, Matrix4f matrix, float scaleOffset) {
        return new CracksEntity(this, pos, matrix, scaleOffset);
    }
}
