package World;

import java.util.ArrayList;

import org.joml.Vector2i;
import org.joml.Vector3i;

import Core.Frustum;
import Core.Mesh;
import Core.TextureAtlas;
import Core.UvRect;

public class ChunkStack {
    public static final int CHUNKS_PER_STACK = 16;
    public static final int HEIGHT = CHUNKS_PER_STACK * Chunk.CHUNK_SIZE;

    private final Vector2i position;
    private final Chunk[] chunks = new Chunk[CHUNKS_PER_STACK];
    private final ChunkStackManager manager;
    private Mesh mesh;

    ChunkStack(Vector2i position, ChunkStackManager manager) {
        this.manager = manager;
        this.position = position;
        for (int i = 0; i < CHUNKS_PER_STACK; i++) {
            chunks[i] = new Chunk();
        }
    }

    public byte getBlock(int x, int y, int z) {
        return chunks[y / Chunk.CHUNK_SIZE].getBlock(x, y % Chunk.CHUNK_SIZE, z);
    }

    public void setBlock(int x, int y, int z, byte block) {
        chunks[y / Chunk.CHUNK_SIZE].setBlock(x, y % Chunk.CHUNK_SIZE, z, block);
    }

    public void buildMesh() {
        ArrayList<Float> vertices = new ArrayList<>();
        for (int x = 0; x < Chunk.CHUNK_SIZE; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                for (int z = 0; z < Chunk.CHUNK_SIZE; z++) {
                    if (isSolid(x, y, z)) {
                        addBlock(vertices, x, y, z);
                    }
                }
            }
        }

        float[] data = new float[vertices.size()];
        for (int i = 0; i < data.length; i++) {
            data[i] = vertices.get(i);
        }
        cleanup();
        mesh = new Mesh(data, data.length / 5);
    }

    public void render(Frustum frustum) {
        float minX = position.x * Chunk.CHUNK_SIZE - 0.5f;
        float minZ = position.y * Chunk.CHUNK_SIZE - 0.5f;
        if (mesh != null && frustum.isBoxVisible(minX, -0.5f, minZ, minX + Chunk.CHUNK_SIZE, HEIGHT, minZ + Chunk.CHUNK_SIZE)) {
            mesh.draw();
        }
    }

    public void cleanup() {
        if (mesh != null) {
            mesh.cleanup();
        }
    }

    private void addBlock(ArrayList<Float> vertices, int x, int y, int z) {
        TextureAtlas.BlockTextures texture = textureFor(getBlock(x, y, z));
        float worldX = position.x * Chunk.CHUNK_SIZE + x;
        float worldZ = position.y * Chunk.CHUNK_SIZE + z;

        for (Face face : Face.values()) {
            if (isSolid(x + face.dx, y + face.dy, z + face.dz)) {
                continue;
            }
            UvRect uv = TextureAtlas.textureMapping(texture, TextureAtlas.atlasSlotFor(face));
            for (int quadIndex : Face.QUAD_INDICES) {
                float[] corner = face.corner(quadIndex);
                float[] cornerUv = Face.CORNER_UVS[quadIndex];
                vertices.add(corner[0] + worldX);
                vertices.add(corner[1] + y);
                vertices.add(corner[2] + worldZ);
                vertices.add(uv.getUMin() + cornerUv[0] * (uv.getUMax() - uv.getUMin()));
                vertices.add(uv.getVMin() + cornerUv[1] * (uv.getVMax() - uv.getVMin()));
            }
        }
    }

    private boolean isSolid(int x, int y, int z) {
        if (y < 0) return true;          
        if (y >= HEIGHT) return false;   

        boolean insideThisStack = x >= 0 && x < Chunk.CHUNK_SIZE && z >= 0 && z < Chunk.CHUNK_SIZE;
        if (insideThisStack) {
            return getBlock(x, y, z) != Block.AIR.ordinal();
        }

        int worldX = position.x * Chunk.CHUNK_SIZE + x;
        int worldZ = position.y * Chunk.CHUNK_SIZE + z;
        return manager.isBlockAt(new Vector3i(worldX, y, worldZ));
    }

    private static TextureAtlas.BlockTextures textureFor(byte block) {
        return switch (Block.values()[block]) {
            case GRASS -> TextureAtlas.BlockTextures.GRASS;
            case DIRT -> TextureAtlas.BlockTextures.DIRT;
            case STONE -> TextureAtlas.BlockTextures.STONE;
            case AIR -> throw new IllegalArgumentException("AIR has no texture");
        };
    }
}
