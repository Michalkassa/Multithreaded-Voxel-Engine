package Core;

import org.joml.Math;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import static org.lwjgl.opengl.GL11.GL_BACK;
import static org.lwjgl.opengl.GL11.GL_CCW;
import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_CULL_FACE;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_TEST;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11.glClearColor;
import static org.lwjgl.opengl.GL11.glCullFace;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL11.glFrontFace;
import static org.lwjgl.opengl.GL20.glGetUniformLocation;
import static org.lwjgl.opengl.GL20.glUniformMatrix4fv;

import World.World;

public class Renderer {

    private Shader shader;
    private Texture texture;
    private Matrix4f model;
    private Matrix4f view;
    private Matrix4f projection;
    private final Camera camera;
    private Frustum frustum;
    private final World world;

    private static final float MAX_DISTANCE_PLANE = 1024f;
    private int model_transform;
    private int view_transform ;
    private int  projection_transform;

    private final float[] matBuffer = new float[16];

    public Renderer(World world, Camera camera) {
        this.world = world;
        this.camera = camera;
    }


    public void init() {

        shader = new Shader("/shaders/vertexShader.glsl","/shaders/fragmentShader.glsl");
        texture = new Texture("src/main/resources/images/texture.png");

        model = new Matrix4f().identity();
        view = new Matrix4f().identity();
        projection = new Matrix4f().identity();
        frustum = new Frustum();

        model_transform = glGetUniformLocation(shader.getShaderProgram(), "model_transform");
        view_transform = glGetUniformLocation(shader.getShaderProgram(), "view_transform");
        projection_transform = glGetUniformLocation(shader.getShaderProgram(), "projection_transform");

        int[] width = new int[1];
        int[] height = new int[1];
        GLFW.glfwGetWindowSize(GLFW.glfwGetCurrentContext(), width, height);

        float aspect_ratio = (float) width[0] / height[0];

        projection.perspective((float)Math.toRadians(camera.getFOV()), aspect_ratio, 0.01f, MAX_DISTANCE_PLANE);

        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        glFrontFace(GL_CCW);
    }

    public void update(float dt){
        glClearColor(0.24f, 0.54f, 0.9f, 1.0f); // sky blue
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        camera.update(dt);
        shader.bind();

        camera.getViewMatrix(view);

        //model.rotate(Math.toRadians(-55f) * deltaTime , new Vector3f(0f,1f,0f)).normalize3x3();

        glUniformMatrix4fv(model_transform, false, model.get(matBuffer));
        glUniformMatrix4fv(view_transform, false, view.get(matBuffer));
        glUniformMatrix4fv(projection_transform, false, projection.get(matBuffer));


        texture.bind();


        model.identity();
        glUniformMatrix4fv(model_transform, false, model.get(matBuffer));
        frustum.update(projection,view);
        world.render(frustum);

    }

    public void cleanup(){
        texture.cleanup();
        world.cleanup();
        shader.cleanup();
    }
}
