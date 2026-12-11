package World;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

import org.joml.Vector2i;
import org.joml.Vector3f;
import org.joml.Vector3i;

import Core.Frustum;

public class ChunkStackManager {
    private static final int LOADS_PER_FRAME = 2;

    private final Map<Vector2i, ChunkStack> stacks = new HashMap<>();
    private final Queue<Vector2i> loadQueue = new ArrayDeque<>();
    private final Queue<Vector2i> unloadQueue = new ArrayDeque<>();
    private final TerrainGenerator terrainGenerator;
    private final int renderDistance;
    private Vector2i playerStack;

    public ChunkStackManager(long seed, int renderDistance) {
        this.terrainGenerator = new TerrainGenerator(seed);
        this.renderDistance = renderDistance;
    }

    public void update(Vector3f playerPosition) {
        Vector2i current = stackPositionOf(Math.round(playerPosition.x), Math.round(playerPosition.z));
        if (!current.equals(playerStack)) {
            playerStack = current;
            fillQueues(current);
        }

        while (!unloadQueue.isEmpty()) {
            ChunkStack stack = stacks.remove(unloadQueue.poll());
            if (stack != null) {
                stack.cleanup();
            }
        }
        for (int i = 0; i < LOADS_PER_FRAME && !loadQueue.isEmpty(); i++) {
            loadStack(loadQueue.poll());
        }
    }

    public void loadStack(Vector2i position) {
        if (stacks.containsKey(position)) {
            return;
        }
        ChunkStack stack = new ChunkStack(position, this);
        for (int x = 0; x < Chunk.CHUNK_SIZE; x++) {
            for (int z = 0; z < Chunk.CHUNK_SIZE; z++) {
                int height = terrainGenerator.getHeight(position.x * Chunk.CHUNK_SIZE + x, position.y * Chunk.CHUNK_SIZE + z);
                for (int y = 0; y < height; y++) {
                    Block block = y == height - 1 ? Block.GRASS : Block.DIRT;
                    stack.setBlock(x, y, z, (byte) block.ordinal());
                }
            }
        }
        stack.buildMesh();
        stacks.put(position, stack);
    }

    public boolean isLoaded(Vector3f worldPosition) {
        return getStackAt(Math.round(worldPosition.x), Math.round(worldPosition.z)) != null;
    }

    public boolean isBlockAt(Vector3i position) {
        ChunkStack stack = getStackAt(position.x, position.z);
        if (stack == null || position.y < 0 || position.y >= ChunkStack.HEIGHT) {
            return false;
        }
        return stack.getBlock(Math.floorMod(position.x, Chunk.CHUNK_SIZE), position.y,
                Math.floorMod(position.z, Chunk.CHUNK_SIZE)) != Block.AIR.ordinal();
    }

    public void setBlockAt(Vector3i position, byte block) {
        ChunkStack stack = getStackAt(position.x, position.z);
        if (stack == null) {
            throw new IllegalArgumentException("No chunk stack loaded at " + position);
        }
        stack.setBlock(Math.floorMod(position.x, Chunk.CHUNK_SIZE), position.y,
                Math.floorMod(position.z, Chunk.CHUNK_SIZE), block);
        stack.buildMesh();
    }

    public void render(Frustum frustum) {
        for (ChunkStack stack : stacks.values()) {
            stack.render(frustum);
        }
    }

    public void cleanup() {
        for (ChunkStack stack : stacks.values()) {
            stack.cleanup();
        }
        stacks.clear();
    }

    private void fillQueues(Vector2i centre) {
        loadQueue.clear();
        unloadQueue.clear();
        for (int x = centre.x - renderDistance; x <= centre.x + renderDistance; x++) {
            for (int z = centre.y - renderDistance; z <= centre.y + renderDistance; z++) {
                Vector2i position = new Vector2i(x, z);
                if (!stacks.containsKey(position)) {
                    loadQueue.add(position);
                }
            }
        }
        for (Vector2i position : stacks.keySet()) {
            if (Math.abs(position.x - centre.x) > renderDistance || Math.abs(position.y - centre.y) > renderDistance) {
                unloadQueue.add(position);
            }
        }
    }

    private ChunkStack getStackAt(int blockX, int blockZ) {
        return stacks.get(stackPositionOf(blockX, blockZ));
    }

    private static Vector2i stackPositionOf(int blockX, int blockZ) {
        return new Vector2i(Math.floorDiv(blockX, Chunk.CHUNK_SIZE), Math.floorDiv(blockZ, Chunk.CHUNK_SIZE));
    }
}
