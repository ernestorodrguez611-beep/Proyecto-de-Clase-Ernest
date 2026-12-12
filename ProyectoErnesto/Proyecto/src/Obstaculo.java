import java.awt.Image;

public class Obstaculo extends EntidadJuego{
    public Obstaculo(double x, double y, int ancho, int alto, Image sprite) {
        super(x, y, ancho, alto, 0, 1, sprite);
    }

    public void reciclar(double nuevaX, double nuevaY, int nuevoAncho, int nuevoAlto, Image nuevoSprite) {
        this.x = nuevaX;
        this.y = nuevaY;
        this.ancho = nuevoAncho;
        this.alto = nuevoAlto;
        this.sprite = nuevoSprite;
        this.activa = true;
    }

    @Override
    public void actualizar() {
        // Los obstáculos permanecen fijos en su posición del escenario
    }
    
}
