package modelo;

public class Golem extends PersonajeBase {

    private int resistencia;
    private String elemento;

    // Constructor completo
    public Golem(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, int resistencia, String elemento) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.resistencia = resistencia;
        this.elemento = elemento;
    }

    // Constructor sobrecargado con valores por defecto
    public Golem(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 90, "Tierra");
    }

    public String mitosisYHivemind(PersonajeBase objetivo) {
        int curacion = Math.max(15, this.resistencia / 2);
        this.curar(curacion);
        this.resistencia += 15;
        this.defensa = Math.min(150, this.defensa + (this.resistencia / 4));

        int danoBruto = this.fuerza + (this.resistencia / 3);
        String msgDano = objetivo.recibirDano(danoBruto);

        return "¡" + nombre + " (" + elemento + ") activa MITOSIS Y HIVEMIND! Regenera +"
                + curacion + " HP (HP: " + this.vida + "/" + this.vidaMaxima
                + "), eleva su defensa a " + this.defensa + " y golpea con masa pétrea. " + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return mitosisYHivemind(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Golem";
    }

    @Override
    public String serializarAtributosExtra() {
        return resistencia + ";" + elemento;
    }

    public int getResistencia() {
        return resistencia;
    }

    public void setResistencia(int resistencia) {
        this.resistencia = resistencia;
    }

    public String getElemento() {
        return elemento;
    }

    public void setElemento(String elemento) {
        this.elemento = elemento;
    }
}
