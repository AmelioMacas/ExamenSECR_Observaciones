package modelo;

public class Curso {
    private String codigo;
    private String nombre;
    private int puntosRecuperacion;
    private int duracionHoras;

    public Curso(String codigo, String nombre, int puntos, int horas) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.puntosRecuperacion = puntos;
        this.duracionHoras = horas;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getPuntosRecuperacion() { return puntosRecuperacion; }
    public int getDuracionHoras() { return duracionHoras; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + puntosRecuperacion + " pts) - " + duracionHoras + " horas";
    }
}

