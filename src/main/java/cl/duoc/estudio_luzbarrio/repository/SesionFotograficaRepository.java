package cl.duoc.estudio_luzbarrio.repository;

import cl.duoc.estudio_luzbarrio.dao.SesionFotograficaDAO;
import cl.duoc.estudio_luzbarrio.dao.SesionFotograficaDAOImpl;
import cl.duoc.estudio_luzbarrio.exception.PersistenciaException;
import cl.duoc.estudio_luzbarrio.model.Cliente;
import cl.duoc.estudio_luzbarrio.model.SesionFotografica;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SesionFotograficaRepository {
    private ObservableList<SesionFotografica> sesiones =
            FXCollections.observableArrayList();

    private ObservableList<Cliente> clientes =
            FXCollections.observableArrayList();

    private  SesionFotograficaDAO dao = new SesionFotograficaDAOImpl();

    public void cargarSesiones() throws PersistenciaException {
        sesiones.setAll(dao.obtenerTodas());
    }

    public ObservableList<SesionFotografica> getSesiones() {
        return sesiones;
    }

    public void agregarSesion(SesionFotografica sesion) throws PersistenciaException {
        if(dao.existeCodigo(sesion.getCodigo())){
            throw new PersistenciaException("El codigo de la sesion ya existe");
        }
        dao.insertar(sesion);
        sesiones.add(sesion);
    }

    public void actualizarSesion(SesionFotografica sesion) throws PersistenciaException {
        dao.actualizar(sesion);
        for(int i = 0; i < sesiones.size(); i++){
            if(sesiones.get(i).getCodigo().equals(sesion.getCodigo())){
                sesiones.set(i, sesion);
                break;
            }
        }
    }

    public void eliminarSesion(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
        for(int i = 0; i < sesiones.size(); i++){
            if(sesiones.get(i).getCodigo().equals(codigo)){
                sesiones.remove(i);
                break;
            }
        }
    }

     public ObservableList<SesionFotografica> buscarSesiones(String texto) {
        ObservableList<SesionFotografica> resultados = FXCollections.observableArrayList();

        if(texto == null || texto.isBlank()){
            resultados.addAll(sesiones);
            return resultados;
        }
        for(SesionFotografica sesion : sesiones){
            if(sesion.getCodigo().toLowerCase().contains(texto.toLowerCase())
                || sesion.getCliente().getNombre().toLowerCase().contains(texto.toLowerCase())) {
                resultados.add(sesion);
            }
        }
        return resultados;
     }

     public void cargarClientes() throws PersistenciaException {
        clientes.setAll(dao.obtenerClientes());
     }

     public ObservableList<Cliente> getClientes() {
        return clientes;
     }

     public void agregarCliente(Cliente cliente) throws PersistenciaException {
        dao.insertarCliente(cliente);
        clientes.add(cliente);
     }

     public ObservableList<Cliente> buscarClientes(String nombre) {
        ObservableList<Cliente> resultados = FXCollections.observableArrayList();

        if(nombre == null || nombre.isBlank()){
            resultados.addAll(clientes);
            return resultados;
        }
        for(Cliente cliente : clientes){
            if(cliente.getNombre().toLowerCase().contains(nombre.toLowerCase())){
                resultados.add(cliente);
            }
        }
        return resultados;
     }
}
