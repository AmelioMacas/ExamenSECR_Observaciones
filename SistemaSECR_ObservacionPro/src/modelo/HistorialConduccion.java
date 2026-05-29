package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Historial de conducción del conductor.
 * Registra tanto las infracciones (que restan puntos) como
 * las recuperaciones aprobadas (que suman puntos) para que
 * calcularPuntajeFinal siempre refleje el puntaje real.
 */
public class HistorialConduccion {

    private List<EventoConduccion> eventos;
    private double puntajeInicial;
    private double puntosRecuperacion;   // ← NUEVO: acumula recuperaciones aprobadas

    public HistorialConduccion() {
        this.eventos          = new ArrayList<>();
        this.puntajeInicial   = 100.0;
        this.puntosRecuperacion = 0.0;
    }

    public void agregarEvento(EventoConduccion e) {
        eventos.add(e);
    }

    /** Registra puntos recuperados por una prueba aprobada. */
    public void agregarRecuperacion(double puntos) {
        puntosRecuperacion += puntos;
    }

    /**
     * Calcula el puntaje final considerando deducciones por infracciones
     * Y los puntos recuperados por cursos aprobados.
     * El resultado siempre está en [0, 100].
     */
    public double calcularPuntajeFinal() {
        double deduccion = 0;
        for (EventoConduccion e : eventos) {
            deduccion += e.calcularPuntosDeduccion();
        }
        return Math.max(0, Math.min(100, puntajeInicial - deduccion + puntosRecuperacion));
    }

    public List<EventoConduccion> getEventos() { return eventos; }
    public int getCantidadEventos()            { return eventos.size(); }
    public double getPuntosRecuperacion()      { return puntosRecuperacion; }
}
