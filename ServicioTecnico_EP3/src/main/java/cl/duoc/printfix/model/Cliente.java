package cl.duoc.printfix.model;

/**
 * Cliente que encarga una orden de servicio.
 * <p>
 * Colabora con {@link Orden}: cada orden tiene una referencia a su cliente.
 * El identificador (id) vale 0 mientras el cliente no ha sido almacenado.
 */
public class Cliente {

    private int id;
    private String nombre;
    private String telefono;

    public Cliente(String nombre, String telefono) {
        setNombre(nombre);
        setTelefono(telefono);
    }

    /** Sobrecarga del constructor: crea un cliente ya almacenado, con su id. */
    public Cliente(int id, String nombre, String telefono) {
        this(nombre, telefono);
        setId(id);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        if (nombre.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre del cliente no puede superar los 80 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono del cliente no puede estar vacío.");
        }
        String limpio = telefono.trim().replace(" ", "");
        if (!limpio.matches("\\+?\\d{8,12}")) {
            throw new IllegalArgumentException("El teléfono debe tener entre 8 y 12 dígitos (ej: 912345678).");
        }
        this.telefono = limpio;
    }

    @Override
    public String toString() {
        return nombre + " (" + telefono + ")";
    }
}
