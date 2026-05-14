package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelos.Documento;

public class DocumentoServicio {

    private static List<Documento> documentos = Collections.emptyList();

    private static String[] encabezados = new String[] {
            "#",
            "Primer Apellido",
            "Segundo Apellido",
            "Nombres",
            "Documento"
    };

    public static String[] getEncabezados() {
        return encabezados;
    }

    public static void cargar(String nombreArchivo) {

        try {

            documentos = Files.lines(Paths.get(nombreArchivo))
                    .map(linea -> linea.replace("\uFEFF", "").trim())
                    .skip(1)
                    .filter(linea -> !linea.isEmpty())
                    .map(linea -> linea.split("\\s+"))
                    .filter(textos -> textos.length >= 4)
                    .map(textos -> {

                        String apellidoUno = textos[0];

                        String apellidoDos = textos[1];

                        String nombre = textos[2];

                        StringBuilder documento = new StringBuilder();

                        for (int indiceActual = 3;
                                indiceActual < textos.length;
                                indiceActual++) {

                            documento.append(textos[indiceActual]);

                            if (indiceActual < textos.length - 1) {

                                documento.append(" ");

                            }

                        }

                        return new Documento(
                                apellidoUno,
                                apellidoDos,
                                nombre,
                                documento.toString());

                    })
                    .collect(Collectors.toList());

            System.out.println(
                    "Datos cargados: "
                            + documentos.size());

        } catch (Exception excepcion) {

            documentos = Collections.emptyList();

            System.out.println(
                    "Error cargando archivo: "
                            + excepcion.getMessage());

        }

    }

    public static void mostrar(JTable tablaDocumentos) {

        AtomicInteger numeroFila = new AtomicInteger(1);

        var datos = documentos.stream()
                .map(documento -> new String[] {
                        String.valueOf(numeroFila.getAndIncrement()),
                        documento.getApellido1(),
                        documento.getApellido2(),
                        documento.getNombre(),
                        documento.getDocumento()
                })
                .collect(Collectors.toList())
                .toArray(String[][]::new);

        DefaultTableModel modeloTabla =
                new DefaultTableModel(datos, encabezados);

        tablaDocumentos.setModel(modeloTabla);

    }

    private static boolean esMayor(
            Documento documentoUno,
            Documento documentoDos,
            int criterioOrdenamiento) {

        if (criterioOrdenamiento == 0) {

            return documentoUno.getNombreCompleto()
                    .compareTo(documentoDos.getNombreCompleto()) > 0

                    ||

                    (documentoUno.getNombreCompleto()
                            .equals(documentoDos.getNombreCompleto())

                            &&

                            documentoUno.getDocumento()
                                    .compareTo(documentoDos.getDocumento()) > 0);

        } else {

            return documentoUno.getDocumento()
                    .compareTo(documentoDos.getDocumento()) > 0

                    ||

                    (documentoUno.getDocumento()
                            .equals(documentoDos.getDocumento())

                            &&

                            documentoUno.getNombreCompleto()
                                    .compareTo(documentoDos.getNombreCompleto()) > 0);

        }

    }

    private static void intercambiar(
            int posicionUno,
            int posicionDos) {

        if (0 <= posicionUno
                && posicionUno < documentos.size()
                && 0 <= posicionDos
                && posicionDos < documentos.size()) {

            Documento documentoTemporal =
                    documentos.get(posicionUno);

            documentos.set(
                    posicionUno,
                    documentos.get(posicionDos));

            documentos.set(
                    posicionDos,
                    documentoTemporal);

        }

    }

    public static void ordenarBurbuja(
            int criterioOrdenamiento) {

        for (int indiceActual = 0;
                indiceActual < documentos.size() - 1;
                indiceActual++) {

            for (int indiceComparacion = indiceActual + 1;
                    indiceComparacion < documentos.size();
                    indiceComparacion++) {

                if (esMayor(
                        documentos.get(indiceActual),
                        documentos.get(indiceComparacion),
                        criterioOrdenamiento)) {

                    intercambiar(
                            indiceActual,
                            indiceComparacion);

                }

            }

        }

    }

    private static int ubicarPivote(
            int inicio,
            int fin,
            int criterioOrdenamiento) {

        int posicionPivote = inicio;

        Documento documentoPivote =
                documentos.get(posicionPivote);

        for (int indiceActual = inicio + 1;
                indiceActual <= fin;
                indiceActual++) {

            if (esMayor(
                    documentoPivote,
                    documentos.get(indiceActual),
                    criterioOrdenamiento)) {

                posicionPivote++;

                if (indiceActual != posicionPivote) {

                    intercambiar(
                            indiceActual,
                            posicionPivote);

                }

            }

        }

        if (inicio != posicionPivote) {

            intercambiar(inicio, posicionPivote);

        }

        return posicionPivote;

    }

