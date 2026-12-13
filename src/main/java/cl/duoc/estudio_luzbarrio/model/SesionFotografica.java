package cl.duoc.estudio_luzbarrio.model;

import java.time.LocalDate;
import java.util.List;

public abstract class SesionFotografica implements IValorizable {
    private String codigo;
    private String descripcion;
    private LocalDate fechaRegistro;
    private String estado;
    private Cliente cliente;

    public abstract String getTipo();


    public static final List<String> ESTADOS = List.of(
            "Registrado",
            "En proceso",
            "Listo",
            "Cerrado");

    public SesionFotografica(String codigo, String descripcion,
                             LocalDate fechaRegistro, String estado, Cliente cliente) {
        this.setCodigo(codigo);
        this.setDescripcion(descripcion);
        this.setFechaRegistro(fechaRegistro);
        this.setEstado(estado);
        this.setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if(codigo == null || codigo.isBlank() || ! codigo.matches("^FOT-\\d{4}$")) {
            throw new IllegalArgumentException("El codigo debe tener el formato FOT-0000");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if(descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripcion no puede ser null o estar vacia");
        }
        if(descripcion.length() > 100) {
            throw new IllegalArgumentException("La descripcion no puede ser mayor a 100 caracteres");
        }
        this.descripcion = descripcion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        if(fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro no puede ser null");
        }
        this.fechaRegistro = fechaRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if(estado == null || estado.isBlank() || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser uno de los permitidos");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if(cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser null");
        }
        this.cliente = cliente;
    }

    public void cambiarEstado() {
        if (estaCerrada()) {
            throw new IllegalStateException("La sesión " + getCodigo() + " ya está cerrada");
        }
        setEstado(ESTADOS.get(ESTADOS.indexOf(getEstado()) + 1));
    }

    public void cambiarEstado(String nuevoEstado) {
        int posicionNueva = ESTADOS.indexOf(nuevoEstado);
        if (posicionNueva == -1) {
            throw new IllegalArgumentException("Estado inválido: " + nuevoEstado);
        }
        if (posicionNueva < ESTADOS.indexOf(getEstado())) {
            throw new IllegalArgumentException("La sesión no puede volver de " + getEstado() + " a " + nuevoEstado);
        }
        setEstado(nuevoEstado);
    }

    public boolean estaCerrada() {
        return getEstado().equals(ESTADOS.get(ESTADOS.size() - 1));
    }

    public String getNombreCliente() {
        return cliente.getNombre();
    }

    public String getValor() {
        return String.valueOf(calcularValor());
    }
}
