package Presentacion;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import Logica.Cajero;
import Logica.ReporteVentasCajero;
import Logica.Venta;

public class pReporteCajero extends JPanel {
    private static final long serialVersionUID = 1L;
    private JComboBox<Cajero> cbxCajero;
    private JTextField tbxDesde;
    private JTextField tbxHasta;
    private JLabel lblKpiCajero;
    private JLabel lblKpiCantidad;
    private JLabel lblKpiTotal;
    private JButton btnExportar;
    private ReporteVentasCajero reporte;
    private String nombreArchivo;
    private boolean cargandoCajeros = false;
    private final DefaultTableModel modelo = pUtil.modelo("Nº de venta", "Fecha y hora", "Método de pago", "Total (Bs)");

    public pReporteCajero() {
        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.BG_APP);

        JPanel zonaSuperior = new JPanel(new BorderLayout(0, 12));
        zonaSuperior.setOpaque(false);

        JPanel cardFiltros = pUtil.tarjeta();
        cardFiltros.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JLabel lblCajero = new JLabel("Cajero:");
        lblCajero.setFont(pUtil.FONT_BOLD);
        lblCajero.setForeground(pUtil.TEXT_SECONDARY);
        cardFiltros.add(lblCajero);

        cbxCajero = pUtil.estilizarCombo(new JComboBox<>());
        cbxCajero.setPreferredSize(new Dimension(200, 34));
        cbxCajero.addActionListener(e -> {
            if (!cargandoCajeros && cbxCajero.getSelectedItem() != null) {
                pUtil.validarEntrada(this, this::generar);
            }
        });
        cardFiltros.add(cbxCajero);

        JLabel lblDesde = new JLabel("Desde:");
        lblDesde.setFont(pUtil.FONT_BOLD);
        lblDesde.setForeground(pUtil.TEXT_SECONDARY);
        cardFiltros.add(lblDesde);

        LocalDate hoy = LocalDate.now();
        tbxDesde = pUtil.estilizarCampo(new JTextField(hoy.minusDays(7).toString(), 10));
        tbxDesde.setToolTipText("Formato AAAA-MM-DD");
        tbxDesde.addActionListener(e -> pUtil.validarEntrada(this, this::generar));
        cardFiltros.add(tbxDesde);

        JLabel lblHasta = new JLabel("Hasta:");
        lblHasta.setFont(pUtil.FONT_BOLD);
        lblHasta.setForeground(pUtil.TEXT_SECONDARY);
        cardFiltros.add(lblHasta);

        tbxHasta = pUtil.estilizarCampo(new JTextField(hoy.toString(), 10));
        tbxHasta.setToolTipText("Formato AAAA-MM-DD");
        tbxHasta.addActionListener(e -> pUtil.validarEntrada(this, this::generar));
        cardFiltros.add(tbxHasta);

        JButton btnGenerar = pUtil.botonPrimario("Generar");
        btnGenerar.addActionListener(e -> pUtil.validarEntrada(this, this::generar));
        cardFiltros.add(btnGenerar);

        JButton btnRefrescar = pUtil.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargarCajerosYGenerar());
        cardFiltros.add(btnRefrescar);
        zonaSuperior.add(cardFiltros, BorderLayout.NORTH);

        JPanel kpis = new JPanel(new GridLayout(1, 3, 12, 0));
        kpis.setOpaque(false);
        lblKpiCajero = new JLabel("—");
        lblKpiCantidad = new JLabel("0");
        lblKpiTotal = new JLabel("Bs 0.00");
        kpis.add(pUtil.tarjetaKpi("Cajero consultado", lblKpiCajero, pUtil.TEXT_SECONDARY));
        kpis.add(pUtil.tarjetaKpi("Cantidad de ventas", lblKpiCantidad, pUtil.PRIMARY));
        kpis.add(pUtil.tarjetaKpi("Monto total vendido", lblKpiTotal, pUtil.SUCCESS));
        zonaSuperior.add(kpis, BorderLayout.CENTER);
        add(zonaSuperior, BorderLayout.NORTH);

        JPanel cardTabla = pUtil.tarjeta();
        JLabel lblDet = new JLabel("Detalle de ventas en el período");
        lblDet.setFont(pUtil.FONT_SECTION);
        cardTabla.add(lblDet, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        pUtil.estilizarTabla(tabla);
        tabla.setAutoCreateRowSorter(true);
        pUtil.alinearDerecha(tabla, 0, 3);
        cardTabla.add(pUtil.envolverTabla(tabla), BorderLayout.CENTER);
        add(cardTabla, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.setOpaque(false);
        btnExportar = pUtil.botonPrimario("Exportar .txt");
        btnExportar.setEnabled(false);
        btnExportar.addActionListener(e -> pUtil.exportar(this, nombreArchivo, reporte));
        pie.add(btnExportar);
        add(pie, BorderLayout.SOUTH);
    }

    void alMostrar() {
        cargarCajerosYGenerar();
    }

    private void cargarCajerosYGenerar() {
        Cajero anterior = (Cajero) cbxCajero.getSelectedItem();
        pUtil.tarea(this, () -> pInicio.sistema.listarCajeros("", true), datos -> {
            cargandoCajeros = true;
            try {
                cbxCajero.removeAllItems();
                for (Cajero fila : datos) {
                    cbxCajero.addItem(fila);
                    if (anterior != null && fila.getIdPersona() == anterior.getIdPersona()) {
                        cbxCajero.setSelectedItem(fila);
                    }
                }
            } finally {
                cargandoCajeros = false;
            }
            if (cbxCajero.getItemCount() > 0) {
                pUtil.validarEntrada(this, this::generar);
            }
        });
    }

    private void generar() {
        Cajero cajero = (Cajero) cbxCajero.getSelectedItem();
        if (cajero == null) {
            return;
        }
        LocalDate desde = pUtil.fecha(tbxDesde.getText());
        LocalDate hasta = pUtil.fecha(tbxHasta.getText());
        btnExportar.setEnabled(false);
        modelo.setRowCount(0);
        lblKpiCajero.setText(cajero.getNombre());
        lblKpiCantidad.setText("…");
        lblKpiTotal.setText("…");
        pUtil.tarea(this, () -> pInicio.sistema.generarReporteCajero(cajero, desde, hasta), resultado -> {
            reporte = resultado;
            nombreArchivo = "reporte-cajero-" + cajero.getIdPersona() + "-" + desde + "-" + hasta;
            for (Venta venta : reporte.getVentas()) {
                modelo.addRow(new Object[] {
                        venta.getIdVenta(),
                        venta.getFechaHora().toString().replace('T', ' '),
                        venta.getMetodoPago().obtenerTipo(),
                        Venta.formatoMonto(venta.getTotalFinal())
                });
            }
            lblKpiCajero.setText(cajero.getNombre());
            lblKpiCantidad.setText(String.valueOf(reporte.getCantidadVentas()));
            lblKpiTotal.setText(Venta.formatoMonto(reporte.getMontoTotalVendido()));
            btnExportar.setEnabled(true);
        });
    }
}
