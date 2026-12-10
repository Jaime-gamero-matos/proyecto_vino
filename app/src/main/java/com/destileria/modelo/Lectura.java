package com.destileria.modelo;

public class Lectura {

    public final String idEntidad;
    public final String nombre;
    public final String unidad;
    public final Double valor;
    public final long actualizadoEn;
    public final String error;
    public final boolean estimada;
    public final int decimales;

    private Lectura(String idEntidad, String nombre, String unidad, Double valor,
                    long actualizadoEn, String error, boolean estimada, int decimales) {
        this.idEntidad = idEntidad;
        this.nombre = nombre;
        this.unidad = unidad;
        this.valor = valor;
        this.actualizadoEn = actualizadoEn;
        this.error = error;
        this.estimada = estimada;
        this.decimales = decimales;
    }

    public static Lectura de(String idEntidad, String nombre, String unidad, double valor,
                             long actualizadoEn, int decimales) {
        return new Lectura(idEntidad, nombre, unidad, valor, actualizadoEn, null, false, decimales);
    }

    public static Lectura estimada(String nombre, String unidad, double valor,
                                   long actualizadoEn, int decimales) {
        return new Lectura("", nombre, unidad, valor, actualizadoEn, null, true, decimales);
    }

    public static Lectura error(String idEntidad, String nombre, String unidad, String error,
                                int decimales) {
        return new Lectura(idEntidad, nombre, unidad, null, 0L, error, false, decimales);
    }

    public boolean tieneValor() {
        return valor != null && !valor.isNaN() && !valor.isInfinite();
    }
}
