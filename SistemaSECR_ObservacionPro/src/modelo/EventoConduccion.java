package modelo;

import java.time.LocalDate;

public class EventoConduccion {

    protected String idEvento;
    protected LocalDate fechaHora;
    protected String ubicacion;
    protected int gravedad;        // 1 a 5
    protected String descripcion;
    protected TipoEvento tipo;

    public EventoConduccion(String idEvento, LocalDate fechaHora, String ubicacion,
                            int gravedad, String descripcion, TipoEvento tipo) {
        this.idEvento = idEvento;
        this.fechaHora = fechaHora;
        this.ubicacion = ubicacion;
        this.gravedad = (gravedad >= 1 && gravedad <= 5) ? gravedad : 1;
        this.descripcion = descripcion != null ? descripcion : "";
        this.tipo = tipo;
    }

    public int calcularPuntosDeduccion() {
        return tipo.getPuntosBase() * gravedad;
    }

    public String clasificarGravedad() {
        return switch (gravedad) {
            case 1 -> "Leve";
            case 2 -> "Moderado";
            case 3 -> "Grave";
            case 4, 5 -> "Muy Grave";
            default -> "Desconocido";
        };
    }

    // Getters
    public String getIdEvento() { return idEvento; }
    public LocalDate getFechaHora() { return fechaHora; }
    public String getUbicacion() { return ubicacion; }
    public int getGravedad() { return gravedad; }
    public String getDescripcion() { return descripcion; }
    public TipoEvento getTipo() { return tipo; }

    @Override
    public String toString() {
        return "  [" + idEvento + "] " + tipo.getNombre() +
                " | Fecha: " + fechaHora +
                " | Gravedad: " + clasificarGravedad() +
                " | Deducción: -" + calcularPuntosDeduccion() + " pts" +
                " | Lugar: " + ubicacion;
    }
}