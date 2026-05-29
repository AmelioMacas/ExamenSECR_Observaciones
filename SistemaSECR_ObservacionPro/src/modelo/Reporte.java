package modelo;

import java.time.LocalDate;
import java.util.List;

public class Reporte {

    private Conductor conductor;
    private LocalDate fechaGeneracion;

    public Reporte(Conductor conductor) {
        this.conductor       = conductor;
        this.fechaGeneracion = LocalDate.now();
    }

    public String generarReporteIndividual(HistorialConduccion historial) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========================================\n");
        sb.append("      REPORTE INDIVIDUAL DE CONDUCTOR   \n");
        sb.append("========================================\n");
        sb.append("Generado el: ").append(fechaGeneracion).append("\n\n");
        sb.append(conductor.toString()).append("\n\n");

        List<EventoConduccion> eventos = historial.getEventos();
        sb.append("--- HISTORIAL DE EVENTOS (").append(eventos.size()).append(" registros) ---\n");

        if (eventos.isEmpty()) {
            sb.append("  Sin eventos registrados.\n");
        } else {
            for (EventoConduccion e : eventos) {
                sb.append(e.toString()).append("\n");
            }
        }

        double puntajeFinal = historial.calcularPuntajeFinal();
        sb.append("\n--- PUNTAJE FINAL: ")
          .append(String.format("%.1f", puntajeFinal)).append(" / 100 ---\n");
        sb.append("Clasificación: ").append(clasificarRiesgo(puntajeFinal)).append("\n");
        sb.append("========================================\n");

        return sb.toString();
    }

    public static String generarReporteEstadistico(List<Conductor> conductores) {
        if (conductores.isEmpty()) {
            return "No hay conductores registrados para generar estadísticas.";
        }

        double sumaPuntajes = 0;
        double sumaEdades   = 0;

        for (Conductor c : conductores) {
            sumaPuntajes += c.getPuntajeActual();
            sumaEdades   += c.getEdad();
        }

        int total = conductores.size();
        StringBuilder sb = new StringBuilder();
        sb.append("\n========================================\n");
        sb.append("       REPORTE ESTADÍSTICO GENERAL      \n");
        sb.append("========================================\n");
        sb.append("Total conductores: ").append(total).append("\n");
        sb.append("Puntaje promedio:  ")
          .append(String.format("%.1f", sumaPuntajes / total)).append(" pts\n");
        sb.append("Edad promedio:     ")
          .append(String.format("%.1f", sumaEdades / total)).append(" años\n");
        sb.append("========================================\n");

        return sb.toString();
    }

    /**
     * FIX: Umbrales alineados con los de Alerta.generarAlerta()
     *   >=80 → RESPONSABLE  (antes: >=80)
     *   >=60 → RIESGOSO     (antes: >=50, inconsistente con AMARILLA/NARANJA de Alerta)
     *   >=40 → ALTO RIESGO  (nuevo nivel, equivalente a NARANJA)
     *   <40  → PELIGROSO    (antes: <50)
     */

    private String clasificarRiesgo(double puntaje) {
        if (puntaje >= 80) return "RESPONSABLE ✓";
        else if (puntaje >= 60) return "RIESGOSO ⚠";
        else if (puntaje >= 40) return "ALTO RIESGO ⚠⚠";
        else return "PELIGROSO ✗";
    }
}
