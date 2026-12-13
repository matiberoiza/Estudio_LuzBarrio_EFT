package cl.duoc.estudio_luzbarrio.model;

import javafx.fxml.FXML;

public class Cliente {
    private int id;
    private String codigo;
    private String nombre;

    public Cliente(int id, String codigo, String nombre) {
        this.setId(id);
        this.setCodigo(codigo);
        this.setNombre(nombre);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if(codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo del cliente no puede ser null o estar vacio");
        }
        if(codigo.length() > 10) {
            throw new IllegalArgumentException("El codigo no puede ser mayor a 10 caracteres");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser null o estar vacio");
        }
        if(nombre.length() > 60) {
            throw new IllegalArgumentException("El nombre no puede ser mayor a 60 caracteres");
        }
        this.nombre = nombre;
    }
    @Override
    public String toString() {
        return nombre;
    }
}
