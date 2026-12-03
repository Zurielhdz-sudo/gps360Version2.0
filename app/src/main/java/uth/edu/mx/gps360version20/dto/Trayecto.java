package uth.edu.mx.gps360version20.dto;

public class Trayecto {

    private int id;
    private String usuario;
    private String nombre;
    private String fecha_creacion;
    private int puntos;
    private double distancia_km;
    private String duracion;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFecha_creacion() { return fecha_creacion; }
    public void setFecha_creacion(String fecha_creacion) { this.fecha_creacion = fecha_creacion; }

    public int getPuntos() { return puntos; }
    public void setPuntos(int puntos) { this.puntos = puntos; }

    public double getDistancia_km() { return distancia_km; }
    public void setDistancia_km(double distancia_km) { this.distancia_km = distancia_km; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }
}