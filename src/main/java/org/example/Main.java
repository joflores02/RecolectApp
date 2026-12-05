package org.example;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        RecolectApp app = new RecolectApp();
        Beneficiario comedor = new Beneficiario("Ana", "ana@example.test", "ana-demo", "RUT-DEMO-1",
                "Dirección ficticia 1", -33.45, -70.66, "Comedor comunitario", 5);
        Beneficiario centro = new Beneficiario("Luis", "luis@example.test", "luis-demo", "RUT-DEMO-2",
                "Dirección ficticia 2", -33.44, -70.64, "Centro comunitario", 3);
        Donante mercado = crearDonante("Mercado", -33.46, -70.66);
        Donante panaderia = crearDonante("Panadería", -33.43, -70.66);
        Donante bodega = crearDonante("Bodega", -33.60, -70.66);
        List.of(comedor, centro, mercado, panaderia, bodega).forEach(app::registrarUsuario);

        Insumo manzanas = mercado.publicarInsumo("Manzanas", "Frutas", 12, "kg");
        Insumo arroz = mercado.publicarInsumo("Arroz", "Abarrotes", 8, "kg");
        mercado.publicarInsumo("Peras", "Frutas", 0, "kg");
        Insumo platanos = mercado.publicarInsumo("Plátanos", "Frutas", 3, "kg");
        mercado.retirarInsumo(platanos.idInsumo());
        panaderia.publicarInsumo("Pan", "Panadería", 15, "unidades");
        bodega.publicarInsumo("Naranjas", "Frutas", 10, "kg");

        mostrarOfertas("Ofertas cercanas", app.consultarOfertasCercanas(comedor.idUsuario(), null));
        mostrarOfertas("Ofertas de frutas", app.consultarOfertasCercanas(comedor.idUsuario(), "frutas"));
        System.out.println("Quedan fuera la bodega lejana, las peras sin stock y los plátanos retirados.");

        Map<Integer, Double> items = new LinkedHashMap<>();
        items.put(manzanas.idInsumo(), 4.0);
        items.put(arroz.idInsumo(), 2.0);
        System.out.printf("Antes de solicitar: manzanas %s, arroz %s%n",
                manzanas.consultarStock(), arroz.consultarStock());
        Solicitud solicitud = app.confirmarSolicitud(comedor.idUsuario(), mercado.idUsuario(), items);
        System.out.printf("Solicitud #%d %s. Expira el %s (%d horas de vigencia)%n",
                solicitud.idSolicitud(), solicitud.estado(), solicitud.fechaExpiracion(),
                Duration.between(solicitud.fechaSolicitud(), solicitud.fechaExpiracion()).toHours());
        for (DetalleSolicitud detalle : solicitud.detalles()) {
            System.out.printf("  %s %s de %s%n",
                    detalle.cantidadSolicitada(), detalle.unidadMedida(), detalle.nombreInsumo());
        }
        try {
            app.confirmarSolicitud(comedor.idUsuario(), mercado.idUsuario(), Map.of(arroz.idInsumo(), 99.0));
        } catch (IllegalArgumentException error) {
            System.out.println("Solicitud inválida: " + error.getMessage());
        }

        System.out.printf("Stock con solicitud pendiente: manzanas %s, arroz %s%n",
                manzanas.consultarStock(), arroz.consultarStock());
        app.aceptarSolicitud(solicitud, mercado);
        System.out.printf("Stock después de aceptar: manzanas %s, arroz %s. Chat %s%n",
                manzanas.consultarStock(), arroz.consultarStock(), solicitud.estadoChat());
        solicitud.enviarMensaje(mercado, "Tenemos todo listo para el retiro.");
        solicitud.enviarMensaje(comedor, "Pasaremos mañana por la entrada principal.");
        solicitud.mensajes().forEach(mensaje -> System.out.println(mensaje.contenido()));

        solicitud.actualizarCoordinacion(comedor, LocalDateTime.now().plusDays(1), "Entrada principal");
        CoordinacionEntrega coordinacion = solicitud.coordinacionEntrega();
        System.out.printf("Entrega acordada para %s en %s%n",
                coordinacion.fechaHoraAcordada(), coordinacion.lugarEntrega());
        solicitud.confirmarEntrega(mercado);
        System.out.printf("Solicitud %s el %s. Chat %s. Stock final: manzanas %s, arroz %s%n",
                solicitud.estado(), coordinacion.fechaHoraEntrega(), solicitud.estadoChat(),
                manzanas.consultarStock(), arroz.consultarStock());

        Solicitud otra = app.confirmarSolicitud(comedor.idUsuario(), mercado.idUsuario(), Map.of(arroz.idInsumo(), 1.0));
        System.out.println("Arroz disponible con la segunda reserva: " + arroz.consultarStock());
        otra.cancelar(comedor);
        System.out.println("Arroz disponible tras cancelar: " + arroz.consultarStock());
    }

    private static Donante crearDonante(String nombre, double latitud, double longitud) {
        return new Donante(nombre, "local" + Math.abs(latitud) + "@example.test",
                "local-demo", "RUT-DEMO-LOCAL", "Dirección ficticia", latitud, longitud, nombre, "Comercio");
    }

    private static void mostrarOfertas(String titulo, Map<Donante, List<Insumo>> ofertas) {
        System.out.println(titulo);
        ofertas.forEach((donante, insumos) -> {
            List<String> nombres = insumos.stream().map(Insumo::nombre).toList();
            System.out.printf("  Donante #%d - %s%n", donante.idUsuario(), String.join(", ", nombres));
        });
    }
}
