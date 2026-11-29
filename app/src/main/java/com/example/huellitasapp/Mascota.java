package com.example.huellitasapp;

import com.google.firebase.firestore.Exclude;

/**
 * Modelo de un documento de la colección "mascotas" de Firestore.
 */
public class Mascota {

    // Opciones de los Spinner (static: Firestore no las guarda)
    @Exclude
    public static final String[] ESPECIES = {"Perro", "Gato", "Otro"};
    @Exclude
    public static final String[] ESTADOS = {"Disponible", "En proceso", "Adoptado"};

    private String id;            // ID del documento (lo genera Firestore, no se guarda como campo)
    private String nombre;        // ej: "Canela"
    private String especie;       // Perro | Gato | Otro
    private int edad;             // años (entero)
    private boolean vacunado;     // true | false
    private String estado;        // Disponible | En proceso | Adoptado
    private String descripcion;   // texto libre

    // Constructor vacío: OBLIGATORIO para que Firestore pueda crear el objeto con toObject()
    public Mascota() {
    }

    public Mascota(String nombre, String especie, int edad, boolean vacunado, String estado, String descripcion) {
        this.nombre = nombre;
        this.especie = especie;
        this.edad = edad;
        this.vacunado = vacunado;
        this.estado = estado;
        this.descripcion = descripcion;
    }

    // @Exclude: el id se usa en la app, pero no se guarda como campo dentro del documento
    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public boolean isVacunado() {
        return vacunado;
    }

    public void setVacunado(boolean vacunado) {
        this.vacunado = vacunado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}