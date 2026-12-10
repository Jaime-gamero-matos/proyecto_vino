package com.destileria.datos;

import android.content.Context;
import android.content.SharedPreferences;

import com.destileria.modelo.ResumenVino;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AlmacenLecturas {

    public static void guardarCache(Context contexto, ResumenVino resumen) {
        preferencias(contexto).edit()
                .putString(ConfiguracionApi.CLAVE_CACHE, resumen.aJson().toString())
                .apply();
    }

    public static ResumenVino cargarCache(Context contexto) {
        String datos = preferencias(contexto).getString(ConfiguracionApi.CLAVE_CACHE, null);
        if (datos == null) {
            return null;
        }
        try {
            return ResumenVino.desdeJson(new JSONObject(datos));
        } catch (Exception e) {
            return null;
        }
    }

    public static void anadirHistorial(Context contexto, ResumenVino resumen) {
        List<ResumenVino> historial = cargarHistorial(contexto);
        historial.add(0, resumen);
        while (historial.size() > ConfiguracionApi.LIMITE_HISTORIAL) {
            historial.remove(historial.size() - 1);
        }

        JSONArray lista = new JSONArray();
        for (ResumenVino elemento : historial) {
            lista.put(elemento.aJson());
        }
        preferencias(contexto).edit()
                .putString(ConfiguracionApi.CLAVE_HISTORIAL, lista.toString())
                .apply();
    }

    public static List<ResumenVino> cargarHistorial(Context contexto) {
        List<ResumenVino> historial = new ArrayList<>();
        String datos = preferencias(contexto).getString(ConfiguracionApi.CLAVE_HISTORIAL, null);
        if (datos == null) {
            return historial;
        }
        try {
            JSONArray lista = new JSONArray(datos);
            for (int i = 0; i < lista.length(); i++) {
                JSONObject elemento = lista.optJSONObject(i);
                if (elemento != null) {
                    historial.add(ResumenVino.desdeJson(elemento));
                }
            }
        } catch (Exception e) {
            historial.clear();
        }
        return historial;
    }

    public static void borrarHistorial(Context contexto) {
        preferencias(contexto).edit().remove(ConfiguracionApi.CLAVE_HISTORIAL).apply();
    }

    private static SharedPreferences preferencias(Context contexto) {
        return contexto.getSharedPreferences(
                ConfiguracionApi.ARCHIVO_PREFERENCIAS, Context.MODE_PRIVATE);
    }
}
