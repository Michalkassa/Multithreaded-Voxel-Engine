package World;

import java.io.IOException;

import org.joml.Vector2i;
import org.joml.Vector3i;

import Core.Frustum;
import Entity.Player;
import Storage.FileCreator;
import Storage.SaveManager;

public class World {
    private final String name;
    private final long seed;
    private final ChunkStackManager chunkStackManager;
    private final SaveManager saveManager;
    private final Player player;
    private final int RENDER_DISTANCE = 128;

    public World(String name, Player player, long seed) {
        this.name = name;
        this.seed = seed;
        this.player = player;
        this.chunkStackManager = new ChunkStackManager(seed, RENDER_DISTANCE);
        this.saveManager = new SaveManager(name);

        if (!FileCreator.worldExists(name)) {
            try {
                FileCreator.createWorldDirectory(name);
                System.out.println("Created new world: " + name);
            } catch (IOException e){
                System.err.println("Cannot create world: " + name);
                System.err.println(e.getMessage());
            }
        }

        // Spawn stack loads straight away so the player can be placed on the surface.
        chunkStackManager.loadStack(new Vector2i(0, 0));
    }

    public void render(Frustum frustum) {
        chunkStackManager.render(frustum);
    }

    public ChunkStackManager getChunkStackManager(){
        return chunkStackManager;
    }

    public void update(){
        chunkStackManager.update(player.getPosition());
    }

    public int getSurfaceHeight(Vector3i worldPosition){
        for (int y = ChunkStack.HEIGHT - 1; y >= 0; y--) {
            if (chunkStackManager.isBlockAt(new Vector3i(worldPosition.x, y, worldPosition.z))) {
                return y;
            }
        }
        return 0;
    }

    public void cleanup(){
        chunkStackManager.cleanup();
    }

    public SaveManager getSaveManager() {
        return saveManager;
    }

}
