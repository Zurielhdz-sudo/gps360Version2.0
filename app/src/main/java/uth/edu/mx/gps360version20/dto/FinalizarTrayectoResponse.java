
package uth.edu.mx.gps360version20.dto;

public class FinalizarTrayectoResponse {

    private boolean guardado;
    private String mensaje;

    public boolean isGuardado() {
        return guardado;
    }

    public void setGuardado(boolean guardado) {
        this.guardado = guardado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
