import java.awt.Image;

public abstract  class  Enemigo extends EntidadJuego {
    protected int puntosAlDestruir;
    public Enemigo(double x, double y, int ancho, int alto, double velocidad, int vida,
                   int puntosAlDestruir, Image sprite) {
        super(x, y, ancho, alto, velocidad, vida, sprite);
        this.puntosAlDestruir = puntosAlDestruir;
    }

    public int getPuntosAlDestruir() {
        return puntosAlDestruir;
    }

    public void recibirImpacto(int danio) {
        vida -= danio;
        if (vida <= 0) {
            activa = false;
        }
    }

    @Override
    public void actualizar() {
        // Avance base hacia abajo si no hay objetivo a la vista
        y += velocidad * 0.5;
    }

    @Override
    public void actualizar(Jugador jugador) {
        if (!activa || jugador == null) return;

        // Movimiento siempre dirigido hacia la posición actual del jugador
        double diffX = (jugador.getX() + jugador.getAncho() / 2.0) - (x + ancho / 2.0);
        double diffY = (jugador.getY() + jugador.getAlto() / 2.0) - (y + alto / 2.0);
        double distancia = Math.hypot(diffX, diffY);

        if (distancia > 0.001) {
            x += (diffX / distancia) * velocidad;
            y += (diffY / distancia) * velocidad;
        }
    }
    
}
