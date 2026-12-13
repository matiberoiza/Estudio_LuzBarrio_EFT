package cl.duoc.estudio_luzbarrio.controller;

import cl.duoc.estudio_luzbarrio.exception.PersistenciaException;
import cl.duoc.estudio_luzbarrio.model.SesionFotografica;
import cl.duoc.estudio_luzbarrio.navigation.Navigator;
import cl.duoc.estudio_luzbarrio.repository.SesionFotograficaRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ELB_Controller {
    @FXML TextField txtBuscar;
    @FXML ComboBox<String> cmbFiltroEstado;
    @FXML TableView<SesionFotografica> tablaSesiones;
    @FXML TableColumn<SesionFotografica, String> colCodigo;
    @FXML TableColumn<SesionFotografica, String> colTipo;
    @FXML TableColumn<SesionFotografica, String> colCliente;
    @FXML TableColumn<SesionFotografica, String> colEstado;
    @FXML TableColumn<SesionFotografica, String> colValor;
    @FXML Label lblEstado;

    private SesionFotograficaRepository repository =
            new SesionFotograficaRepository();

    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(datos ->
                new ReadOnlyObjectWrapper<Double>(datos.getValue().calcularValor()).asString());
        try {
            repository.cargarSesiones();
            tablaSesiones.setItems(repository.getSesiones());
            lblEstado.setText("Sesiones cargadas correctamente");
        } catch (PersistenciaException e) {
            lblEstado.setText("Error al cargar sesiones");
        }
        cmbFiltroEstado.getItems().add("Todos");
        cmbFiltroEstado.getItems().addAll(SesionFotografica.ESTADOS);
        cmbFiltroEstado.setValue("Todos");

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> {
            filtrarSesiones();
        });
        cmbFiltroEstado.setOnAction(event -> filtrarSesiones());
    }

    private void filtrarSesiones() {
        ObservableList<SesionFotografica> resultados =
                repository.buscarSesiones(txtBuscar.getText());

        ObservableList<SesionFotografica> filtrados =
                FXCollections.observableArrayList();

        for (SesionFotografica sesion : resultados) {
            if ("Todos".equals(cmbFiltroEstado.getValue()) ||
                    sesion.getEstado().equals(cmbFiltroEstado.getValue())) {
                filtrados.add(sesion);
            }
        }
        tablaSesiones.setItems(filtrados);
    }

    @FXML
    private void nuevaSesion() {
        Navigator.showView("formulario-view.fxml", "Nueva Sesion");
    }

    @FXML
    private void avanzarEstado() {
        SesionFotografica sesion = tablaSesiones.getSelectionModel().getSelectedItem();
        if (sesion == null) {
            lblEstado.setText("Seleccione un Sesion");
            return;
        }
        try {
            sesion.cambiarEstado();
            repository.actualizarSesion(sesion);
            filtrarSesiones();
            lblEstado.setText("Estado cambiado correctamente");
        }catch (PersistenciaException e) {
            lblEstado.setText("Error al actualizar el estado: " + e.getMessage());
        }catch (IllegalStateException e) {
            lblEstado.setText(e.getMessage());
        }
    }

    @FXML
    private void eliminarSesion() {
        SesionFotografica sesion = tablaSesiones.getSelectionModel().getSelectedItem();
        if (sesion == null) {
            lblEstado.setText("Seleccione un Sesion");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar Sesion");
        alerta.setHeaderText("Estas seguro de eliminar esta sesion?");
        alerta.setContentText("Codigo: " + sesion.getCodigo());

        if(alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminarSesion(sesion.getCodigo());
                filtrarSesiones();
                lblEstado.setText("Sesion eliminada correctamente");
            } catch (PersistenciaException e) {
                lblEstado.setText("Error al eliminar el Sesion " + e.getMessage());
            }
        }
    }

    @FXML
    private void editarSesion() {
        SesionFotografica sesion = tablaSesiones.getSelectionModel().getSelectedItem();

        if(sesion == null) {
            lblEstado.setText("Seleccione un Sesion");
            return;
        }

        Navigator.showView("formulario-view.fxml", "Editar Sesion", sesion);
    }
}
