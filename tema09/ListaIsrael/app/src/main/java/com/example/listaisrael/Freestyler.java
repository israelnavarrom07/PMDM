package com.example.listaisrael;

public class Freestyler {
    private String nombre;
    private String resultado;
    private String imagen;
    private final int id;
    public Freestyler(String nombre, String resultado, String imagen, int id) {
        this.nombre = nombre;
        this.resultado = resultado;
        this.imagen = imagen;
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getResultado() {
        return resultado;
    }

    public String getImagen() {
        return imagen;
    }

    public int getId() {
        return id;
    }
}
