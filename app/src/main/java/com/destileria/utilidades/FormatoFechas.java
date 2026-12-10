package com.destileria.utilidades;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class FormatoFechas {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-ES");

    public static String haceTiempo(long milisegundos) {
        if (milisegundos <= 0L) {
            return "—";
        }
        long diferencia = System.currentTimeMillis() - milisegundos;
        if (diferencia < 0L) {
            diferencia = 0L;
        }
        long minutos = diferencia / 60_000L;
        if (minutos < 1L) {
            return "hace un momento";
        }
        if (minutos < 60L) {
            return "hace " + minutos + " min";
        }
        long horas = minutos / 60L;
        if (horas < 24L) {
            return "hace " + horas + " h";
        }
        long dias = horas / 24L;
        return "hace " + dias + " d";
    }

    public static String diaYHora(long milisegundos) {
        return formatear(milisegundos, "d MMM · HH:mm");
    }

    private static String formatear(long milisegundos, String patron) {
        SimpleDateFormat formato = new SimpleDateFormat(patron, ESPANOL);
        formato.setTimeZone(TimeZone.getDefault());
        return formato.format(new Date(milisegundos));
    }
}
