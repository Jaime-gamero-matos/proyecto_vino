package com.destileria.modelo;

import com.destileria.R;

import java.util.Locale;

public enum Parametro {

    TEMPERATURA(
            R.string.param_temperature,
            R.drawable.ic_thermometer,
            R.string.range_temperature,
            R.string.unit_celsius,
            1,
            14.0, 17.0,
            12.0, 20.0
    ),

    PH(
            R.string.param_ph,
            R.drawable.ic_flask,
            R.string.range_ph,
            R.string.unit_ph,
            2,
            3.30, 3.60,
            3.20, 3.70
    ),

    DENSIDAD(
            R.string.param_density,
            R.drawable.ic_scale,
            R.string.range_density,
            R.string.unit_density,
            0,
            990.0, 996.0,
            985.0, 1000.0
    );

    public final int titulo;
    public final int icono;
    public final int rango;
    public final int unidad;
    public final int decimales;
    public final double idealMinimo;
    public final double idealMaximo;
    public final double avisoMinimo;
    public final double avisoMaximo;

    Parametro(int titulo, int icono, int rango, int unidad, int decimales,
              double idealMinimo, double idealMaximo, double avisoMinimo, double avisoMaximo) {
        this.titulo = titulo;
        this.icono = icono;
        this.rango = rango;
        this.unidad = unidad;
        this.decimales = decimales;
        this.idealMinimo = idealMinimo;
        this.idealMaximo = idealMaximo;
        this.avisoMinimo = avisoMinimo;
        this.avisoMaximo = avisoMaximo;
    }

    public String formatear(double valor) {
        return String.format(Locale.US, "%." + decimales + "f", valor);
    }
}
