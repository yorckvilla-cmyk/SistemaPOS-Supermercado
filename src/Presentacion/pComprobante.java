package Presentacion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Datos.daoComprobante;
import Logica.IImprimible;
import Logica.Venta;

public class pComprobante extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTextField tbxBuscar;
    private JTable tabla;
    private JTextArea txaTexto;
    private JLabel lblResumen;
    private JButton btnExportar;
    private final DefaultTableModel modelo = pUtil.modelo("Número", "Tipo", "Fecha y hora", "Total");
    private List<daoComprobante.Resumen> registros = List.of();
    private IImprimible documento;
    private String nombreArchivo;

    public pComprobante() {
        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.BG_APP);

        JPanel cardBarra = pUtil.tarjeta();
        cardBarra.setLayout(new BorderLayout(10, 0));

        JPanel barraIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraIzq.setOpaque(false);
        JLabel lblBuscar = new JLabel("Número o tipo:");
        lblBuscar.setFont(pUtil.FONT_BOLD);
        lblBuscar.setForeground(pUtil.TEXT_SECONDARY);
        barraIzq.add(lblBuscar);

        tbxBuscar = pUtil.estilizarCampo(new JTextField(20));
        tbxBuscar.setToolTipText("Ejemplo: T-000001, F-000002, FACTURA o TICKET");
        tbxBuscar.addActionListener(e -> cargar());
        barraIzq.add(tbxBuscar);

        JButton btnBuscar = pUtil.botonPrimario("Buscar");
        btnBuscar.addActionListener(e -> cargar());
        barraIzq.add(btnBuscar);

        JButton btnLimpiar = pUtil.botonSecundario("Limpiar");
        btnLimpiar.addActionListener(e -> {
            tbxBuscar.setText("");
            cargar();
        });
        barraIzq.add(btnLimpiar);

        JButton btnRefrescar = pUtil.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargar());
        barraIzq.add(btnRefrescar);
        cardBarra.add(barraIzq, BorderLayout.WEST);

        lblResumen = new JLabel("Cargando comprobantes…");
        lblResumen.setFont(pUtil.FONT_SMALL);
        lblResumen.setForeground(pUtil.TEXT_MUTED);
        cardBarra.add(lblResumen, BorderLayout.EAST);
        add(cardBarra, BorderLayout.NORTH);

        tabla = new JTable(modelo);
        pUtil.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(95);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(85);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(145);
        pUtil.alinearDerecha(tabla, 3);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccionado();
            }
        });

        JPanel cardLista = pUtil.tarjeta();
        JLabel lblLista = new JLabel("Comprobantes emitidos");
        lblLista.setFont(pUtil.FONT_SECTION);
        cardLista.add(lblLista, BorderLayout.NORTH);
        cardLista.add(pUtil.envolverTabla(tabla), BorderLayout.CENTER);

        JPanel cardVista = pUtil.tarjeta();
        JLabel lblVista = new JLabel("Vista previa del comprobante");
        lblVista.setFont(pUtil.FONT_SECTION);
        cardVista.add(lblVista, BorderLayout.NORTH);
        txaTexto = new JTextArea();
        cardVista.add(pUtil.envolverRecibo(txaTexto), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cardLista, cardVista);
        split.setResizeWeight(0.5);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        btnExportar = pUtil.botonPrimario("Exportar .txt");
        btnExportar.setEnabled(false);
        btnExportar.addActionListener(e -> pUtil.exportar(this, nombreArchivo, documento));
        acciones.add(btnExportar);
        add(acciones, BorderLayout.SOUTH);
    }

    void alMostrar() {
        cargar();
    }

    private void cargar() {
        String filtro = tbxBuscar.getText();
        pUtil.tarea(this, () -> pInicio.sistema.listarComprobantes(filtro), datos -> {
            registros = datos;
            modelo.setRowCount(0);
            for (daoComprobante.Resumen r : registros) {
                modelo.addRow(new Object[] {
                        r.numero(),
                        r.tipo(),
                        r.fechaEmision().toString().replace('T', ' '),
                        Venta.formatoMonto(r.montoTotal())
                });
            }
            lblResumen.setText(registros.size() + " comprobante(s)");
            if (registros.isEmpty()) {
                documento = null;
                nombreArchivo = null;
                txaTexto.setText("No se encontraron comprobantes con el criterio indicado.");
                btnExportar.setEnabled(false);
            } else {
                tabla.setRowSelectionInterval(0, 0);
                mostrarSeleccionado();
            }
        });
    }

    private void mostrarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int idx = tabla.convertRowIndexToModel(fila);
        if (idx < 0 || idx >= registros.size()) {
            return;
        }
        daoComprobante.Resumen r = registros.get(idx);
        nombreArchivo = r.numero();
        documento = r.comoImprimible();
        txaTexto.setText(documento.generarFormatoTexto());
        txaTexto.setCaretPosition(0);
        btnExportar.setEnabled(true);
    }

    static void mostrarDialogo(Component origen, String titulo, String nombre, IImprimible comprobante) {
        Window padre = origen instanceof Window w ? w : SwingUtilities.getWindowAncestor(origen);
        JDialog dialogo = new JDialog(padre, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(620, 520);
        dialogo.setLocationRelativeTo(origen);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(pUtil.BG_APP);
        raiz.setBorder(new EmptyBorder(14, 16, 14, 16));
        dialogo.setContentPane(raiz);

        JPanel card = pUtil.tarjeta();
        JTextArea area = new JTextArea(comprobante.generarFormatoTexto());
        area.setCaretPosition(0);
        card.add(pUtil.envolverRecibo(area), BorderLayout.CENTER);
        raiz.add(card, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.setOpaque(false);
        JButton btnExport = pUtil.botonPrimario("Exportar .txt");
        btnExport.addActionListener(e -> pUtil.exportar(dialogo, nombre, comprobante));
        pie.add(btnExport);

        JButton btnCerrar = pUtil.botonSecundario("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        pie.add(btnCerrar);
        raiz.add(pie, BorderLayout.SOUTH);

        dialogo.setVisible(true);
    }
}
