package modelo;

import java.time.LocalDate;

public class Licencia {
    private String numero;
    private String categoria;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;

    public Licencia(String numero, String categoria, LocalDate emision, LocalDate vencimiento) {
        this.numero = numero;
        this.categoria = categoria;
        this.fechaEmision = emision;
        this.fechaVencimiento = vencimiento;
    }

    public boolean estaVencida() {
        return LocalDate.now().isAfter(fechaVencimiento);
    }

    public boolean estaCercaDeCaducar(int diasAnticipacion) {
        return LocalDate.now().plusDays(diasAnticipacion).isAfter(fechaVencimiento);
    }

    // Getters y Setters
    public String getNumero() { return numero; }
    public String getCategoria() { return categoria; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fecha) { this.fechaVencimiento = fecha; }

    @Override
    public String toString() {
        String estado = estaVencida() ? "VENCIDA" : "VIGENTE";
        return "Licencia: " + numero + " | Categoría: " + categoria +
                " | Vence: " + fechaVencimiento + " [" + estado + "]";
    }
}