import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import javax.imageio.ImageIO;

public class GestorRecursos {
    private final HashMap<String, Image> imagenes = new HashMap<>();


    public void cargarImagen(String clave, String rutaArchivo, Color colorRespaldo, int ancho, int alto) {
        try {
            File archivo = new File(rutaArchivo);
            if (archivo.exists()) {
                Image img = ImageIO.read(archivo);
                imagenes.put(clave, img.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
                return;
            }
        } catch (Exception ignored) {
            
        }
        imagenes.put(clave, crearSpriteRespaldo(colorRespaldo, ancho, alto, clave));
    }


    public void cargarImagen(String clave, String rutaArchivo, Color colorRespaldo) {
        cargarImagen(clave, rutaArchivo, colorRespaldo, 48, 48);
    }

    public Image getImagen(String clave) {
        return imagenes.get(clave);
    }

    private BufferedImage crearSpriteRespaldo(Color color, int ancho, int alto, String etiqueta) {
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, ancho, alto);

        g.setColor(color.brighter());
        g.drawRect(1, 1, ancho - 3, alto - 3);

        g.setColor(Color.WHITE);
        if (etiqueta.startsWith("tile")) {
            g.setColor(new Color(255, 255, 255, 35));
            g.drawRect(0, 0, ancho - 1, alto - 1);
        }
        g.dispose();
        return img;
    }
}
