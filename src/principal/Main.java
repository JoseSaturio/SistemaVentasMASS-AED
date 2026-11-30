package principal;

import java.awt.Font;
import java.util.Enumeration;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import vista.VentanaTiendaMASS;

public class Main {
    /** Tamano de letra base de toda la interfaz. */
    public static final int TAMANIO_LETRA = 15;

    public static void main(String[] args) {
        aplicarFuenteGlobal(new Font("Segoe UI", Font.PLAIN, TAMANIO_LETRA));
        SwingUtilities.invokeLater(() -> {
            VentanaTiendaMASS ventana = new VentanaTiendaMASS();
            ventana.setVisible(true);
        });
    }

    /** Cambia la fuente por defecto de etiquetas, botones, tablas, campos, etc. */
    public static void aplicarFuenteGlobal(Font fuente) {
        FontUIResource f = new FontUIResource(fuente);
        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object clave = claves.nextElement();
            if (UIManager.get(clave) instanceof FontUIResource) UIManager.put(clave, f);
        }
    }
}
