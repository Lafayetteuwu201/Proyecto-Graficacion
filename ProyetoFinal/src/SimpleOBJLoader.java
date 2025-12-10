import com.jogamp.opengl.GL2;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class SimpleOBJLoader {
    private static List<float[]> vertices = new ArrayList<>();

    public static void loadOBJ(GL2 gl, String filePath) {
        vertices.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            gl.glBegin(GL2.GL_TRIANGLES);

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\s+");

                if (line.startsWith("v ")) {
                    // Vértices
                    vertices.add(new float[]{
                            Float.parseFloat(parts[1]),
                            Float.parseFloat(parts[2]),
                            Float.parseFloat(parts[3])
                    });
                }
                // IGNORAMOS LAS LÍNEAS 'vt' y 'vn' DEL ARCHIVO.
                // Las calcularemos matemáticamente.
                else if (line.startsWith("f ")) {
                    int numVertices = parts.length - 1;
                    int[] vInd = new int[numVertices];

                    for (int i = 0; i < numVertices; i++) {
                        String[] subParts = parts[i + 1].split("/");
                        vInd[i] = Integer.parseInt(subParts[0]) - 1;
                    }

                    // TRIANGULACIÓN (Si es Quad)
                    for (int i = 0; i < numVertices - 2; i++) {
                        drawVertex(gl, vInd[0]);
                        drawVertex(gl, vInd[i + 1]);
                        drawVertex(gl, vInd[i + 2]);
                    }
                }
            }
            gl.glEnd();
            System.out.println("Modelo cargado con Mapeo Esférico Manual.");

        } catch (Exception e) {
            System.err.println("Error en OBJ: " + e.getMessage());
        }
    }

    private static void drawVertex(GL2 gl, int vIndex) {
        float[] v = vertices.get(vIndex);

        float len = (float) Math.sqrt(v[0]*v[0] + v[1]*v[1] + v[2]*v[2]);
        float nx = v[0] / len;
        float ny = v[1] / len;
        float nz = v[2] / len;

        float u = (float) (0.5 + Math.atan2(nz, nx) / (2 * Math.PI));

        // V = Ángulo de polo a polo (asin)
        float vCoord = (float) (0.5 - Math.asin(ny) / Math.PI);


        gl.glTexCoord2f(u, vCoord);
        gl.glNormal3f(nx, ny, nz);
        gl.glVertex3f(v[0], v[1], v[2]);
    }
}