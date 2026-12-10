package World;

public class ChunkBad {
    public static final int CHUNK_SIZE = 16;

    private final byte[] blocks = new byte[CHUNK_SIZE * CHUNK_SIZE * CHUNK_SIZE];

    public byte getBlock(int x, int y, int z) {
        return blocks[index(x, y, z)];
    }

    public void setBlock(int x, int y, int z, byte block) {
        int i = index(x, y, z);
        blocks[i] = block;
    }

    private static int index(int x, int y, int z) {
        if (x < 0 || x >= CHUNK_SIZE || y < 0 || y >= CHUNK_SIZE || z < 0 || z >= CHUNK_SIZE) {
            throw new IndexOutOfBoundsException("Block outside chunk: " + x + ", " + y + ", " + z);
        }
        return (y * CHUNK_SIZE + z) * CHUNK_SIZE + x;
    }

}
