import com.jogamp.opengl.GL2;
import com.jogamp.opengl.util.texture.Texture;

public class Pokebola {
    private int displayListId;

    // Propiedades del Material
    private float[] matSpecular = { 1.0f, 1.0f, 1.0f, 1.0f };
    private float[] matShininess = { 50.0f };

    // --- CAMBIO DE TAMAÑO ---
    // Antes: 0.0005f (Muy pequeño para el modelo anterior)
    // Ahora: 0.025f (Perfecto para tu nuevo modelo de 100 unidades)
    private float scaleFactor = 0.025f;

    public Pokebola(int displayListId) {
        this.displayListId = displayListId;
    }

    public void draw(GL2 gl, Texture texture) {
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SPECULAR, matSpecular, 0);
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SHININESS, matShininess, 0);

        if (texture != null) {
            gl.glEnable(GL2.GL_TEXTURE_2D);
            texture.bind(gl);
            gl.glTexEnvi(GL2.GL_TEXTURE_ENV, GL2.GL_TEXTURE_ENV_MODE, GL2.GL_MODULATE);
        }

        gl.glPushMatrix();
        gl.glScalef(scaleFactor, scaleFactor, scaleFactor);
        gl.glCallList(displayListId);
        gl.glPopMatrix();

        if (texture != null) gl.glDisable(GL2.GL_TEXTURE_2D);
    }

    public void drawSombra(GL2 gl, float sueloY) {
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glDisable(GL2.GL_TEXTURE_2D);
        gl.glColor3f(0.0f, 0.0f, 0.0f);

        gl.glPushMatrix();
        // 1. Mover al suelo
        gl.glTranslatef(0, sueloY, 0);

        // 2. Aplastar
        gl.glScalef(1.0f, 0.0f, 1.0f);

        // 3. Escalar al tamaño del objeto
        gl.glScalef(scaleFactor, scaleFactor, scaleFactor);

        gl.glCallList(displayListId);

        gl.glPopMatrix();

        gl.glEnable(GL2.GL_LIGHTING);
    }
}