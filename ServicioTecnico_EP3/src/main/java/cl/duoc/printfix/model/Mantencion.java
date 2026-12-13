package cl.duoc.printfix.model;

/**
 * Mantención.
 * <p>
 * Costo: $25.000; +20% si incluye limpieza de cabezal.
 */
public class Mantencion extends Orden implements ConLimpieza {

    public static final String TIPO = "Mantención";
    private static final double VALOR_BASE = 25000;
    private static final double RECARGO = 0.20;

    private String tipoImpresora;
    private boolean limpiezaCabezal;

    public Mantencion(String nombreCliente, String descripcionFalla, int diasEntrega,
                      String tipoImpresora, boolean limpiezaCabezal) {
        super(nombreCliente, descripcionFalla, diasEntrega);
        setTipoImpresora(tipoImpresora);
        this.limpiezaCabezal = limpiezaCabezal;
    }

    public String getTipoImpresora() {
        return tipoImpresora;
    }

    public void setTipoImpresora(String tipoImpresora) {
        if (tipoImpresora == null || tipoImpresora.isBlank()) {
            throw new IllegalArgumentException("Selecciona el tipo de impresora.");
        }
        this.tipoImpresora = tipoImpresora.trim();
    }

    @Override
    public boolean isLimpiezaCabezal() {
        return limpiezaCabezal;
    }

    @Override
    public void setLimpiezaCabezal(boolean limpiezaCabezal) {
        this.limpiezaCabezal = limpiezaCabezal;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = VALOR_BASE;
        if (limpiezaCabezal) {
            costo += costo * RECARGO;
        }
        return costo;
    }
}
