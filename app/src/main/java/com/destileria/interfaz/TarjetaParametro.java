package com.destileria.interfaz;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.destileria.R;
import com.destileria.modelo.Estado;
import com.destileria.modelo.Lectura;
import com.destileria.modelo.Parametro;
import com.google.android.material.card.MaterialCardView;

public class TarjetaParametro extends MaterialCardView {

    private ImageView icono;
    private ImageView iconoEstado;
    private TextView titulo;
    private TextView valor;
    private TextView unidad;
    private TextView etiquetaRango;
    private TextView textoEstado;
    private TextView etiquetaEstimada;
    private View etiquetaEstado;

    public TarjetaParametro(Context contexto) {
        super(contexto);
        iniciar();
    }

    public TarjetaParametro(Context contexto, AttributeSet atributos) {
        super(contexto, atributos);
        iniciar();
    }

    public TarjetaParametro(Context contexto, AttributeSet atributos, int estilo) {
        super(contexto, atributos, estilo);
        iniciar();
    }

    private void iniciar() {
        setCardBackgroundColor(ContextCompat.getColor(getContext(), R.color.white));
        setRadius(dp(18));
        setCardElevation(dp(1));
        setStrokeColor(ContextCompat.getColor(getContext(), R.color.sand));
        setStrokeWidth((int) dp(1));
        setUseCompatPadding(false);
        setPreventCornerOverlap(true);

        LayoutInflater.from(getContext()).inflate(R.layout.vista_tarjeta_parametro, this, true);

        icono = findViewById(R.id.icono);
        iconoEstado = findViewById(R.id.icono_estado);
        titulo = findViewById(R.id.titulo);
        valor = findViewById(R.id.valor);
        unidad = findViewById(R.id.unidad);
        etiquetaRango = findViewById(R.id.etiqueta_rango);
        textoEstado = findViewById(R.id.texto_estado);
        etiquetaEstimada = findViewById(R.id.etiqueta_estimada);
        etiquetaEstado = findViewById(R.id.etiqueta_estado);
    }

    public void mostrar(Parametro parametro, Lectura lectura, Estado estado) {
        Context contexto = getContext();
        icono.setImageResource(parametro.icono);
        icono.setColorFilter(ContextCompat.getColor(contexto, R.color.wine_600));

        titulo.setText(parametro.titulo);

        boolean hayValor = lectura != null && lectura.tieneValor();
        String textoUnidad = hayValor && lectura.unidad != null && !lectura.unidad.trim().isEmpty()
                ? lectura.unidad
                : contexto.getString(parametro.unidad);

        valor.setText(hayValor ? parametro.formatear(lectura.valor) : "—");
        if (textoUnidad == null || textoUnidad.trim().isEmpty()) {
            unidad.setVisibility(GONE);
        } else {
            unidad.setVisibility(VISIBLE);
            unidad.setText(textoUnidad);
        }

        etiquetaEstimada.setVisibility(hayValor && lectura.estimada ? VISIBLE : GONE);
        etiquetaRango.setText(parametro.rango);

        int color = ContextCompat.getColor(contexto, estado.colorTexto);
        etiquetaEstado.setBackgroundResource(estado.fondo);
        iconoEstado.setImageResource(estado.icono);
        ImageViewCompat.setImageTintList(iconoEstado, ColorStateList.valueOf(color));
        textoEstado.setText(estado.nombre);
        textoEstado.setTextColor(color);
    }

    private float dp(float valor) {
        return valor * getResources().getDisplayMetrics().density;
    }
}
