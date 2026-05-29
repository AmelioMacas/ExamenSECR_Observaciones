package modelo;

import negocio.*;
import util.SistemaSECR;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static SistemaSECR sistema = new SistemaSECR();
    static GestorConductores gestorC = sistema.getGestorConductores();
    static GestorEventos gestorE = sistema.getGestorEventos();

    public static void main(String[] args) {
        sistema.cargarDatosPrueba();

        System.out.println("==============================================");
        System.out.println("  SISTEMA DE EVALUACIÓN DE CONDUCCIÓN (SECR) ");
         System.out.println("==============================================");

        int opcion;
        do {
            mostrarMenuPrincipal();
            opcion = leerEntero("Seleccione una opción: ");
            switch (opcion) {
                case 1 -> moduloConductores();
                case 2 -> moduloEventos();
                case 3 -> moduloReportesYAlertas();
                case 4 -> moduloEmisionLicencias();
                case 5 -> moduloRecuperacionPuntos();
                case 0 -> System.out.println("\n¡Gracias por usar SECR! Hasta pronto.");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    static void mostrarMenuPrincipal() {
        System.out.println("\n------------- MENÚ PRINCIPAL ---------------");
        System.out.println("1. Módulo de Conductores");
        System.out.println("2. Módulo de Eventos / Infracciones (CRUD)");
        System.out.println("3. Reportes y Alertas");
        System.out.println("4. Emisión / Renovación de Licencias");
        System.out.println("5. Recuperación de Puntos (Cursos + Pruebas)");
        System.out.println("0. Salir");
        System.out.println("--------------------------------------------");
    }

    // ==================== MÓDULO 1: CONDUCTORES ====================
    static void moduloConductores() {
        int op;
        do {
            System.out.println("\n--- MÓDULO CONDUCTORES ---");
            System.out.println("1. Registrar nuevo conductor");
            System.out.println("2. Consultar conductor");
            System.out.println("3. Actualizar conductor");
            System.out.println("4. Cambiar estado del conductor (A/I)");
            System.out.println("5. Listar todos los conductores");
            System.out.println("0. Volver");
            op = leerEntero("Opción: ");

            switch (op) {
                case 1 -> registrarConductor();
                case 2 -> consultarConductor();
                case 3 -> actualizarConductor();
                case 4 -> cambiarEstadoConductor();
                case 5 -> listarConductores();
            }
        } while (op != 0);
    }

    static void registrarConductor() {
        System.out.println("\n--- REGISTRAR NUEVO CONDUCTOR ---");
        System.out.print("Cédula: ");
        String cedula = sc.nextLine().trim();

        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine().trim();

        LocalDate fechaNac = leerFecha("Fecha de nacimiento (dd/MM/yyyy): ");

        System.out.print("Número de licencia: ");
        String numLic = sc.nextLine().trim();

        System.out.print("Categoría (B/C/E): ");
        String cat = sc.nextLine().trim();

        LocalDate emision = leerFecha("Fecha de emisión (dd/MM/yyyy): ");
        LocalDate venc    = leerFecha("Fecha de vencimiento (dd/MM/yyyy): ");

        Licencia lic = new Licencia(numLic, cat, emision, venc);
        Conductor c  = new Conductor(cedula, nombre, fechaNac, lic);
        gestorC.registrarConductor(c);
    }

    static void consultarConductor() {
        System.out.print("Número de licencia: ");
        String lic = sc.nextLine().trim();
        Conductor c = gestorC.buscarPorLicencia(lic);
        System.out.println(c != null ? c : "Conductor no encontrado.");
    }

    static void actualizarConductor() {
        System.out.println("\n--- ACTUALIZAR CONDUCTOR ---");
        System.out.print("Número de licencia del conductor: ");
        String lic = sc.nextLine().trim();
        Conductor c = gestorC.buscarPorLicencia(lic);

        if (c == null) {
            System.out.println("❌ Conductor no encontrado.");
            return;
        }

        System.out.println("Datos actuales:");
        System.out.println(c);

        System.out.println("\n¿Qué desea actualizar?");
        System.out.println("1. Nombre completo");
        System.out.println("2. Fecha de nacimiento");
        System.out.println("3. Fecha de vencimiento de licencia");
        System.out.println("4. Estado (Activo/Inactivo)");
        int op = leerEntero("Opción: ");

        switch (op) {
            case 1 -> {
                System.out.print("Nuevo nombre completo: ");
                c.setNombreCompleto(sc.nextLine().trim());
                System.out.println("✅ Nombre actualizado.");
            }
            case 2 -> {
                LocalDate nuevaFechaNac = leerFecha("Nueva fecha de nacimiento (dd/MM/yyyy): ");
                c.setFechaNacimiento(nuevaFechaNac);
                System.out.println("✅ Fecha de nacimiento actualizada. Nueva edad: " + c.getEdad() + " años");
            }
            case 3 -> {
                LocalDate nuevoVenc = leerFecha("Nueva fecha de vencimiento (dd/MM/yyyy): ");
                c.getLicencia().setFechaVencimiento(nuevoVenc);
                System.out.println("✅ Fecha de vencimiento actualizada.");
            }
            case 4 -> {
                System.out.print("Nuevo estado (Activo / Inactivo): ");
                String estado = sc.nextLine().trim();
                c.cambiarEstado(estado);
            }
            default -> System.out.println("Opción no válida.");
        }
    }

    static void listarConductores() {
        List<Conductor> lista = gestorC.listarTodos();
        System.out.println(lista.isEmpty() ? "No hay conductores." : sistema.mostrarColeccion(lista));
    }

    static void cambiarEstadoConductor() {
        System.out.print("Número de licencia: ");
        String lic = sc.nextLine().trim();
        Conductor c = gestorC.buscarPorLicencia(lic);
        if (c == null) { System.out.println("Conductor no encontrado."); return; }
        System.out.print("Nuevo estado (Activo / Inactivo): ");
        c.cambiarEstado(sc.nextLine().trim());
    }

    // ==================== MÓDULO 2: EVENTOS ====================
    static void moduloEventos() {
        int op;
        do {
            System.out.println("\n--- CRUD EVENTOS / INFRACCIONES ---");
            System.out.println("1. Registrar nuevo evento");
            System.out.println("2. Ver infracciones de un conductor");
            System.out.println("3. Ver TODOS los eventos registrados");
            System.out.println("0. Volver");
            op = leerEntero("Opción: ");

            switch (op) {
                case 1 -> registrarEvento();
                case 2 -> verInfraccionesConductor();
                case 3 -> gestorE.mostrarTodosLosEventos(gestorC);
            }
        } while (op != 0);
    }

    static void registrarEvento() {
        System.out.print("Licencia del conductor: ");
        String lic = sc.nextLine().trim();

        List<TipoEvento> tipos = gestorE.getTiposEvento();
        for (int i = 0; i < tipos.size(); i++)
            System.out.println((i + 1) + ". " + tipos.get(i));

        int idx = leerEntero("Tipo de evento (número): ") - 1;
        LocalDate fecha = leerFecha("Fecha (dd/MM/yyyy): ");
        System.out.print("Ubicación: ");
        String ubi = sc.nextLine().trim();
        int gravedad = leerEntero("Gravedad (1-5): ");
        System.out.print("Descripción: ");
        String desc = sc.nextLine().trim();

        gestorE.registrarEvento(lic, idx, fecha, ubi, gravedad, desc, gestorC);
    }

    static void verInfraccionesConductor() {
        System.out.print("Número de licencia: ");
        String lic = sc.nextLine().trim();
        Conductor c = gestorC.buscarPorLicencia(lic);

        if (c == null) { System.out.println("❌ Conductor no encontrado."); return; }

        List<Infraccion> lista = c.getInfracciones();
        if (lista.isEmpty()) { System.out.println("Este conductor no tiene eventos registrados."); return; }

        System.out.println("\n--- INFRACCIONES DE " + c.getNombreCompleto() + " ---");
        for (Infraccion e : lista) {
            System.out.println(e.toString());
            System.out.println("   Gravedad: " + e.clasificarGravedad() + " (" + e.getGravedad() + "/5)");
            System.out.println("   ───────────────────────────────");
        }
    }

    // ==================== MÓDULO 3: REPORTES Y ALERTAS ====================
    static void moduloReportesYAlertas() {
        int op;
        do {
            System.out.println("\n--- REPORTES Y ALERTAS ---");
            System.out.println("1. Reporte Individual");
            System.out.println("2. Reporte Estadístico General");
            System.out.println("3. Alertas de Caducidad de Licencia");
            System.out.println("4. Infracción más cometida");
            System.out.println("0. Volver");
            op = leerEntero("Opción: ");

            switch (op) {
                case 1 -> verReporteIndividual();
                case 2 -> verReporteEstadistico();
                case 3 -> alertasCaducidad();
                case 4 -> System.out.println(gestorC.estadisticaInfraccionMasComun());
            }
        } while (op != 0);
    }

    static void verReporteIndividual() {
        System.out.print("Licencia: ");
        String lic = sc.nextLine().trim();
        Conductor c = gestorC.buscarPorLicencia(lic);
        if (c == null) { System.out.println("❌ Conductor no encontrado."); return; }
        System.out.println(new Reporte(c).generarReporteIndividual(c.getHistorialConduccion()));
    }

    static void verReporteEstadistico() {
        System.out.println(Reporte.generarReporteEstadistico(gestorC.listarTodos()));
    }

    static void alertasCaducidad() {
        List<Conductor> alertas = gestorC.obtenerAlertasCaducidad(30);
        if (alertas.isEmpty()) System.out.println("No hay alertas de caducidad.");
        else alertas.forEach(c -> System.out.println(c.getNombreCompleto() + " - " + c.getLicencia()));
    }

    // ==================== MÓDULO 4: EMISIÓN LICENCIAS ====================
    static void moduloEmisionLicencias() {
        System.out.print("Licencia del conductor: ");
        String lic = sc.nextLine().trim();
        Conductor c = gestorC.buscarPorLicencia(lic);
        if (c == null) { System.out.println("❌ Conductor no encontrado."); return; }

        System.out.println(c.puedeRenovarLicencia()
            ? "✅ Puede renovar/emisión de licencia."
            : "❌ NO puede renovar (puntaje bajo o licencia vencida).");

        Alerta.generarAlerta(c);
    }

    // ==================== MÓDULO 5: RECUPERACIÓN DE PUNTOS ====================
    static void moduloRecuperacionPuntos() {
        System.out.print("Licencia: ");
        String lic = sc.nextLine().trim();
        Conductor c = gestorC.buscarPorLicencia(lic);
        if (c == null) { System.out.println("❌ Conductor no encontrado."); return; }

        if (c.getPuntajeActual() >= 100) {
            System.out.println("Ya tiene puntaje máximo (100 pts).");
            return;
        }

        List<Curso> cursos = List.of(
            new Curso("CUR-101", "Manejo Defensivo Básico",   20, 8),
            new Curso("CUR-102", "Recuperación Avanzada",     30, 12)
        );

        System.out.println("Cursos disponibles:");
        for (int i = 0; i < cursos.size(); i++)
            System.out.println((i + 1) + ". " + cursos.get(i));

        int idx  = leerEntero("Seleccione curso (número): ") - 1;
        if (idx < 0 || idx >= cursos.size()) { System.out.println("Opción inválida."); return; }
        Curso curso = cursos.get(idx);

        List<Pregunta> preguntas = BancoPreguntas.getPreguntasAleatorias(5);
        List<Integer>  respuestas = new ArrayList<>();

        System.out.println("\n--- PRUEBA TEÓRICA (" + preguntas.size() + " preguntas) ---");
        for (int i = 0; i < preguntas.size(); i++) {
            Pregunta p = preguntas.get(i);
            System.out.println("\n" + (i + 1) + ". " + p.getTexto());
            for (int j = 0; j < p.getOpciones().size(); j++) {
                // FIX: las opciones ya traen "A) ...", "B) ...", no añadir prefijo extra
                System.out.println("   " + p.getOpciones().get(j));
            }
            // El índice de respuesta coincide con el índice de la opción (0-based)
            int resp = leerEntero("Su respuesta (1-" + p.getOpciones().size() + "): ") - 1;
            respuestas.add(resp);
        }

        Prueba prueba = gestorC.realizarPruebaRecuperacion(lic, curso, respuestas);
        if (prueba != null) {
            System.out.println(prueba);
            System.out.println("Nuevo puntaje: " + String.format("%.1f", c.getPuntajeActual()) + " pts");
        }
    }

    // ==================== UTILIDADES ====================
    static int leerEntero(String msg) {
        while (true) {
            System.out.print(msg);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (Exception e) { System.out.println("Ingrese un número válido."); }
        }
    }

    static LocalDate leerFecha(String msg) {
        while (true) {
            System.out.print(msg);
            try { return LocalDate.parse(sc.nextLine().trim(), fmt); }
            catch (Exception e) { System.out.println("Formato incorrecto. Use: dd/MM/yyyy"); }
        }
    }
}
