package org.example;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RecolectApp {
    private final List<Usuario> usuarios = new ArrayList<>();
    private final ServicioNotificaciones servicioNotificaciones;

    public RecolectApp() {
        this(new ServicioNotificaciones());
    }

    RecolectApp(ServicioNotificaciones servicioNotificaciones) {
        this.servicioNotificaciones = Objects.requireNonNull(servicioNotificaciones);
    }

    void registrarUsuario(Usuario usuario) {
        if (!(usuario instanceof Donante || usuario instanceof Beneficiario)) {
            throw new IllegalArgumentException("Se requiere un donante o beneficiario");
        }
        for (Usuario registrado : usuarios) {
            if (registrado.tieneCorreo(usuario.correo())
                    || registrado.idUsuario() == usuario.idUsuario()) {
                throw new IllegalArgumentException("Usuario o correo ya registrado");
            }
        }
        usuarios.add(usuario);
    }

    public Map<Donante, List<Insumo>> consultarOfertasCercanas(int idBeneficiario, String tipoInsumo) {
        Beneficiario beneficiario = buscarUsuario(idBeneficiario, Beneficiario.class);
        double[] busqueda = beneficiario.datosBusqueda();
        Map<Donante, List<Insumo>> ofertas = new LinkedHashMap<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Donante donante
                    && donante.estaDentroDeRadio(busqueda[0], busqueda[1], busqueda[2])) {
                List<Insumo> insumos = donante.insumosOfertables(tipoInsumo);
                if (!insumos.isEmpty()) {
                    ofertas.put(donante, insumos);
                }
            }
        }
        return ofertas;
    }

    public Solicitud confirmarSolicitud(int idBeneficiario, int idDonante, Map<Integer, Double> items) {
        Beneficiario beneficiario = buscarUsuario(idBeneficiario, Beneficiario.class);
        Donante donante = buscarUsuario(idDonante, Donante.class);
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La selección debe contener al menos un insumo");
        }

        Map<Insumo, Double> pares = new LinkedHashMap<>();
        Map<Integer, ResultadoItem> errores = new LinkedHashMap<>();
        for (Map.Entry<Integer, Double> item : items.entrySet()) {
            Integer id = item.getKey();
            Double cantidad = item.getValue();
            if (id == null) {
                errores.put(null, ResultadoItem.NO_DISPONIBLE);
                continue;
            }

            Map.Entry<Insumo, ResultadoItem> resultado = donante.insumoSolicitable(
                    id, cantidad == null ? Double.NaN : cantidad);
            if (resultado.getValue() == ResultadoItem.VALIDA) {
                pares.put(resultado.getKey(), cantidad);
            } else {
                errores.put(id, resultado.getValue());
            }
        }

        if (!errores.isEmpty()) {
            throw new IllegalArgumentException("Insumos inválidos: " + errores);
        }
        Solicitud solicitud = beneficiario.realizarSolicitud(donante, pares);
        servicioNotificaciones.notificarNuevaSolicitud(solicitud);
        return solicitud;
    }

    public Usuario iniciarSesion(String correo, String clave) {
        for (Usuario usuario : usuarios) {
            if (usuario.tieneCorreo(correo) && usuario.verificarCredencial(clave)) {
                return usuario;
            }
        }
        return null;
    }

    void aceptarSolicitud(Solicitud solicitud, Donante actor) {
        solicitud.aceptar(actor);
        servicioNotificaciones.notificarAceptacion(solicitud);
    }

    void rechazarSolicitud(Solicitud solicitud, Donante actor) {
        solicitud.rechazar(actor);
        servicioNotificaciones.notificarRechazo(solicitud);
    }

    private <T extends Usuario> T buscarUsuario(int id, Class<T> tipo) {
        for (Usuario usuario : usuarios) {
            if (usuario.idUsuario() == id && tipo.isInstance(usuario)) {
                return tipo.cast(usuario);
            }
        }
        throw new IllegalArgumentException("Identificador de " + tipo.getSimpleName() + " inválido: " + id);
    }
}
