package modelo;

public class Barbaro extends PersonajeBase {

    private int estamina;
    private int resistencia;
    private String armaAdicional;

    // Constructor completo
    public Barbaro(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, int estamina, int resistencia, String armaAdicional) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.estamina = estamina;
        this.resistencia = resistencia;
        this.armaAdicional = armaAdicional;
    }

    // Constructor sobrecargado con valores por defecto
    public Barbaro(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 100, 60, "Hacha Secundaria");
    }

    public String furiaDobleArma(PersonajeBase objetivo) {
        int defensaSacrificada = this.defensa / 2;
        this.defensa -= defensaSacrificada;
        this.estamina = Math.max(0, this.estamina - 20);

        int danoBruto = (int) ((this.fuerza * 1.75) + (this.resistencia / 4));
        String msgDano = objetivo.recibirDano(danoBruto);

        return "¡" + nombre + " desata FURIA DOBLE ARMA (" + arma + " + " + armaAdicional
                + ")! Sacrifica -" + defensaSacrificada + " de defensa para un golpe crítico brutal. " + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return furiaDobleArma(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Barbaro";
    }

    @Override
    public String serializarAtributosExtra() {
        return estamina + ";" + resistencia + ";" + armaAdicional;
    }

    public int getEstamina() {
        return estamina;
    }

    public void setEstamina(int estamina) {
        this.estamina = estamina;
    }

    public int getResistencia() {
        return resistencia;
    }

    public void setResistencia(int resistencia) {
        this.resistencia = resistencia;
    }

    public String getArmaAdicional() {
        return armaAdicional;
    }

    public void setArmaAdicional(String armaAdicional) {
        this.armaAdicional = armaAdicional;
    }
}
