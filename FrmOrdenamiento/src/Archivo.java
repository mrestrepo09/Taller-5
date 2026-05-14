import java.io.*;
import javax.swing.*;

public class Archivo {

    public static String elegirArchivo() {

        JFileChooser selectorArchivos = new JFileChooser();

        if (selectorArchivos.showOpenDialog(new JFrame())
                == JFileChooser.APPROVE_OPTION) {

            File archivoSeleccionado = selectorArchivos.getSelectedFile();

            return archivoSeleccionado.getAbsolutePath();

        } else {

            return "";

        }

    }

    public static BufferedReader abrirArchivo(String nombreArchivo) {

        File archivo = new File(nombreArchivo);

        if (archivo.exists()) {

            try {

                FileReader lectorArchivo = new FileReader(archivo);

                return new BufferedReader(lectorArchivo);

            } catch (IOException excepcion) {

                return null;

            }

        } else {

            return null;

        }

    }

    public static boolean guardarArchivo(
            String nombreArchivo,
            String[] lineas) {

        if (lineas != null) {

            try {

                BufferedWriter escritorArchivo =
                        new BufferedWriter(
                                new FileWriter(nombreArchivo));

                for (int indiceActual = 0;
                        indiceActual < lineas.length;
                        indiceActual++) {

                    escritorArchivo.write(lineas[indiceActual]);

                    escritorArchivo.newLine();

                }

                escritorArchivo.close();

                return true;

            } catch (IOException excepcion) {

                return false;

            }

        } else {

            return false;

        }

    }

}