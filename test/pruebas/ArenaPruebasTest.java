package pruebas;

import java.sql.SQLException;
import modelo.*;
import org.junit.Test;
import static org.junit.Assert.*;
import validacion.ValidadorPersonaje;

public class ArenaPruebasTest {

    @Test
    public void testCalculoDanoNetoConDefensa() {
        // Un Golem con 200 HP y 40 de defensa recibe 50 de daño bruto
        // Fórmula: 50 - (40 / 4) = 40 de daño neto -> Vida restante: 160
        Golem golem = new Golem("PER-010", "Rockt", 200, 50, 30, 40, "Puños", "recursos/golem.png");
        golem.recibirDano(50);
        assertEquals(160, golem.getVida());
    }

    @Test
    public void testHabilidadPolimorficaSaiyan() {
        Saiyan goku = new Saiyan("PER-001", "Goku", 300, 80, 90, 25, "Báculo", "recursos/goku.png");
        Orco orco = new Orco("PER-002", "Thrall", 300, 70, 20, 20, "Hacha", "recursos/orco.png");

        String narracion = goku.ejecutarHabilidadEspecial(orco);

        assertTrue("El Orco debe recibir daño", orco.getVida() < 300);
        assertTrue("La narración debe mencionar el Ki", narracion.toLowerCase().contains("ki"));
    }

    @Test
    public void testCuracionPolimorficaBardo() {
        Bardo bardo = new Bardo("PER-003", "Jaskier", 200, 40, 60, 15, "Laúd", "recursos/bardo.png");
        Orco rival = new Orco("PER-004", "Gor", 200, 50, 10, 20, "Mazo", "recursos/orco.png");

        bardo.setVida(100); // Lo dejamos herido a la mitad
        bardo.ejecutarHabilidadEspecial(rival);

        assertTrue("El Bardo debe curarse al usar su habilidad", bardo.getVida() > 100);
    }

    @Test
    public void testExpresionesRegularesValidador() {
        // Casos válidos
        assertTrue(ValidadorPersonaje.esIdValido("PER-007"));
        assertTrue(ValidadorPersonaje.esNombreValido("Vegeta"));
        assertTrue(ValidadorPersonaje.esImagenValida("recursos/avatar.png"));

        // Casos inválidos
        assertFalse(ValidadorPersonaje.esIdValido("ABC-12"));
        assertFalse(ValidadorPersonaje.esNombreValido("goku")); // Inicia con minúscula
        assertFalse(ValidadorPersonaje.esImagenValida("archivo.exe"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBloqueoIdDuplicadoEnModelo() throws SQLException {
        GestorArenaModelo gestor = new GestorArenaModelo();
        Saiyan p1 = new Saiyan("PER-999", "Gohan", 250, 70, 80, 20, "Espada", "recursos/gohan.png");
        Orco p2 = new Orco("PER-999", "Clon", 200, 60, 10, 20, "Mazo", "recursos/orco.png");

        gestor.agregar(p1);
        gestor.agregar(p2);
    }
}