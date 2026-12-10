package com.destileria.datos;

import android.content.Context;
import android.content.SharedPreferences;

public class Preferencias {

    private final SharedPreferences preferencias;

    public Preferencias(Context contexto) {
        preferencias = contexto.getSharedPreferences(
                ConfiguracionApi.ARCHIVO_PREFERENCIAS, Context.MODE_PRIVATE);
    }

    public String getUrl() {
        return preferencias.getString(ConfiguracionApi.CLAVE_URL, ConfiguracionApi.URL_POR_DEFECTO);
    }

    public void guardarUrl(String url) {
        preferencias.edit().putString(ConfiguracionApi.CLAVE_URL, url).apply();
    }

    public String getToken() {
        return preferencias.getString(ConfiguracionApi.CLAVE_TOKEN, ConfiguracionApi.TOKEN_POR_DEFECTO);
    }

    public void guardarToken(String token) {
        preferencias.edit().putString(ConfiguracionApi.CLAVE_TOKEN, token).apply();
    }

    public String getEntidadTemperatura() {
        return preferencias.getString(ConfiguracionApi.CLAVE_ENTIDAD_TEMPERATURA,
                ConfiguracionApi.ENTIDAD_TEMPERATURA);
    }

    public String getEntidadPh() {
        return preferencias.getString(ConfiguracionApi.CLAVE_ENTIDAD_PH,
                ConfiguracionApi.ENTIDAD_PH);
    }

    public String getEntidadDensidad() {
        return preferencias.getString(ConfiguracionApi.CLAVE_ENTIDAD_DENSIDAD,
                ConfiguracionApi.ENTIDAD_DENSIDAD);
    }

    public String getEntidadHumedad() {
        return preferencias.getString(ConfiguracionApi.CLAVE_ENTIDAD_HUMEDAD,
                ConfiguracionApi.ENTIDAD_HUMEDAD);
    }

    public void guardarConexion(String url, String token, String entidadTemperatura,
                                String entidadPh, String entidadDensidad, String entidadHumedad) {
        preferencias.edit()
                .putString(ConfiguracionApi.CLAVE_URL, url)
                .putString(ConfiguracionApi.CLAVE_TOKEN, token)
                .putString(ConfiguracionApi.CLAVE_ENTIDAD_TEMPERATURA, entidadTemperatura)
                .putString(ConfiguracionApi.CLAVE_ENTIDAD_PH, entidadPh)
                .putString(ConfiguracionApi.CLAVE_ENTIDAD_DENSIDAD, entidadDensidad)
                .putString(ConfiguracionApi.CLAVE_ENTIDAD_HUMEDAD, entidadHumedad)
                .apply();
    }

    public void restablecer() {
        preferencias.edit().clear().apply();
    }
}
