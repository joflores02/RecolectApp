package org.example;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Donante extends Usuario {
    private final String nombreLocal;
    private final String tipoComercio;
    private final List<Insumo> insumos = new ArrayList<>();
    private final List<Solicitud> solicitudesRecibidas = new ArrayList<>();

    Donante(String nombre, String correo, String clave, String rut, String direccion,
            double latitud, double longitud, String nombreLocal, String tipoComercio) {
        super(nombre, correo, clave, rut, direccion, latitud, longitud);
        this.nombreLocal = nombreLocal;
        this.tipoComercio = tipoComercio;
    }

    boolean estaDentroDeRadio(double lat, double lon, double radio) {
        if (!Double.isFinite(radio) || radio <= 0) {
            throw new IllegalArgumentException("El radio debe ser finito y positivo");
        }
        return distanciaA(lat, lon) <= radio;
    }

    void actualizarExpiraciones() {
        solicitudesRecibidas.forEach(Solicitud::expirar);
    }

    List<Insumo> insumosOfertables(String tipo) {
        actualizarExpiraciones();
        return insumos.stream().filter(insumo -> insumo.esOfertable(tipo)).toList();
    }

    Map.Entry<Insumo, ResultadoItem> insumoSolicitable(int idInsumo, double cantidad) {
        actualizarExpiraciones();
        Insumo insumo = buscarInsumo(idInsumo);
        return new SimpleImmutableEntry<>(insumo,
                insumo == null ? ResultadoItem.NO_DISPONIBLE : insumo.admite(cantidad));
    }

    Insumo publicarInsumo(String nombre, String tipo, double cantidad, String unidad) {
        Insumo insumo = new Insumo(nombre, tipo, cantidad, unidad);
        insumos.add(insumo);
        return insumo;
    }

    boolean tieneInsumo(Insumo insumo) {
        return insumos.contains(insumo);
    }

    void editarInsumo(int idInsumo, String nombre, String tipo, double cantidad, String unidad) {
        exigirInsumoPropio(idInsumo).actualizarDatos(nombre, tipo, cantidad, unidad);
    }

    void retirarInsumo(int idInsumo) {
        exigirInsumoPropio(idInsumo).desactivar();
    }

    private Insumo exigirInsumoPropio(int idInsumo) {
        Insumo insumo = buscarInsumo(idInsumo);
        if (insumo == null) {
            throw new IllegalArgumentException("Insumo ajeno o inexistente: " + idInsumo);
        }
        return insumo;
    }

    private Insumo buscarInsumo(int idInsumo) {
        return insumos.stream().filter(insumo -> insumo.idInsumo() == idInsumo)
                .findFirst().orElse(null);
    }

    void registrarSolicitud(Solicitud solicitud) {
        solicitudesRecibidas.add(solicitud);
    }

    List<Solicitud> solicitudesRecibidas() {
        return solicitudesRecibidas.stream().filter(solicitud -> switch (solicitud.estado()) {
            case PENDIENTE, ACEPTADA, RECHAZADA -> true;
            default -> false;
        }).toList();
    }

    List<Solicitud> historialEntregas() {
        return solicitudesRecibidas.stream()
                .filter(solicitud -> solicitud.estado() == EstadoSolicitud.ENTREGADA).toList();
    }
}
