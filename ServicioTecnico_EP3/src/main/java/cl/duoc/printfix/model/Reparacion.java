package cl.duoc.printfix.model;

/**
 * Reparación.
 * <p>
 * Costo: $45.000; +30% si usa repuesto original.
 */
public class Reparacion extends Orden {

    public static final String TIPO = "Reparación";
    private static final double VALOR_BASE = 45000;
    private static final double RECARGO = 0.30;

    private boolean repuestoOriginal;

    public Reparacion(String nombreCliente, String descripcionFalla, int diasEntrega,
                      boolean repuestoOriginal) {
        super(nombreCliente, descripcionFalla, diasEntrega);
        this.repuestoOriginal = repuestoOriginal;
    }

    public boolean isRepuestoOriginal() {
        return repuestoOriginal;
    }

    public void setRepuestoOriginal(boolean repuestoOriginal) {
        this.repuestoOriginal = repuestoOriginal;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = VALOR_BASE;
        if (repuestoOriginal) {
            costo += costo * RECARGO;
        }
        return costo;
    }
}
