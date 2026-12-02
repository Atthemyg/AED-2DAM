package ies.puesto.juegos.repository.entity;

public class JuegoEntity {
    private  long idFila;
    private  String nombreFila;
    private String categoriaFila;
    private int precioFila;
    private int minJugadoresFila;
    private int maxJugadoresFila;
    private int duracionFila;

    public JuegoEntity() {
    }

    public JuegoEntity(long idFila) {
        this.idFila = idFila;
    }

    public JuegoEntity(long idFila, String nombreFila, String categoriaFila, int precioFila,
                       int minJugadoresFila, int maxJugadoresFila, int duracionFila) {
        this.idFila = idFila;
        this.nombreFila = nombreFila;
        this.categoriaFila = categoriaFila;
        this.precioFila = precioFila;
        this.minJugadoresFila = minJugadoresFila;
        this.maxJugadoresFila = maxJugadoresFila;
        this.duracionFila = duracionFila;
    }

    public long getIdFila() {
        return idFila;
    }

    public void setIdFila(long idFila) {
        this.idFila = idFila;
    }

    public String getNombreFila() {
        return nombreFila;
    }

    public void setNombreFila(String nombreFila) {
        this.nombreFila = nombreFila;
    }

    public String getCategoriaFila() {
        return categoriaFila;
    }

    public void setCategoriaFila(String categoriaFila) {
        this.categoriaFila = categoriaFila;
    }

    public int getPrecioFila() {
        return precioFila;
    }

    public void setPrecioFila(int precioFila) {
        this.precioFila = precioFila;
    }

    public int getMinJugadoresFila() {
        return minJugadoresFila;
    }

    public void setMinJugadoresFila(int minJugadoresFila) {
        this.minJugadoresFila = minJugadoresFila;
    }

    public int getMaxJugadoresFila() {
        return maxJugadoresFila;
    }

    public void setMaxJugadoresFila(int maxJugadoresFila) {
        this.maxJugadoresFila = maxJugadoresFila;
    }

    public int getDuracionFila() {
        return duracionFila;
    }

    public void setDuracionFila(int duracionFila) {
        this.duracionFila = duracionFila;
    }
}
