package org.conspiracraft.rooms;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public class Room {
    public Long2ObjectOpenHashMap<Cell> cells;
    public Room() {
        cells = new Long2ObjectOpenHashMap<>();
    }
    public Room(Long2ObjectOpenHashMap<Cell> cells) {
        this.cells = cells;
    }
}
