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
    // El saldo visible es double; el inventario exacto permite deshacer reservas sin perder decimales.
    private BigDecimal inventario;
    private BigDecimal reservado = BigDecimal.ZERO;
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
        BigDecimal nuevoInventario = BigDecimal.valueOf(cantidad).add(reservado);
        if (nuevoInventario.compareTo(BigDecimal.valueOf(Double.MAX_VALUE)) > 0) {
            throw new IllegalArgumentException("El inventario con sus reservas supera el máximo");
        }
        inventario = nuevoInventario;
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
        reservado = reservado.add(BigDecimal.valueOf(cantidad));
        actualizarDisponible();
    }

    private void actualizarDisponible() {
        BigDecimal saldo = inventario.subtract(reservado);
        double aproximacion = saldo.doubleValue();
        cantidadDisponible = BigDecimal.valueOf(aproximacion).compareTo(saldo) > 0
                ? Math.nextDown(aproximacion) : aproximacion;
    }

    void liberarStock(double cantidad) {
        if (!cantidadValida(cantidad)) {
            throw new IllegalArgumentException("La cantidad a liberar debe ser finita y positiva");
        }
        BigDecimal unidades = BigDecimal.valueOf(cantidad);
        if (reservado.compareTo(unidades) < 0) {
            throw new IllegalArgumentException("La cantidad supera la reserva");
        }
        reservado = reservado.subtract(unidades);
        actualizarDisponible();
    }

    void consolidarReserva(double cantidad) {
        if (!cantidadValida(cantidad) || reservado.compareTo(BigDecimal.valueOf(cantidad)) < 0) {
            throw new IllegalArgumentException("Cantidad a consolidar fuera de la reserva");
        }
        BigDecimal unidades = BigDecimal.valueOf(cantidad);
        inventario = inventario.subtract(unidades);
        reservado = reservado.subtract(unidades);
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
