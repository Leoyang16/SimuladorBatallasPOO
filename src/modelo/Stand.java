package modelo;

public class Stand extends PersonajeBase {

    private int rango;
    private String tipo;
    private String frase;
    private String usuario;

    // Constructor completo
    public Stand(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, int rango, String tipo, String frase, String usuario) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.rango = rango;
        this.tipo = tipo;
        this.frase = frase;
        this.usuario = usuario;
    }

    // Constructor sobrecargado con valores por defecto
    public Stand(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, 10, "Corto Alcance", "¡ORA ORA ORA!", "Jotaro");
    }

    public String manifestarRafaga(PersonajeBase objetivo) {
        int golpes = Math.max(3, this.rango / 2);
        int danoBruto = this.fuerza + (this.poder / 2) + (golpes * 4);
        String msgDano = objetivo.recibirDano(danoBruto);

        return "¡" + usuario + " manifiesta a " + nombre + " (Stand " + tipo + ") gritando: \""
                + frase + "\"! Ejecuta una ráfaga de " + golpes + " impactos veloces. " + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return manifestarRafaga(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Stand";
    }

    @Override
    public String serializarAtributosExtra() {
        return rango + ";" + tipo + ";" + frase + ";" + usuario;
    }

    public int getRango() {
        return rango;
    }

    public void setRango(int rango) {
        this.rango = rango;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getFrase() {
        return frase;
    }

    public void setFrase(String frase) {
        this.frase = frase;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
}
