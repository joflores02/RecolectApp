package org.example;

public class DetalleSolicitud {
    private final double cantidadSolicitada;
    private final String nombreInsumo;
    private final String unidadMedida;
    private final Insumo insumo;

    DetalleSolicitud(Insumo i, double cantidad) {
        if (i == null || !Double.isFinite(cantidad) || cantidad <= 0) {
            throw new IllegalArgumentException("Detalle de solicitud inválido");
        }
        insumo = i;
        cantidadSolicitada = cantidad;
        nombreInsumo = i.nombre();
        unidadMedida = i.unidadMedida();
    }

    void comprobarDisponibilidad() {
        ResultadoItem resultado = insumo.admite(cantidadSolicitada);
        if (resultado != ResultadoItem.VALIDA) {
            throw new IllegalStateException("Insumo " + insumo.idInsumo() + ": " + resultado);
        }
    }

    void reservar() {
        insumo.reservarStock(cantidadSolicitada);
    }

    void liberar() {
        insumo.liberarStock(cantidadSolicitada);
    }

    double cantidadSolicitada() {
        return cantidadSolicitada;
    }

    String nombreInsumo() {
        return nombreInsumo;
    }

    String unidadMedida() {
        return unidadMedida;
    }
}
