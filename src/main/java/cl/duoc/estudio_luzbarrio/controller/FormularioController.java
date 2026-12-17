package cl.duoc.estudio_luzbarrio.controller;

import cl.duoc.estudio_luzbarrio.exception.PersistenciaException;
import cl.duoc.estudio_luzbarrio.model.Cliente;
import cl.duoc.estudio_luzbarrio.model.Productos;
import cl.duoc.estudio_luzbarrio.model.Retrato;
import cl.duoc.estudio_luzbarrio.model.SesionFotografica;
import cl.duoc.estudio_luzbarrio.navigation.Navigator;
import cl.duoc.estudio_luzbarrio.repository.SesionFotograficaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class FormularioController {
    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private DatePicker dpFechaRegistro;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String>  cmbEstado;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private VBox panelRetrato;
    @FXML private VBox panelProductos;
    @FXML private TextField txtPersonas;
    @FXML private TextField txtFotos;
    @FXML private TextField txtProductos;
    @FXML private TextField txtFondos;
    @FXML private Label lblError;

    private SesionFotograficaRepository repository =
            new SesionFotograficaRepository();

    private SesionFotografica sesionEditar;

    @FXML
    private void cancelar() {
            Navigator.showView("main-view.fxml", "Estudio fotografico Luz de Barrio");
    }

    public void initialize(){
        cmbEstado.getItems().addAll(SesionFotografica.ESTADOS);
        cmbTipo.getItems().addAll("RETRATO", "PRODUCTOS");
        cmbEstado.setValue(SesionFotografica.ESTADOS.get(0));
        cmbEstado.setDisable(true);
        try {
            repository.cargarClientes();
            cmbCliente.setItems((repository.getClientes()));
        } catch (PersistenciaException e) {
            lblError.setText("Error al cargar los clientes" + e.getMessage());
        }
        panelRetrato.setDisable(true);
        panelProductos.setDisable(true);
    }

    public void cargarSesion(SesionFotografica sesion){
        sesionEditar = sesion;
        txtCodigo.setDisable(true);
        lblTitulo.setText("Editar Sesion");
        txtCodigo.setText(sesion.getCodigo());
        txtDescripcion.setText(sesion.getDescripcion());
        dpFechaRegistro.setValue(sesion.getFechaRegistro());
        cmbCliente.setValue(sesion.getCliente());
        cmbEstado.setValue(sesion.getEstado());
        cmbEstado.setDisable(false);
        cmbTipo.setValue(sesion.getTipo());
        cambiarTipo();

        if(sesion instanceof Retrato) {
            Retrato retrato = (Retrato) sesion;
            txtPersonas.setText(String.valueOf(retrato.getPersonasParticipantes()));
            txtFotos.setText(String.valueOf(retrato.getFotografiasEditadas()));

        } else if(sesion instanceof Productos) {
            Productos productos = (Productos) sesion;
            txtProductos.setText(String.valueOf(productos.getProductosFotografiados()));
            txtFondos.setText(String.valueOf(productos.getFondosUtilizados()));

        }
    }

    @FXML
    private void cambiarTipo() {
        if("RETRATO".equals(cmbTipo.getValue())) {
            panelRetrato.setDisable(false);
            panelProductos.setDisable(true);
        } else if ("PRODUCTOS".equals(cmbTipo.getValue())) {
            panelRetrato.setDisable(true);
            panelProductos.setDisable(false);
        }
    }

    @FXML
    private void guardar() {
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        LocalDate fechaRegistro = dpFechaRegistro.getValue();
        Cliente cliente = cmbCliente.getValue();
        String estado = cmbEstado.getValue();
        String tipo = cmbTipo.getValue();

        if(codigo.isBlank()
            || descripcion.isBlank()
                ||fechaRegistro == null
                ||cliente == null
                ||estado== null
                ||tipo== null) {
            lblError.setText("Completa todos los campos");
            return;
        }

        if(!codigo.matches("FOT-\\d{4}")) {
            lblError.setText("El codigo debe tener formato FOT-0000");
            return;
        }

        if (sesionEditar != null
                && SesionFotografica.ESTADOS.indexOf(estado) < SesionFotografica.ESTADOS.indexOf(sesionEditar.getEstado())) {
            lblError.setText("No se puede volver de " + sesionEditar.getEstado() + " a " + estado);
            return;
        }

        if("RETRATO".equals(tipo)) {
            if (txtPersonas.getText().isBlank()
                    || txtFotos.getText().isBlank()) {
                lblError.setText("Completa los datos de la sesion retrato");
                return;
            }
            try {
                int personas = Integer.parseInt(txtPersonas.getText());
                int fotos = Integer.parseInt(txtFotos.getText());
                if (personas < 1 || personas > 8 || fotos < 1 || fotos > 20) {
                    lblError.setText("En retrato permite de 1 a 8 personas y de 1 a 20 fotos");
                    return;
                }
                Retrato retrato = new Retrato(
                        codigo,
                        descripcion,
                        fechaRegistro,
                        estado,
                        cliente,
                        personas,
                        fotos
                );
                if (sesionEditar == null) {
                    repository.agregarSesion(retrato);
                } else {
                    repository.actualizarSesion(retrato);
                }
                Navigator.showView("main-view.fxml", "Estudio fotografico Luz de Barrio");
            } catch (NumberFormatException e) {
                lblError.setText("Debe ingresar datos validos en retrato");
            } catch (IllegalArgumentException e) {
                lblError.setText(e.getMessage());
            } catch (PersistenciaException e) {
                lblError.setText("Error al guardar la sesion: " + e.getMessage());
            }
        } else if ("PRODUCTOS".equals(tipo)) {
            if(txtProductos.getText().isBlank()
                    || txtFondos.getText().isBlank()) {
                lblError.setText("Completa los datos de la sesion productos");
                return;
            }
            try {
                int productos = Integer.parseInt(txtProductos.getText());
                int fondos = Integer.parseInt(txtFondos.getText());
                if(productos < 1 || productos > 20 || fondos < 1 || fondos > 4) {
                    lblError.setText("En productos se permite de 1 a 20 productos y de 1 a 4 fondos");
                    return;
                }
                Productos producto = new Productos(
                        codigo,
                        descripcion,
                        fechaRegistro,
                        estado,
                        cliente,
                        productos,
                        fondos
                );
                if(sesionEditar == null) {
                    repository.agregarSesion(producto);
                } else {
                    repository.actualizarSesion(producto);
                }
                Navigator.showView("main-view.fxml", "Estudio fotografico Luz de Barrio");
            } catch (NumberFormatException e) {
                lblError.setText("Debe ingresar datos validos en productos");
            } catch (IllegalArgumentException e) {
                lblError.setText(e.getMessage());
            } catch (PersistenciaException e) {
                lblError.setText("Error al guardar la sesion: " + e.getMessage());
            }
        }
    }

    @FXML
    private void limpiar() {
        if (sesionEditar == null) {
            txtCodigo.clear();
            cmbEstado.setValue(SesionFotografica.ESTADOS.get(0));
        } else {
            cmbEstado.setValue(null);
        }
        txtDescripcion.clear();
        dpFechaRegistro.setValue(null);
        cmbCliente.setValue(null);
        cmbTipo.setValue(null);
        txtPersonas.clear();
        txtFotos.clear();
        txtProductos.clear();
        txtFondos.clear();
        panelRetrato.setDisable(true);
        panelProductos.setDisable(true);
        lblError.setText("");
    }
}
