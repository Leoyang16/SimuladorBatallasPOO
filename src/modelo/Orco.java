package modelo;

public class Orco extends PersonajeBase {

    private int colmillos;
    private String tamano;
    private String color;
    private String aditamento;

    public Orco(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, int colmillos, String tamano, String color, String aditamento) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.colmillos = colmillos;
        this.tamano = tamano;
        this.color = color;
        this.aditamento = aditamento;
    }

    // Constructor sobrecargado con valores por defecto
    public Orco(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 4, "Grande", "Verde", "Hombreras de hierro");
    }

    public String wagh(PersonajeBase objetivo) {
        int bonoFuerza = 15 + (colmillos * 2);
        this.fuerza += bonoFuerza;
        int danoBruto = (int) (this.fuerza * 1.4);
        String msgDano = objetivo.recibirDano(danoBruto);
        return nombre + " ¡RUGE! Su fuerza sube +" + bonoFuerza + " y embiste con " + aditamento + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return wagh(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Orco";
    }

    @Override
    public String serializarAtributosExtra() {
        return colmillos + ";" + tamano + ";" + color + ";" + aditamento;
    }

    // Getters y Setters
    public int getColmillos() {
        return colmillos;
    }

    public void setColmillos(int colmillos) {
        this.colmillos = colmillos;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getAditamento() {
        return aditamento;
    }

    public void setAditamento(String aditamento) {
        this.aditamento = aditamento;
    }
}
