import java.awt.Image;
public class Proyectil extends EntidadJuego {

    public Proyectil(double x, double y, int ancho, int alto, double velocidad, Image sprite) {
        super(x, y, ancho, alto, velocidad, 1, sprite);
    }

    @Override
    public void actualizar() {
        // Siempre avanza hacia arriba (parte superior de la ventana)
        y -= velocidad;
    }
}
