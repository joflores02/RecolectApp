package org.example;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PruebasRecolectApp {
    private static int comprobaciones;

    public static void main(String[] args) throws ReflectiveOperationException {
        Datos datos = new Datos();
        probarConsulta(datos);
        probarCreacion(datos);
        probarStock(new Datos());
        probarEstados(datos);
        probarChatYEntrega(datos);
        probarUsuarios(datos);
        System.out.printf("Pruebas superadas: %d comprobaciones en 6 grupos.%n", comprobaciones);
    }

    private static void probarConsulta(Datos d) {
        verificar(d.beneficiario.distanciaA(0, 0) == 0, "Coordenadas iguales");
        double unGrado = Math.PI * 6371 / 180;
        verificar(Math.abs(d.beneficiario.distanciaA(0, 1) - unGrado) < 1e-10, "Haversine");
        double limite = d.limite.distanciaA(0, 0);
        d.beneficiario.actualizarRadioBusqueda(limite);
        verificar(d.donante.estaDentroDeRadio(0, 0, limite), "Dentro del radio");
        verificar(d.limite.estaDentroDeRadio(0, 0, limite), "Radio inclusivo");
        verificar(!d.lejano.estaDentroDeRadio(0, 0, limite), "Fuera del radio");

        Map<Donante, List<Insumo>> todas = d.app.consultarOfertasCercanas(d.idBeneficiario(), null);
        verificar(todas.equals(Map.of(d.donante, List.of(d.arroz, d.manzanas),
                d.limite, List.of(d.pan))), "Solo donantes cercanos con ofertas activas y stock");
        verificar(!todas.get(d.donante).contains(d.retirado), "Excluye insumo retirado");
        verificar(!todas.get(d.donante).contains(d.agotado), "Excluye insumo agotado");
        verificar(d.app.consultarOfertasCercanas(d.idBeneficiario(), "fRuTaS")
                .equals(Map.of(d.donante, List.of(d.manzanas))), "Filtro por categoría");
        verificar(d.app.consultarOfertasCercanas(d.idBeneficiario(), "  ").equals(todas), "Filtro en blanco");
        verificar(d.app.consultarOfertasCercanas(d.idBeneficiario(), "Verduras").isEmpty(), "Sin coincidencias");
        d.beneficiario.actualizarRadioBusqueda(0.1);
        verificar(d.app.consultarOfertasCercanas(d.idBeneficiario(), null).isEmpty(), "Sin donantes cercanos");
        d.beneficiario.actualizarRadioBusqueda(limite);
        falla(IllegalArgumentException.class, () -> d.app.consultarOfertasCercanas(-1, null));
        falla(IllegalArgumentException.class, () -> d.app.consultarOfertasCercanas(d.donante.idUsuario(), null));
        falla(UnsupportedOperationException.class, () -> todas.get(d.donante).clear());
        todas.clear();
        verificar(d.app.consultarOfertasCercanas(d.idBeneficiario(), null).size() == 2, "Mapa independiente");
        verificar(d.arroz.consultarStock() == 50 && d.manzanas.consultarStock() == 50
                && d.beneficiario.solicitudesRealizadas().isEmpty()
                && d.donante.solicitudesRecibidas().isEmpty() && d.notificaciones.eventos.isEmpty(),
                "Consulta sin cambios en el dominio");
        falla(IllegalArgumentException.class, () -> d.donante.distanciaA(91, 0));
        falla(IllegalArgumentException.class, () -> d.donante.distanciaA(0, Double.NaN));
        falla(IllegalArgumentException.class, () -> d.donante.distanciaA(0, -181));
    }

    private static void probarCreacion(Datos d) {
        Map<Integer, Double> items = new LinkedHashMap<>();
        items.put(d.arroz.idInsumo(), 2.0);
        items.put(d.manzanas.idInsumo(), 3.0);
        Solicitud solicitud = d.confirmar(items);
        verificar(solicitud.estado() == EstadoSolicitud.PENDIENTE, "Estado inicial");
        verificar(solicitud.detalles().size() == 2, "Dos detalles");
        verificar(solicitud.beneficiario() == d.beneficiario && solicitud.donante() == d.donante,
                "Participantes");
        DetalleSolicitud detalle = solicitud.detalles().get(0);
        verificar(detalle.cantidadSolicitada() == 2 && detalle.nombreInsumo().equals("Arroz")
                && detalle.unidadMedida().equals("kg"), "Detalle histórico");
        verificar(solicitud.fechaExpiracion().equals(solicitud.fechaSolicitud().plusHours(24)), "Vigencia");
        verificar(solicitud.fechaAceptacion() == null && solicitud.estadoChat() == null
                && solicitud.coordinacionEntrega() == null, "Composiciones opcionales iniciales");
        verificar(d.notificaciones.eventos.equals(List.of("nueva")) && d.notificaciones.ultima == solicitud,
                "Notificación de creación");
        verificar(d.beneficiario.solicitudesRealizadas().equals(List.of(solicitud))
                && d.donante.solicitudesRecibidas().equals(List.of(solicitud)), "Registro bidireccional");

        for (double cantidad : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY, 51}) {
            falla(IllegalArgumentException.class, () -> d.confirmar(Map.of(d.arroz.idInsumo(), cantidad)));
        }
        falla(IllegalArgumentException.class, () -> d.confirmar(Map.of(-1, 1.0)));
        falla(IllegalArgumentException.class, () -> d.confirmar(Map.of(d.pan.idInsumo(), 1.0)));
        falla(IllegalArgumentException.class, () -> d.confirmar(Map.of(d.retirado.idInsumo(), 1.0)));
        falla(IllegalArgumentException.class, () -> d.confirmar(Map.of(d.agotado.idInsumo(), 1.0)));
        falla(IllegalArgumentException.class, () -> d.confirmar(Map.of()));
        falla(IllegalArgumentException.class, () -> d.confirmar(null));
        falla(IllegalArgumentException.class, () -> d.app.confirmarSolicitud(
                d.idBeneficiario(), d.otroBeneficiario.idUsuario(), items));
        items.put(d.pan.idInsumo(), 1.0);
        items.put(d.retirado.idInsumo(), 1.0);
        IllegalArgumentException error = falla(IllegalArgumentException.class, () -> d.confirmar(items));
        verificar(error.getMessage().contains(d.pan.idInsumo() + "=NO_DISPONIBLE")
                && error.getMessage().contains(d.retirado.idInsumo() + "=NO_DISPONIBLE"),
                "Detalla todos los insumos inválidos");
        Map<Integer, Double> nulos = new HashMap<>();
        nulos.put(null, 1.0);
        nulos.put(d.arroz.idInsumo(), null);
        falla(IllegalArgumentException.class, () -> d.confirmar(nulos));
        falla(IllegalArgumentException.class, () -> d.beneficiario.realizarSolicitud(d.donante, Map.of(d.pan, 1.0)));
        verificar(d.notificaciones.eventos.size() == 1, "Sin avisos para solicitudes inválidas");
        verificar(d.beneficiario.solicitudesRealizadas().size() == 1 && d.donante.solicitudesRecibidas().size() == 1,
                "Sin registros parciales");
        verificar(d.arroz.consultarStock() == 48 && d.manzanas.consultarStock() == 47, "Pendiente con reserva");
        falla(UnsupportedOperationException.class, () -> solicitud.detalles().clear());
        falla(UnsupportedOperationException.class, () -> d.beneficiario.solicitudesRealizadas().clear());
    }

    private static void probarStock(Datos d) throws ReflectiveOperationException {
        Insumo decimal = d.donante.publicarInsumo("Aceite", "Abarrotes", 0.3, "l");
        DetalleSolicitud detalle = new DetalleSolicitud(decimal, 0.2);
        detalle.reservar();
        verificar(decimal.consultarStock() == 0.1, "Reserva decimal");
        falla(IllegalStateException.class, () -> decimal.reservarStock(Math.nextUp(0.1)));
        verificar(decimal.consultarStock() == 0.1, "Reserva excesiva conserva el stock");
        decimal.reservarStock(0.1);
        verificar(decimal.consultarStock() == 0, "Reserva exacta");
        falla(IllegalStateException.class, () -> decimal.reservarStock(Double.MIN_VALUE));
        detalle.liberar();
        decimal.liberarStock(0.1);
        verificar(decimal.consultarStock() == 0.3, "Liberación decimal");
        falla(IllegalArgumentException.class, () -> decimal.liberarStock(Double.NaN));
        falla(IllegalArgumentException.class, () -> decimal.liberarStock(-1));
        Insumo enorme = d.donante.publicarInsumo("Stock máximo", "Prueba", Double.MAX_VALUE, "kg");
        falla(IllegalArgumentException.class, () -> enorme.liberarStock(Double.MAX_VALUE));
        enorme.reservarStock(1);
        verificar(enorme.consultarStock() < Double.MAX_VALUE, "La reserva reduce el stock aun con escalas dispares");

        enorme.liberarStock(1);
        verificar(enorme.consultarStock() == Double.MAX_VALUE, "Restitución exacta con escalas dispares");
        Insumo lote = d.donante.publicarInsumo("Lentejas", "Abarrotes", 10, "kg");
        Map<Integer, Double> seis = Map.of(lote.idInsumo(), 6.0);
        Solicitud primera = d.confirmar(seis);
        verificar(primera.estado() == EstadoSolicitud.PENDIENTE && lote.consultarStock() == 4, "Reserva inicial");
        falla(IllegalStateException.class, primera::reservarInsumos);
        int avisos = d.notificaciones.eventos.size();
        Map<Integer, Double> incompatibles = new LinkedHashMap<>();
        incompatibles.put(d.arroz.idInsumo(), 1.0);
        incompatibles.put(lote.idInsumo(), 5.0);
        falla(IllegalArgumentException.class, () -> d.confirmar(incompatibles));
        verificar(lote.consultarStock() == 4 && d.arroz.consultarStock() == 50
                && d.notificaciones.eventos.size() == avisos
                && d.donante.solicitudesRecibidas().equals(List.of(primera))
                && d.beneficiario.solicitudesRealizadas().equals(List.of(primera)), "Creación incompatible atómica");
        falla(IllegalArgumentException.class, () -> primera.cancelar(d.otroBeneficiario));
        verificar(lote.consultarStock() == 4, "Usuario ajeno no libera stock");
        d.app.aceptarSolicitud(primera, d.donante);
        falla(IllegalStateException.class, () -> primera.aceptar(d.donante));
        falla(IllegalStateException.class, () -> primera.cancelar(d.beneficiario));
        falla(IllegalStateException.class, primera::reservarInsumos);
        primera.expirar();
        verificar(primera.estado() == EstadoSolicitud.ACEPTADA && lote.consultarStock() == 4, "Reserva aceptada");
        primera.confirmarEntrega(d.donante);
        falla(IllegalStateException.class, () -> primera.confirmarEntrega(d.donante));
        verificar(primera.estado() == EstadoSolicitud.ENTREGADA && lote.consultarStock() == 4, "Reserva entregada");

        d.donante.editarInsumo(lote.idInsumo(), "Lentejas", "Abarrotes", 10, "kg");
        Solicitud rechazo = d.confirmar(seis);
        d.app.rechazarSolicitud(rechazo, d.donante);
        falla(IllegalStateException.class, () -> rechazo.rechazar(d.donante));
        verificar(lote.consultarStock() == 10 && rechazo.estadoChat() == null
                && d.notificaciones.ultimoEvento().equals("rechazada"), "Rechazo libera una vez");

        RelojPruebas reloj = new RelojPruebas();
        Solicitud vencida = new Solicitud(d.beneficiario, d.donante, Map.of(lote, 6.0), reloj);
        avisos = d.notificaciones.eventos.size();
        reloj.instante = reloj.instante.plus(24, ChronoUnit.HOURS);
        d.app.consultarOfertasCercanas(d.idBeneficiario(), null);
        verificar(lote.consultarStock() == 10, "La consulta libera reservas vencidas");
        vencida.expirar();
        d.donante.insumosOfertables(null);
        verificar(vencida.estado() == EstadoSolicitud.EXPIRADA && lote.consultarStock() == 10
                && d.notificaciones.eventos.size() == avisos, "Expiración idempotente y silenciosa");

        Solicitud retirada = d.confirmar(seis);
        avisos = d.notificaciones.eventos.size();
        d.donante.retirarInsumo(lote.idInsumo());
        retirada.cancelar(d.beneficiario);
        falla(IllegalStateException.class, () -> retirada.cancelar(d.beneficiario));
        verificar(lote.consultarStock() == 10 && !d.donante.insumosOfertables(null).contains(lote)
                && !d.donante.solicitudesRecibidas().contains(retirada)
                && !d.beneficiario.solicitudesRealizadas().contains(retirada)
                && retirada.detalles().get(0).nombreInsumo().equals("Lentejas")
                && d.notificaciones.eventos.size() == avisos, "Cancelación restituye stock retirado");

        Insumo fallo = new Insumo("Prueba de reversión", "Prueba", 1, "kg") {
            @Override
            void reservarStock(double cantidad) {
                verificar(decimal.consultarStock() == 0.1, "El primer detalle ya se reservó");
                throw new IllegalStateException("Fallo simulado en el segundo detalle");
            }
        };
        @SuppressWarnings("unchecked")
        List<Insumo> publicados = (List<Insumo>) interno(d.donante, "insumos");
        publicados.add(fallo);
        Map<Integer, Double> mezcla = new LinkedHashMap<>();
        mezcla.put(decimal.idInsumo(), 0.2);
        mezcla.put(fallo.idInsumo(), 1.0);
        int recibidas = interno(d.donante, "solicitudesRecibidas").size();
        int realizadas = interno(d.beneficiario, "solicitudesRealizadas").size();
        for (int intento = 0; intento < 3; intento++) {
            falla(IllegalStateException.class, () -> d.confirmar(mezcla));
            verificar(decimal.consultarStock() == 0.3 && fallo.consultarStock() == 1,
                    "Reversión decimal exacta");
        }
        verificar(interno(d.donante, "solicitudesRecibidas").size() == recibidas
                && interno(d.beneficiario, "solicitudesRealizadas").size() == realizadas
                && d.notificaciones.eventos.size() == avisos, "Reserva fallida sin registros ni avisos");
    }

    private static void probarEstados(Datos d) throws ReflectiveOperationException {
        Map<Integer, Double> items = Map.of(d.arroz.idInsumo(), 1.0);
        Solicitud aceptada = d.confirmar(items);
        falla(IllegalArgumentException.class, () -> d.app.aceptarSolicitud(aceptada, d.limite));
        falla(IllegalArgumentException.class, () -> d.app.rechazarSolicitud(aceptada, d.limite));
        falla(IllegalStateException.class, () -> aceptada.confirmarEntrega(d.donante));
        verificar(aceptada.estado() == EstadoSolicitud.PENDIENTE && aceptada.estadoChat() == null,
                "Acciones inválidas conservan estado");
        d.app.aceptarSolicitud(aceptada, d.donante);
        verificar(aceptada.estado() == EstadoSolicitud.ACEPTADA && aceptada.fechaAceptacion() != null
                && d.notificaciones.ultimoEvento().equals("aceptada"), "Aceptación y aviso");
        falla(IllegalStateException.class, () -> d.app.aceptarSolicitud(aceptada, d.donante));
        falla(IllegalStateException.class, () -> aceptada.cancelar(d.beneficiario));
        falla(IllegalStateException.class, () -> d.app.rechazarSolicitud(aceptada, d.donante));

        Solicitud rechazada = d.confirmar(items);
        d.app.rechazarSolicitud(rechazada, d.donante);
        verificar(rechazada.estado() == EstadoSolicitud.RECHAZADA && rechazada.estadoChat() == null
                && d.notificaciones.ultimoEvento().equals("rechazada"), "Rechazo y aviso");
        falla(IllegalStateException.class, () -> d.app.aceptarSolicitud(rechazada, d.donante));

        Solicitud cancelada = d.confirmar(items);
        falla(IllegalArgumentException.class, () -> cancelada.cancelar(d.otroBeneficiario));
        verificar(cancelada.estado() == EstadoSolicitud.PENDIENTE, "Cancelación ajena sin cambios");
        int avisos = d.notificaciones.eventos.size();
        cancelada.cancelar(d.beneficiario);
        verificar(cancelada.estado() == EstadoSolicitud.CANCELADA, "Cancelación propia");
        falla(IllegalStateException.class, () -> d.app.aceptarSolicitud(cancelada, d.donante));

        RelojPruebas reloj = new RelojPruebas();
        Solicitud expirada = new Solicitud(d.beneficiario, d.donante, Map.of(d.arroz, 1.0), reloj);
        reloj.instante = reloj.instante.plus(24, ChronoUnit.HOURS).minusNanos(1);
        expirada.expirar();
        verificar(expirada.estado() == EstadoSolicitud.PENDIENTE, "Vigente hasta el límite");
        reloj.instante = reloj.instante.plusNanos(1);
        falla(IllegalStateException.class, () -> d.app.aceptarSolicitud(expirada, d.donante));
        falla(IllegalStateException.class, () -> d.app.rechazarSolicitud(expirada, d.donante));
        falla(IllegalStateException.class, () -> expirada.cancelar(d.beneficiario));
        expirada.expirar();
        verificar(expirada.estado() == EstadoSolicitud.EXPIRADA && expirada.estadoChat() == null,
                "Expiración en el instante límite");
        verificar(d.notificaciones.eventos.size() == avisos && d.arroz.consultarStock() == 47,
                "Rechazo, cancelación y expiración sin descuento adicional");
        verificar(interno(d.beneficiario, "solicitudesRealizadas").containsAll(List.of(cancelada, expirada))
                && interno(d.donante, "solicitudesRecibidas").containsAll(List.of(cancelada, expirada)),
                "Se conservan los registros cancelados y expirados");
        verificar(d.beneficiario.solicitudesRealizadas().containsAll(List.of(aceptada, rechazada))
                && !d.beneficiario.solicitudesRealizadas().contains(cancelada)
                && !d.beneficiario.solicitudesRealizadas().contains(expirada), "Listado de beneficiario");
        verificar(d.donante.solicitudesRecibidas().containsAll(List.of(aceptada, rechazada))
                && !d.donante.solicitudesRecibidas().contains(cancelada)
                && !d.donante.solicitudesRecibidas().contains(expirada), "Listado del donante");
    }

    private static void probarChatYEntrega(Datos d) throws ReflectiveOperationException {
        Solicitud s = d.confirmar(Map.of(d.manzanas.idInsumo(), 4.0));
        LocalDateTime acordada = LocalDateTime.now().plusDays(1);
        verificar(s.estadoChat() == null, "Pendiente sin chat");
        falla(IllegalStateException.class, () -> s.enviarMensaje(d.donante, "Hola"));
        falla(IllegalStateException.class, () -> s.actualizarCoordinacion(d.donante, acordada, "Local"));
        d.app.aceptarSolicitud(s, d.donante);
        verificar(s.estadoChat() == EstadoChat.ABIERTO && s.mensajes().isEmpty(), "Chat abierto al aceptar");
        falla(IllegalArgumentException.class, () -> s.enviarMensaje(d.limite, "Hola"));
        falla(IllegalArgumentException.class, () -> s.enviarMensaje(null, "Hola"));
        falla(IllegalArgumentException.class, () -> s.enviarMensaje(d.donante, ""));
        falla(IllegalArgumentException.class, () -> s.enviarMensaje(d.donante, "  "));
        falla(IllegalArgumentException.class, () -> s.enviarMensaje(d.donante, null));
        LocalDateTime antes = LocalDateTime.now();
        Mensaje primero = s.enviarMensaje(d.beneficiario, "Iremos al local");
        Mensaje segundo = s.enviarMensaje(d.donante, "De acuerdo");
        verificar(primero.emisor() == d.beneficiario && segundo.emisor() == d.donante
                && primero.contenido().equals("Iremos al local"), "Mensaje y emisor");
        verificar(!primero.fechaHoraEnvio().isBefore(antes)
                && !segundo.fechaHoraEnvio().isAfter(LocalDateTime.now()), "Fecha de envío");
        verificar(primero.idMensaje() != segundo.idMensaje(), "IDs de mensajes distintos");
        falla(UnsupportedOperationException.class, () -> s.mensajes().clear());

        falla(IllegalArgumentException.class, () -> s.actualizarCoordinacion(d.limite, acordada, "Local"));
        s.actualizarCoordinacion(d.beneficiario, acordada, "Local");
        CoordinacionEntrega coordinacion = s.coordinacionEntrega();
        verificar(coordinacion.fechaHoraAcordada().equals(acordada) && coordinacion.lugarEntrega().equals("Local")
                && coordinacion.fechaHoraEntrega() == null, "Coordinación registrada");
        falla(IllegalArgumentException.class, () -> s.confirmarEntrega(d.limite));
        verificar(s.estadoChat() == EstadoChat.ABIERTO, "Entrega ajena conserva el chat");
        double stock = d.manzanas.consultarStock();
        LocalDateTime antesDeEntrega = LocalDateTime.now();
        s.confirmarEntrega(d.donante);
        verificar(s.estado() == EstadoSolicitud.ENTREGADA && s.estadoChat() == EstadoChat.CERRADO,
                "Entrega y cierre automático");
        verificar(!coordinacion.fechaHoraEntrega().isBefore(antesDeEntrega)
                && !coordinacion.fechaHoraEntrega().isAfter(LocalDateTime.now()), "Fecha de entrega");
        verificar(coordinacion.fechaHoraAcordada().equals(acordada) && coordinacion.lugarEntrega().equals("Local"),
                "Se conserva el acuerdo");
        LocalDateTime entrega = coordinacion.fechaHoraEntrega();
        falla(IllegalStateException.class, () -> s.confirmarEntrega(d.donante));
        verificar(coordinacion.fechaHoraEntrega().equals(entrega), "Entrega irrepetible");
        falla(IllegalStateException.class, () -> s.enviarMensaje(d.donante, "Cerrado"));
        verificar(s.mensajes().equals(List.of(primero, segundo)), "Se conservan mensajes");
        verificar(d.manzanas.consultarStock() == stock, "Entrega sin segundo descuento");
        verificar(d.donante.historialEntregas().equals(List.of(s)) && !d.donante.solicitudesRecibidas().contains(s)
                && d.beneficiario.solicitudesRealizadas().contains(s), "Historial de entregas");

        d.donante.editarInsumo(d.manzanas.idInsumo(), "Manzanas verdes", "Frutas", stock, "cajas");
        d.donante.retirarInsumo(d.manzanas.idInsumo());
        DetalleSolicitud detalle = s.detalles().get(0);
        verificar(detalle.nombreInsumo().equals("Manzanas") && detalle.unidadMedida().equals("kg")
                && detalle.cantidadSolicitada() == 4, "Historial preserva los datos originales");

        Solicitud sinAcuerdo = d.confirmar(Map.of(d.arroz.idInsumo(), 1.0));
        d.app.aceptarSolicitud(sinAcuerdo, d.donante);
        sinAcuerdo.confirmarEntrega(d.donante);
        verificar(sinAcuerdo.coordinacionEntrega().fechaHoraAcordada() == null
                && sinAcuerdo.coordinacionEntrega().fechaHoraEntrega() != null, "Entrega sin acuerdo previo");

        Chat chat = new Chat();
        chat.cerrar();
        Field campoCierre = Chat.class.getDeclaredField("fechaHoraCierre");
        campoCierre.setAccessible(true);
        Object cierre = campoCierre.get(chat);
        chat.cerrar();
        verificar(cierre != null && cierre.equals(campoCierre.get(chat)), "Cierre idempotente");
        falla(IllegalStateException.class, () -> chat.enviarMensaje(d.donante, "Cerrado"));
    }

    private static void probarUsuarios(Datos d) {
        verificar(d.app.iniciarSesion("COMEDOR@example.test", "clave-demo") == d.beneficiario, "Credencial válida");
        verificar(d.app.iniciarSesion("comedor@example.test", "incorrecta") == null, "Clave incorrecta");
        verificar(d.app.iniciarSesion("ausente@example.test", "clave-demo") == null, "Correo inexistente");
        verificar(d.app.iniciarSesion(null, null) == null, "Inicio de sesión sin datos");
        falla(IllegalArgumentException.class, () -> d.app.registrarUsuario(nuevoDonante("COMEDOR", 1)));
        falla(IllegalArgumentException.class, () -> d.app.registrarUsuario(d.donante));
        double radio = d.beneficiario.datosBusqueda()[2];
        for (double invalido : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            falla(IllegalArgumentException.class, () -> d.beneficiario.actualizarRadioBusqueda(invalido));
        }
        verificar(d.beneficiario.datosBusqueda()[2] == radio, "Se conserva el radio válido");
        verificar(new HashSet<>(List.of(d.idBeneficiario(), d.otroBeneficiario.idUsuario(),
                d.donante.idUsuario(), d.limite.idUsuario(), d.lejano.idUsuario())).size() == 5,
                "IDs únicos de usuario");
        verificar(d.arroz.idInsumo() != d.pan.idInsumo(), "IDs únicos de insumo");
        falla(IllegalArgumentException.class, () -> d.donante.publicarInsumo("  ", "Frutas", 2, "kg"));
        falla(IllegalArgumentException.class, () -> d.donante.publicarInsumo("Uvas", "", 2, "kg"));
        falla(IllegalArgumentException.class, () -> d.donante.publicarInsumo("Uvas", "Frutas", -1, "kg"));
        falla(IllegalArgumentException.class, () -> d.donante.publicarInsumo("Uvas", "Frutas", 2, null));
        falla(IllegalArgumentException.class, () -> d.donante.editarInsumo(d.pan.idInsumo(), "Pan", "Pan", 2, "kg"));
        falla(IllegalArgumentException.class, () -> d.donante.retirarInsumo(d.pan.idInsumo()));
        verificar(d.pan.consultarStock() == 7 && d.pan.esOfertable(null), "Gestión ajena sin efectos");
    }

    private static List<?> interno(Usuario usuario, String nombre) throws ReflectiveOperationException {
        Field campo = usuario.getClass().getDeclaredField(nombre);
        campo.setAccessible(true);
        return (List<?>) campo.get(usuario);
    }

    private static Donante nuevoDonante(String nombre, double longitud) {
        return new Donante(nombre, nombre + "@example.test", "clave-demo", "RUT-DEMO",
                "Dirección ficticia", 0, longitud, nombre, "Comercio");
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError(descripcion);
        }
        comprobaciones++;
    }

    private static <T extends RuntimeException> T falla(Class<T> tipo, Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException error) {
            if (!tipo.isInstance(error)) {
                throw new AssertionError("Se esperaba " + tipo.getSimpleName(), error);
            }
            comprobaciones++;
            return tipo.cast(error);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName());
    }

    private static class Datos {
        private final RegistroAvisos notificaciones = new RegistroAvisos();
        private final RecolectApp app = new RecolectApp(notificaciones);
        private final Beneficiario beneficiario = new Beneficiario("Comedor", "comedor@example.test",
                "clave-demo", "RUT-DEMO-A", "Dirección ficticia", 0, 0, "Comedor", 100);
        private final Beneficiario otroBeneficiario = new Beneficiario("Centro", "centro@example.test",
                "clave-demo", "RUT-DEMO-B", "Dirección ficticia", 0, 0, "Centro", 100);
        private final Donante donante = nuevoDonante("mercado", 0.5);
        private final Donante limite = nuevoDonante("panaderia", 1);
        private final Donante lejano = nuevoDonante("bodega", 2);
        private final Insumo arroz = donante.publicarInsumo("Arroz", "Abarrotes", 50, "kg");
        private final Insumo manzanas = donante.publicarInsumo("Manzanas", "Frutas", 50, "kg");
        private final Insumo retirado = donante.publicarInsumo("Peras", "Frutas", 5, "kg");
        private final Insumo agotado = donante.publicarInsumo("Uvas", "Frutas", 0, "kg");
        private final Insumo pan = limite.publicarInsumo("Pan", "Panadería", 7, "unidades");

        Datos() {
            List.of(beneficiario, otroBeneficiario, donante, limite, lejano).forEach(app::registrarUsuario);
            donante.retirarInsumo(retirado.idInsumo());
            lejano.publicarInsumo("Plátanos", "Frutas", 8, "kg");
        }

        int idBeneficiario() {
            return beneficiario.idUsuario();
        }

        Solicitud confirmar(Map<Integer, Double> items) {
            return app.confirmarSolicitud(idBeneficiario(), donante.idUsuario(), items);
        }
    }

    private static class RegistroAvisos extends ServicioNotificaciones {
        private final List<String> eventos = new ArrayList<>();
        private Solicitud ultima;

        @Override
        public void notificarNuevaSolicitud(Solicitud s) {
            verificar(s.estado() == EstadoSolicitud.PENDIENTE
                    && s.donante().solicitudesRecibidas().contains(s)
                    && s.beneficiario().solicitudesRealizadas().contains(s), "Aviso tras registro completo");
            eventos.add("nueva");
            ultima = s;
        }

        @Override
        public void notificarAceptacion(Solicitud s) {
            verificar(s.estado() == EstadoSolicitud.ACEPTADA, "Aviso tras aceptación");
            eventos.add("aceptada");
        }

        @Override
        public void notificarRechazo(Solicitud s) {
            verificar(s.estado() == EstadoSolicitud.RECHAZADA, "Aviso tras rechazo");
            eventos.add("rechazada");
        }

        String ultimoEvento() {
            return eventos.get(eventos.size() - 1);
        }
    }

    private static class RelojPruebas extends Clock {
        private Instant instante = Instant.parse("2026-01-01T00:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(instante, zone);
        }

        @Override
        public Instant instant() {
            return instante;
        }
    }
}
