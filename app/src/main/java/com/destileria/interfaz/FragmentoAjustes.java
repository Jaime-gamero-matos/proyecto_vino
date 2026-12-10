package com.destileria.interfaz;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.destileria.R;
import com.destileria.datos.AlmacenLecturas;
import com.destileria.datos.ClienteHomeAssistant;
import com.destileria.datos.Preferencias;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class FragmentoAjustes extends Fragment {

    private Preferencias preferencias;
    private final ClienteHomeAssistant cliente = new ClienteHomeAssistant();

    private TextInputLayout campoUrl;
    private TextInputLayout campoToken;
    private TextInputEditText textoUrl;
    private TextInputEditText textoToken;
    private TextInputEditText textoEntidadTemperatura;
    private TextInputEditText textoEntidadPh;
    private TextInputEditText textoEntidadDensidad;
    private TextInputEditText textoEntidadHumedad;
    private MaterialButton botonProbar;
    private TextView textoResultado;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, @Nullable ViewGroup contenedor,
                             @Nullable Bundle estadoGuardado) {
        return inflador.inflate(R.layout.fragment_ajustes, contenedor, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle estadoGuardado) {
        super.onViewCreated(vista, estadoGuardado);
        preferencias = new Preferencias(requireContext());

        campoUrl = vista.findViewById(R.id.campo_url);
        campoToken = vista.findViewById(R.id.campo_token);
        textoUrl = vista.findViewById(R.id.texto_url);
        textoToken = vista.findViewById(R.id.texto_token);
        textoEntidadTemperatura = vista.findViewById(R.id.texto_entidad_temperatura);
        textoEntidadPh = vista.findViewById(R.id.texto_entidad_ph);
        textoEntidadDensidad = vista.findViewById(R.id.texto_entidad_densidad);
        textoEntidadHumedad = vista.findViewById(R.id.texto_entidad_humedad);
        MaterialButton botonGuardar = vista.findViewById(R.id.boton_guardar);
        botonProbar = vista.findViewById(R.id.boton_probar);
        MaterialButton botonRestaurar = vista.findViewById(R.id.boton_restaurar);
        textoResultado = vista.findViewById(R.id.texto_resultado);

        cargarCampos();

        botonGuardar.setOnClickListener(boton -> guardar());
        botonProbar.setOnClickListener(boton -> probarConexion());
        botonRestaurar.setOnClickListener(boton -> confirmarRestaurar());
    }

    private void cargarCampos() {
        textoUrl.setText(preferencias.getUrl());
        textoToken.setText(preferencias.getToken());
        textoEntidadTemperatura.setText(preferencias.getEntidadTemperatura());
        textoEntidadPh.setText(preferencias.getEntidadPh());
        textoEntidadDensidad.setText(preferencias.getEntidadDensidad());
        textoEntidadHumedad.setText(preferencias.getEntidadHumedad());
        textoResultado.setVisibility(View.GONE);
    }

    private void guardar() {
        campoUrl.setError(null);
        campoToken.setError(null);

        String url = ClienteHomeAssistant.normalizarUrl(texto(textoUrl));
        String token = texto(textoToken);

        if (!ClienteHomeAssistant.esUrlValida(url)) {
            campoUrl.setError(getString(R.string.settings_invalid_url));
            return;
        }
        if (token.isEmpty()) {
            campoToken.setError(getString(R.string.settings_invalid_token));
            return;
        }

        preferencias.guardarConexion(url, token,
                texto(textoEntidadTemperatura),
                texto(textoEntidadPh),
                texto(textoEntidadDensidad),
                texto(textoEntidadHumedad));

        textoUrl.setText(url);
        ocultarTeclado();
        Snackbar.make(requireView(), R.string.settings_saved, Snackbar.LENGTH_SHORT).show();
    }

    private void probarConexion() {
        campoUrl.setError(null);
        campoToken.setError(null);

        final String url = ClienteHomeAssistant.normalizarUrl(texto(textoUrl));
        final String token = texto(textoToken);

        if (!ClienteHomeAssistant.esUrlValida(url)) {
            campoUrl.setError(getString(R.string.settings_invalid_url));
            return;
        }
        if (token.isEmpty()) {
            campoToken.setError(getString(R.string.settings_invalid_token));
            return;
        }

        ocultarTeclado();
        botonProbar.setEnabled(false);
        textoResultado.setVisibility(View.VISIBLE);
        textoResultado.setText(R.string.settings_testing);
        textoResultado.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_soft));
        textoResultado.setBackgroundResource(R.drawable.bg_panel_unknown);

        new Thread(() -> {
            String error = cliente.probarConexion(url, token);
            if (getActivity() == null) {
                return;
            }
            getActivity().runOnUiThread(() -> mostrarResultadoPrueba(error));
        }).start();
    }

    private void mostrarResultadoPrueba(String error) {
        if (!isAdded()) {
            return;
        }
        botonProbar.setEnabled(true);
        if (error.isEmpty()) {
            textoResultado.setText(getString(R.string.settings_test_ok));
            textoResultado.setTextColor(ContextCompat.getColor(requireContext(), R.color.ok_green));
            textoResultado.setBackgroundResource(R.drawable.bg_panel_ok);
        } else {
            textoResultado.setText(getString(R.string.settings_test_error, error));
            textoResultado.setTextColor(ContextCompat.getColor(requireContext(), R.color.alert_red));
            textoResultado.setBackgroundResource(R.drawable.bg_panel_alert);
        }
    }

    private void confirmarRestaurar() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_reset)
                .setMessage(R.string.settings_reset_confirm)
                .setNegativeButton(R.string.history_cancel, null)
                .setPositiveButton(R.string.settings_reset_ok, (dialogo, opcion) -> {
                    preferencias.restablecer();
                    AlmacenLecturas.borrarHistorial(requireContext());
                    cargarCampos();
                    Snackbar.make(requireView(), R.string.settings_reset_done,
                            Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    private static String texto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    private void ocultarTeclado() {
        InputMethodManager teclado = (InputMethodManager) requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        View enfocado = requireActivity().getCurrentFocus();
        if (teclado != null && enfocado != null) {
            teclado.hideSoftInputFromWindow(enfocado.getWindowToken(), 0);
            enfocado.clearFocus();
        }
    }
}
