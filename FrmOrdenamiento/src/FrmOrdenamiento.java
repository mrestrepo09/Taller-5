import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.table.DefaultTableModel;
import servicios.DocumentoServicio;
import servicios.Util;

public class FrmOrdenamiento extends JFrame {

    private JButton botonOrdenarBurbuja;
    private JButton botonOrdenarRapido;
    private JButton botonOrdenarInsercion;
    private JButton botonOrdenarSeleccion;
    private JButton botonOrdenarMezcla;

    private JToolBar barraHerramientas;
    private JComboBox comboCriterio;
    private JTextField textoTiempo;
    private JTable tablaDocumentos;

    private boolean ejecutando;

    public FrmOrdenamiento() {

        barraHerramientas = new JToolBar();

        botonOrdenarBurbuja = new JButton("Burbuja");
        botonOrdenarRapido = new JButton("Rápido");
        botonOrdenarInsercion = new JButton("Inserción");
        botonOrdenarSeleccion = new JButton("Selección");
        botonOrdenarMezcla = new JButton("Mezcla");

        comboCriterio = new JComboBox();

        textoTiempo = new JTextField();
        textoTiempo.setColumns(12);

        tablaDocumentos = new JTable();

        DefaultTableModel modeloTabla = new DefaultTableModel(
                null,
                DocumentoServicio.getEncabezados());

        tablaDocumentos.setModel(modeloTabla);

        JScrollPane panelScroll = new JScrollPane(tablaDocumentos);

        setSize(900, 500);
        setTitle("Ordenamiento de Documentos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        botonOrdenarBurbuja.addActionListener(evento -> {
            botonOrdenarBurbujaClick(evento);
        });

        botonOrdenarRapido.addActionListener(evento -> {
            botonOrdenarRapidoClick(evento);
        });

        botonOrdenarInsercion.addActionListener(evento -> {
            botonOrdenarInsercionClick(evento);
        });

        botonOrdenarSeleccion.addActionListener(evento -> {
            botonOrdenarSeleccionClick(evento);
        });

        botonOrdenarMezcla.addActionListener(evento -> {
            botonOrdenarMezclaClick(evento);
        });

        barraHerramientas.add(botonOrdenarBurbuja);
        barraHerramientas.add(botonOrdenarRapido);
        barraHerramientas.add(botonOrdenarInsercion);
        barraHerramientas.add(botonOrdenarSeleccion);
        barraHerramientas.add(botonOrdenarMezcla);

        comboCriterio.setModel(
                new DefaultComboBoxModel(
                        new String[] {
                                "Nombre Completo - Documento",
                                "Documento - Nombre Completo"
                        }));

        barraHerramientas.add(comboCriterio);
        barraHerramientas.add(textoTiempo);

        getContentPane().add(barraHerramientas, BorderLayout.NORTH);
        getContentPane().add(panelScroll, BorderLayout.CENTER);

        cargarDatos();

    }

    private void cargarDatos() {

        String nombreArchivo = System.getProperty("user.dir")
                + "/src/datos/Datos.csv";

        DocumentoServicio.cargar(nombreArchivo);
        DocumentoServicio.mostrar(tablaDocumentos);

        tablaDocumentos.revalidate();
        tablaDocumentos.repaint();

    }

    private void prepararBotones(boolean estado) {

        botonOrdenarBurbuja.setEnabled(estado);
        botonOrdenarRapido.setEnabled(estado);
        botonOrdenarInsercion.setEnabled(estado);
        botonOrdenarSeleccion.setEnabled(estado);
        botonOrdenarMezcla.setEnabled(estado);
        comboCriterio.setEnabled(estado);

    }

    private void botonOrdenarBurbujaClick(ActionEvent evento) {

        ejecutarOrdenamiento("Burbuja");

    }

    private void botonOrdenarRapidoClick(ActionEvent evento) {

        ejecutarOrdenamiento("Rapido");

    }

    private void botonOrdenarInsercionClick(ActionEvent evento) {

        ejecutarOrdenamiento("Insercion");

    }

    private void botonOrdenarSeleccionClick(ActionEvent evento) {

        ejecutarOrdenamiento("Seleccion");

    }

    private void botonOrdenarMezclaClick(ActionEvent evento) {

        ejecutarOrdenamiento("Mezcla");

    }

    private void ejecutarOrdenamiento(String nombreAlgoritmo) {

        if (comboCriterio.getSelectedIndex() >= 0) {

            textoTiempo.setText("00:00:00.000");
            prepararBotones(false);

            Util.iniciarCronometro();
            ejecutando = true;

            new Thread(() -> {

                if (nombreAlgoritmo.equals("Burbuja")) {

                    DocumentoServicio.ordenarBurbuja(
                            comboCriterio.getSelectedIndex());

                } else if (nombreAlgoritmo.equals("Rapido")) {

                    DocumentoServicio.ordenarRapido(
                            comboCriterio.getSelectedIndex());

                } else if (nombreAlgoritmo.equals("Insercion")) {

                    DocumentoServicio.ordenarInsercion(
                            comboCriterio.getSelectedIndex());

                } else if (nombreAlgoritmo.equals("Seleccion")) {

                    DocumentoServicio.ordenarSeleccion(
                            comboCriterio.getSelectedIndex());

                } else if (nombreAlgoritmo.equals("Mezcla")) {

                    DocumentoServicio.ordenarMezcla(
                            comboCriterio.getSelectedIndex());

                }

                ejecutando = false;

                textoTiempo.setText(Util.getTextoTiempoCronometro());

                DocumentoServicio.mostrar(tablaDocumentos);

                prepararBotones(true);

            }).start();

            actualizarTiempo();

        }

    }

    private void actualizarTiempo() {

        new Thread(() -> {

            while (ejecutando) {

                Util.pausarMilisegundos(10);

                textoTiempo.setText(
                        Util.getTextoTiempoCronometro());

            }

        }).start();

    }

}