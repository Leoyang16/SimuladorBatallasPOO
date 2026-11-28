package modelo;

public class Polinene extends PersonajeBase {

    private int cantidadPolimonedas;
    private int inteligencia;
    private boolean tamear;

    public Polinene(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, int cantidadPolimonedas, int inteligencia, boolean tamear) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.cantidadPolimonedas = cantidadPolimonedas;
        this.inteligencia = inteligencia;
        this.tamear = tamear;
    }

    // Constructor sobrecargado con valores por defecto
    public Polinene(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 50, 80, true);
    }

    public String estudiarYTamearBurrito(PersonajeBase objetivo) {
        this.inteligencia += 20;
        this.poder += 15;
        this.cantidadPolimonedas += 10;

        int bonoBurrito = this.tamear ? 35 : 0;
        int danoBruto = this.poder + (this.inteligencia / 2) + bonoBurrito;
        String msgDano = objetivo.recibirDano(danoBruto);

        String accion = this.tamear
                ? "estudia y tamea al Burrito Blanco (+35 daño)"
                : "estudia intensamente elevando su inteligencia";

        return nombre + " " + accion + " (Int: " + inteligencia + ")" + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return estudiarYTamearBurrito(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Polinene";
    }

    @Override
    public String serializarAtributosExtra() {
        return cantidadPolimonedas + ";" + inteligencia + ";" + tamear;
    }

    //Getters y Setters
    public int getCantidadPolimonedas() {
        return cantidadPolimonedas;
    }

    public void setCantidadPolimonedas(int cantidadPolimonedas) {
        this.cantidadPolimonedas = cantidadPolimonedas;
    }

    public int getInteligencia() {
        return inteligencia;
    }

    public void setInteligencia(int inteligencia) {
        this.inteligencia = inteligencia;
    }

    public boolean isTamear() {
        return tamear;
    }

    public void setTamear(boolean tamear) {
        this.tamear = tamear;
    }
}
