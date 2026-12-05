package org.example;

public class ServicioNotificaciones {
    public void notificarNuevaSolicitud(Solicitud s) {
        notificar(s, s.donante(), "Nueva solicitud");
    }

    public void notificarAceptacion(Solicitud s) {
        notificar(s, s.beneficiario(), "Solicitud aceptada");
    }

    public void notificarRechazo(Solicitud s) {
        notificar(s, s.beneficiario(), "Solicitud rechazada");
    }

    private void notificar(Solicitud solicitud, Usuario destinatario, String evento) {
        System.out.printf("%s #%d → %s%n", evento, solicitud.idSolicitud(), destinatario.correo());
    }
}
