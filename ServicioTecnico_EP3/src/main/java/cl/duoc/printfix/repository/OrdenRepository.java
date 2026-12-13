package cl.duoc.printfix.repository;

import cl.duoc.printfix.dao.OrdenDAO;
import cl.duoc.printfix.dao.PersistenciaException;
import cl.duoc.printfix.model.Orden;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.util.Iterator;

/**
 * Repository: centraliza las operaciones sobre la colección de órdenes.
 * <p>
 * Trabaja SOLO con la interfaz {@link OrdenDAO} (no conoce la implementación concreta,
 * que se le entrega por el constructor). El controlador interactúa únicamente con esta clase.
 * <p>
 * Mantiene una colección observable con todas las órdenes y una vista filtrada de ella,
 * que es la que muestra la tabla.
 */
public class OrdenRepository {

    private final OrdenDAO dao;
    private final ObservableList<Orden> ordenes = FXCollections.observableArrayList();
    private final FilteredList<Orden> ordenesFiltradas = new FilteredList<>(ordenes, o -> true);

    /** @param dao implementación del acceso a datos (inyectada desde afuera). */
    public OrdenRepository(OrdenDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El repositorio necesita una implementación de OrdenDAO.");
        }
        this.dao = dao;
    }

    /** @return colección observable y filtrada que muestra la tabla. */
    public ObservableList<Orden> getOrdenes() {
        return ordenesFiltradas;
    }

    /** Vuelve a leer todas las órdenes desde el almacenamiento. */
    public void cargar() throws PersistenciaException {
        ordenes.setAll(dao.obtenerTodos());
    }

    /** Guarda una orden nueva y la agrega a la colección. */
    public void agregar(Orden orden) throws PersistenciaException {
        dao.insertar(orden);
        ordenes.add(orden);
    }

    /** Modifica una orden existente y la reemplaza en la colección. */
    public void actualizar(Orden orden) throws PersistenciaException {
        dao.actualizar(orden);
        int posicion = buscarPosicion(orden.getId());
        if (posicion >= 0) {
            ordenes.set(posicion, orden);
        } else {
            ordenes.add(orden);
        }
    }

    /** Elimina una orden del almacenamiento y de la colección. */
    public void eliminar(Orden orden) throws PersistenciaException {
        dao.eliminar(orden.getId());
        Iterator<Orden> it = ordenes.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == orden.getId()) {
                it.remove();
                break;
            }
        }
    }

    /**
     * Filtra la tabla por texto (cliente, teléfono, falla o tipo).
     *
     * @param texto criterio ingresado por el usuario.
     */
    public void filtrar(String texto) {
        ordenesFiltradas.setPredicate(o -> o.coincideCon(texto));
    }

    /**
     * Sobrecarga de filtrar: filtra por texto y además por tipo de servicio.
     *
     * @param texto criterio ingresado por el usuario.
     * @param tipo  "Mantención", "Reparación", o null / "Todos" para no filtrar por tipo.
     */
    public void filtrar(String texto, String tipo) {
        boolean todosLosTipos = tipo == null || tipo.equals("Todos");
        ordenesFiltradas.setPredicate(o -> o.coincideCon(texto) && (todosLosTipos || o.getTipo().equals(tipo)));
    }

    /** @return cantidad de órdenes visibles (después del filtro). */
    public int cantidadVisible() {
        return ordenesFiltradas.size();
    }

    /** @return suma del costo de las órdenes visibles (recorre la colección). */
    public double totalVisible() {
        double total = 0;
        for (Orden orden : ordenesFiltradas) {
            total += orden.calcularCosto();
        }
        return total;
    }

    /** @return posición de la orden con ese id en la colección, o -1 si no está. */
    private int buscarPosicion(int id) {
        for (int i = 0; i < ordenes.size(); i++) {
            if (ordenes.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }
}
