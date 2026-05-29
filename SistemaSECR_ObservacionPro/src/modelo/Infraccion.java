package modelo;

import java.time.LocalDate;

public class Infraccion extends EventoConduccion {
    public Infraccion(String idEvento, LocalDate fecha, String ubicacion,
                      int gravedad, String desc, TipoEvento tipo) {
        super(idEvento, fecha, ubicacion, gravedad, desc, tipo);
    }
}