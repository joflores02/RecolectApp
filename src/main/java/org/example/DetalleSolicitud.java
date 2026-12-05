package org.example;

public class DetalleSolicitud {
    private final double cantidadSolicitada;
    private final String nombreInsumo;
    private final String unidadMedida;
    private final Insumo insumo;
    private boolean reservado;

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
        if (reservado) {
            throw new IllegalStateException("Detalle ya reservado");
        }
        insumo.reservarStock(cantidadSolicitada);
        reservado = true;
    }

    void consolidar() {
        exigirReserva();
        insumo.consolidarReserva(cantidadSolicitada);
        reservado = false;
    }

    void liberar() {
        exigirReserva();
        insumo.liberarStock(cantidadSolicitada);
        reservado = false;
    }

    private void exigirReserva() {
        if (!reservado) {
            throw new IllegalStateException("El detalle no tiene una reserva activa");
        }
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
