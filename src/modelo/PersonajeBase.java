package modelo;

public abstract class PersonajeBase {

    protected String id;
    protected String nombre;
    protected int vida;
    protected int vidaMaxima;
    protected int fuerza;
    protected int poder;
    protected int defensa;
    protected String arma;
    protected String rutaImagen;

    public PersonajeBase(String id, String nombre, int vida, int fuerza,
            int poder, int defensa, String arma, String rutaImagen) {
        this.id = id;
        this.nombre = nombre;
        this.vida = vida;
        this.vidaMaxima = vida;
        this.fuerza = fuerza;
        this.poder = poder;
        this.defensa = defensa;
        this.arma = arma;
        this.rutaImagen = rutaImagen;
    }

    public String atacarBasico(PersonajeBase objetivo) {
        int danoBruto = this.fuerza + (this.poder / 5);
        String resultado = objetivo.recibirDano(danoBruto);
        return this.nombre + " (" + getTipoClase() + ") ataca con " + this.arma + ". " + resultado;
    }

    public String recibirDano(int danoBruto) {
        int danoNeto = Math.max(1, danoBruto - (this.defensa / 4));
        this.vida = Math.max(0, this.vida - danoNeto);
        return this.nombre + " recibe " + danoNeto + " pts de daño (HP: " + this.vida + "/"
                + this.vidaMaxima + ")";
    }

    private String objetivoInfo(int danoNeto) {
        return this.nombre + " recibe " + danoNeto + " pts de daño (HP: " + this.vida + "/" + this.vidaMaxima + ")";
    }

    public void curar(int puntos) {
        this.vida = Math.min(this.vidaMaxima, this.vida + Math.max(0, puntos));
    }

    public boolean estaVivo() {
        return this.vida > 0;
    }

    public abstract String ejecutarHabilidadEspecial(PersonajeBase objetivo);

    public abstract String getTipoClase();

    public abstract String serializarAtributosExtra();

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = Math.max(0, Math.min(vida, this.vidaMaxima));
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public void setVidaMaxima(int vidaMaxima) {
        this.vidaMaxima = vidaMaxima;
    }

    public int getFuerza() {
        return fuerza;
    }

    public void setFuerza(int fuerza) {
        this.fuerza = fuerza;
    }

    public int getPoder() {
        return poder;
    }

    public void setPoder(int poder) {
        this.poder = poder;
    }

    public int getDefensa() {
        return defensa;
    }

    public void setDefensa(int defensa) {
        this.defensa = defensa;
    }

    public String getArma() {
        return arma;
    }

    public void setArma(String arma) {
        this.arma = arma;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }
}
