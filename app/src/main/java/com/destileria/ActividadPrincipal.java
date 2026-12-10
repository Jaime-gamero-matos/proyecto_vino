package com.destileria;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.destileria.interfaz.FragmentoAjustes;
import com.destileria.interfaz.FragmentoHistorial;
import com.destileria.interfaz.FragmentoSensores;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ActividadPrincipal extends AppCompatActivity {

    private BottomNavigationView navegacion;

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        EdgeToEdge.enable(this);
        super.onCreate(estadoGuardado);
        setContentView(R.layout.activity_principal);

        View raiz = findViewById(R.id.raiz_principal);
        View espacioBarraEstado = findViewById(R.id.espacio_barra_estado);
        navegacion = findViewById(R.id.navegacion_inferior);

        final int rellenoInferior = navegacion.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (vista, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            espacioBarraEstado.getLayoutParams().height = barras.top;
            espacioBarraEstado.requestLayout();
            navegacion.setPadding(navegacion.getPaddingLeft(), navegacion.getPaddingTop(),
                    navegacion.getPaddingRight(), rellenoInferior + barras.bottom);
            return insets;
        });

        WindowCompat.getInsetsController(getWindow(), raiz).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), raiz).setAppearanceLightNavigationBars(true);

        navegacion.setOnItemSelectedListener(elemento -> {
            mostrarPestana(elemento.getItemId());
            return true;
        });

        if (estadoGuardado == null) {
            mostrarPestana(R.id.nav_sensores);
        }
    }

    private void mostrarPestana(int identificador) {
        Fragment fragmento;
        if (identificador == R.id.nav_historial) {
            fragmento = new FragmentoHistorial();
        } else if (identificador == R.id.nav_ajustes) {
            fragmento = new FragmentoAjustes();
        } else {
            fragmento = new FragmentoSensores();
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.contenedor_fragmentos, fragmento)
                .commit();
    }
}
