package modelo;

public class Caballero extends PersonajeBase {

    private int armadura;
    private int resistencia;
    private boolean escudo;
    private String criaturaApoyo;

    // Constructor completo
    public Caballero(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, int armadura, int resistencia,
            boolean escudo, String criaturaApoyo) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.armadura = armadura;
        this.resistencia = resistencia;
        this.escudo = escudo;
        this.criaturaApoyo = criaturaApoyo;
    }

    // Constructor sobrecargado con valores por defecto
    public Caballero(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 60, 50, true, "Corcel Blindado");
    }

    public String bloquearYMontarCriatura(PersonajeBase objetivo) {
        int bonoDef = this.escudo ? (15 + this.armadura / 5) : (this.armadura / 6);
        this.defensa = Math.min(150, this.defensa + bonoDef);

        int danoBruto = this.fuerza + (this.armadura / 3) + (this.resistencia / 4);
        String msgDano = objetivo.recibirDano(danoBruto);

        String estadoEscudo = this.escudo ? "alza su escudo (+ " + bonoDef + " defensa)" : "refuerza su armadura";
        return "¡" + nombre + " " + estadoEscudo + " y embiste montado en " + criaturaApoyo
                + " con " + arma + "! " + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return bloquearYMontarCriatura(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Caballero";
    }

    @Override
    public String serializarAtributosExtra() {
        return armadura + ";" + resistencia + ";" + escudo + ";" + criaturaApoyo;
    }

    public int getArmadura() {
        return armadura;
    }

    public void setArmadura(int armadura) {
        this.armadura = armadura;
    }

    public int getResistencia() {
        return resistencia;
    }

    public void setResistencia(int resistencia) {
        this.resistencia = resistencia;
    }

    public boolean isEscudo() {
        return escudo;
    }

    public void setEscudo(boolean escudo) {
        this.escudo = escudo;
    }

    public String getCriaturaApoyo() {
        return criaturaApoyo;
    }

    public void setCriaturaApoyo(String criaturaApoyo) {
        this.criaturaApoyo = criaturaApoyo;
    }
}
