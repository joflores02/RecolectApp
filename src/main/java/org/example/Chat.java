package org.example;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Chat {
    private static final AtomicInteger SIGUIENTE_ID = new AtomicInteger(1);
    private final int idChat = SIGUIENTE_ID.getAndIncrement();
    private EstadoChat estadoChat = EstadoChat.ABIERTO;
    private final LocalDateTime fechaHoraApertura = LocalDateTime.now();
    private LocalDateTime fechaHoraCierre;
    private final List<Mensaje> mensajes = new ArrayList<>();

    Chat() {
    }

    boolean estaAbierto() {
        return estadoChat == EstadoChat.ABIERTO;
    }

    Mensaje enviarMensaje(Usuario emisor, String texto) {
        if (!estaAbierto()) {
            throw new IllegalStateException("El chat está cerrado");
        }
        if (emisor == null || texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Emisor y contenido requeridos");
        }
        Mensaje mensaje = new Mensaje(emisor, texto);
        mensajes.add(mensaje);
        return mensaje;
    }

    void cerrar() {
        if (estaAbierto()) {
            fechaHoraCierre = LocalDateTime.now();
            estadoChat = EstadoChat.CERRADO;
        }
    }

    List<Mensaje> mensajes() {
        return List.copyOf(mensajes);
    }
}
