import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
public class GestorPuntuaciones {
    public static class RegistroPuntaje {
        public final String nombre;
        public final int puntos;

        public RegistroPuntaje(String nombre, int puntos) {
            this.nombre = nombre;
            this.puntos = puntos;
        }
    }

    private static final int MAX_REGISTROS = 10;
    private final String rutaArchivo;
    private final List<RegistroPuntaje> top10 = new ArrayList<>();

    public GestorPuntuaciones(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        cargarPuntuaciones();
    }

    public void cargarPuntuaciones() {
        top10.clear();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(";");
                if (partes.length == 2) {
                    String nombre = partes[0].trim();
                    int pts = Integer.parseInt(partes[1].trim());
                    top10.add(new RegistroPuntaje(nombre, pts));
                }
            }
            ordenarYRecortar();
        } catch (Exception e) {
            System.err.println("Error leyendo puntuaciones: " + e.getMessage());
        }
    }

    public boolean entraEnTop10(int puntuacion) {
        if (puntuacion <= 0) return false;
        if (top10.size() < MAX_REGISTROS) return true;
        int menorPuntaje = top10.get(top10.size() - 1).puntos;
        return puntuacion > menorPuntaje;
    }


    // le mostrara un mensaje par agregar su nombre y se guardara en el txt
    public void procesarFinPartida(int puntuacion) {
        if (entraEnTop10(puntuacion)) {
            String nombre = JOptionPane.showInputDialog(
                null,
                "¡Tu puntuacion es! : " + puntuacion + "\n Ingresa el nombre:",
                "Top 10 - Fuga del Sector 9",
                JOptionPane.PLAIN_MESSAGE
            );
            if (nombre == null || nombre.trim().isEmpty()) {
                nombre = "Unidad-09";
            } else {
                nombre = nombre.trim().replace(";", ",");
            }

            top10.add(new RegistroPuntaje(nombre, puntuacion));
            ordenarYRecortar();
            guardarPuntuaciones();
        }
    }

    private void ordenarYRecortar() {
        top10.sort(Comparator.comparingInt((RegistroPuntaje r) -> r.puntos).reversed());
        while (top10.size() > MAX_REGISTROS) {
            top10.remove(top10.size() - 1);
        }
    }

    private void guardarPuntuaciones() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (RegistroPuntaje r : top10) {
                bw.write(r.nombre + ";" + r.puntos);
                bw.newLine();
            }
        } catch (Exception e) {
            System.err.println("Error guardando puntuaciones: " + e.getMessage());
        }
    }

    public List<RegistroPuntaje> getTop10() {
        return top10;
    }
}
