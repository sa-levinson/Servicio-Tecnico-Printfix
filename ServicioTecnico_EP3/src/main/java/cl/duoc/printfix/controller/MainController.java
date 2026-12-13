package cl.duoc.printfix.controller;

import cl.duoc.printfix.dao.PersistenciaException;
import cl.duoc.printfix.model.Cliente;
import cl.duoc.printfix.model.Mantencion;
import cl.duoc.printfix.model.Orden;
import cl.duoc.printfix.model.Reparacion;
import cl.duoc.printfix.repository.OrdenRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, búsqueda, tabla y área de mensajes.
 * <p>
 * Accede a los datos únicamente a través de {@link OrdenRepository}, que recibe por su
 * constructor. No conoce el DAO ni la base de datos.
 */
public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";

    private final OrdenRepository repositorio;

    // Formulario
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDescripcionFalla;
    @FXML private TextField txtDiasEntrega;
    @FXML private ComboBox<String> cbTipoImpresora;
    @FXML private CheckBox chkLimpiezaCabezal;
    @FXML private CheckBox chkRepuestoOriginal;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // Búsqueda
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Button btnLimpiarBusqueda;

    // Tabla
    @FXML private TableView<Orden> tabla;
    @FXML private TableColumn<Orden, Integer> colId;
    @FXML private TableColumn<Orden, String> colTipo;
    @FXML private TableColumn<Orden, String> colNombreCliente;
    @FXML private TableColumn<Orden, String> colDescripcionFalla;
    @FXML private TableColumn<Orden, Integer> colDiasEntrega;
    @FXML private TableColumn<Orden, String> colCosto;
    @FXML private Button btnDetalle;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblResumen;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Orden enEdicion;

    /** @param repositorio único punto de acceso a los datos (lo entrega App). */
    public MainController(OrdenRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        // Combos
        cbTipo.setItems(FXCollections.observableArrayList(Mantencion.TIPO, Reparacion.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbTipoImpresora.setItems(FXCollections.observableArrayList(
                "Láser", "Tinta", "Matriz de punto", "Multifuncional"));
        cbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, Mantencion.TIPO, Reparacion.TIPO));
        cbFiltroTipo.setValue(TODOS);
        mostrarPromptCuandoVacio(cbTipo);
        mostrarPromptCuandoVacio(cbTipoImpresora);

        // Columnas
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombreCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colDescripcionFalla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcionFalla()));
        colDiasEntrega.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasEntrega()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        tabla.setPlaceholder(new Label("No hay órdenes para mostrar."));

        // La tabla muestra la colección observable (y filtrada) del repositorio
        tabla.setItems(repositorio.getOrdenes());

        // Filtrado dinámico: se aplica con cada tecla, sin presionar ningún botón
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        // Botones de la tabla: solo activos si hay una fila seleccionada
        btnDetalle.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            boolean sinSeleccion = actual == null;
            btnDetalle.setDisable(sinSeleccion);
            btnEditar.setDisable(sinSeleccion);
            btnEliminar.setDisable(sinSeleccion);
        });

        // Doble clic en una fila: abre el detalle
        tabla.setRowFactory(tv -> {
            TableRow<Orden> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirDetalle(fila.getItem());
                }
            });
            return fila;
        });

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Orden orden;
        try {
            orden = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                repositorio.agregar(orden);
                limpiarFormulario();
                mostrarExito("Orden de " + describir(orden) + " registrada correctamente.");
            } else {
                orden.setId(enEdicion.getId());
                repositorio.actualizar(orden);
                limpiarFormulario();
                mostrarExito("Orden de " + describir(orden) + " actualizada correctamente.");
            }
            actualizarResumen();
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
        cargarEnFormulario(seleccionada);
    }

    @FXML
    private void onVerDetalle() {
        Orden seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para ver su detalle.");
            return;
        }
        abrirDetalle(seleccionada);
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Orden seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para eliminar.");
            return;
        }
        try {
            repositorio.eliminar(seleccionada);
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            actualizarResumen();
            mostrarExito("Orden de " + describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiarBusqueda() {
        txtBuscar.clear();
        cbFiltroTipo.setValue(TODOS);
    }

    // ---------------------------------------------------------------- vista secundaria

    /**
     * Abre la ventana de detalle (modal), le entrega la orden y, al cerrarse,
     * revisa si el usuario pidió editarla.
     */
    private void abrirDetalle(Orden orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/printfix/view/detalle-view.fxml"));
            Parent raiz = loader.load();

            DetalleController detalle = loader.getController();
            detalle.setOrden(orden);                         // principal -> secundaria

            Stage ventana = new Stage();
            ventana.setTitle("Detalle de la orden N° " + orden.getId());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();

            if (detalle.isEditarSolicitado()) {             // secundaria -> principal
                cargarEnFormulario(detalle.getOrden());
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el detalle de la orden: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Lee todas las órdenes a través del repositorio. */
    private void cargarTabla() {
        try {
            repositorio.cargar();
            actualizarResumen();
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        repositorio.filtrar(txtBuscar.getText(), cbFiltroTipo.getValue());
        actualizarResumen();
    }

    private void actualizarResumen() {
        lblResumen.setText(repositorio.cantidadVisible() + " órdenes  ·  Total: "
                + formatearCosto(repositorio.totalVisible()));
    }

    private void cargarEnFormulario(Orden orden) {
        enEdicion = orden;
        cbTipo.setValue(orden.getTipo());
        cbTipo.setDisable(true);
        txtNombreCliente.setText(orden.getCliente().getNombre());
        txtTelefono.setText(orden.getCliente().getTelefono());
        txtDescripcionFalla.setText(orden.getDescripcionFalla());
        txtDiasEntrega.setText(String.valueOf(orden.getDiasEntrega()));
        if (orden instanceof Mantencion m) {
            cbTipoImpresora.setValue(m.getTipoImpresora());
            chkLimpiezaCabezal.setSelected(m.isLimpiezaCabezal());
        } else if (orden instanceof Reparacion r) {
            chkRepuestoOriginal.setSelected(r.isRepuestoOriginal());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombreCliente.requestFocus();
        mostrarInfo("Editando la orden de " + describir(orden)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    private Orden crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de servicio.");
        }
        Cliente cliente = new Cliente(txtNombreCliente.getText(), txtTelefono.getText());
        String descripcionFalla = txtDescripcionFalla.getText();
        int diasEntrega = leerEntero(txtDiasEntrega.getText(), "Días de entrega: debe ser un número entero.");

        if (Mantencion.TIPO.equals(tipo)) {
            return new Mantencion(cliente, descripcionFalla, diasEntrega,
                    cbTipoImpresora.getValue(), chkLimpiezaCabezal.isSelected());
        }
        return new Reparacion(cliente, descripcionFalla, diasEntrega, chkRepuestoOriginal.isSelected());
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
        txtTelefono.clear();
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

    /** Hace que el ComboBox vuelva a mostrar su texto guía ("Seleccione") al quedar vacío. */
    private void mostrarPromptCuandoVacio(ComboBox<String> combo) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? combo.getPromptText() : item);
            }
        });
    }

    private String describir(Orden registro) {
        return registro.getCliente().getNombre() + " (" + registro.getTipo() + ")";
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
