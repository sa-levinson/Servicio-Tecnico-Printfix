package cl.duoc.printfix.model;

/**
 * Datos comunes de todas las órdenes de servicio técnico.
 * <p>
 * El identificador (id) vale 0 mientras el registro no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 * <p>
 * Colaboración entre objetos: cada orden tiene una referencia a un {@link Cliente}.
 */
public abstract class Orden {

    private int id;
    private Cliente cliente;
    private String descripcionFalla;
    private int diasEntrega;

    protected Orden(Cliente cliente, String descripcionFalla, int diasEntrega) {
        setCliente(cliente);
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

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La orden debe tener un cliente.");
        }
        this.cliente = cliente;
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

    /**
     * @return costo del servicio, en pesos. Cada subclase lo redefine (polimorfismo).
     */
    public abstract double calcularCosto();

    /**
     * Sobrecarga de calcularCosto: costo aplicando un porcentaje de descuento.
     *
     * @param porcentajeDescuento descuento entre 0 y 100 (por ejemplo 10 = 10%).
     * @return costo con el descuento aplicado, en pesos.
     */
    public double calcularCosto(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100.");
        }
        return calcularCosto() * (1 - porcentajeDescuento / 100);
    }

    /**
     * @param texto criterio de búsqueda (sin distinguir mayúsculas).
     * @return true si el cliente, el teléfono, la falla o el tipo contienen el texto.
     */
    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String t = texto.trim().toLowerCase();
        return cliente.getNombre().toLowerCase().contains(t)
                || cliente.getTelefono().contains(t)
                || descripcionFalla.toLowerCase().contains(t)
                || getTipo().toLowerCase().contains(t);
    }
}
