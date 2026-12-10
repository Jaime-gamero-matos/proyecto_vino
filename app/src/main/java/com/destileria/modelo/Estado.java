package com.destileria.modelo;

import com.destileria.R;

public enum Estado {

    CORRECTO(R.string.status_ok, R.drawable.bg_chip_ok, R.drawable.ic_check,
            R.color.ok_green),

    AVISO(R.string.status_warning, R.drawable.bg_chip_warn, R.drawable.ic_warning,
            R.color.warn_amber),

    ALERTA(R.string.status_alert, R.drawable.bg_chip_alert, R.drawable.ic_error,
            R.color.alert_red),

    SIN_DATOS(R.string.status_unknown, R.drawable.bg_chip_unknown, R.drawable.ic_info,
            R.color.unknown_gray);

    public final int nombre;
    public final int fondo;
    public final int icono;
    public final int colorTexto;

    Estado(int nombre, int fondo, int icono, int colorTexto) {
        this.nombre = nombre;
        this.fondo = fondo;
        this.icono = icono;
        this.colorTexto = colorTexto;
    }

    public boolean esProblema() {
        return this == AVISO || this == ALERTA;
    }
}
