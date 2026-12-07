package org.conspiracraft.entities.types;

import static org.conspiracraft.entities.types.EntityTypes.entityTypeMap;

public class ComplexEntityType extends EntityType {
    public ComplexEntityType(String name) {
        this.id = entityTypeMap.size();
        this.name = name;
    }
}
