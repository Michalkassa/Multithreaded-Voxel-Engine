package World;

public class Chunk{
    public static final int CHUNK_SIZE = 16;

    private byte[] blocks;
    private int nonAirCount;

    public byte getBlock(int x, int y, int z) {
        if(isEmpty()){
            return (byte) Block.AIR.ordinal();
        }
        return blocks[index(x, y, z)];
    }

    public void setBlock(int x, int y, int z, byte block) {
        if(isEmpty()){
            if (block == (byte) Block.AIR.ordinal()) return; 
           blocks = new byte[CHUNK_SIZE * CHUNK_SIZE * CHUNK_SIZE]; 
        }
        int i = index(x, y, z);
        byte old = blocks[i];
        if (old == block) return;

        if (old == (byte) Block.AIR.ordinal()) nonAirCount++;
        if (block == (byte) Block.AIR.ordinal())  nonAirCount--;
        blocks[i] = block;

        if (nonAirCount == 0) blocks = null;
    }

    private static int index(int x, int y, int z) {
        if (x < 0 || x >= CHUNK_SIZE || y < 0 || y >= CHUNK_SIZE || z < 0 || z >= CHUNK_SIZE) {
            throw new IndexOutOfBoundsException("Block outside chunk: " + x + ", " + y + ", " + z);
        }
        return (y * CHUNK_SIZE + z) * CHUNK_SIZE + x;
    }

    public boolean isEmpty(){
        return blocks == null; 
    }
}
