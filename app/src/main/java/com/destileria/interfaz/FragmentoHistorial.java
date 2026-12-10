package com.destileria.interfaz;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.destileria.R;
import com.destileria.datos.AlmacenLecturas;
import com.destileria.modelo.Estado;
import com.destileria.modelo.EvaluadorVino;
import com.destileria.modelo.Parametro;
import com.destileria.modelo.ResumenVino;
import com.destileria.utilidades.FormatoFechas;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class FragmentoHistorial extends Fragment {

    private static final int MAX_PUNTOS_GRAFICA = 30;
    private static final int MAX_ELEMENTOS_LISTA = 60;

    private GraficaTendencia graficaTemperatura;
    private GraficaTendencia graficaPh;
    private GraficaTendencia graficaDensidad;
    private TextView textoTendenciaTemperatura;
    private TextView textoTendenciaPh;
    private TextView textoTendenciaDensidad;
    private TextView textoTendenciasVacio;
    private TextView textoContadorHistorial;
    private LinearLayout listaHistorial;
    private LinearLayout estadoVacio;
    private MaterialButton botonBorrarHistorial;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, @Nullable ViewGroup contenedor,
                             @Nullable Bundle estadoGuardado) {
        return inflador.inflate(R.layout.fragment_historial, contenedor, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle estadoGuardado) {
        super.onViewCreated(vista, estadoGuardado);
        graficaTemperatura = vista.findViewById(R.id.grafica_temperatura);
        graficaPh = vista.findViewById(R.id.grafica_ph);
        graficaDensidad = vista.findViewById(R.id.grafica_densidad);
        textoTendenciaTemperatura = vista.findViewById(R.id.texto_tendencia_temperatura);
        textoTendenciaPh = vista.findViewById(R.id.texto_tendencia_ph);
        textoTendenciaDensidad = vista.findViewById(R.id.texto_tendencia_densidad);
        textoTendenciasVacio = vista.findViewById(R.id.texto_tendencias_vacio);
        textoContadorHistorial = vista.findViewById(R.id.texto_contador_historial);
        listaHistorial = vista.findViewById(R.id.lista_historial);
        estadoVacio = vista.findViewById(R.id.estado_vacio);
        botonBorrarHistorial = vista.findViewById(R.id.boton_borrar_historial);

        botonBorrarHistorial.setOnClickListener(boton -> confirmarBorrado());
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        if (!isAdded()) {
            return;
        }
        List<ResumenVino> historial = AlmacenLecturas.cargarHistorial(requireContext());
        pintarTendencias(historial);
        pintarLista(historial);
    }

    private void pintarTendencias(List<ResumenVino> historial) {
        if (historial.size() < 2) {
            graficaTemperatura.ponerDatos(new ArrayList<>(),
                    ContextCompat.getColor(requireContext(), R.color.wine_600));
            graficaPh.ponerDatos(new ArrayList<>(),
                    ContextCompat.getColor(requireContext(), R.color.ok_green));
            graficaDensidad.ponerDatos(new ArrayList<>(),
                    ContextCompat.getColor(requireContext(), R.color.chart_density));
            textoTendenciaTemperatura.setText("—");
            textoTendenciaPh.setText("—");
            textoTendenciaDensidad.setText("—");
            textoTendenciasVacio.setVisibility(View.VISIBLE);
            return;
        }
        textoTendenciasVacio.setVisibility(View.GONE);

        int cantidad = Math.min(historial.size(), MAX_PUNTOS_GRAFICA);
        List<ResumenVino> recientes = new ArrayList<>(historial.subList(0, cantidad));

        List<Float> temperaturas = new ArrayList<>();
        List<Float> valoresPh = new ArrayList<>();
        List<Float> densidades = new ArrayList<>();
        for (int i = recientes.size() - 1; i >= 0; i--) {
            ResumenVino elemento = recientes.get(i);
            if (elemento.temperatura != null) {
                temperaturas.add(elemento.temperatura.floatValue());
            }
            if (elemento.ph != null) {
                valoresPh.add(elemento.ph.floatValue());
            }
            if (elemento.densidad != null) {
                densidades.add(elemento.densidad.floatValue());
            }
        }

        graficaTemperatura.ponerDatos(temperaturas,
                ContextCompat.getColor(requireContext(), R.color.wine_600));
        graficaPh.ponerDatos(valoresPh,
                ContextCompat.getColor(requireContext(), R.color.ok_green));
        graficaDensidad.ponerDatos(densidades,
                ContextCompat.getColor(requireContext(), R.color.chart_density));

        actualizarInfoTendencia(textoTendenciaTemperatura, temperaturas, Parametro.TEMPERATURA);
        actualizarInfoTendencia(textoTendenciaPh, valoresPh, Parametro.PH);
        actualizarInfoTendencia(textoTendenciaDensidad, densidades, Parametro.DENSIDAD);
    }

    private void actualizarInfoTendencia(TextView destino, List<Float> valores,
                                         Parametro parametro) {
        if (valores.isEmpty()) {
            destino.setText("—");
            return;
        }
        float minimo = Float.MAX_VALUE;
        float maximo = -Float.MAX_VALUE;
        for (float valor : valores) {
            minimo = Math.min(minimo, valor);
            maximo = Math.max(maximo, valor);
        }
        String texto = parametro.formatear(valores.get(valores.size() - 1))
                + " · " + parametro.formatear(minimo) + " – " + parametro.formatear(maximo);
        destino.setText(texto);
    }

    private void pintarLista(List<ResumenVino> historial) {
        listaHistorial.removeAllViews();
        boolean vacio = historial.isEmpty();
        estadoVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        botonBorrarHistorial.setVisibility(vacio ? View.GONE : View.VISIBLE);
        textoContadorHistorial.setText(vacio ? ""
                : getString(R.string.history_records_count, historial.size()));

        LayoutInflater inflador = LayoutInflater.from(requireContext());
        int limite = Math.min(historial.size(), MAX_ELEMENTOS_LISTA);
        for (int i = 0; i < limite; i++) {
            ResumenVino elemento = historial.get(i);
            View fila = inflador.inflate(R.layout.item_historial, listaHistorial, false);
            pintarElemento(fila, elemento);
            listaHistorial.addView(fila);
        }
    }

    private void pintarElemento(View fila, ResumenVino elemento) {
        TextView fecha = fila.findViewById(R.id.fecha);
        TextView temperatura = fila.findViewById(R.id.temperatura);
        TextView ph = fila.findViewById(R.id.ph);
        TextView densidad = fila.findViewById(R.id.densidad);
        TextView estado = fila.findViewById(R.id.estado);
        View punto = fila.findViewById(R.id.punto);

        fecha.setText(FormatoFechas.diaYHora(elemento.guardadoEn));
        temperatura.setText(elemento.temperatura == null ? "—"
                : Parametro.TEMPERATURA.formatear(elemento.temperatura) + " °C");
        ph.setText(elemento.ph == null ? "—" : Parametro.PH.formatear(elemento.ph));
        densidad.setText(elemento.densidad == null ? "—"
                : Parametro.DENSIDAD.formatear(elemento.densidad) + " g/L");

        Estado general = EvaluadorVino.estadoGeneral(elemento);
        int color = ContextCompat.getColor(requireContext(), general.colorTexto);
        estado.setText(general.nombre);
        estado.setTextColor(color);
        punto.setBackgroundResource(fondoPunto(general));
    }

    private int fondoPunto(Estado estado) {
        if (estado == Estado.CORRECTO) {
            return R.drawable.bg_dot_green;
        }
        if (estado == Estado.AVISO) {
            return R.drawable.bg_dot_amber;
        }
        if (estado == Estado.ALERTA) {
            return R.drawable.bg_dot_red;
        }
        return R.drawable.bg_dot_gray;
    }

    private void confirmarBorrado() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.history_clear_confirm_title)
                .setMessage(R.string.history_clear_confirm_text)
                .setNegativeButton(R.string.history_cancel, null)
                .setPositiveButton(R.string.history_delete, (dialogo, opcion) -> {
                    AlmacenLecturas.borrarHistorial(requireContext());
                    cargar();
                    Snackbar.make(requireView(), R.string.history_cleared, Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }
}
