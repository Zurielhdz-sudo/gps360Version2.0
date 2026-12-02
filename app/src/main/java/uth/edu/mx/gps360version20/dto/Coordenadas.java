
package uth.edu.mx.gps360version20.dto;

import com.google.gson.annotations.SerializedName;

public class Coordenadas {

    private double latitud;
    private double longitud;

    @SerializedName("registrado_en")
    private String fecha_registro;

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public String getFecha_registro() {
        return fecha_registro;
    }

    public void setFecha_registro(String fecha_registro) {
        this.fecha_registro = fecha_registro;
    }
}

