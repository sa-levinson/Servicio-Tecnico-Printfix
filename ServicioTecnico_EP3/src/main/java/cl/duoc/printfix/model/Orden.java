package cl.duoc.printfix.model;

/**
 * Datos comunes de todas las órdenes de servicio técnico.
 * <p>
 * El identificador (id) vale 0 mientras el registro no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Orden {

    private int id;
    private String nombreCliente;
    private String descripcionFalla;
    private int diasEntrega;

    protected Orden(String nombreCliente, String descripcionFalla, int diasEntrega) {
        setNombreCliente(nombreCliente);
        setDescripcionFalla(descripcionFalla);
        setDiasEntrega(diasEntrega);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar el registro (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        if (nombreCliente == null || nombreCliente.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        if (nombreCliente.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre del cliente no puede superar los 80 caracteres.");
        }
        this.nombreCliente = nombreCliente.trim();
    }

    public String getDescripcionFalla() {
        return descripcionFalla;
    }

    public void setDescripcionFalla(String descripcionFalla) {
        if (descripcionFalla == null || descripcionFalla.isBlank()) {
            throw new IllegalArgumentException("La descripción de la falla no puede estar vacía.");
        }
        if (descripcionFalla.trim().length() > 200) {
            throw new IllegalArgumentException("La descripción de la falla no puede superar los 200 caracteres.");
        }
        this.descripcionFalla = descripcionFalla.trim();
    }

    public int getDiasEntrega() {
        return diasEntrega;
    }

    public void setDiasEntrega(int diasEntrega) {
        if (diasEntrega <= 0) {
            throw new IllegalArgumentException("Los días de entrega deben ser mayores que cero.");
        }
        this.diasEntrega = diasEntrega;
    }

    /** @return tipo de servicio: "Mantención" o "Reparación". */
    public abstract String getTipo();

    /** @return costo del servicio, en pesos. */
    public abstract double calcularCosto();
}
