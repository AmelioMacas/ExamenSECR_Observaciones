package modelo;

import java.util.List;

public class Pregunta {
    private String texto;
    private List<String> opciones;
    private int respuestaCorrecta; // índice de la opción correcta

    public Pregunta(String texto, List<String> opciones, int respuestaCorrecta) {
        this.texto = texto;
        this.opciones = opciones;
        this.respuestaCorrecta = respuestaCorrecta;
    }

    public String getTexto() { return texto; }
    public List<String> getOpciones() { return opciones; }
    public boolean esCorrecta(int respuesta) { return respuesta == respuestaCorrecta; }
}