    private static void ordenarRapido(
            int inicio,
            int fin,
            int criterioOrdenamiento) {

        if (inicio >= fin) {

            return;

        } else {

            int posicionPivote = ubicarPivote(
                    inicio,
                    fin,
                    criterioOrdenamiento);

            ordenarRapido(
                    inicio,
                    posicionPivote - 1,
                    criterioOrdenamiento);

            ordenarRapido(
                    posicionPivote + 1,
                    fin,
                    criterioOrdenamiento);

        }

    }

    public static void ordenarRapido(
            int criterioOrdenamiento) {

        ordenarRapido(
                0,
                documentos.size() - 1,
                criterioOrdenamiento);

    }

    public static void ordenarInsercion(
            int criterioOrdenamiento) {

        for (int indiceActual = 1;
                indiceActual < documentos.size();
                indiceActual++) {

            Documento documentoActual =
                    documentos.get(indiceActual);

            int indiceAnterior = indiceActual - 1;

            while (indiceAnterior >= 0
                    && esMayor(
                            documentos.get(indiceAnterior),
                            documentoActual,
                            criterioOrdenamiento)) {

                documentos.set(
                        indiceAnterior + 1,
                        documentos.get(indiceAnterior));

                indiceAnterior--;

            }

            documentos.set(
                    indiceAnterior + 1,
                    documentoActual);

        }

    }

    public static void ordenarSeleccion(
            int criterioOrdenamiento) {

        for (int indiceActual = 0;
                indiceActual < documentos.size() - 1;
                indiceActual++) {

            int indiceMenor = indiceActual;

            for (int indiceComparacion = indiceActual + 1;
                    indiceComparacion < documentos.size();
                    indiceComparacion++) {

                if (esMayor(
                        documentos.get(indiceMenor),
                        documentos.get(indiceComparacion),
                        criterioOrdenamiento)) {

                    indiceMenor = indiceComparacion;

                }

            }

            if (indiceActual != indiceMenor) {

                intercambiar(
                        indiceActual,
                        indiceMenor);

            }

        }

    }

    public static void ordenarMezcla(
            int criterioOrdenamiento) {

        if (documentos.size() > 1) {

            ordenarMezcla(
                    0,
                    documentos.size() - 1,
                    criterioOrdenamiento);

        }

    }

    private static void ordenarMezcla(
            int inicio,
            int fin,
            int criterioOrdenamiento) {

        if (inicio < fin) {

            int mitad = (inicio + fin) / 2;

            ordenarMezcla(
                    inicio,
                    mitad,
                    criterioOrdenamiento);

            ordenarMezcla(
                    mitad + 1,
                    fin,
                    criterioOrdenamiento);

            mezclar(
                    inicio,
                    mitad,
                    fin,
                    criterioOrdenamiento);

        }

    }

    private static void mezclar(
            int inicio,
            int mitad,
            int fin,
            int criterioOrdenamiento) {

        List<Documento> documentosIzquierda =
                new ArrayList<>();

        List<Documento> documentosDerecha =
                new ArrayList<>();

        for (int indiceActual = inicio;
                indiceActual <= mitad;
                indiceActual++) {

            documentosIzquierda.add(
                    documentos.get(indiceActual));

        }

        for (int indiceActual = mitad + 1;
                indiceActual <= fin;
                indiceActual++) {

            documentosDerecha.add(
                    documentos.get(indiceActual));

        }

        int indiceIzquierda = 0;

        int indiceDerecha = 0;

        int indiceDocumentos = inicio;

        while (indiceIzquierda < documentosIzquierda.size()
                && indiceDerecha < documentosDerecha.size()) {

            Documento documentoIzquierda =
                    documentosIzquierda.get(indiceIzquierda);

            Documento documentoDerecha =
                    documentosDerecha.get(indiceDerecha);

            if (!esMayor(
                    documentoIzquierda,
                    documentoDerecha,
                    criterioOrdenamiento)) {

                documentos.set(
                        indiceDocumentos,
                        documentoIzquierda);

                indiceIzquierda++;

            } else {

                documentos.set(
                        indiceDocumentos,
                        documentoDerecha);

                indiceDerecha++;

            }

            indiceDocumentos++;

        }

        while (indiceIzquierda
                < documentosIzquierda.size()) {

            documentos.set(
                    indiceDocumentos,
                    documentosIzquierda.get(indiceIzquierda));

            indiceIzquierda++;

            indiceDocumentos++;

        }

        while (indiceDerecha
                < documentosDerecha.size()) {

            documentos.set(
                    indiceDocumentos,
                    documentosDerecha.get(indiceDerecha));

            indiceDerecha++;

            indiceDocumentos++;

        }

    }

}