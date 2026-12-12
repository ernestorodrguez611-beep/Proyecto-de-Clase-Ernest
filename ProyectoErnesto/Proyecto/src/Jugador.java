
import java.awt.Image;
public class Jugador extends EntidadJuego {
    private boolean arriba, abajo, izquierda, derecha;
    private final int limiteIzquierdo;
    private final int limiteDerecho;
    private int cooldownDisparo = 0;

    public Jugador(double x, double y, int ancho, int alto, double velocidad, int vida,
                   Image sprite, int limiteIzquierdo, int limiteDerecho) {
        super(x, y, ancho, alto, velocidad, vida, sprite);
        this.limiteIzquierdo = limiteIzquierdo;
        this.limiteDerecho = limiteDerecho;
    }

    public void setDirecciones(boolean arriba, boolean abajo, boolean izquierda, boolean derecha) {
        this.arriba = arriba;
        this.abajo = abajo;
        this.izquierda = izquierda;
        this.derecha = derecha;
    }

    public boolean puedeDisparar() {
        return cooldownDisparo <= 0;
    }

    public void reiniciarCooldownDisparo() {
        this.cooldownDisparo = 14; // ~0.23s a 60 FPS
    }

    public Proyectil disparar(Image spriteProyectil) {
        reiniciarCooldownDisparo();
        double px = x + (ancho / 2.0) - 4;
        double py = y - 14;
        return new Proyectil(px, py, 8, 16, 9.0, spriteProyectil);
    }

    @Override
    public void actualizar() {
        if (cooldownDisparo > 0) {
            cooldownDisparo--;
        }

        double dx = 0;
        double dy = 0;
        if (izquierda) dx -= 1;
        if (derecha) dx += 1;
        if (arriba) dy -= 1;
        if (abajo) dy += 1;

        // Normaliza movimiento diagonal para que no sea más rapido que en línea recta
        if (dx != 0 && dy != 0) {
            double factor = 1.0 / Math.sqrt(2.0);
            dx *= factor;
            dy *= factor;
        }

        x += dx * velocidad;
        y += dy * velocidad;

        // Restricción de ancho fijo del escenario
        if (x < limiteIzquierdo) x = limiteIzquierdo;
        if (x + ancho > limiteDerecho) x = limiteDerecho - ancho;
    }

    // Aplica el límite inferior del scroll para impedir retroceder por debajo de la zona permitida
    public void aplicarLimiteInferiorScroll(int limiteInferiorMundo) {
        if (y + alto > limiteInferiorMundo) {
            y = limiteInferiorMundo - alto;
        }
    }
}
