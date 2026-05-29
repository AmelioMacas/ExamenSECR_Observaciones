package modelo;

import java.time.LocalDate;

public class Prueba {
    private String id;
    private LocalDate fecha;
    private Conductor conductor;
    private Curso curso;
    private double calificacion;
    private String motivo;

    public Prueba(String id, Conductor conductor, Curso curso, String motivo) {
        this.id = id;
        this.fecha = LocalDate.now();
        this.conductor = conductor;
        this.curso = curso;
        this.motivo = motivo;
        this.calificacion = 0.0;
    }

    public boolean estaAprobada() { return calificacion >= 70; }

    // Getters y Setters
    public String getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public Conductor getConductor() { return conductor; }
    public Curso getCurso() { return curso; }
    public double getCalificacion() { return calificacion; }
    public void setCalificacion(double calificacion) { this.calificacion = calificacion; }
    public String getMotivo() { return motivo; }

    @Override
    public String toString() {
        return "Prueba[" + id + "] | " + fecha + " | " + curso.getNombre() +
                " | Nota: " + String.format("%.1f", calificacion) +
                (estaAprobada() ? " (APROBADA)" : " (REPROBADA)");
    }
}