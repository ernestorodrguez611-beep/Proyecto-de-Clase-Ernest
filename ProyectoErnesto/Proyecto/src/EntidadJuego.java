
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
public abstract  class EntidadJuego {
    protected double x;
    protected double y;
    protected int ancho;
    protected int alto;
    protected double velocidad;
    protected int vida;
    protected boolean activa = true;
    protected Image sprite;

    public EntidadJuego(double x, double y, int ancho, int alto, double velocidad, int vida, Image sprite) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.velocidad = velocidad;
        this.vida = vida;
        this.sprite = sprite;
    }

    public abstract void actualizar();

    // Sobrecarga de actualizar para entidades que reaccionan a un objetivo (ej. jugador)
    public void actualizar(Jugador objetivo) {
        actualizar();
    }

    public void dibujar(Graphics g, int camaraY) {
        if (!activa) return;
        int pantallaY = (int) Math.round(y - camaraY);
        if (sprite != null) {
            g.drawImage(sprite, (int) Math.round(x), pantallaY, ancho, alto, null);
        } else {
            g.fillRect((int) Math.round(x), pantallaY, ancho, alto);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), ancho, alto);
    }

    public double getX() { 
        return x;
     }

    public void setX(double x) {
         this.x = x;
         }

    public double getY() {
         return y; 
        }

    public void setY(double y) { 
        this.y = y;
     }

    public int getAncho() { 
        return ancho;
     }
    public int getAlto() {
         return alto;
         }

    public int getVida() {
         return vida;
         }
    public void setVida(int vida) {
         this.vida = vida;
         }

    public boolean isActiva() {
         return activa;
         }
    public void setActiva(boolean activa) {
         this.activa = activa;
         }
}
