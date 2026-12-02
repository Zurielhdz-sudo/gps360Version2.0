package uth.edu.mx.gps360version20.dto;

import java.util.List;

public class DetalleTrayectoResponse {
    private boolean encontrado;
    private String mensaje;
    private List<Coordenadas> coordenadas;

    public boolean isEncontrado() {
        return encontrado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<Coordenadas> getCoordenadas() {
        return coordenadas;
    }
}
