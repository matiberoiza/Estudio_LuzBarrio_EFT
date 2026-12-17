package cl.duoc.estudio_luzbarrio.controller;

import cl.duoc.estudio_luzbarrio.exception.PersistenciaException;
import cl.duoc.estudio_luzbarrio.model.SesionFotografica;
import cl.duoc.estudio_luzbarrio.navigation.Navigator;
import cl.duoc.estudio_luzbarrio.repository.SesionFotograficaRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Locale;

public class ELB_Controller {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<SesionFotografica> tablaSesiones;
    @FXML private TableColumn<SesionFotografica, String> colCodigo;
    @FXML private TableColumn<SesionFotografica, String> colTipo;
    @FXML private TableColumn<SesionFotografica, String> colCliente;
    @FXML private TableColumn<SesionFotografica, String> colEstado;
    @FXML private TableColumn<SesionFotografica, String> colValor;
    @FXML private Label lblEstado;

    private SesionFotograficaRepository repository =
            new SesionFotograficaRepository();

    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(datos -> new ReadOnlyStringWrapper(
                String.format(Locale.of("es", "CL"), "$%,.0f", datos.getValue().calcularValor())));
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
            lblEstado.setText("Selecciona una sesion de la tabla");
            return;
        }
        String estadoAnterior = sesion.getEstado();
        try {
            sesion.cambiarEstado();
            repository.actualizarSesion(sesion);
            filtrarSesiones();
            tablaSesiones.refresh();
            lblEstado.setText("Estado cambiado correctamente");
        } catch (PersistenciaException e) {
            sesion.setEstado(estadoAnterior);
            lblEstado.setText("Error al actualizar el estado: " + e.getMessage());
        } catch (IllegalStateException e) {
            lblEstado.setText(e.getMessage());
        }
    }

    @FXML
    private void eliminarSesion() {
        SesionFotografica sesion = tablaSesiones.getSelectionModel().getSelectedItem();
        if (sesion == null) {
            lblEstado.setText("Selecciona una sesion de la tabla");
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
                lblEstado.setText("Error al eliminar la Sesion " + e.getMessage());
            }
        }
    }

    @FXML
    private void editarSesion() {
        SesionFotografica sesion = tablaSesiones.getSelectionModel().getSelectedItem();

        if(sesion == null) {
            lblEstado.setText("Selecciona una sesion de la tabla");
            return;
        }

        Navigator.showView("formulario-view.fxml", "Editar Sesion", sesion);
    }
}
