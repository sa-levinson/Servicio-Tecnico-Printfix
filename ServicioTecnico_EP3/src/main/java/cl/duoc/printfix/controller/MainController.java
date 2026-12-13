package cl.duoc.printfix.controller;

import cl.duoc.printfix.dao.OrdenDAO;
import cl.duoc.printfix.dao.OrdenDAOMySQL;
import cl.duoc.printfix.dao.PersistenciaException;
import cl.duoc.printfix.model.Mantencion;
import cl.duoc.printfix.model.Orden;
import cl.duoc.printfix.model.Reparacion;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz OrdenDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de OrdenDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final OrdenDAO dao = new OrdenDAOMySQL();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtDescripcionFalla;
    @FXML private TextField txtDiasEntrega;
    @FXML private ComboBox<String> cbTipoImpresora;
    @FXML private CheckBox chkLimpiezaCabezal;
    @FXML private CheckBox chkRepuestoOriginal;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Orden> tabla;
    @FXML private TableColumn<Orden, Integer> colId;
    @FXML private TableColumn<Orden, String> colTipo;
    @FXML private TableColumn<Orden, String> colNombreCliente;
    @FXML private TableColumn<Orden, String> colDescripcionFalla;
    @FXML private TableColumn<Orden, Integer> colDiasEntrega;
    @FXML private TableColumn<Orden, String> colCosto;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Orden enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Mantencion.TIPO, Reparacion.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbTipoImpresora.setItems(FXCollections.observableArrayList(
                "Láser", "Tinta", "Matriz de punto", "Multifuncional"));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombreCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCliente()));
        colDescripcionFalla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcionFalla()));
        colDiasEntrega.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasEntrega()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        tabla.setPlaceholder(new Label("No hay órdenes para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Orden orden;
        try {
            orden = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(orden);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Orden de " + describir(orden) + " registrada correctamente.");
            } else {
                orden.setId(enEdicion.getId());
                dao.actualizar(orden);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Orden de " + describir(orden) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Orden seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtNombreCliente.setText(seleccionada.getNombreCliente());
        txtDescripcionFalla.setText(seleccionada.getDescripcionFalla());
        txtDiasEntrega.setText(String.valueOf(seleccionada.getDiasEntrega()));
        if (seleccionada instanceof Mantencion m) {
            cbTipoImpresora.setValue(m.getTipoImpresora());
            chkLimpiezaCabezal.setSelected(m.isLimpiezaCabezal());
        } else if (seleccionada instanceof Reparacion r) {
            chkRepuestoOriginal.setSelected(r.isRepuestoOriginal());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombreCliente.requestFocus();
        mostrarInfo("Editando la orden de " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Orden seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Orden de " + describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los registros desde el almacenamiento y los muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de OrdenDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Orden crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de servicio.");
        }
        String nombreCliente = txtNombreCliente.getText();
        String descripcionFalla = txtDescripcionFalla.getText();
        int diasEntrega = leerEntero(txtDiasEntrega.getText(), "Días de entrega: debe ser un número entero.");

        if (Mantencion.TIPO.equals(tipo)) {
            return new Mantencion(nombreCliente, descripcionFalla, diasEntrega,
                    cbTipoImpresora.getValue(), chkLimpiezaCabezal.isSelected());
        }
        return new Reparacion(nombreCliente, descripcionFalla, diasEntrega,
                chkRepuestoOriginal.isSelected());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esMantencion = Mantencion.TIPO.equals(cbTipo.getValue());
        boolean esReparacion = Reparacion.TIPO.equals(cbTipo.getValue());
        cbTipoImpresora.setDisable(!esMantencion);
        chkLimpiezaCabezal.setDisable(!esMantencion);
        chkRepuestoOriginal.setDisable(!esReparacion);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtNombreCliente.clear();
        txtDescripcionFalla.clear();
        txtDiasEntrega.clear();
        cbTipoImpresora.setValue(null);
        chkLimpiezaCabezal.setSelected(false);
        chkRepuestoOriginal.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Orden registro) {
        return registro.getNombreCliente() + " (" + registro.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
