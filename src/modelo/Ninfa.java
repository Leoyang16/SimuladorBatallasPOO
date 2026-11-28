package modelo;

public class Ninfa extends PersonajeBase {

    private String elemento;
    private int nivelSeduccion;
    private int experiencia;

    public Ninfa(String id, String nombre, int vida, int fuerza, int poder, int defensa,
            String arma, String rutaImagen, String elemento, int nivelSeduccion, int experiencia) {
        super(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen);
        this.elemento = elemento;
        this.nivelSeduccion = nivelSeduccion;
        this.experiencia = experiencia;
    }

    // Constructor sobrecargado con valores por defecto
    public Ninfa(String id, String nombre, int vida, int fuerza, int poder, int defensa, String arma, String rutaImagen) {
        this(id, nombre, vida, fuerza, poder, defensa, arma, rutaImagen, "Agua", 25, 100);
    }

    public String seduccionYUlti(PersonajeBase objetivo) {
        int reduccionDef = Math.max(5, this.nivelSeduccion / 3);
        objetivo.setDefensa(Math.max(0, objetivo.getDefensa() - reduccionDef));

        int danoBruto = this.poder + this.nivelSeduccion + (this.experiencia / 10);
        this.experiencia += 15;
        String msgDano = objetivo.recibirDano(danoBruto);

        return nombre + " usa seduccion y ultea con " + elemento + ". Reduce la defensa rival en -"
                + reduccionDef + " y desata una descarga elemental " + msgDano;
    }

    @Override
    public String ejecutarHabilidadEspecial(PersonajeBase objetivo) {
        return seduccionYUlti(objetivo);
    }

    @Override
    public String getTipoClase() {
        return "Ninfa";
    }

    @Override
    public String serializarAtributosExtra() {
        return elemento + ";" + nivelSeduccion + ";" + experiencia;
    }
    
    //Getters y Setters
    public String getElemento() {
        return elemento;
    }

    public void setElemento(String elemento) {
        this.elemento = elemento;
    }

    public int getNivelSeduccion() {
        return nivelSeduccion;
    }

    public void setNivelSeduccion(int nivelSeduccion) {
        this.nivelSeduccion = nivelSeduccion;
    }

    public int getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(int experiencia) {
        this.experiencia = experiencia;
    }
}
