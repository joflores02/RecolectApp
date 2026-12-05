package org.example;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public class Mensaje {
    private static final AtomicInteger SIGUIENTE_ID = new AtomicInteger(1);
    private final int idMensaje;
    private final String contenido;
    private final LocalDateTime fechaHoraEnvio;
    private final Usuario emisor;

    Mensaje(Usuario emisor, String contenido) {
        idMensaje = SIGUIENTE_ID.getAndIncrement();
        this.emisor = emisor;
        this.contenido = contenido;
        fechaHoraEnvio = LocalDateTime.now();
    }

    int idMensaje() {
        return idMensaje;
    }

    String contenido() {
        return contenido;
    }

    LocalDateTime fechaHoraEnvio() {
        return fechaHoraEnvio;
    }

    Usuario emisor() {
        return emisor;
    }
}
