package cl.duoc.estudio_luzbarrio.dao;

import cl.duoc.estudio_luzbarrio.exception.PersistenciaException;
import cl.duoc.estudio_luzbarrio.model.Cliente;
import cl.duoc.estudio_luzbarrio.model.SesionFotografica;

import java.util.List;

public interface SesionFotograficaDAO {

    List<SesionFotografica> obtenerTodas() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    void insertar(SesionFotografica sesion) throws PersistenciaException;

    void actualizar(SesionFotografica sesion) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    List<Cliente> obtenerClientes() throws PersistenciaException;

    void insertarCliente(Cliente cliente) throws PersistenciaException;
}
