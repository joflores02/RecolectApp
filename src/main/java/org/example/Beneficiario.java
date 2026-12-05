package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Beneficiario extends Usuario {
    private final String nombreOrganizacion;
    private double radioBusqueda;
    private final List<Solicitud> solicitudesRealizadas = new ArrayList<>();

    Beneficiario(String nombre, String correo, String clave, String rut, String direccion,
                 double latitud, double longitud, String nombreOrganizacion, double radioBusqueda) {
        super(nombre, correo, clave, rut, direccion, latitud, longitud);
        this.nombreOrganizacion = nombreOrganizacion;
        actualizarRadioBusqueda(radioBusqueda);
    }

    double[] datosBusqueda() {
        return new double[] {latitud(), longitud(), radioBusqueda};
    }

    Solicitud realizarSolicitud(Donante d, Map<Insumo, Double> pares) {
        return new Solicitud(this, d, pares);
    }

    void actualizarRadioBusqueda(double radio) {
        if (!Double.isFinite(radio) || radio <= 0) {
            throw new IllegalArgumentException("El radio debe ser finito y positivo");
        }
        radioBusqueda = radio;
    }

    void registrarSolicitud(Solicitud solicitud) {
        solicitudesRealizadas.add(solicitud);
    }

    List<Solicitud> solicitudesRealizadas() {
        return solicitudesRealizadas.stream().filter(solicitud -> switch (solicitud.estado()) {
            case PENDIENTE, ACEPTADA, RECHAZADA, ENTREGADA -> true;
            default -> false;
        }).toList();
    }
}
