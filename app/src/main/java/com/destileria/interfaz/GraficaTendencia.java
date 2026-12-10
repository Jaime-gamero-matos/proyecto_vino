package com.destileria.interfaz;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.destileria.R;

import java.util.ArrayList;
import java.util.List;

public class GraficaTendencia extends View {

    private final Paint pinturaLinea = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaRelleno = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaRejilla = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaPunto = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path trazoLinea = new Path();
    private final Path trazoRelleno = new Path();

    private final List<Float> valores = new ArrayList<>();
    private int colorPrincipal;

    public GraficaTendencia(Context contexto) {
        super(contexto);
        iniciar();
    }

    public GraficaTendencia(Context contexto, @Nullable AttributeSet atributos) {
        super(contexto, atributos);
        iniciar();
    }

    public GraficaTendencia(Context contexto, @Nullable AttributeSet atributos, int estilo) {
        super(contexto, atributos, estilo);
        iniciar();
    }

    private void iniciar() {
        colorPrincipal = ContextCompat.getColor(getContext(), R.color.wine_600);
        pinturaLinea.setStyle(Paint.Style.STROKE);
        pinturaLinea.setStrokeWidth(dp(2f));
        pinturaLinea.setStrokeCap(Paint.Cap.ROUND);
        pinturaLinea.setStrokeJoin(Paint.Join.ROUND);
        pinturaRelleno.setStyle(Paint.Style.FILL);
        pinturaRejilla.setStyle(Paint.Style.STROKE);
        pinturaRejilla.setStrokeWidth(dp(1f));
        pinturaRejilla.setColor(ContextCompat.getColor(getContext(), R.color.sand));
        pinturaPunto.setStyle(Paint.Style.FILL);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void ponerDatos(@NonNull List<Float> nuevos, @ColorInt int color) {
        valores.clear();
        valores.addAll(nuevos);
        colorPrincipal = color;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas lienzo) {
        super.onDraw(lienzo);
        int ancho = getWidth();
        int alto = getHeight();
        if (ancho <= 0 || alto <= 0) {
            return;
        }

        float izquierda = dp(2f);
        float derecha = ancho - dp(6f);
        float arriba = dp(8f);
        float abajo = alto - dp(8f);

        for (int i = 0; i < 3; i++) {
            float y = arriba + (abajo - arriba) * i / 2f;
            lienzo.drawLine(izquierda, y, derecha, y, pinturaRejilla);
        }

        if (valores.size() < 2) {
            return;
        }

        float minimo = Float.MAX_VALUE;
        float maximo = -Float.MAX_VALUE;
        for (Float valor : valores) {
            if (valor == null || valor.isNaN()) {
                continue;
            }
            minimo = Math.min(minimo, valor);
            maximo = Math.max(maximo, valor);
        }
        if (minimo == Float.MAX_VALUE) {
            return;
        }
        if (maximo - minimo < 0.0001f) {
            maximo = minimo + 1f;
        }

        trazoLinea.reset();
        trazoRelleno.reset();
        float pasoX = (derecha - izquierda) / (valores.size() - 1);

        for (int i = 0; i < valores.size(); i++) {
            float valor = valores.get(i);
            float x = izquierda + pasoX * i;
            float y = abajo - ((valor - minimo) / (maximo - minimo)) * (abajo - arriba);
            if (i == 0) {
                trazoLinea.moveTo(x, y);
                trazoRelleno.moveTo(x, abajo);
                trazoRelleno.lineTo(x, y);
            } else {
                trazoLinea.lineTo(x, y);
                trazoRelleno.lineTo(x, y);
            }
        }

        float ultimaX = izquierda + pasoX * (valores.size() - 1);
        trazoRelleno.lineTo(ultimaX, abajo);
        trazoRelleno.close();

        pinturaRelleno.setShader(new LinearGradient(0f, arriba, 0f, abajo,
                conTransparencia(colorPrincipal, 70), conTransparencia(colorPrincipal, 0),
                Shader.TileMode.CLAMP));
        lienzo.drawPath(trazoRelleno, pinturaRelleno);

        pinturaLinea.setColor(colorPrincipal);
        lienzo.drawPath(trazoLinea, pinturaLinea);

        float ultimoValor = valores.get(valores.size() - 1);
        float ultimaY = abajo - ((ultimoValor - minimo) / (maximo - minimo)) * (abajo - arriba);
        pinturaPunto.setColor(colorPrincipal);
        lienzo.drawCircle(ultimaX, ultimaY, dp(3f), pinturaPunto);
        pinturaPunto.setColor(Color.WHITE);
        lienzo.drawCircle(ultimaX, ultimaY, dp(1.2f), pinturaPunto);
    }

    private static int conTransparencia(int color, int alfa) {
        return Color.argb(alfa, Color.red(color), Color.green(color), Color.blue(color));
    }

    private float dp(float valor) {
        return valor * getResources().getDisplayMetrics().density;
    }
}
