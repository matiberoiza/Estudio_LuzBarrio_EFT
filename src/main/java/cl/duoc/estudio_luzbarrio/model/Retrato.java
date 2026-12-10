package cl.duoc.estudio_luzbarrio.model;

import java.time.LocalDate;

public class Retrato extends SesionFotografica  implements IValorizable {
    private int personasParticipantes;
    private int fotografiasEditadas;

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
        return 18000 + (4000 * getPersonasParticipantes()
        + (1000 * getFotografiasEditadas()));
    }
}
