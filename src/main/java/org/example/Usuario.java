package org.example;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public abstract class Usuario {
    private static final AtomicInteger SIGUIENTE_ID = new AtomicInteger(1);
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final int ITERACIONES = 120_000;

    private final int idUsuario;
    private final String nombre;
    private final String correo;
    private final String credencialAcceso;
    private final String rut;
    private final String direccion;
    private final double latitud;
    private final double longitud;
    private final EstadoVerificacionRUT estadoVerificacionRUT;

    Usuario(String nombre, String correo, String clave, String rut, String direccion,
            double latitud, double longitud) {
        validarCoordenadas(latitud, longitud);
        this.nombre = Objects.requireNonNull(nombre, "Nombre requerido");
        if (correo == null || correo.isBlank() || clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("Correo y clave requeridos");
        }
        this.correo = correo.strip();
        this.rut = Objects.requireNonNull(rut, "RUT requerido");
        this.direccion = Objects.requireNonNull(direccion, "Dirección requerida");
        this.latitud = latitud;
        this.longitud = longitud;
        estadoVerificacionRUT = EstadoVerificacionRUT.PENDIENTE;
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        Base64.Encoder codificador = Base64.getEncoder();
        credencialAcceso = codificador.encodeToString(sal) + ":"
                + codificador.encodeToString(derivarClave(clave, sal));
        idUsuario = SIGUIENTE_ID.getAndIncrement();
    }

    private static byte[] derivarClave(String clave, byte[] sal) {
        PBEKeySpec especificacion = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("No se pudo verificar la credencial", error);
        } finally {
            especificacion.clearPassword();
        }
    }

    public int idUsuario() {
        return idUsuario;
    }

    boolean tieneCorreo(String correo) {
        return correo != null && this.correo.equalsIgnoreCase(correo.strip());
    }

    String correo() {
        return correo;
    }

    double latitud() {
        return latitud;
    }

    double longitud() {
        return longitud;
    }

    boolean verificarCredencial(String clave) {
        if (clave == null) {
            return false;
        }
        String[] partes = credencialAcceso.split(":", 2);
        Base64.Decoder decodificador = Base64.getDecoder();
        return MessageDigest.isEqual(decodificador.decode(partes[1]),
                derivarClave(clave, decodificador.decode(partes[0])));
    }

    public double distanciaA(double lat, double lon) {
        validarCoordenadas(lat, lon);
        double diferenciaLatitud = Math.toRadians(lat - latitud);
        double diferenciaLongitud = Math.toRadians(lon - longitud);
        double senoLatitud = Math.sin(diferenciaLatitud / 2);
        double senoLongitud = Math.sin(diferenciaLongitud / 2);
        double haversine = senoLatitud * senoLatitud
                + Math.cos(Math.toRadians(latitud)) * Math.cos(Math.toRadians(lat))
                * senoLongitud * senoLongitud;
        return 2 * 6371 * Math.asin(Math.sqrt(Math.clamp(haversine, 0, 1)));
    }

    private static void validarCoordenadas(double lat, double lon) {
        if (!Double.isFinite(lat) || Math.abs(lat) > 90
                || !Double.isFinite(lon) || Math.abs(lon) > 180) {
            throw new IllegalArgumentException("Coordenadas fuera del rango válido");
        }
    }
}
