package Presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Logica.Caja;
import Logica.CierreCaja;
import Logica.Venta;

public class pCierreCaja extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTabbedPane pestanas;

    private JLabel lblKpiInicial;
    private JLabel lblKpiEfectivo;
    private JLabel lblKpiDigital;
    private JLabel lblKpiEsperado;
    private JLabel lblEstadoTurno;
    private JButton btnIrAbrir;
    private JTextArea txaTurnoActual;
    private JButton btnConfirmarCierre;
    private JButton btnExportarActual;
    private int aperturaActual;
    private CierreCaja cierreActualMostrado;

    private JTextField tbxFecha;
    private JLabel lblEstadoHistorial;
    private JTable tablaHistorial;
    private final DefaultTableModel modeloHistorial = pUtil.modelo("Nº", "Fecha y hora", "Efectivo", "Tarjeta", "QR", "Total");
    private JTextArea txaHistorial;
    private JButton btnResumenDia;
    private JButton btnExportarHistorial;
    private JButton btnLeerRespaldo;
    private List<CierreCaja> historial = List.of();
    private LocalDate fechaFiltroActual;

    public pCierreCaja() {
        setLayout(new BorderLayout());
        setBackground(pUtil.BG_APP);

        pestanas = new JTabbedPane();
        pestanas.setFont(pUtil.FONT_BOLD);
        pestanas.addTab("Arqueo del turno actual", crearTabTurnoActual());
        pestanas.addTab("Historial de cierres", crearTabHistorial());
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel crearTabTurnoActual() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(pUtil.BG_APP);
        raiz.setBorder(new EmptyBorder(12, 6, 6, 6));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setOpaque(false);
        lblKpiInicial = new JLabel("—");
        lblKpiEfectivo = new JLabel("—");
        lblKpiDigital = new JLabel("—");
        lblKpiEsperado = new JLabel("—");
        kpis.add(pUtil.tarjetaKpi("Monto inicial", lblKpiInicial, pUtil.TEXT_SECONDARY));
        kpis.add(pUtil.tarjetaKpi("Ventas en efectivo", lblKpiEfectivo, pUtil.PRIMARY));
        kpis.add(pUtil.tarjetaKpi("Ventas tarjeta y QR", lblKpiDigital, new Color(124, 58, 237)));
        kpis.add(pUtil.tarjetaKpi("Efectivo esperado", lblKpiEsperado, pUtil.SUCCESS));
        raiz.add(kpis, BorderLayout.NORTH);

        JPanel cardPreview = pUtil.tarjeta();
        JPanel barraEstado = new JPanel(new BorderLayout(10, 0));
        barraEstado.setOpaque(false);
        lblEstadoTurno = new JLabel("Consultando turno actual…");
        lblEstadoTurno.setFont(pUtil.FONT_SECTION);
        lblEstadoTurno.setForeground(pUtil.TEXT_PRIMARY);
        barraEstado.add(lblEstadoTurno, BorderLayout.CENTER);

        btnIrAbrir = pUtil.botonExito("Ir a abrir caja");
        btnIrAbrir.setVisible(false);
        btnIrAbrir.addActionListener(e -> pInicio.irA(pInicio.VISTA_CAJA));
        barraEstado.add(btnIrAbrir, BorderLayout.EAST);
        cardPreview.add(barraEstado, BorderLayout.NORTH);

        txaTurnoActual = new JTextArea();
        cardPreview.add(pUtil.envolverRecibo(txaTurnoActual), BorderLayout.CENTER);
        raiz.add(cardPreview, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        JButton btnRefrescar = pUtil.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargarTurnoActual());
        acciones.add(btnRefrescar);

        btnExportarActual = pUtil.botonSecundario("Exportar .txt");
        btnExportarActual.setEnabled(false);
        btnExportarActual.addActionListener(e -> {
            if (cierreActualMostrado != null) {
                pUtil.exportar(this, "cierre-" + cierreActualMostrado.getIdCierre(), cierreActualMostrado);
            }
        });
        acciones.add(btnExportarActual);

        btnConfirmarCierre = pUtil.botonPeligro("Confirmar cierre de caja");
        btnConfirmarCierre.setEnabled(false);
        btnConfirmarCierre.addActionListener(e -> cerrarCaja());
        acciones.add(btnConfirmarCierre);
        raiz.add(acciones, BorderLayout.SOUTH);

        return raiz;
    }

    private JPanel crearTabHistorial() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(pUtil.BG_APP);
        raiz.setBorder(new EmptyBorder(12, 6, 6, 6));

        JPanel cardFiltro = pUtil.tarjeta();
        cardFiltro.setLayout(new BorderLayout(10, 0));
        JPanel barraIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraIzq.setOpaque(false);
        JLabel lblFecha = new JLabel("Fecha (AAAA-MM-DD):");
        lblFecha.setFont(pUtil.FONT_BOLD);
        lblFecha.setForeground(pUtil.TEXT_SECONDARY);
        barraIzq.add(lblFecha);

        tbxFecha = pUtil.estilizarCampo(new JTextField(11));
        tbxFecha.setToolTipText("Ejemplo: " + LocalDate.now());
        tbxFecha.addActionListener(e -> pUtil.validarEntrada(this, this::filtrarPorFecha));
        barraIzq.add(tbxFecha);

        JButton btnFiltrar = pUtil.botonPrimario("Filtrar");
        btnFiltrar.addActionListener(e -> pUtil.validarEntrada(this, this::filtrarPorFecha));
        barraIzq.add(btnFiltrar);

        JButton btnTodos = pUtil.botonSecundario("Mostrar todos");
        btnTodos.addActionListener(e -> {
            tbxFecha.setText("");
            cargarTodosCierres();
        });
        barraIzq.add(btnTodos);

        JButton btnRefrescar = pUtil.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> {
            if (tbxFecha.getText().isBlank()) {
                cargarTodosCierres();
            } else {
                pUtil.validarEntrada(this, this::filtrarPorFecha);
            }
        });
        barraIzq.add(btnRefrescar);
        cardFiltro.add(barraIzq, BorderLayout.WEST);

        lblEstadoHistorial = new JLabel("Cargando cierres…");
        lblEstadoHistorial.setFont(pUtil.FONT_SMALL);
        lblEstadoHistorial.setForeground(pUtil.TEXT_MUTED);
        cardFiltro.add(lblEstadoHistorial, BorderLayout.EAST);
        raiz.add(cardFiltro, BorderLayout.NORTH);

        tablaHistorial = new JTable(modeloHistorial);
        pUtil.estilizarTabla(tablaHistorial);
        tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHistorial.getColumnModel().getColumn(0).setPreferredWidth(46);
        tablaHistorial.getColumnModel().getColumn(1).setPreferredWidth(145);
        pUtil.alinearDerecha(tablaHistorial, 2, 3, 4, 5);
        tablaHistorial.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccionHistorial();
            }
        });

        txaHistorial = new JTextArea();

        JPanel panelIzq = pUtil.tarjeta();
        JLabel lblLista = new JLabel("Cierres registrados");
        lblLista.setFont(pUtil.FONT_SECTION);
        panelIzq.add(lblLista, BorderLayout.NORTH);
        panelIzq.add(pUtil.envolverTabla(tablaHistorial), BorderLayout.CENTER);

        JPanel panelDer = pUtil.tarjeta();
        JLabel lblDet = new JLabel("Detalle del cierre seleccionado");
        lblDet.setFont(pUtil.FONT_SECTION);
        panelDer.add(lblDet, BorderLayout.NORTH);
        panelDer.add(pUtil.envolverRecibo(txaHistorial), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzq, panelDer);
        split.setResizeWeight(0.56);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        split.setPreferredSize(new Dimension(900, 380));
        raiz.add(split, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        btnResumenDia = pUtil.botonSecundario("Resumen del día");
        btnResumenDia.setEnabled(false);
        btnResumenDia.addActionListener(e -> pUtil.validarEntrada(this, this::mostrarResumenDia));
        acciones.add(btnResumenDia);

        btnLeerRespaldo = pUtil.botonSecundario("Leer respaldo .dat");
        btnLeerRespaldo.addActionListener(e -> pUtil.validarEntrada(this, this::leerRespaldo));
        acciones.add(btnLeerRespaldo);

        btnExportarHistorial = pUtil.botonPrimario("Exportar .txt");
        btnExportarHistorial.setEnabled(false);
        btnExportarHistorial.addActionListener(e -> {
            CierreCaja sel = cierreSeleccionado();
            if (sel != null) {
                pUtil.exportar(this, "cierre-" + sel.getIdCierre(), sel);
            }
        });
        acciones.add(btnExportarHistorial);
        raiz.add(acciones, BorderLayout.SOUTH);

        return raiz;
    }

    void alMostrar() {
        cargarTurnoActual();
        cargarTodosCierres();
    }

    private void cargarTurnoActual() {
        pUtil.tarea(this, () -> pInicio.sistema.obtenerCaja(), this::pintarTurnoActual);
    }

    private void pintarTurnoActual(Caja caja) {
        if (caja.isEstadoAbierta()) {
            aperturaActual = caja.getIdApertura();
            CierreCaja vistaPrevia = pInicio.sistema.previsualizarCierre(caja);
            cierreActualMostrado = vistaPrevia;
            lblEstadoTurno.setText("Caja Nº " + caja.getNumeroCaja() + " abierta · Vista previa del turno actual");
            lblKpiInicial.setText(Venta.formatoMonto(caja.getMontoInicial()));
            lblKpiEfectivo.setText(Venta.formatoMonto(vistaPrevia.getTotalEfectivo()));
            lblKpiDigital.setText(Venta.formatoMonto(vistaPrevia.getTotalTarjeta() + vistaPrevia.getTotalQR()));
            lblKpiEsperado.setText(Venta.formatoMonto(vistaPrevia.getEfectivoEsperado()));
            txaTurnoActual.setText(vistaPrevia.generarFormatoTexto());
            txaTurnoActual.setCaretPosition(0);
            btnIrAbrir.setVisible(false);
            btnConfirmarCierre.setEnabled(true);
            btnExportarActual.setEnabled(false);
        } else {
            cierreActualMostrado = null;
            lblEstadoTurno.setText("Caja Nº " + caja.getNumeroCaja() + " cerrada · Sin turno activo");
            lblKpiInicial.setText("—");
            lblKpiEfectivo.setText("—");
            lblKpiDigital.setText("—");
            lblKpiEsperado.setText("—");
            txaTurnoActual.setText("No existe un turno abierto en este momento.\n\n"
                    + "• Para iniciar operaciones, abra la caja desde 'Caja y apertura'.\n"
                    + "• Para revisar cierres anteriores, abra la pestaña 'Historial de cierres'.");
            txaTurnoActual.setCaretPosition(0);
            btnIrAbrir.setVisible(true);
            btnConfirmarCierre.setEnabled(false);
            btnExportarActual.setEnabled(false);
        }
    }

    private void cerrarCaja() {
        if (!pUtil.confirmar(this, "¿Desea cerrar la caja y guardar el arqueo definitivo?")) {
            return;
        }
        int apertura = aperturaActual;
        pUtil.tareaBloqueante(this, () -> pInicio.sistema.cerrarCaja(apertura), cierre -> {
            cierreActualMostrado = cierre;
            lblEstadoTurno.setText("Turno cerrado correctamente · Cierre Nº " + cierre.getIdCierre());
            txaTurnoActual.setText(cierre.generarFormatoTexto());
            txaTurnoActual.setCaretPosition(0);
            btnConfirmarCierre.setEnabled(false);
            btnExportarActual.setEnabled(true);
            btnIrAbrir.setVisible(true);
            pInicio.notificarCambioCaja();
            respaldarAutomatico(cierre);
            cargarTodosCierres();
        });
    }

    private void respaldarAutomatico(CierreCaja cierre) {
        pUtil.tarea(this, () -> {
            pInicio.sistema.respaldarCierre(cierre);
            return cierre.getIdCierre();
        }, id -> pUtil.avisar(this, "Cierre Nº " + id + " registrado en MySQL y respaldado en archivo local (.dat)."));
    }

    private void cargarTodosCierres() {
        fechaFiltroActual = null;
        pUtil.tarea(this, () -> pInicio.sistema.listarTodosCierres(), datos -> poblarHistorial(datos, null));
    }

    private void filtrarPorFecha() {
        LocalDate fecha = pUtil.fecha(tbxFecha.getText());
        fechaFiltroActual = fecha;
        pUtil.tarea(this, () -> pInicio.sistema.listarCierres(fecha), datos -> poblarHistorial(datos, fecha));
    }

    private void poblarHistorial(List<CierreCaja> datos, LocalDate fecha) {
        historial = datos;
        modeloHistorial.setRowCount(0);
        for (CierreCaja c : historial) {
            modeloHistorial.addRow(new Object[] {
                    c.getIdCierre(),
                    c.getFechaCierre().toString().replace('T', ' '),
                    Venta.formatoMonto(c.getTotalEfectivo()),
                    Venta.formatoMonto(c.getTotalTarjeta()),
                    Venta.formatoMonto(c.getTotalQR()),
                    Venta.formatoMonto(c.getTotalGeneral())
            });
        }
        if (historial.isEmpty()) {
            lblEstadoHistorial.setText(fecha == null ? "Sin cierres registrados"
                    : "Sin cierres guardados el " + fecha);
            txaHistorial.setText(fecha == null ? "Todavía no existen cierres registrados en la base de datos."
                    : "No se registraron cierres de caja en la fecha " + fecha
                    + ".\n\nNota: si la caja sigue abierta hoy, consulte la pestaña 'Arqueo del turno actual'.");
            btnResumenDia.setEnabled(false);
            btnExportarHistorial.setEnabled(false);
        } else {
            lblEstadoHistorial.setText(fecha == null ? "Mostrando " + historial.size() + " cierres guardados"
                    : historial.size() + " cierre(s) encontrados el " + fecha);
            tablaHistorial.setRowSelectionInterval(0, 0);
            mostrarSeleccionHistorial();
        }
    }

    private CierreCaja cierreSeleccionado() {
        int fila = tablaHistorial.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        int idx = tablaHistorial.convertRowIndexToModel(fila);
        if (idx < 0 || idx >= historial.size()) {
            return null;
        }
        return historial.get(idx);
    }

    private void mostrarSeleccionHistorial() {
        CierreCaja sel = cierreSeleccionado();
        if (sel == null) {
            txaHistorial.setText("");
            btnExportarHistorial.setEnabled(false);
            btnResumenDia.setEnabled(false);
            return;
        }
        txaHistorial.setText(sel.generarFormatoTexto());
        txaHistorial.setCaretPosition(0);
        btnExportarHistorial.setEnabled(true);
        btnResumenDia.setEnabled(true);
    }

    private void mostrarResumenDia() {
        LocalDate fecha = fechaFiltroActual;
        if (fecha == null) {
            CierreCaja sel = cierreSeleccionado();
            if (sel == null) {
                throw new IllegalArgumentException("Seleccione un cierre o filtre una fecha.");
            }
            fecha = sel.getFechaCierre().toLocalDate();
        }
        LocalDate objetivo = fecha;
        pUtil.tarea(this, () -> {
            List<CierreCaja> delDia = pInicio.sistema.listarCierres(objetivo);
            return pInicio.sistema.generarResumenDiario(objetivo, delDia);
        }, resumen -> pComprobante.mostrarDialogo(this, "Resumen diario · " + objetivo,
                "arqueo-" + objetivo, resumen));
    }

    private void leerRespaldo() {
        CierreCaja sel = cierreSeleccionado();
        String sugerido = sel == null ? "" : String.valueOf(sel.getIdCierre());
        String texto = (String) JOptionPane.showInputDialog(this, "Ingrese el número de cierre respaldado (.dat):",
                "Leer respaldo binario", JOptionPane.QUESTION_MESSAGE, null, null, sugerido);
        if (texto == null) {
            return;
        }
        int id = pUtil.entero(texto, "Número de cierre");
        if (id <= 0) {
            throw new IllegalArgumentException("Ingrese un número de cierre mayor a cero.");
        }
        pUtil.tarea(this, () -> pInicio.sistema.leerRespaldoCierre(id), respaldo ->
                pComprobante.mostrarDialogo(this, "Respaldo local (.dat) · Cierre Nº " + id,
                        "cierre-" + id, respaldo));
    }
}
