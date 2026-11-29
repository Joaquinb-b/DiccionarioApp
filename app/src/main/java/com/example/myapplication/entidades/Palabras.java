package com.example.myapplication.entidades;

public class Palabras {

    private int id;
    private String Palabra;
    private String Definicion;
    // Ubicación GPS donde se registró la palabra (null si no se obtuvo)
    private Double latitud;
    private Double longitud;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPalabra() {
        return Palabra;
    }

    public void setPalabra(String palabra) {
        Palabra = palabra;
    }

    public String getDefinicion() {
        return Definicion;
    }

    public void setDefinicion(String definicion) {
        Definicion = definicion;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }

    public boolean tieneUbicacion() {
        return latitud != null && longitud != null;
    }
}
