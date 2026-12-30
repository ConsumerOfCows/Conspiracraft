package org.conspiracraft.world.trees.canopies;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import org.conspiracraft.blocks.types.BlockTypes;
import org.conspiracraft.world.Chunk;
import org.conspiracraft.world.LongPos;

import java.util.Random;

import static org.conspiracraft.world.World.getBlockWorldgen;
import static org.conspiracraft.world.World.isAir;

public class AppleCanopy extends Canopy {

    private static void addToMap(Long2IntOpenHashMap map, long pos, int blockType, int blockSubType) {
        map.put(pos, Chunk.packInts(blockType, blockSubType));
    }
    
    public static Long2IntOpenHashMap generateCanopy(Random random, Long2IntOpenHashMap blocks, int x, int y, int z, int blockType, int blockSubType, int trunkHeight, long treeOrigin) {
        int height = trunkHeight-4;
        int i = 3;
        boolean small = true;
        for (int lY = y; lY >= y - height;) {
            i++;
            //if (lY > y-(height*0.5f)) {i--;}
            int radius = (int) (i*(small ? 1.f : 2.f));
            for (int lX = x - radius; lX <= x + radius; lX++) {
                for (int lZ = z - radius; lZ <= z + radius; lZ++) {
                    int xDist = lX - x;
                    int zDist = lZ - z;
                    int dist = xDist * xDist + zDist * zDist;
                    if (dist <= radius * 2) {
                        addToMap(blocks, LongPos.pack(lX, lY, lZ), blockType, blockSubType);
                        float chance = random.nextFloat();
                        if (chance < 0.05f) {
                            addToMap(blocks, LongPos.pack(lX, lY+1, lZ), blockType, blockSubType);
                        } else if (chance < 0.4f) {
                            addToMap(blocks, LongPos.pack(lX, lY-1, lZ), blockType, blockSubType);
                            if (chance < 0.07f) {
                                addToMap(blocks, LongPos.pack(lX, lY-2, lZ), BlockTypes.APPLE.id, 0);
                            }
                        } else if (chance < 0.5f) {
                            addToMap(blocks, LongPos.pack(lX, lY-1, lZ), BlockTypes.APPLE.id, 0);
                        }
                    }
                }
            }
            lY-=random.nextInt(1, 2);
            small = !small;
        }
        addToMap(blocks, LongPos.pack(x, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x-1, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x+1, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x, y, z-1), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x, y, z+1), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x-1, y, z-1), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x+1, y, z+1), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x-1, y, z-1), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x+1, y, z+1), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x-2, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x+2, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x, y, z-2), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x, y, z+2), blockType, blockSubType);

        y++;
        addToMap(blocks, LongPos.pack(x, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x-1, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x+1, y, z), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x, y, z-1), blockType, blockSubType);
        addToMap(blocks, LongPos.pack(x, y, z+1), blockType, blockSubType);
        return blocks;
    }

    private static boolean solid(int block) {
        if (block == 0) {return false;}
        return BlockTypes.blockTypes[block >> 16].blockProperties.isSolid;
    }
}