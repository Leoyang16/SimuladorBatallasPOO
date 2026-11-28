package modelo;

public class Bardo extends PersonajeBase {
    private int inspiracion;

    // Constructor completo
    public Bardo(String id, String nombre, int vida, int fuerza, int poder, int defensa,
                 String arma, String rutaImagen, int inspiracion) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.inspiracion = inspiracion;
    }

    // Constructor sobrecargado con valores por defecto
    public Bardo(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 30);
    }

    public String buffEInspirar(PersonajeBase objetivo) {
        int curacion = this.inspiracion * 2;
        this.curar(curacion);
        this.fuerza += 12;
        this.inspiracion += 10;

        int danoBruto = this.poder + (this.inspiracion / 2);
        String msgDano = objetivo.recibirDano(danoBruto);

        return "¡" + nombre + " entona BUFF E INSPIRAR con " + arma + "! Recupera +"
                + curacion + " HP (HP actual: " + this.vida + "/" + this.vidaMaxima
                + "), sube su fuerza +12 y lanza ondas sonoras. " + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return buffEInspirar(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Bardo";
    }

    @Override
    public String serializarAtributosExtra() {
        return String.valueOf(inspiracion);
    }

    public int getInspiracion() { return inspiracion; }
    public void setInspiracion(int inspiracion) { this.inspiracion = inspiracion; }
}