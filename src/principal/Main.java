package principal;

import controlador.ArenaControlador;
import javax.swing.SwingUtilities;
import modelo.GestorArenaModelo;
import vista.ArenaBatallaVista;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GestorArenaModelo modelo = new GestorArenaModelo();
            ArenaBatallaVista vista = new ArenaBatallaVista();
            new ArenaControlador(modelo, vista);
            vista.setVisible(true);
        });
    }
}
