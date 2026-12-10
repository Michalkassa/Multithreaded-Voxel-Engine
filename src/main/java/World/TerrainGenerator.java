package World;

import org.joml.Vector2d;

public class TerrainGenerator {
    private static final int MIN_HEIGHT = 10;
    private static final int MAX_HEIGHT = 16;

    private final PerlinNoise noise;

    public TerrainGenerator(long seed) {
        this.noise = new PerlinNoise(seed);
    }

    public int getHeight(int worldX, int worldZ) {
        float noiseValue = noise.getOctaveNoise(new Vector2d(worldX, worldZ));
        double normalizedNoise = Math.pow((noiseValue + 1.0f) / 2.0f, 3);
        return (int) (MIN_HEIGHT + normalizedNoise * (MAX_HEIGHT - MIN_HEIGHT));
    }
}
