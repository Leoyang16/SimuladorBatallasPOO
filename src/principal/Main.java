package principal;

import controlador.ArenaControlador;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import modelo.GestorArenaModelo;
import vista.ArenaBatallaVista;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                GestorArenaModelo modelo = new GestorArenaModelo();
                ArenaBatallaVista vista = new ArenaBatallaVista();
                new ArenaControlador(modelo, vista);
                vista.setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar con MySQL (puerto 3307):\n" + ex.getMessage(),
                        "Error de Conexión BD", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
