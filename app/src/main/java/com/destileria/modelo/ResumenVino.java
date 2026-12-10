package com.destileria.modelo;

import org.json.JSONObject;

public class ResumenVino {

    public Double temperatura;
    public Double ph;
    public Double densidad;
    public Double humedad;

    public long temperaturaEn;
    public long phEn;
    public long densidadEn;
    public long humedadEn;

    public boolean densidadEstimada;
    public long guardadoEn = System.currentTimeMillis();

    public Double valorDe(Parametro parametro) {
        if (parametro == Parametro.TEMPERATURA) {
            return temperatura;
        }
        if (parametro == Parametro.PH) {
            return ph;
        }
        if (parametro == Parametro.DENSIDAD) {
            return densidad;
        }
        return null;
    }

    public long horaDe(Parametro parametro) {
        if (parametro == Parametro.TEMPERATURA) {
            return temperaturaEn;
        }
        if (parametro == Parametro.PH) {
            return phEn;
        }
        if (parametro == Parametro.DENSIDAD) {
            return densidadEn;
        }
        return 0L;
    }

    public void aplicar(Parametro parametro, Lectura lectura) {
        if (parametro == Parametro.TEMPERATURA) {
            temperatura = lectura.valor;
            temperaturaEn = lectura.actualizadoEn;
        } else if (parametro == Parametro.PH) {
            ph = lectura.valor;
            phEn = lectura.actualizadoEn;
        } else if (parametro == Parametro.DENSIDAD) {
            densidad = lectura.valor;
            densidadEn = lectura.actualizadoEn;
            densidadEstimada = lectura.estimada;
        }
    }

    public boolean estaVacio() {
        return temperatura == null && ph == null && densidad == null;
    }

    public long ultimaLectura() {
        return Math.max(temperaturaEn, Math.max(phEn, densidadEn));
    }

    public JSONObject aJson() {
        JSONObject datos = new JSONObject();
        try {
            datos.put("guardadoEn", guardadoEn);
            ponerNumero(datos, "temperatura", temperatura);
            ponerNumero(datos, "ph", ph);
            ponerNumero(datos, "densidad", densidad);
            ponerNumero(datos, "humedad", humedad);
            datos.put("temperaturaEn", temperaturaEn);
            datos.put("phEn", phEn);
            datos.put("densidadEn", densidadEn);
            datos.put("humedadEn", humedadEn);
            datos.put("densidadEstimada", densidadEstimada);
        } catch (Exception e) {
            return datos;
        }
        return datos;
    }

    public static ResumenVino desdeJson(JSONObject datos) {
        ResumenVino resumen = new ResumenVino();
        resumen.guardadoEn = datos.optLong("guardadoEn", System.currentTimeMillis());
        resumen.temperatura = leerNumero(datos, "temperatura");
        resumen.ph = leerNumero(datos, "ph");
        resumen.densidad = leerNumero(datos, "densidad");
        resumen.humedad = leerNumero(datos, "humedad");
        resumen.temperaturaEn = datos.optLong("temperaturaEn", 0L);
        resumen.phEn = datos.optLong("phEn", 0L);
        resumen.densidadEn = datos.optLong("densidadEn", 0L);
        resumen.humedadEn = datos.optLong("humedadEn", 0L);
        resumen.densidadEstimada = datos.optBoolean("densidadEstimada", false);
        return resumen;
    }

    private static void ponerNumero(JSONObject datos, String clave, Double valor) throws Exception {
        if (valor == null || valor.isNaN() || valor.isInfinite()) {
            datos.put(clave, JSONObject.NULL);
        } else {
            datos.put(clave, valor);
        }
    }

    private static Double leerNumero(JSONObject datos, String clave) {
        if (datos.isNull(clave)) {
            return null;
        }
        double valor = datos.optDouble(clave, Double.NaN);
        if (Double.isNaN(valor)) {
            return null;
        }
        return valor;
    }
}
