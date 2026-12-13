package cl.duoc.printfix.model;

/**
 * Comportamiento asociado a: servicio que puede incluir limpieza de cabezal.
 */
public interface ConLimpieza {

    boolean isLimpiezaCabezal();

    void setLimpiezaCabezal(boolean limpiezaCabezal);
}
