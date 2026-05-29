package modelo;

public class TipoEvento {

    private String nombre;
    private String descripcion;
    private int puntosBase;

    public TipoEvento(String nombre, String descripcion, int puntosBase) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.puntosBase = puntosBase;
    }

    public int getPuntosBase() {
        return puntosBase;
    }

    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }

    @Override
    public String toString() {
        return nombre + " (descuenta " + puntosBase + " pts base)";
    }
}