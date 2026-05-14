package servicios;

import java.text.DecimalFormat;

public class Util {
    private static long inicio;

    public static void iniciarCronometro() {
        inicio = System.currentTimeMillis();
    }

    public static long getTiempoCronometro() {
        return System.currentTimeMillis() - inicio;
    }

    public static String getTextoTiempoCronometro() {
        long tiempo = getTiempoCronometro();
        long milisegundos = tiempo % 1000;
        tiempo = (tiempo - milisegundos) / 1000;
        long segundos = tiempo % 60;
        tiempo = (tiempo - segundos) / 60;
        long minutos = tiempo % 60;
        tiempo = (tiempo - minutos) / 60;
        long horas = tiempo % 60;

        DecimalFormat formatoTiempo = new DecimalFormat("00");
        DecimalFormat formatoMilisegundos = new DecimalFormat("000");

        return formatoTiempo.format(horas) + ":" 
                + formatoTiempo.format(minutos) + ":" 
                + formatoTiempo.format(segundos) + "." 
                + formatoMilisegundos.format(milisegundos);
    }

    public static void pausarMilisegundos(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException excepcion) {
            excepcion.printStackTrace();
        }
    }
}
