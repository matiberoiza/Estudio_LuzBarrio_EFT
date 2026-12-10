package cl.duoc.estudio_luzbarrio.model;

import java.time.LocalDate;

public class Productos extends SesionFotografica implements IValorizable {
    private int productosFotografiados;
    private int fondosUtilizados;

    public Productos(String codigo, String descripcion, LocalDate fechaRegistro, String estado,
                     Cliente cliente, int productosFotografiados, int fondosUtilizados) {
        super(codigo, descripcion, fechaRegistro, estado, cliente);
        this.setProductosFotografiados(productosFotografiados);
        this.setFondosUtilizados(fondosUtilizados);
    }

    public int getProductosFotografiados() {
        return productosFotografiados;
    }

    public void setProductosFotografiados(int productosFotografiados) {
        if(productosFotografiados < 1 || productosFotografiados > 20) {
             throw new IllegalArgumentException("La cantidad de productos fotografiados debe estar entre 1 y 20");
        }
        this.productosFotografiados = productosFotografiados;
    }

    public int getFondosUtilizados() {
        return fondosUtilizados;
    }

    public void setFondosUtilizados(int fondosUtilizados) {
        if(fondosUtilizados < 1 || fondosUtilizados > 4) {
            throw new IllegalArgumentException("La cantidad de fondos utilizados debe estar entre 1 y 4");
        }
        this.fondosUtilizados = fondosUtilizados;
    }

    @Override
    public double calcularValor() {
        return 15000 + (3500 * getProductosFotografiados()
                + (2000 * getFondosUtilizados()));
    }
}
