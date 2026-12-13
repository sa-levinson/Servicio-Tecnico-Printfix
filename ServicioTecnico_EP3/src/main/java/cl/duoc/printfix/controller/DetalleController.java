package cl.duoc.printfix.controller;

import cl.duoc.printfix.model.Mantencion;
import cl.duoc.printfix.model.Orden;
import cl.duoc.printfix.model.Reparacion;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.util.Locale;

/**
 * Controlador de la vista secundaria "Detalle de la orden".
 * <p>
 * Recibe la orden desde el controlador principal ({@link #setOrden(Orden)}) y, al cerrarse,
 * le informa si el usuario pidió editarla ({@link #isEditarSolicitado()}).
 */
public class DetalleController {

    /** Descuento que se muestra para pago al contado (usa la sobrecarga calcularCosto(double)). */
    private static final double DESCUENTO_CONTADO = 10;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private Label lblTitulo;
    @FXML private Label lblTipo;
    @FXML private Label lblCliente;
    @FXML private Label lblTelefono;
    @FXML private Label lblFalla;
    @FXML private Label lblDias;
    @FXML private Label lblDatosTipo;
    @FXML private Label lblCosto;
    @FXML private Label lblCostoContado;
    @FXML private Button btnEditar;
    @FXML private Button btnCerrar;

    private Orden orden;
    private boolean editarSolicitado;

    /** Recibe la orden que se debe mostrar y llena la vista. */
    public void setOrden(Orden orden) {
        this.orden = orden;
        lblTitulo.setText("Orden N° " + orden.getId() + " — " + orden.getTipo());
        lblTipo.setText(orden.getTipo());
        lblCliente.setText(orden.getCliente().getNombre());
        lblTelefono.setText(orden.getCliente().getTelefono());
        lblFalla.setText(orden.getDescripcionFalla());
        lblDias.setText(orden.getDiasEntrega() + (orden.getDiasEntrega() == 1 ? " día" : " días"));

        if (orden instanceof Mantencion m) {
            lblDatosTipo.setText("Impresora " + m.getTipoImpresora()
                    + (m.isLimpiezaCabezal() ? ", con limpieza de cabezal" : ", sin limpieza de cabezal"));
        } else if (orden instanceof Reparacion r) {
            lblDatosTipo.setText(r.isRepuestoOriginal() ? "Con repuesto original" : "Con repuesto alternativo");
        }

        lblCosto.setText(formatear(orden.calcularCosto()));
        lblCostoContado.setText(formatear(orden.calcularCosto(DESCUENTO_CONTADO))
                + "  (" + (int) DESCUENTO_CONTADO + "% dcto.)");
    }

    public Orden getOrden() {
        return orden;
    }

    /** @return true si el usuario presionó "Editar esta orden". */
    public boolean isEditarSolicitado() {
        return editarSolicitado;
    }

    @FXML
    private void onEditar() {
        editarSolicitado = true;
        cerrar();
    }

    @FXML
    private void onCerrar() {
        editarSolicitado = false;
        cerrar();
    }

    private void cerrar() {
        Stage ventana = (Stage) btnCerrar.getScene().getWindow();
        ventana.close();
    }

    private String formatear(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }
}
