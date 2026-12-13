package com.aibnb.backend.application.geo;

import java.math.BigDecimal;

/**
 * Distancia en línea recta entre dos coordenadas usando la fórmula de Haversine.
 * Es una distancia sobre la superficie terrestre, NO una ruta por carretera.
 * Clase utilitaria sin estado: no depende de JPA ni de Spring.
 */
public final class DistanciaGeografica {

    /** Radio medio de la Tierra en kilómetros. */
    public static final double RADIO_TIERRA_KM = 6371.0088;

    private DistanciaGeografica() {
    }

    public static double kilometros(double lat1, double lon1, double lat2, double lon2) {
        validarCoordenada(lat1, lon1);
        validarCoordenada(lat2, lon2);

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);
        // min(1, ...) evita NaN por errores de redondeo en puntos casi antípodas.
        return 2 * RADIO_TIERRA_KM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    /**
     * Variante para los valores de {@code Inmueble} (latitud/longitud son nullable).
     * Devuelve {@code null} si falta alguna coordenada, para que el llamador decida
     * qué hacer con inmuebles sin ubicación (nunca se asume 0,0).
     */
    public static Double kilometros(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return null;
        }
        return kilometros(lat1.doubleValue(), lon1.doubleValue(), lat2.doubleValue(), lon2.doubleValue());
    }

    private static void validarCoordenada(double lat, double lon) {
        if (Double.isNaN(lat) || Double.isNaN(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new IllegalArgumentException("Coordenada fuera de rango: lat=" + lat + ", lon=" + lon);
        }
    }
}
