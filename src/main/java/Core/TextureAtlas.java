package Core;

import java.util.HashMap;
import java.util.Map;

import World.Face;

public class TextureAtlas {

    private static final int TEXTURE_SIZE = 32;
    private static final int  RELATIVE_ATLAS_WIDTH = 4;
    private static final int RELATIVE_ATLAS_HEIGHT= 4;

    public enum BlockTextures {
        GRASS,
        DIRT,
        STONE,
        SAND,
        SNOW,
        WOOD,
        LEAF,
    }

    public static final int TOP = 0;
    public static final int SIDE = 1;
    public static final int BOTTOM = 2;


    public static int atlasSlotFor(Face face) {
        return switch (face) {
            case TOP    -> TextureAtlas.TOP;
            case BOTTOM -> TextureAtlas.BOTTOM;
            default     -> TextureAtlas.SIDE;
        };
    }

    public static final Map<BlockTextures, int[]> TEXTURE_ATLAS_RELATIVE_INDEX = new HashMap<>() {{
        put(BlockTextures.GRASS, new int[]{ 10, 7, 6 });
        put(BlockTextures.DIRT, new int[]{ 6, 6, 6 });
        put(BlockTextures.STONE, new int[]{ 9,9,9 });
    }};

    public static UvRect textureMapping(BlockTextures blockTexture, int faceSlot) {
        int[] indices = TEXTURE_ATLAS_RELATIVE_INDEX.get(blockTexture);
        if (indices == null) {
            throw new IllegalArgumentException("No atlas entry for " + blockTexture);
        }
        int index = indices[faceSlot];
        int tileX = index % RELATIVE_ATLAS_WIDTH;
        int tileY = index / RELATIVE_ATLAS_WIDTH;

        float uMin = (float) tileX / RELATIVE_ATLAS_WIDTH;
        float uMax = (float) (tileX + 1) / RELATIVE_ATLAS_WIDTH;
        float vMin = 1.0f - (float) (tileY + 1) / RELATIVE_ATLAS_HEIGHT;
        float vMax = 1.0f - (float) tileY / RELATIVE_ATLAS_HEIGHT;

        return new UvRect(uMin, vMin, uMax, vMax);
}

}
