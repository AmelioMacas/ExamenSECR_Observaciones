package negocio;

import modelo.*;

import java.time.LocalDate;
import java.util.*;

public class GestorConductores {

    private Map<String, Conductor> conductores = new HashMap<>();           // clave: número de licencia
    private Map<String, HistorialConduccion> historiales = new HashMap<>();

    // ===================== CRUD CONDUCTORES =====================

    public boolean registrarConductor(Conductor c) {
        if (c.getEdad() < 18) {
            System.out.println("❌ ERROR: El conductor debe tener al menos 18 años.");
            return false;
        }

        String numLicencia = c.getLicencia().getNumero();
        if (conductores.containsKey(numLicencia)) {
            System.out.println("❌ ERROR: Ya existe un conductor con esa licencia.");
            return false;
        }

        // Permite registrar aunque la licencia esté vencida
        if (c.getLicencia().estaVencida()) {
            System.out.println("⚠️  AVISO: La licencia del conductor está VENCIDA, pero se registrará igualmente.");
        }

        conductores.put(numLicencia, c);
        historiales.put(numLicencia, c.getHistorialConduccion());

        System.out.println("✅ Conductor registrado exitosamente: " + c.getNombreCompleto() +
                " (" + c.getEdad() + " años)");
        return true;
    }

    public Conductor buscarPorLicencia(String licencia) {
        return conductores.get(licencia);
    }

    public List<Conductor> listarTodos() {
        return new ArrayList<>(conductores.values());
    }

    public boolean actualizarConductor(String licencia, String nuevoNombre, LocalDate nuevaFechaNac, LocalDate nuevoVencimiento) {
        Conductor c = buscarPorLicencia(licencia);
        if (c == null) return false;

        if (nuevoNombre != null) c.setNombreCompleto(nuevoNombre);
        if (nuevaFechaNac != null) c.setFechaNacimiento(nuevaFechaNac);
        if (nuevoVencimiento != null) c.getLicencia().setFechaVencimiento(nuevoVencimiento);

        System.out.println("✅ Conductor actualizado correctamente.");
        return true;
    }

    // ===================== GESTIÓN DE PUNTOS Y ALERTAS =====================

    public void actualizarPuntaje(String licencia) {
        Conductor c = conductores.get(licencia);
        if (c != null) {
            c.setPuntajeActual(c.getHistorialConduccion().calcularPuntajeFinal());
        }
    }

    public List<Conductor> obtenerAlertasCaducidad(int diasAnticipacion) {
        List<Conductor> alertas = new ArrayList<>();
        for (Conductor c : conductores.values()) {
            Licencia lic = c.getLicencia();
            if (lic.estaVencida() || lic.estaCercaDeCaducar(diasAnticipacion)) {
                alertas.add(c);
            }
        }
        return alertas;
    }

    public String estadoPuntosConductor(String licencia) {
        Conductor c = buscarPorLicencia(licencia);
        if (c == null) return "Conductor no encontrado.";
        return "Conductor: " + c.getNombreCompleto() +
                "\nPuntaje actual: " + String.format("%.1f", c.getPuntajeActual()) + " pts";
    }

    // ===================== RECUPERACIÓN DE PUNTOS =====================

    public Prueba realizarPruebaRecuperacion(String licencia, Curso curso, List<Integer> respuestas) {
        Conductor c = buscarPorLicencia(licencia);
        if (c == null) return null;

        if (c.getPuntajeActual() >= 100) {
            System.out.println("❌ El conductor ya tiene el puntaje máximo.");
            return null;
        }

        List<Pregunta> preguntas = BancoPreguntas.getPreguntasAleatorias(5);
        double calificacion = evaluarPrueba(preguntas, respuestas);

        String idPrueba = "PRU-" + System.currentTimeMillis() % 10000;
        Prueba prueba = new Prueba(idPrueba, c, curso, "Recuperación de puntos por bajo puntaje");
        prueba.setCalificacion(calificacion);

        c.agregarPrueba(prueba);
        actualizarPuntaje(licencia);

        System.out.println("✅ Prueba realizada. Calificación: " + calificacion + "%");
        return prueba;
    }

    private double evaluarPrueba(List<Pregunta> preguntas, List<Integer> respuestas) {
        int correctas = 0;
        for (int i = 0; i < preguntas.size() && i < respuestas.size(); i++) {
            if (preguntas.get(i).esCorrecta(respuestas.get(i))) {
                correctas++;
            }
        }
        return (correctas * 100.0) / preguntas.size();
    }

    // ===================== ESTADÍSTICAS =====================

    public String estadisticaInfraccionMasComun() {
        Map<String, Integer> conteo = new HashMap<>();
        int totalInfracciones = 0;

        for (Conductor c : conductores.values()) {
            for (Infraccion inf : c.getInfracciones()) {
                String nombre = inf.getTipo().getNombre();
                conteo.put(nombre, conteo.getOrDefault(nombre, 0) + 1);
                totalInfracciones++;
            }
        }

        if (totalInfracciones == 0) return "No hay infracciones registradas.";

        String masComun = null;
        int max = 0;
        for (Map.Entry<String, Integer> entry : conteo.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                masComun = entry.getKey();
            }
        }

        double porcentaje = (max * 100.0) / totalInfracciones;
        return "Infracción más cometida: " + masComun +
                "\nCantidad: " + max + " veces (" + String.format("%.1f", porcentaje) + "% del total)";
    }
}