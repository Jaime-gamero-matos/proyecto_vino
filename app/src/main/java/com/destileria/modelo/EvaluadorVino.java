package com.destileria.modelo;

import java.util.ArrayList;
import java.util.List;

public class EvaluadorVino {

    public static Estado evaluar(Parametro parametro, Double valor) {
        if (valor == null || valor.isNaN() || valor.isInfinite()) {
            return Estado.SIN_DATOS;
        }
        if (valor >= parametro.idealMinimo && valor <= parametro.idealMaximo) {
            return Estado.CORRECTO;
        }
        if (valor >= parametro.avisoMinimo && valor <= parametro.avisoMaximo) {
            return Estado.AVISO;
        }
        return Estado.ALERTA;
    }

    public static Estado evaluar(ResumenVino resumen, Parametro parametro) {
        return evaluar(parametro, resumen.valorDe(parametro));
    }

    public static Estado estadoGeneral(ResumenVino resumen) {
        Estado temperatura = evaluar(resumen, Parametro.TEMPERATURA);
        Estado ph = evaluar(resumen, Parametro.PH);
        Estado densidad = evaluar(resumen, Parametro.DENSIDAD);

        if (temperatura == Estado.ALERTA || ph == Estado.ALERTA || densidad == Estado.ALERTA) {
            return Estado.ALERTA;
        }
        if (temperatura == Estado.AVISO || ph == Estado.AVISO || densidad == Estado.AVISO) {
            return Estado.AVISO;
        }
        if (temperatura == Estado.CORRECTO || ph == Estado.CORRECTO || densidad == Estado.CORRECTO) {
            return Estado.CORRECTO;
        }
        return Estado.SIN_DATOS;
    }

    public static double estimarDensidad(double temperatura) {
        double densidad = 994.0 - (temperatura - 15.0) * 0.25;
        densidad = Math.max(985.0, Math.min(1005.0, densidad));
        return Math.round(densidad);
    }

    public static String consejo(Parametro parametro, double valor) {
        if (parametro == Parametro.TEMPERATURA) {
            if (valor > 17.0) {
                return "Temperatura alta: activa ventilación natural nocturna en la bodega; "
                        + "si supera 20 °C, usa refrigeración eficiente solo lo imprescindible.";
            }
            return "Temperatura baja: aísla la barrica y aprovecha el calor de la nave; "
                    + "evita calefactores eléctricos.";
        }
        if (parametro == Parametro.PH) {
            if (valor > 3.60) {
                return "pH elevado: corrige con ácido tartárico y revisa la limpieza; "
                        + "evita un exceso de sulfitos.";
            }
            return "pH bajo: valora un coupage con un vino menos ácido y controla la temperatura "
                    + "de fermentación.";
        }
        if (parametro == Parametro.DENSIDAD) {
            if (valor > 996.0) {
                return "Densidad alta: remueve las lías y comprueba que la fermentación no se ha estancado.";
            }
            return "Densidad baja: revisa aportes de agua o una sobreextracción y ajusta el proceso.";
        }
        return "";
    }

    public static Recomendacion recomendar(ResumenVino resumen) {
        Estado temperatura = evaluar(resumen, Parametro.TEMPERATURA);
        Estado ph = evaluar(resumen, Parametro.PH);
        Estado densidad = evaluar(resumen, Parametro.DENSIDAD);
        Estado general = estadoGeneral(resumen);

        List<String> consejos = new ArrayList<>();
        String texto;

        if (general == Estado.SIN_DATOS) {
            texto = "Todavía no hay datos suficientes para valorar la barrica.";
            consejos.add("Actualiza los datos cuando el servidor esté disponible.");
            consejos.add("Revisa la URL, el token y las entidades en Ajustes API.");
        } else if (general == Estado.CORRECTO) {
            texto = "Todos los parámetros están en su rango óptimo.";
            consejos.add("Si la temperatura supera 17 °C, activa ventilación natural nocturna "
                    + "en la bodega (evita la refrigeración eléctrica).");
            consejos.add("Mantén la barrica a la sombra y revisa el pH una vez por semana.");
        } else {
            texto = general == Estado.ALERTA
                    ? "Hay parámetros que necesitan una actuación correctiva."
                    : "Hay parámetros fuera del rango ideal: conviene vigilarlos.";
            anadirConsejo(consejos, Parametro.TEMPERATURA, temperatura, resumen.temperatura);
            anadirConsejo(consejos, Parametro.PH, ph, resumen.ph);
            anadirConsejo(consejos, Parametro.DENSIDAD, densidad, resumen.densidad);
            consejos.add("Prioriza la temperatura: el resto de parámetros evolucionan mejor "
                    + "cuando la barrica está entre 14 y 17 °C.");
        }

        if (resumen.densidadEstimada && resumen.densidad != null) {
            consejos.add("La densidad es una estimación térmica: instala un densímetro para "
                    + "medirla con precisión.");
        }

        return new Recomendacion(general, texto, consejos);
    }

    private static void anadirConsejo(List<String> consejos, Parametro parametro, Estado estado,
                                      Double valor) {
        if (estado.esProblema() && valor != null) {
            consejos.add(consejo(parametro, valor));
        }
    }

    public static class Recomendacion {
        public final Estado estado;
        public final String texto;
        public final List<String> consejos;

        Recomendacion(Estado estado, String texto, List<String> consejos) {
            this.estado = estado;
            this.texto = texto;
            this.consejos = consejos;
        }
    }
}
