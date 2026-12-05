package org.example;

import java.time.LocalDateTime;
import java.util.Objects;

public class CoordinacionEntrega {
    private LocalDateTime fechaHoraAcordada;
    private String lugarEntrega;
    private LocalDateTime fechaHoraEntrega;

    CoordinacionEntrega() {
    }

    void actualizarCoordinacion(LocalDateTime fecha, String lugar) {
        fechaHoraAcordada = fecha;
        lugarEntrega = lugar;
    }

    void registrarEntrega(LocalDateTime ahora) {
        fechaHoraEntrega = Objects.requireNonNull(ahora, "Fecha de entrega requerida");
    }

    LocalDateTime fechaHoraAcordada() {
        return fechaHoraAcordada;
    }

    String lugarEntrega() {
        return lugarEntrega;
    }

    LocalDateTime fechaHoraEntrega() {
        return fechaHoraEntrega;
    }
}
