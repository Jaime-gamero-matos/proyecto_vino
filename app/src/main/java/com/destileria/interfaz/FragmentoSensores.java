package com.destileria.interfaz;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.destileria.R;
import com.destileria.datos.AlmacenLecturas;
import com.destileria.datos.ClienteHomeAssistant;
import com.destileria.datos.Preferencias;
import com.destileria.modelo.Estado;
import com.destileria.modelo.EvaluadorVino;
import com.destileria.modelo.Lectura;
import com.destileria.modelo.Parametro;
import com.destileria.modelo.ResumenVino;
import com.destileria.utilidades.FormatoFechas;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

public class FragmentoSensores extends Fragment {

    private Preferencias preferencias;
    private final ClienteHomeAssistant cliente = new ClienteHomeAssistant();

    private TarjetaParametro tarjetaTemperatura;
    private TarjetaParametro tarjetaPh;
    private TarjetaParametro tarjetaDensidad;
    private TextView textoConexion;
    private TextView textoUltimaLectura;
    private TextView textoHumedad;
    private TextView tituloPanel;
    private TextView resumenPanel;
    private TextView consejosPanel;
    private TextView textoPie;
    private View puntoUltimaLectura;
    private View panelRecomendacion;
    private ImageView iconoPanel;
    private LinearLayout pastillaHumedad;
    private MaterialButton botonActualizar;
    private SwipeRefreshLayout refrescar;

