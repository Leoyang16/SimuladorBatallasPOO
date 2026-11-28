package modelo;

public class Arquero extends PersonajeBase {

    private int rango;
    private String municion;

    public Arquero(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, int rango, String municion) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.rango = rango;
        this.municion = municion;
    }

    // Constructor sobrecargado con valores por defecto
    public Arquero(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 30, "Flecha");
    }

    public String disparoPerforante(PersonajeBase objetivo) {
        int perforacion = objetivo.getDefensa() / 5;
        int danoBruto = this.fuerza + (this.rango / 3) + perforacion;
        String msgDano = objetivo.recibirDano(danoBruto);

        return nombre + " dispara con " + arma + " usando " + municion
                + " a rango " + rango + "m (DISPARO PERFORANTE)! " + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return disparoPerforante(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Arquero";
    }

    @Override
    public String serializarAtributosExtra() {
        return rango + ";" + municion + ";";
    }

    //Getters y Setters
    public int getRango() {
        return rango;
    }

    public String getMunicion() {
        return municion;
    }

    public void setRango(int rango) {
        this.rango = rango;
    }

    public void setMunicion(String municion) {
        this.municion = municion;
    }

}
