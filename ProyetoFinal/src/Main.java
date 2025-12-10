import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLJPanel;
import com.jogamp.opengl.util.FPSAnimator;
import com.jogamp.opengl.util.gl2.GLUT;
import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.TextureIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.File;

public class Main extends JFrame implements GLEventListener, KeyListener {

    private float rotateX = 0.0f;
    private float rotateY = 0.0f;
    private float zoom = -6.0f;

    private float luzX = 0.0f;
    private float luzY = 10.0f;
    private float luzZ = 20.0f;

    private Pokebola miPokebola;
    private Texture texturaPokebola;
    private Texture texturaFondo; // <--- NUEVA VARIABLE PARA EL FONDO
    private GLUT glut = new GLUT();

    public static void main(String[] args) {
        System.setProperty("sun.java2d.noddraw", "true");
        System.setProperty("sun.java2d.d3d", "false");

        SwingUtilities.invokeLater(() -> {
            try {
                GLProfile profile = GLProfile.getDefault();
                GLCapabilities capabilities = new GLCapabilities(profile);
                capabilities.setBitmap(true);
                capabilities.setDepthBits(24);

                final GLJPanel glpanel = new GLJPanel(capabilities);
                Main app = new Main();
                glpanel.addGLEventListener(app);
                glpanel.addKeyListener(app);
                glpanel.setFocusable(true);
                glpanel.requestFocusInWindow();

                final JFrame frame = new JFrame("Pokebola");
                frame.getContentPane().add(glpanel);
                frame.setSize(800, 600);
                frame.setVisible(true);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                final FPSAnimator animator = new FPSAnimator(glpanel, 60, true);
                animator.start();
            } catch (Exception e) { e.printStackTrace(); }
        });
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        final GL2 gl = drawable.getGL().getGL2();

        gl.glClearColor(0.0f, 0.0f, 0.0f, 1.0f); // Fondo negro por si la imagen falla
        gl.glEnable(GL2.GL_DEPTH_TEST);
        gl.glDepthFunc(GL2.GL_LEQUAL);
        gl.glDisable(GL2.GL_CULL_FACE);

        // Configuración de Luces
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);
        gl.glEnable(GL2.GL_NORMALIZE);
        gl.glLightModeli(GL2.GL_LIGHT_MODEL_TWO_SIDE, GL2.GL_TRUE);

        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, new float[]{1f, 1f, 1f, 1f}, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, new float[]{0.2f, 0.2f, 0.2f, 1f}, 0);

        // --- CARGAR TEXTURAS ---
        try {
            // Textura de la Pokebola
            File imgPoke = new File("Pokeball3.jpg");
            if (imgPoke.exists()) {
                texturaPokebola = TextureIO.newTexture(imgPoke, true);
                texturaPokebola.setTexParameteri(gl, GL2.GL_TEXTURE_MIN_FILTER, GL2.GL_LINEAR);
                texturaPokebola.setTexParameteri(gl, GL2.GL_TEXTURE_MAG_FILTER, GL2.GL_LINEAR);
            }

            // Textura del Fondo (NUEVO)
            File imgFondo = new File("Fondo.jpg"); // <--- Asegúrate de tener esta imagen
            if (imgFondo.exists()) {
                texturaFondo = TextureIO.newTexture(imgFondo, true);
                texturaFondo.setTexParameteri(gl, GL2.GL_TEXTURE_MIN_FILTER, GL2.GL_LINEAR);
                texturaFondo.setTexParameteri(gl, GL2.GL_TEXTURE_MAG_FILTER, GL2.GL_LINEAR);
                // GL_CLAMP_TO_EDGE evita que se vea una línea rara en los bordes
                texturaFondo.setTexParameteri(gl, GL2.GL_TEXTURE_WRAP_S, GL2.GL_CLAMP_TO_EDGE);
                texturaFondo.setTexParameteri(gl, GL2.GL_TEXTURE_WRAP_T, GL2.GL_CLAMP_TO_EDGE);
            } else {
                System.out.println("ADVERTENCIA: No se encontró Fondo.jpg");
            }

        } catch (Exception e) { e.printStackTrace(); }

        // Cargar OBJ
        int idLista = gl.glGenLists(1);
        gl.glNewList(idLista, GL2.GL_COMPILE);
        SimpleOBJLoader.loadOBJ(gl, "Pokeball_Obj.obj");
        gl.glEndList();

        miPokebola = new Pokebola(idLista);
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        final GL2 gl = drawable.getGL().getGL2();

        gl.glClear(GL2.GL_COLOR_BUFFER_BIT | GL2.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();

        gl.glPushMatrix();
        gl.glDepthMask(false);
        gl.glTranslatef(0, 0, -300);
        dibujarFondo(gl);
        gl.glDepthMask(true);
        gl.glPopMatrix();


        // 2. CÁMARA Y ESCENA
        gl.glTranslatef(0f, 0f, zoom);

        // Luz
        float[] lightPos = { luzX, luzY, luzZ, 1.0f };
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, lightPos, 0);

        // Esfera de luz (visual)
        gl.glPushMatrix();
        gl.glTranslatef(luzX, luzY, luzZ);
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(1.0f, 1.0f, 0.0f);
        glut.glutSolidSphere(0.2, 10, 10);
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glPopMatrix();



        // 3. POKEBOLA
        gl.glPushMatrix();
        gl.glRotatef(rotateX, 1.0f, 0.0f, 0.0f);
        gl.glRotatef(rotateY, 0.0f, 1.0f, 0.0f);
        miPokebola.draw(gl, texturaPokebola);
        gl.glPopMatrix();
    }

    private void dibujarFondo(GL2 gl) {
        gl.glDisable(GL2.GL_LIGHTING); // El fondo debe verse tal cual es la imagen (sin luz 3D)
        gl.glColor3f(1f, 1f, 1f);       // Color blanco puro para no teñir la imagen

        if (texturaFondo != null) {
            gl.glEnable(GL2.GL_TEXTURE_2D);
            texturaFondo.bind(gl);
            // REPLACE hace que la imagen se vea vibrante, ignorando cualquier luz ambiental
            gl.glTexEnvi(GL2.GL_TEXTURE_ENV, GL2.GL_TEXTURE_ENV_MODE, GL2.GL_REPLACE);
        }

        // Dibujamos un cuadrado GIGANTE que cubra toda la visión
        float tam = 180.0f; // Tamaño gigante

        gl.glBegin(GL2.GL_QUADS);
        // Coordenadas de textura (0,0 a 1,1) y Coordenadas espaciales (X,Y,Z)
        gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(-tam, -tam, 0.0f);
        gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f( tam, -tam, 0.0f);
        gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f( tam,  tam, 0.0f);
        gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(-tam,  tam, 0.0f);
        gl.glEnd();

        if (texturaFondo != null) gl.glDisable(GL2.GL_TEXTURE_2D);
        gl.glEnable(GL2.GL_LIGHTING); // Reactivar luz para el resto de la escena
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        final GL2 gl = drawable.getGL().getGL2();
        if (height <= 0) height = 1;
        float h = (float) width / (float) height;
        gl.glViewport(0, 0, width, height);
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        float fov = 45.0f;
        float zNear = 0.1f;
        // Aumentamos zFar para poder ver el fondo que pusimos en -300
        float zFar = 1000.0f;
        float fH = (float) Math.tan(fov / 360 * Math.PI) * zNear;
        float fW = fH * h;
        gl.glFrustum(-fW, fW, -fH, fH, zNear, zFar);
        gl.glMatrixMode(GL2.GL_MODELVIEW);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        float lightSpeed = 2.0f;

        if (key == KeyEvent.VK_Z) zoom += 1.0f;
        if (key == KeyEvent.VK_X) zoom -= 1.0f;

        if (key == KeyEvent.VK_A) luzX -= lightSpeed;
        if (key == KeyEvent.VK_D) luzX += lightSpeed;
        if (key == KeyEvent.VK_W) luzY += lightSpeed;
        if (key == KeyEvent.VK_S) luzY -= lightSpeed;
        if (key == KeyEvent.VK_Q) luzZ -= lightSpeed;
        if (key == KeyEvent.VK_E) luzZ += lightSpeed;

        if (key == KeyEvent.VK_LEFT)  rotateY -= 5.0f;
        if (key == KeyEvent.VK_RIGHT) rotateY += 5.0f;
        if (key == KeyEvent.VK_UP)    rotateX -= 5.0f;
        if (key == KeyEvent.VK_DOWN)  rotateX += 5.0f;

        if (e.getSource() instanceof GLJPanel) ((GLJPanel) e.getSource()).repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}
    @Override
    public void dispose(GLAutoDrawable drawable) {}
}