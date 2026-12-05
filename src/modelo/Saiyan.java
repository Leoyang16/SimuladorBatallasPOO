package modelo;

public class Saiyan extends PersonajeBase {

    private boolean cola;
    private int celulasZ;
    private int zenkai;
    private int ki;

    public Saiyan(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, boolean cola, int celulasZ, int zenkai, int ki) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.cola = cola;
        this.celulasZ = celulasZ;
        this.zenkai = zenkai;
        this.ki = ki;
    }

    // Constructor sobrecargado con valores por defecto
    public Saiyan(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, true, 50, 10, 100);
    }

    public String cargarKiYTransformar(PersonajeBase objetivo) {
        this.ki += 50;
        double multiplicador = (this.vida < this.vidaMaxima * 0.30) ? 1.8 : 1.3;
        if (this.vida < this.vidaMaxima * 0.30) {
            this.zenkai += 20;
        }
        this.fuerza = (int) (this.fuerza * multiplicador);
        this.poder = (int) (this.poder * multiplicador);
        int danoBruto = this.poder + (this.ki / 2) + this.zenkai;
        String msgDano = objetivo.recibirDano(danoBruto);
        return nombre + " carga su KI Y se transforma (Ki: " + ki + ")" + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return cargarKiYTransformar(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Saiyan";
    }

    @Override
    public String serializarAtributosExtra() {
        return cola + ";" + celulasZ + ";" + zenkai + ";" + ki;
    }

    // Getters y Setters
    public boolean isCola() {
        return cola;
    }

    public void setCola(boolean cola) {
        this.cola = cola;
    }

    public int getCelulasZ() {
        return celulasZ;
    }

    public void setCelulasZ(int celulasZ) {
        this.celulasZ = celulasZ;
    }

    public int getZenkai() {
        return zenkai;
    }

    public void setZenkai(int zenkai) {
        this.zenkai = zenkai;
    }

    public int getKi() {
        return ki;
    }

    public void setKi(int ki) {
        this.ki = ki;
    }

}