    private ResumenVino resumenActual = new ResumenVino();
    private boolean modoDemo;
    private boolean cargando;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, @Nullable ViewGroup contenedor,
                             @Nullable Bundle estadoGuardado) {
        return inflador.inflate(R.layout.fragment_sensores, contenedor, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle estadoGuardado) {
        super.onViewCreated(vista, estadoGuardado);
        preferencias = new Preferencias(requireContext());

        tarjetaTemperatura = vista.findViewById(R.id.tarjeta_temperatura);
        tarjetaPh = vista.findViewById(R.id.tarjeta_ph);
        tarjetaDensidad = vista.findViewById(R.id.tarjeta_densidad);
        textoConexion = vista.findViewById(R.id.texto_conexion);
        textoUltimaLectura = vista.findViewById(R.id.texto_ultima_lectura);
        textoHumedad = vista.findViewById(R.id.texto_humedad);
        tituloPanel = vista.findViewById(R.id.titulo_panel);
        resumenPanel = vista.findViewById(R.id.resumen_panel);
        consejosPanel = vista.findViewById(R.id.consejos_panel);
        textoPie = vista.findViewById(R.id.texto_pie);
        puntoUltimaLectura = vista.findViewById(R.id.punto_ultima_lectura);
        panelRecomendacion = vista.findViewById(R.id.panel_recomendacion);
        iconoPanel = vista.findViewById(R.id.icono_panel);
        pastillaHumedad = vista.findViewById(R.id.pastilla_humedad);
        botonActualizar = vista.findViewById(R.id.boton_actualizar);
        refrescar = vista.findViewById(R.id.refrescar);

        refrescar.setColorSchemeResources(R.color.wine_700, R.color.ok_green);
        refrescar.setProgressBackgroundColorSchemeResource(R.color.white);
        refrescar.setOnRefreshListener(() -> actualizar(true));
        botonActualizar.setOnClickListener(boton -> actualizar(true));

        ResumenVino cache = AlmacenLecturas.cargarCache(requireContext());
        if (cache != null && !cache.estaVacio()) {
            resumenActual = cache;
            pintar(cache);
            ponerConexion(getString(R.string.connection_cached), R.color.warn_amber,
                    R.drawable.bg_dot_amber);
            textoUltimaLectura.setText(getString(R.string.last_reading_cached,
                    FormatoFechas.haceTiempo(horaDe(cache))));
        } else {
            pintar(resumenActual);
            ponerConexion(getString(R.string.sensor_connecting), R.color.warn_amber,
                    R.drawable.bg_dot_amber);
            textoUltimaLectura.setText(R.string.last_reading_never);
        }

        actualizar(false);
    }

    private void actualizar(boolean avisar) {
        if (!isAdded() || cargando) {
            return;
        }
        cargando = true;
        mostrarCargando(true, avisar);
        ponerConexion(getString(R.string.sensor_connecting), R.color.warn_amber,
                R.drawable.bg_dot_amber);

        final String url = preferencias.getUrl();
        final String token = preferencias.getToken();
        final String entidadTemperatura = preferencias.getEntidadTemperatura();
        final String entidadPh = preferencias.getEntidadPh();
        final String entidadDensidad = preferencias.getEntidadDensidad();
        final String entidadHumedad = preferencias.getEntidadHumedad();

        final String etiquetaTemperatura = getString(R.string.param_temperature);
        final String etiquetaPh = getString(R.string.param_ph);
        final String etiquetaDensidad = getString(R.string.param_density);
        final String etiquetaHumedad = getString(R.string.humidity_label);
        final String unidadTemperatura = getString(R.string.unit_celsius);
        final String unidadPh = getString(R.string.unit_ph);
        final String unidadDensidad = getString(R.string.unit_density);

        new Thread(() -> {
            ResumenVino nuevo = new ResumenVino();
            String error = "";

            Lectura temperatura = cliente.pedirEstado(url, token, entidadTemperatura,
                    etiquetaTemperatura, unidadTemperatura, Parametro.TEMPERATURA.decimales);
            if (temperatura.tieneValor()) {
                nuevo.aplicar(Parametro.TEMPERATURA, temperatura);
            } else {
                error = temperatura.error;
            }

            Lectura ph = cliente.pedirEstado(url, token, entidadPh, etiquetaPh, unidadPh,
                    Parametro.PH.decimales);
            if (ph.tieneValor()) {
                nuevo.aplicar(Parametro.PH, ph);
            } else if (error.isEmpty()) {
                error = ph.error;
            }

            if (!entidadHumedad.trim().isEmpty()) {
                Lectura humedad = cliente.pedirEstado(url, token, entidadHumedad,
                        etiquetaHumedad, "%", 1);
                if (humedad.tieneValor()) {
                    nuevo.humedad = humedad.valor;
                    nuevo.humedadEn = humedad.actualizadoEn;
                }
            }

            if (entidadDensidad.trim().isEmpty()) {
                if (nuevo.temperatura != null) {
                    nuevo.densidad = EvaluadorVino.estimarDensidad(nuevo.temperatura);
                    nuevo.densidadEn = nuevo.temperaturaEn;
                    nuevo.densidadEstimada = true;
                }
            } else {
                Lectura densidad = cliente.pedirEstado(url, token, entidadDensidad,
                        etiquetaDensidad, unidadDensidad, Parametro.DENSIDAD.decimales);
                if (densidad.tieneValor()) {
                    nuevo.aplicar(Parametro.DENSIDAD, densidad);
                } else if (error.isEmpty()) {
                    error = densidad.error;
                }
            }

            final String mensajeError = error;
            if (getActivity() == null) {
                return;
            }
            getActivity().runOnUiThread(() -> terminarActualizacion(nuevo, mensajeError, avisar));
        }).start();
    }

    private void terminarActualizacion(ResumenVino nuevo, String mensajeError, boolean avisar) {
        if (!isAdded()) {
            return;
        }
        cargando = false;
        mostrarCargando(false, avisar);

        boolean hayDatos = nuevo.temperatura != null || nuevo.ph != null || nuevo.densidad != null;
        if (!hayDatos) {
            if (!resumenActual.estaVacio() && !modoDemo) {
                pintar(resumenActual);
                ponerConexion(getString(R.string.sensor_offline), R.color.alert_red,
                        R.drawable.bg_dot_red);
                textoUltimaLectura.setText(getString(R.string.last_reading_cached,
                        FormatoFechas.haceTiempo(horaDe(resumenActual))));
            } else {
                mostrarDemo();
            }
            if (avisar && !mensajeError.isEmpty()) {
                Snackbar.make(requireView(), getString(R.string.read_error_detail, mensajeError),
                        Snackbar.LENGTH_LONG).show();
            }
            return;
        }

        modoDemo = false;
        resumenActual = nuevo;
        AlmacenLecturas.guardarCache(requireContext(), nuevo);
        AlmacenLecturas.anadirHistorial(requireContext(), nuevo);
        pintar(nuevo);

        if (mensajeError.isEmpty()) {
            ponerConexion(getString(R.string.sensor_connected), R.color.ok_green,
                    R.drawable.bg_dot_green);
            if (avisar) {
                Snackbar.make(requireView(), R.string.refresh_ok, Snackbar.LENGTH_SHORT).show();
            }
        } else {
            ponerConexion(getString(R.string.connection_partial), R.color.warn_amber,
                    R.drawable.bg_dot_amber);
            if (avisar) {
                Snackbar.make(requireView(), getString(R.string.read_partial_detail, mensajeError),
                        Snackbar.LENGTH_LONG).show();
            }
        }
    }

    private void mostrarDemo() {
        ResumenVino demo = new ResumenVino();
        demo.temperatura = 15.0;
        demo.ph = 3.55;
        demo.densidad = 994.0;
        demo.densidadEstimada = true;
        demo.humedad = 81.4;
        demo.guardadoEn = 0L;
        resumenActual = demo;
        modoDemo = true;
        pintar(demo);
        ponerConexion(getString(R.string.connection_demo), R.color.warn_amber,
                R.drawable.bg_dot_amber);
        textoUltimaLectura.setText(R.string.last_reading_demo);
    }

    private void pintar(ResumenVino resumen) {
        pintarTarjeta(tarjetaTemperatura, Parametro.TEMPERATURA, resumen);
        pintarTarjeta(tarjetaPh, Parametro.PH, resumen);
        pintarTarjeta(tarjetaDensidad, Parametro.DENSIDAD, resumen);

        EvaluadorVino.Recomendacion recomendacion = EvaluadorVino.recomendar(resumen);
        pintarRecomendacion(recomendacion);

        long ultima = resumen.ultimaLectura();
        if (ultima > 0) {
            textoUltimaLectura.setText(getString(R.string.last_reading, FormatoFechas.haceTiempo(ultima)));
        }

        if (resumen.humedad != null) {
            String valor = String.format(Locale.US, "%.1f", resumen.humedad) + " %";
            textoHumedad.setText(getString(R.string.humidity_short, valor));
            pastillaHumedad.setVisibility(View.VISIBLE);
        } else {
            pastillaHumedad.setVisibility(View.GONE);
        }

        textoPie.setText(getString(R.string.api_footer, mostrarHost(preferencias.getUrl())));
    }

    private void pintarTarjeta(TarjetaParametro tarjeta, Parametro parametro, ResumenVino resumen) {
        Double valor = resumen.valorDe(parametro);
        Estado estado = EvaluadorVino.evaluar(parametro, valor);
        Lectura lectura;

        if (valor == null) {
            lectura = Lectura.error("", getString(parametro.titulo), getString(parametro.unidad),
                    getString(R.string.error_unavailable), parametro.decimales);
        } else if (parametro == Parametro.DENSIDAD && resumen.densidadEstimada) {
            lectura = Lectura.estimada(getString(parametro.titulo), getString(parametro.unidad),
                    valor, resumen.densidadEn, parametro.decimales);
        } else {
            lectura = Lectura.de("", getString(parametro.titulo), getString(parametro.unidad),
                    valor, resumen.horaDe(parametro), parametro.decimales);
        }
        tarjeta.mostrar(parametro, lectura, estado);
    }

    private void pintarRecomendacion(EvaluadorVino.Recomendacion recomendacion) {
        int color = ContextCompat.getColor(requireContext(), recomendacion.estado.colorTexto);
        int fondo;
        if (recomendacion.estado == Estado.CORRECTO) {
            fondo = R.drawable.bg_panel_ok;
        } else if (recomendacion.estado == Estado.AVISO) {
            fondo = R.drawable.bg_panel_warn;
        } else if (recomendacion.estado == Estado.ALERTA) {
            fondo = R.drawable.bg_panel_alert;
        } else {
            fondo = R.drawable.bg_panel_unknown;
        }

        panelRecomendacion.setBackgroundResource(fondo);
        iconoPanel.setImageResource(recomendacion.estado == Estado.CORRECTO
                ? R.drawable.ic_leaf : recomendacion.estado.icono);
        iconoPanel.setColorFilter(color);
        tituloPanel.setTextColor(color);
        resumenPanel.setTextColor(color);
        consejosPanel.setTextColor(color);
        resumenPanel.setText(recomendacion.texto);
        consejosPanel.setText("• " + TextUtils.join("\n• ", recomendacion.consejos));
    }

    private void ponerConexion(String texto, int color, int punto) {
        textoConexion.setText(texto);
        textoConexion.setTextColor(ContextCompat.getColor(requireContext(), color));
        puntoUltimaLectura.setBackgroundResource(punto);
    }

    private void mostrarCargando(boolean mostrar, boolean indicador) {
        botonActualizar.setEnabled(!mostrar);
        botonActualizar.setText(mostrar ? R.string.refreshing : R.string.refresh_api);
        if (indicador) {
            refrescar.setRefreshing(mostrar);
        }
    }

    private long horaDe(ResumenVino resumen) {
        long ultima = resumen.ultimaLectura();
        return ultima > 0 ? ultima : resumen.guardadoEn;
    }

    private String mostrarHost(String url) {
        String normalizada = ClienteHomeAssistant.normalizarUrl(url);
        return normalizada.replaceFirst("^https?://", "");
    }
}
