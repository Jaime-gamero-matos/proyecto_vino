package com.destileria.datos;

import com.destileria.modelo.Lectura;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ClienteHomeAssistant {

    private final OkHttpClient cliente = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build();

    public Lectura pedirEstado(String url, String token, String entidad, String nombre,
                               String unidad, int decimales) {
        String urlBase = normalizarUrl(url);
        if (!esUrlValida(urlBase)) {
            return Lectura.error(entidad, nombre, unidad, "La URL del servidor no es válida", decimales);
        }
        if (token == null || token.trim().isEmpty()) {
            return Lectura.error(entidad, nombre, unidad, "Falta el token de acceso", decimales);
        }
        if (entidad == null || !entidad.trim().matches("[A-Za-z0-9_]+\\.[A-Za-z0-9_]+")) {
            return Lectura.error(entidad == null ? "" : entidad, nombre, unidad,
                    "El ID de la entidad no es válido", decimales);
        }

        Request peticion = new Request.Builder()
                .url(urlBase + "/api/states/" + entidad.trim())
                .header("Authorization", "Bearer " + token.trim())
                .build();

        try (Response respuesta = cliente.newCall(peticion).execute()) {
            String cuerpo = respuesta.body() == null ? "" : respuesta.body().string();
            if (!respuesta.isSuccessful()) {
                return Lectura.error(entidad, nombre, unidad,
                        mensajeError(respuesta.code()), decimales);
            }
            return leerEstado(cuerpo, entidad, nombre, unidad, decimales);
        } catch (Exception e) {
            return Lectura.error(entidad, nombre, unidad, "Error de red: " + e.getMessage(), decimales);
        }
    }

    public String probarConexion(String url, String token) {
        String urlBase = normalizarUrl(url);
        if (!esUrlValida(urlBase)) {
            return "La URL del servidor no es válida";
        }
        if (token == null || token.trim().isEmpty()) {
            return "Falta el token de acceso";
        }

        Request peticion = new Request.Builder()
                .url(urlBase + "/api/")
                .header("Authorization", "Bearer " + token.trim())
                .build();

        try (Response respuesta = cliente.newCall(peticion).execute()) {
            if (respuesta.isSuccessful()) {
                return "";
            }
            return mensajeError(respuesta.code());
        } catch (Exception e) {
            return "Error de red: " + e.getMessage();
        }
    }

    private Lectura leerEstado(String cuerpo, String entidad, String nombre, String unidad,
                               int decimales) {
        try {
            JSONObject datos = new JSONObject(cuerpo);
            String estado = datos.optString("state", "").trim();

            JSONObject atributos = datos.optJSONObject("attributes");
            if (atributos != null) {
                String unidadApi = atributos.optString("unit_of_measurement", "");
                if (!unidadApi.trim().isEmpty()) {
                    unidad = unidadApi;
                }
            }

            if (estado.isEmpty() || "unavailable".equalsIgnoreCase(estado)
                    || "unknown".equalsIgnoreCase(estado)) {
                return Lectura.error(entidad, nombre, unidad, "Sensor no disponible", decimales);
            }

            double valor = Double.parseDouble(estado.replace(',', '.'));
            long fecha = leerFecha(datos.optString("last_updated", ""));
            return Lectura.de(entidad, nombre, unidad, valor, fecha, decimales);
        } catch (Exception e) {
            return Lectura.error(entidad, nombre, unidad,
                    "Respuesta no válida del servidor", decimales);
        }
    }

    public static String normalizarUrl(String url) {
        String valor = url == null ? "" : url.trim();
        if (valor.isEmpty()) {
            return "";
        }
        if (!valor.startsWith("http://") && !valor.startsWith("https://")) {
            valor = "http://" + valor;
        }
        while (valor.endsWith("/")) {
            valor = valor.substring(0, valor.length() - 1);
        }
        return valor;
    }

    public static boolean esUrlValida(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        android.net.Uri direccion = android.net.Uri.parse(url);
        String esquema = direccion.getScheme();
        return direccion.getHost() != null
                && ("http".equals(esquema) || "https".equals(esquema));
    }

    private static long leerFecha(String texto) {
        if (texto == null || texto.length() < 19) {
            return 0L;
        }
        try {
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            formato.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date fecha = formato.parse(texto.substring(0, 19));
            return fecha == null ? 0L : fecha.getTime();
        } catch (Exception e) {
            return 0L;
        }
    }

    private static String mensajeError(int codigo) {
        if (codigo == 401) {
            return "Token no válido o caducado (HTTP 401)";
        }
        if (codigo == 403) {
            return "El token no tiene permisos (HTTP 403)";
        }
        if (codigo == 404) {
            return "Entidad no encontrada (HTTP 404)";
        }
        return "El servidor respondió HTTP " + codigo;
    }
}
