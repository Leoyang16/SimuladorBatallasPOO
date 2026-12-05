package validacion;

import java.util.regex.Pattern;

public class ValidadorPersonaje {

    // Expresiones regulares precompiladas
    private static final Pattern PATRON_ID = Pattern.compile("^PER-\\d{3}$");
    private static final Pattern PATRON_NOMBRE = Pattern.compile("^[A-ZÁÉÍÓÚÑ][a-zA-ZáéíóúñÑ0-9\\s]{2,24}$");
    private static final Pattern PATRON_IMAGEN = Pattern.compile("^.+\\.(png|jpg|jpeg)$", Pattern.CASE_INSENSITIVE);

    public static boolean esIdValido(String id) {
        return id != null && PATRON_ID.matcher(id.trim()).matches();
    }

    public static boolean esNombreValido(String nombre) {
        return nombre != null && PATRON_NOMBRE.matcher(nombre.trim()).matches();
    }

    public static boolean esImagenValida(String ruta) {
        return ruta != null && PATRON_IMAGEN.matcher(ruta.trim()).matches();
    }

    public static void validarEstadisticas(int vida, int fuerza, int poder, int defensa) {
        if (vida < 50 || vida > 1000) {
            throw new IllegalArgumentException("La vida debe estar entre 50 y 1000 puntos.");
        }
        if (fuerza < 10 || fuerza > 250) {
            throw new IllegalArgumentException("La fuerza debe estar entre 10 y 250 puntos.");
        }
        if (poder < 10 || poder > 250) {
            throw new IllegalArgumentException("El poder debe estar entre 10 y 250 puntos.");
        }
        if (defensa < 0 || defensa > 150) {
            throw new IllegalArgumentException("La defensa debe estar entre 0 y 150 puntos.");
        }
    }

    // Método auxiliar opcional para validar todos los campos generales en un solo paso desde el Controlador
    public static void validarTodo(String id, String nombre, String arma, String rutaImagen,
            int vida, int fuerza, int poder, int defensa) {
        if (!esIdValido(id)) {
            throw new IllegalArgumentException("El ID debe tener el formato PER-000 (ej. PER-001).");
        }
        if (!esNombreValido(nombre)) {
            throw new IllegalArgumentException("El nombre debe iniciar con mayúscula y tener entre 3 y 25 caracteres.");
        }
        if (arma == null || arma.trim().isEmpty()) {
            throw new IllegalArgumentException("Debes especificar un arma de combate.");
        }
        if (rutaImagen != null && !rutaImagen.trim().isEmpty() && !esImagenValida(rutaImagen)) {
            throw new IllegalArgumentException("La imagen debe tener formato .png, .jpg o .jpeg.");
        }
        validarEstadisticas(vida, fuerza, poder, defensa);
    }
}
