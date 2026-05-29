package negocio;

import modelo.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestorEventos {

    private List<TipoEvento> tiposEvento = new ArrayList<>();
    private int contadorEvento = 1;

    public GestorEventos() {
        cargarTiposEvento();
    }

    private void cargarTiposEvento() {
        tiposEvento.add(new TipoEvento("Exceso de velocidad", "Conducir sobre el límite permitido", 5));
        tiposEvento.add(new TipoEvento("Uso de celular", "Uso del teléfono mientras conduce", 4));
        tiposEvento.add(new TipoEvento("Frenada brusca", "Frenado repentino sin causa justificada", 3));
        tiposEvento.add(new TipoEvento("Invasión de carril", "Cambio de carril sin señalización", 3));
        tiposEvento.add(new TipoEvento("No respetar señal", "Pasar semáforo en rojo u otras señales", 6));
        tiposEvento.add(new TipoEvento("Conducción bajo efectos", "Alcohol u otras sustancias", 10));
    }

    public List<TipoEvento> getTiposEvento() {
        return tiposEvento;
    }

    public TipoEvento buscarTipo(int indice) {
        if (indice >= 0 && indice < tiposEvento.size()) {
            return tiposEvento.get(indice);
        }
        return null;
    }

    // ===================== CRUD EVENTOS / INFRACCIONES =====================

    public boolean registrarEvento(String licencia, int indiceTipo, LocalDate fecha,
                                   String ubicacion, int gravedad, String descripcion,
                                   GestorConductores gestorC) {

        Conductor c = gestorC.buscarPorLicencia(licencia);
        if (c == null) {
            System.out.println("❌ Conductor no encontrado.");
            return false;
        }

        TipoEvento tipo = buscarTipo(indiceTipo);
        if (tipo == null) {
            System.out.println("❌ Tipo de evento no válido.");
            return false;
        }

        String idEvento = generarIdEvento();
        Infraccion infraccion = new Infraccion(idEvento, fecha, ubicacion, gravedad, descripcion, tipo);

        c.agregarInfraccion(infraccion);
        gestorC.actualizarPuntaje(licencia);

        System.out.println("✅ Evento registrado exitosamente.");
        System.out.println("   Deducción: -" + infraccion.calcularPuntosDeduccion() + " puntos");
        System.out.println("   Puntaje actual: " + String.format("%.1f", c.getPuntajeActual()) + " pts");
        return true;
    }

    public String generarIdEvento() {
        return "EVT-" + String.format("%03d", contadorEvento++);
    }

    // ===================== LISTADO Y CONSULTAS =====================

    public List<Infraccion> obtenerInfraccionesConductor(String licencia, GestorConductores gestorC) {
        Conductor c = gestorC.buscarPorLicencia(licencia);
        return c != null ? c.getInfracciones() : new ArrayList<>();
    }

    // ===================== LISTADO GENERAL DE EVENTOS =====================
    public void mostrarTodosLosEventos(GestorConductores gestorC) {
        System.out.println("\n=== LISTADO GENERAL DE TODOS LOS EVENTOS ===");
        boolean hayEventos = false;

        for (Conductor c : gestorC.listarTodos()) {
            List<Infraccion> eventos = c.getInfracciones();
            if (!eventos.isEmpty()) {
                hayEventos = true;
                System.out.println("\n📌 Conductor: " + c.getNombreCompleto() +
                        " (" + c.getLicencia().getNumero() + ")");
                for (Infraccion e : eventos) {
                    System.out.println("   " + e.toString());
                    System.out.println("   Gravedad: " + e.clasificarGravedad() +
                            " (" + e.getGravedad() + "/5)");
                    System.out.println("   ───────────────────────────────");
                }
            }
        }

        if (!hayEventos) {
            System.out.println("No hay eventos registrados todavía.");
        }
    }

    public List<Conductor> obtenerConductoresConEventos(GestorConductores gestorC) {
        List<Conductor> conEventos = new ArrayList<>();
        for (Conductor c : gestorC.listarTodos()) {
            if (!c.getInfracciones().isEmpty()) {
                conEventos.add(c);
            }
        }
        return conEventos;
    }
}