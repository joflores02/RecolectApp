package org.example;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public class Insumo {
    private static final AtomicInteger SIGUIENTE_ID = new AtomicInteger(1);
    private final int idInsumo;
    private String nombre;
    private String tipo;
    private double cantidadDisponible;
    private String unidadMedida;
    private final LocalDateTime fechaPublicacion;
    private EstadoOferta estadoOferta;

    Insumo(String nombre, String tipo, double cantidad, String unidad) {
        actualizarDatos(nombre, tipo, cantidad, unidad);
        idInsumo = SIGUIENTE_ID.getAndIncrement();
        fechaPublicacion = LocalDateTime.now();
        estadoOferta = EstadoOferta.ACTIVA;
    }

    void actualizarDatos(String nombre, String tipo, double cantidad, String unidad) {
        if (nombre == null || nombre.isBlank() || tipo == null || tipo.isBlank()
                || unidad == null || unidad.isBlank()) {
            throw new IllegalArgumentException("Nombre, tipo y unidad requeridos");
        }
        if (!Double.isFinite(cantidad) || cantidad < 0) {
            throw new IllegalArgumentException("El stock debe ser finito y no negativo");
        }
        this.nombre = nombre.strip();
        this.tipo = tipo.strip();
        cantidadDisponible = cantidad;
        unidadMedida = unidad.strip();
    }

    void desactivar() {
        estadoOferta = EstadoOferta.INACTIVA;
    }

    ResultadoItem admite(double cantidad) {
        if (!cantidadValida(cantidad)) {
            return ResultadoItem.CANTIDAD_INVALIDA;
        }
        if (estadoOferta == EstadoOferta.INACTIVA) {
            return ResultadoItem.NO_DISPONIBLE;
        }
        return cantidad > cantidadDisponible ? ResultadoItem.SIN_STOCK : ResultadoItem.VALIDA;
    }

    boolean esOfertable(String tipo) {
        return estadoOferta == EstadoOferta.ACTIVA && cantidadDisponible > 0
                && (tipo == null || tipo.isBlank() || this.tipo.equalsIgnoreCase(tipo.strip()));
    }

    void reservarStock(double cantidad) {
        ResultadoItem resultado = admite(cantidad);
        if (resultado != ResultadoItem.VALIDA) {
            throw new IllegalStateException("Insumo " + idInsumo + ": " + resultado);
        }
        // Conserva los decimales de entrada y redondea hacia abajo si el saldo no es representable.
        BigDecimal saldo = BigDecimal.valueOf(cantidadDisponible).subtract(BigDecimal.valueOf(cantidad));
        double aproximacion = saldo.doubleValue();
        cantidadDisponible = BigDecimal.valueOf(aproximacion).compareTo(saldo) > 0
                ? Math.nextDown(aproximacion) : aproximacion;
    }

    void liberarStock(double cantidad) {
        if (!cantidadValida(cantidad)) {
            throw new IllegalArgumentException("La cantidad a liberar debe ser finita y positiva");
        }
        double total = BigDecimal.valueOf(cantidadDisponible)
                .add(BigDecimal.valueOf(cantidad)).doubleValue();
        if (!Double.isFinite(total)) {
            throw new IllegalArgumentException("El stock resultante supera el rango permitido");
        }
        cantidadDisponible = total;
    }

    private static boolean cantidadValida(double cantidad) {
        return Double.isFinite(cantidad) && cantidad > 0;
    }

    int idInsumo() {
        return idInsumo;
    }

    String nombre() {
        return nombre;
    }

    String unidadMedida() {
        return unidadMedida;
    }

    public double consultarStock() {
        return cantidadDisponible;
    }
}
