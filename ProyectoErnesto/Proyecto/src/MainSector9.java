import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class MainSector9 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Fuga del Sector 9");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setResizable(false);

            PanelJuego panel = new PanelJuego();
            ventana.add(panel);
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);

            panel.requestFocusInWindow();
        });
    }
}
