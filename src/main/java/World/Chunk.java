package World;

import java.util.ArrayList;

import org.joml.Vector3f;
import org.joml.Vector3i;

import Core.Mesh;
import Core.TextureAtlas;
import Core.UvRect;

public class Chunk {
    private final byte[][][] blocks;
    private Mesh ChunkMesh;
    private final Vector3i chunkPosition;
    public ChunkManager chunkManager;

    public static final int CHUNK_SIZE = 16;
    public static final int CHUNK_HEIGHT = 16;

    private ArrayList<Float> vertices;

    public Chunk(Vector3i position, ChunkManager chunkManager, byte[][][] loadedBlocks){
        this.chunkPosition = position;
        this.blocks = loadedBlocks;
        this.chunkManager = chunkManager;
    }

    public byte getBlock(int x, int y, int z){
        if(x >= CHUNK_SIZE || x < 0){
            throw new RuntimeException("Accessing x coordinate outside the chunk");
        }
        if(y >= CHUNK_HEIGHT || y < 0){
            throw new RuntimeException("Accessing y coordinate outside the chunk");
        }
        if(z >= CHUNK_SIZE || z < 0){
            throw new RuntimeException("Accessing z coordinate outside the chunk");
        }

        return blocks[x][y][z];
    }

    private static TextureAtlas.BlockTextures textureFor(byte blockType) {
        return switch (Block.values()[blockType]) {
            case GRASS -> TextureAtlas.BlockTextures.GRASS;
            case DIRT  -> TextureAtlas.BlockTextures.DIRT;
            case STONE -> TextureAtlas.BlockTextures.STONE;
            case AIR   -> throw new IllegalArgumentException("AIR has no texture");
    };
    }

    private static int atlasSlotFor(Face face) {
        return switch (face) {
            case TOP    -> TextureAtlas.TOP;
            case BOTTOM -> TextureAtlas.BOTTOM;
            default     -> TextureAtlas.SIDE;
        };
    }
    public void buildMesh(){

        if (ChunkMesh != null) {
            ChunkMesh.cleanup();
        }

        vertices = new ArrayList<>();

        float worldX =  chunkPosition.x * CHUNK_SIZE;
        float worldY = 0;
        float worldZ = chunkPosition.z * CHUNK_SIZE;

        for(int x = 0 ; x < CHUNK_SIZE; x++){
            for(int y = 0 ; y < CHUNK_HEIGHT; y++){
                for(int z = 0 ; z < CHUNK_SIZE; z++){
                    if(blocks[x][y][z] != 0){
                        addBlock(new Vector3f(x + worldX,y + worldY, z + worldZ), new Vector3i(x,y,z), blocks[x][y][z]);
                    }
                }
            }
        }

        float[] data = new float[vertices.size()];
        for (int i = 0; i < vertices.size(); i++) {
            data[i] = vertices.get(i);
        }

        ChunkMesh = new Mesh(data, data.length / 5);

    }

    private boolean isSolid(int worldX, int worldY, int worldZ) {
        if (chunkManager == null) {
            return false;
        }
        return chunkManager.isBlockAt(new Vector3i(worldX, worldY, worldZ));
    }

    private void addBlock(Vector3f position, Vector3i relativeChunkPosition, byte blockType){

        TextureAtlas.BlockTextures texture = textureFor(blockType);

        int x = relativeChunkPosition.x;
        int y = relativeChunkPosition.y;
        int z = relativeChunkPosition.z;

        int worldX = chunkPosition.x * CHUNK_SIZE + x;
        int worldY = y;
        int worldZ = chunkPosition.z * CHUNK_SIZE + z;
        
        for (Face face : Face.values()){
            if (isSolid(face.dx + worldX, face.dy + worldY, face.dz + worldZ)) 
                continue;
           
            int faceId = TextureAtlas.atlasSlotFor(face);
            UvRect uvRect = TextureAtlas.textureMapping(texture, faceId);

            for(int quadIndex : Face.QUAD_INDICES){
                float[] corner = face.corner(quadIndex);
                float[] cornerUv = Face.CORNER_UVS[quadIndex];

                vertices.add(face.corner(quadIndex)[0] + position.x);
                vertices.add(face.corner(quadIndex)[1] + position.y);
                vertices.add(face.corner(quadIndex)[2] + position.z);
                vertices.add(uvRect.getUMin() + cornerUv[0] * (uvRect.getUMax() - uvRect.getUMin()));
                vertices.add(uvRect.getVMin() + cornerUv[1] * (uvRect.getVMax() - uvRect.getVMin()));
            }

        }
    }

    public void setBlock(Vector3i relative_chunk_position, byte block_type){
        int x = relative_chunk_position.x;
        int y = relative_chunk_position.y;
        int z = relative_chunk_position.z;

        if(x >= CHUNK_SIZE || x < 0){
            throw new RuntimeException("Accessing x coordinate outside the chunk");
        }
        if(y >= CHUNK_HEIGHT || y < 0){
            throw new RuntimeException("Accessing y coordinate outside the chunk");
        }
        if(z >= CHUNK_SIZE || z < 0){
            throw new RuntimeException("Accessing z coordinate outside the chunk");
        }

        blocks[x][y][z] = block_type;
        buildMesh();
    }

    public boolean isOnBorder(int x, int z) {
        return x == 0 || x == CHUNK_SIZE - 1 || z == 0 || z == CHUNK_SIZE - 1;
    }

    public Vector3i getChunkPosition() { return chunkPosition; }

    public void render(){
        if (ChunkMesh != null) {
            ChunkMesh.draw();
        }
    }

    public void cleanup(){
        if (ChunkMesh != null) {
            ChunkMesh.cleanup();
        }
    }

}
