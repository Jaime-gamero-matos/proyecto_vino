package com.destileria.datos;

public class ConfiguracionApi {

    public static final String URL_POR_DEFECTO = "http://suarezdefigueroa.es:8086";

    public static final String TOKEN_POR_DEFECTO =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                    + "eyJpc3MiOiJkNjI1MzI1MGRkN2I0OTUwYjMwMzEwMWE4NjJiOTYwOCIsImlhdCI6MTc2MDg5MjExNiwiZXhwIjoyMDY2MjUyMTE2fQ."
                    + "PCFqgLj880O5hA5ztGO6ON-pGXF1-H3rDWgG3qAtioY";

    public static final String ENTIDAD_TEMPERATURA =
            "sensor.agsex_sdf_invernadero_lht65n_temperatura";
    public static final String ENTIDAD_PH = "sensor.agsex_sdf_huerto_ph_soilph";
    public static final String ENTIDAD_DENSIDAD = "";
    public static final String ENTIDAD_HUMEDAD =
            "sensor.agsex_sdf_invernadero_lht65n_humedad";

    public static final String ARCHIVO_PREFERENCIAS = "preferencias_destileria";
    public static final String CLAVE_URL = "url";
    public static final String CLAVE_TOKEN = "token";
    public static final String CLAVE_ENTIDAD_TEMPERATURA = "entidad_temperatura";
    public static final String CLAVE_ENTIDAD_PH = "entidad_ph";
    public static final String CLAVE_ENTIDAD_DENSIDAD = "entidad_densidad";
    public static final String CLAVE_ENTIDAD_HUMEDAD = "entidad_humedad";
    public static final String CLAVE_CACHE = "cache";
    public static final String CLAVE_HISTORIAL = "historial";

    public static final int LIMITE_HISTORIAL = 100;

    private ConfiguracionApi() {
    }
}
