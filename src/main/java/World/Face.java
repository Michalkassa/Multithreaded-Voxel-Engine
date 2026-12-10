package World;

public enum Face {
    TOP(0, 1, 0, new float[][]{
            {-0.5f,  0.5f,  0.5f},   // BL
            { 0.5f,  0.5f,  0.5f},   // BR
            { 0.5f,  0.5f, -0.5f},   // TR
            {-0.5f,  0.5f, -0.5f}}), // TL

    BOTTOM(0, -1, 0, new float[][]{
            {-0.5f, -0.5f, -0.5f},
            { 0.5f, -0.5f, -0.5f},
            { 0.5f, -0.5f,  0.5f},
            {-0.5f, -0.5f,  0.5f}}),

    POS_X(1, 0, 0, new float[][]{   
            { 0.5f, -0.5f,  0.5f},
            { 0.5f, -0.5f, -0.5f},
            { 0.5f,  0.5f, -0.5f},
            { 0.5f,  0.5f,  0.5f}}),

    NEG_X(-1, 0, 0, new float[][]{   
            {-0.5f, -0.5f, -0.5f},
            {-0.5f, -0.5f,  0.5f},
            {-0.5f,  0.5f,  0.5f},
            {-0.5f,  0.5f, -0.5f}}),

    POS_Z(0, 0, 1, new float[][]{   
            {-0.5f, -0.5f,  0.5f},
            { 0.5f, -0.5f,  0.5f},
            { 0.5f,  0.5f,  0.5f},
            {-0.5f,  0.5f,  0.5f}}),

    NEG_Z(0, 0, -1, new float[][]{  
            { 0.5f, -0.5f, -0.5f},
            {-0.5f, -0.5f, -0.5f},
            {-0.5f,  0.5f, -0.5f},
            { 0.5f,  0.5f, -0.5f}});

    public static final float[][] CORNER_UVS = { {0, 0}, {1, 0}, {1, 1}, {0, 1} };

    public static final int[] QUAD_INDICES = { 0, 1, 2,  2, 3, 0 };

    public final int dx, dy, dz;
    private final float[][] corners;

    Face(int dx, int dy, int dz, float[][] corners) {
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
        this.corners = corners;
    }

    public float[] corner(int i) { return corners[i]; }
}