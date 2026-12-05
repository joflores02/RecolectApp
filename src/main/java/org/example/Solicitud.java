package org.example;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class Solicitud {
    private static final AtomicInteger SIGUIENTE_ID = new AtomicInteger(1);
    private static final long HORAS_DE_VIGENCIA = 24;

    private final int idSolicitud;
    private final LocalDateTime fechaSolicitud;
    private EstadoSolicitud estado;
    private LocalDateTime fechaAceptacion;
    private final LocalDateTime fechaExpiracion;
    private final Beneficiario beneficiario;
    private final Donante donante;
    private final List<DetalleSolicitud> detalles;
    private Chat chat;
    private CoordinacionEntrega coordinacionEntrega;
    private final Clock reloj;
    private boolean reservaActiva;

    Solicitud(Beneficiario b, Donante d, Map<Insumo, Double> pares) {
        this(b, d, pares, Clock.systemDefaultZone());
    }

    Solicitud(Beneficiario b, Donante d, Map<Insumo, Double> pares, Clock reloj) {
        beneficiario = Objects.requireNonNull(b, "Beneficiario requerido");
        donante = Objects.requireNonNull(d, "Donante requerido");
        this.reloj = Objects.requireNonNull(reloj, "Reloj requerido");
        if (pares == null || pares.isEmpty()) {
            throw new IllegalArgumentException("La solicitud necesita al menos un insumo");
        }
        donante.actualizarExpiraciones();
        List<DetalleSolicitud> seleccion = new ArrayList<>();
        for (Map.Entry<Insumo, Double> par : pares.entrySet()) {
            Insumo insumo = par.getKey();
            Double cantidad = par.getValue();
            if (insumo == null || !donante.tieneInsumo(insumo) || cantidad == null
                    || insumo.admite(cantidad) != ResultadoItem.VALIDA) {
                throw new IllegalArgumentException("La solicitud contiene un insumo o cantidad inválida");
            }
            seleccion.add(new DetalleSolicitud(insumo, cantidad));
        }

        detalles = List.copyOf(seleccion);
        idSolicitud = SIGUIENTE_ID.getAndIncrement();
        fechaSolicitud = LocalDateTime.now(reloj);
        fechaExpiracion = fechaSolicitud.plusHours(HORAS_DE_VIGENCIA);
        estado = EstadoSolicitud.PENDIENTE;
        reservarInsumos();
        beneficiario.registrarSolicitud(this);
        donante.registrarSolicitud(this);
    }

    void reservarInsumos() {
        if (reservaActiva || estado != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("La solicitud ya fue reservada");
        }
        detalles.forEach(DetalleSolicitud::comprobarDisponibilidad);
        int reservados = 0;
        try {
            for (DetalleSolicitud detalle : detalles) {
                detalle.reservar();
                reservados++;
            }
            reservaActiva = true;
        } catch (RuntimeException error) {
            for (int indice = reservados - 1; indice >= 0; indice--) {
                detalles.get(indice).liberar();
            }
            throw error;
        }
    }

    void aceptar(Donante actor) {
        exigirDonante(actor);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        exigirPendienteVigente(ahora);
        if (!reservaActiva) {
            throw new IllegalStateException("La solicitud carece de reserva");
        }
        fechaAceptacion = ahora;
        chat = new Chat();
        estado = EstadoSolicitud.ACEPTADA;
    }

    void rechazar(Donante actor) {
        exigirDonante(actor);
        exigirPendienteVigente(LocalDateTime.now(reloj));
        liberarReserva(EstadoSolicitud.RECHAZADA);
    }

    void cancelar(Beneficiario actor) {
        if (actor != beneficiario) {
            throw new IllegalArgumentException("Solo el beneficiario de la solicitud puede cancelarla");
        }
        exigirPendienteVigente(LocalDateTime.now(reloj));
        liberarReserva(EstadoSolicitud.CANCELADA);
    }

    void expirar() {
        if (estado == EstadoSolicitud.PENDIENTE && !LocalDateTime.now(reloj).isBefore(fechaExpiracion)) {
            liberarReserva(EstadoSolicitud.EXPIRADA);
        }
    }

    private void liberarReserva(EstadoSolicitud nuevoEstado) {
        detalles.forEach(DetalleSolicitud::liberar);
        reservaActiva = false;
        estado = nuevoEstado;
    }

    void confirmarEntrega(Donante actor) {
        exigirDonante(actor);
        exigirAceptada();
        coordinacion().registrarEntrega(LocalDateTime.now(reloj));
        detalles.forEach(DetalleSolicitud::consolidar);
        reservaActiva = false;
        chat.cerrar();
        estado = EstadoSolicitud.ENTREGADA;
    }

    Mensaje enviarMensaje(Usuario emisor, String texto) {
        exigirParticipante(emisor);
        exigirAceptada();
        return chat.enviarMensaje(emisor, texto);
    }

    void actualizarCoordinacion(Usuario actor, LocalDateTime fecha, String lugar) {
        exigirParticipante(actor);
        exigirAceptada();
        coordinacion().actualizarCoordinacion(fecha, lugar);
    }

    private CoordinacionEntrega coordinacion() {
        if (coordinacionEntrega == null) {
            coordinacionEntrega = new CoordinacionEntrega();
        }
        return coordinacionEntrega;
    }

    private void exigirDonante(Donante actor) {
        if (actor != donante) {
            throw new IllegalArgumentException("Solo el donante de la solicitud puede responder o entregar");
        }
    }

    private void exigirParticipante(Usuario actor) {
        if (actor != donante && actor != beneficiario) {
            throw new IllegalArgumentException("El usuario no participa en la solicitud");
        }
    }

    private void exigirPendienteVigente(LocalDateTime ahora) {
        if (estado == EstadoSolicitud.PENDIENTE && !ahora.isBefore(fechaExpiracion)) {
            liberarReserva(EstadoSolicitud.EXPIRADA);
        }
        if (estado != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("Se requiere una solicitud pendiente y vigente");
        }
    }

    private void exigirAceptada() {
        if (estado != EstadoSolicitud.ACEPTADA) {
            throw new IllegalStateException("Se requiere una solicitud aceptada");
        }
    }

    int idSolicitud() {
        return idSolicitud;
    }

    EstadoSolicitud estado() {
        expirar();
        return estado;
    }

    LocalDateTime fechaSolicitud() {
        return fechaSolicitud;
    }

    LocalDateTime fechaExpiracion() {
        return fechaExpiracion;
    }

    LocalDateTime fechaAceptacion() {
        return fechaAceptacion;
    }

    Donante donante() {
        return donante;
    }

    Beneficiario beneficiario() {
        return beneficiario;
    }

    List<DetalleSolicitud> detalles() {
        return detalles;
    }

    EstadoChat estadoChat() {
        if (chat == null) {
            return null;
        }
        return chat.estaAbierto() ? EstadoChat.ABIERTO : EstadoChat.CERRADO;
    }

    List<Mensaje> mensajes() {
        return chat == null ? List.of() : chat.mensajes();
    }

    CoordinacionEntrega coordinacionEntrega() {
        return coordinacionEntrega;
    }
}
