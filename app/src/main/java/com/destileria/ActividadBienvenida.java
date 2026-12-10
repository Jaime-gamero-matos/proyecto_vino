package com.destileria;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class ActividadBienvenida extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        EdgeToEdge.enable(this);
        super.onCreate(estadoGuardado);
        setContentView(R.layout.activity_bienvenida);

        View raiz = findViewById(R.id.raiz_bienvenida);
        View bloqueInferior = findViewById(R.id.bloque_inferior);
        View logo = findViewById(R.id.anillo_logo);
        TextView textoSuperior = findViewById(R.id.texto_superior);
        TextView titulo = findViewById(R.id.titulo);
        TextView subtitulo = findViewById(R.id.subtitulo);
        View separador = findViewById(R.id.separador);
        MaterialButton botonComenzar = findViewById(R.id.boton_comenzar);

        WindowCompat.getInsetsController(getWindow(), raiz).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), raiz).setAppearanceLightNavigationBars(false);

        final int rellenoInferior = bloqueInferior.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (vista, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            bloqueInferior.setPadding(bloqueInferior.getPaddingLeft(),
                    bloqueInferior.getPaddingTop(), bloqueInferior.getPaddingRight(),
                    rellenoInferior + barras.bottom);
            return insets;
        });

        logo.setAlpha(0f);
        logo.setScaleX(0.82f);
        logo.setScaleY(0.82f);
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(700L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        animarEntrada(textoSuperior, 0f, 120L);
        animarEntrada(titulo, 18f, 180L);
        animarEntrada(subtitulo, 12f, 320L);
        separador.setAlpha(0f);
        separador.animate().alpha(1f).setStartDelay(380L).setDuration(500L).start();
        bloqueInferior.setAlpha(0f);
        bloqueInferior.animate().alpha(1f).setStartDelay(500L).setDuration(600L).start();

        botonComenzar.setOnClickListener(vista -> {
            startActivity(new Intent(this, ActividadPrincipal.class));
            finish();
        });
    }

    private void animarEntrada(View vista, float desplazamiento, long retraso) {
        vista.setAlpha(0f);
        vista.setTranslationY(dp(desplazamiento));
        vista.animate().alpha(1f).translationY(0f)
                .setStartDelay(retraso)
                .setDuration(600L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private float dp(float valor) {
        return valor * getResources().getDisplayMetrics().density;
    }
}
