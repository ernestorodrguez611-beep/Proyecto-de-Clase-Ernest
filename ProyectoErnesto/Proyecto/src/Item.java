import java.awt.Image;

public class Item extends EntidadJuego{
    public enum TipoItem {
        CHIP_DATOS,
        CELDA_REPARACION
    }

    private final TipoItem tipo;
    private final int valor;

    public Item(double x, double y, TipoItem tipo, int valor, Image sprite) {
        super(x, y, 28, 28, 0, 1, sprite);
        this.tipo = tipo;
        this.valor = valor;
    }

    public TipoItem getTipo() {
        return tipo;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public void actualizar() {
        // Este es para la posicion actual del jugador se actualiza cada vez que se mueve
    }
}
