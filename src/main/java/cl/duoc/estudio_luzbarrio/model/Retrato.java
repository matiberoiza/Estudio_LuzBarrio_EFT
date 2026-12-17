package cl.duoc.estudio_luzbarrio.model;

import java.time.LocalDate;

public class Retrato extends SesionFotografica  {
    private int personasParticipantes;
    private int fotografiasEditadas;

    private static final int VALOR_BASE = 18000;
    private static final int VALOR_POR_PERSONA = 4000;
    private static final int VALOR_POR_FOTO_EDITADA = 1000;
    private static final int PERSONAS_PARA_DESCUENTO = 5;
    private static final double PORCENTAJE_DESCUENTO = 0.10;

    public Retrato(String codigo, String descripcion, LocalDate fechaRegistro, String estado,
                   Cliente cliente, int personasParticipantes, int fotografiasEditadas) {
        super(codigo, descripcion, fechaRegistro, estado, cliente);
        this.setPersonasParticipantes(personasParticipantes);
        this.setFotografiasEditadas(fotografiasEditadas);
    }

    public int getPersonasParticipantes() {
        return personasParticipantes;
    }

    public void setPersonasParticipantes(int personasParticipantes) {
        if(personasParticipantes < 1 || personasParticipantes > 8) {
            throw new IllegalArgumentException("La cantidad de personas participantes debe estar entre 1 y 8");
        }
        this.personasParticipantes = personasParticipantes;
    }

    public int getFotografiasEditadas() {
        return fotografiasEditadas;
    }

    public void setFotografiasEditadas(int fotografiasEditadas) {
        if(fotografiasEditadas < 1 || fotografiasEditadas > 20) {
            throw new IllegalArgumentException("La cantidad de fotografias editadas debe estar entre 1 y 20");
        }
        this.fotografiasEditadas = fotografiasEditadas;
    }

    @Override
    public double calcularValor() {
        return calcularValorBase() - calcularDescuento();
    }

    @Override
    public double calcularDescuento() {
        if (getPersonasParticipantes() >= PERSONAS_PARA_DESCUENTO) {
            return calcularValorBase() * PORCENTAJE_DESCUENTO;
        }
        return 0;
    }

    private double calcularValorBase() {
        return VALOR_BASE + VALOR_POR_PERSONA * getPersonasParticipantes()
                + VALOR_POR_FOTO_EDITADA * getFotografiasEditadas();
    }

    @Override
    public String getTipo() {
        return  "RETRATO";
    }
}
