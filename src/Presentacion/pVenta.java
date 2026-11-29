package Presentacion;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

import Logica.Cajero;
import Logica.Cliente;
import Logica.Comprobante;
import Logica.DescuentoMonto;
import Logica.DescuentoPorcentaje;
import Logica.DetalleVenta;
import Logica.IDescuento;
import Logica.IMetodoPago;
import Logica.PagoEfectivo;
import Logica.PagoQR;
import Logica.PagoTarjeta;
import Logica.Producto;
import Logica.Venta;

public class pVenta extends JPanel {
    private static final long serialVersionUID = 1L;
    private JPanel panelAvisoCaja;
    private JTable tabla;
    private JTextField tbxCodigo;
    private JTextField tbxCantidad;
    private JTextField tbxDescuento;
    private JTextField tbxRecibido;
    private JTextField tbxUltimos;
    private JTextField tbxAutorizacion;
    private JTextField tbxTransaccion;
    private JTextField tbxBanco;
    private JComboBox<String> cbxTarjeta;
    private JComboBox<String> cbxDescuento;
    private JComboBox<String> cbxPago;
    private JComboBox<String> cbxComprobante;
    private JComboBox<Cliente> cbxCliente;
    private JComboBox<Cajero> cbxCajero;
    private JLabel lblAvisoFactura;
    private JLabel lblSubtotal;
    private JLabel lblDescuento;
    private JLabel lblTotal;
    private JLabel lblCambio;
    private final DefaultTableModel modelo = pUtil.modelo("Código", "Producto", "Cantidad", "P. unitario", "Subtotal");
    private final Map<Integer, DetalleVenta> carrito = new LinkedHashMap<>();

    public pVenta() {
        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.BG_APP);

        JPanel zonaSuperior = new JPanel();
        zonaSuperior.setLayout(new BoxLayout(zonaSuperior, BoxLayout.Y_AXIS));
        zonaSuperior.setOpaque(false);

        panelAvisoCaja = crearAvisoCajaCerrada();
        panelAvisoCaja.setVisible(false);
        zonaSuperior.add(panelAvisoCaja);

        JPanel cardControles = pUtil.tarjeta();
        cardControles.setLayout(new BoxLayout(cardControles, BoxLayout.Y_AXIS));

        JPanel filaPersonas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filaPersonas.setOpaque(false);
        filaPersonas.add(crearEtiqueta("Cajero:"));
        cbxCajero = pUtil.estilizarCombo(new JComboBox<>());
        cbxCajero.setPrototypeDisplayValue(new Cajero(0, "0", "Nombre del empleado", "0", "Turno"));
        filaPersonas.add(cbxCajero);

        filaPersonas.add(crearEtiqueta("Cliente:"));
        cbxCliente = pUtil.estilizarCombo(new JComboBox<>());
        cbxCliente.setPrototypeDisplayValue(new Cliente(0, "0", "Sin cliente (ticket)", "0", "Cliente"));
        DefaultListCellRenderer render = new DefaultListCellRenderer();
        cbxCliente.setRenderer((lista, cliente, indice, seleccionado, foco) ->
                render.getListCellRendererComponent(lista, cliente == null ? "Sin cliente (ticket)" : cliente,
                        indice, seleccionado, foco));
        filaPersonas.add(cbxCliente);

        filaPersonas.add(crearEtiqueta("Comprobante:"));
        cbxComprobante = pUtil.estilizarCombo(new JComboBox<>(new String[] {"Ticket", "Factura"}));
        cbxComprobante.setPreferredSize(new Dimension(115, 34));
        filaPersonas.add(cbxComprobante);

        lblAvisoFactura = new JLabel("Seleccione un cliente para facturar");
        lblAvisoFactura.setFont(pUtil.FONT_SMALL);
        lblAvisoFactura.setForeground(pUtil.DANGER_TEXT);
        lblAvisoFactura.setVisible(false);
        filaPersonas.add(lblAvisoFactura);

        JPanel filaProducto = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filaProducto.setOpaque(false);
        filaProducto.add(crearEtiqueta("Código de barras:"));
        tbxCodigo = pUtil.estilizarCampo(new JTextField(16));
        tbxCodigo.setToolTipText("Escriba o escanee el código y presione Enter");
        tbxCodigo.addActionListener(e -> pUtil.validarEntrada(this, this::agregarPorCodigo));
        filaProducto.add(tbxCodigo);

        filaProducto.add(crearEtiqueta("Cantidad:"));
        tbxCantidad = pUtil.estilizarCampo(new JTextField("1", 5));
        tbxCantidad.setPreferredSize(new Dimension(68, 34));
        tbxCantidad.addActionListener(e -> pUtil.validarEntrada(this, this::agregarPorCodigo));
        filaProducto.add(tbxCantidad);

        JButton btnAgregar = pUtil.botonPrimario("Agregar");
        btnAgregar.setToolTipText("Agrega al carrito el producto con el código ingresado");
        btnAgregar.addActionListener(e -> pUtil.validarEntrada(this, this::agregarPorCodigo));
        filaProducto.add(btnAgregar);

        JButton btnCatalogo = pUtil.botonSecundario("Buscar en catálogo");
        btnCatalogo.setToolTipText("Abre la lista de productos para elegir uno por nombre");
        btnCatalogo.addActionListener(e -> abrirSelectorProducto());
        filaProducto.add(btnCatalogo);

        JButton btnQuitar = pUtil.botonPeligro("Quitar ítem");
        btnQuitar.setToolTipText("Elimina la fila seleccionada del carrito");
        btnQuitar.addActionListener(e -> pUtil.validarEntrada(this, this::quitar));
        filaProducto.add(btnQuitar);

        cardControles.add(filaPersonas);
        cardControles.add(Box.createVerticalStrut(4));
        cardControles.add(filaProducto);
        zonaSuperior.add(cardControles);
        add(zonaSuperior, BorderLayout.NORTH);

        JPanel cardTabla = pUtil.tarjeta();
        JLabel lblCarrito = new JLabel("Detalle de la venta actual");
        lblCarrito.setFont(pUtil.FONT_SECTION);
        lblCarrito.setForeground(pUtil.TEXT_PRIMARY);
        cardTabla.add(lblCarrito, BorderLayout.NORTH);

        tabla = new JTable(modelo);
        pUtil.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
        pUtil.alinearDerecha(tabla, 2, 3, 4);
        cardTabla.add(pUtil.envolverTabla(tabla), BorderLayout.CENTER);
        add(cardTabla, BorderLayout.CENTER);

        add(crearPanelCobro(), BorderLayout.SOUTH);

        cbxComprobante.addActionListener(e -> actualizarAvisoFactura());
        cbxCliente.addActionListener(e -> actualizarAvisoFactura());
        cbxCajero.addActionListener(e -> actualizarImportes());
    }

    private JPanel crearAvisoCajaCerrada() {
        JPanel aviso = new JPanel(new BorderLayout(12, 0));
        aviso.setBackground(pUtil.WARNING_BG);
        aviso.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(pUtil.WARNING_BORDER, 1),
                new EmptyBorder(8, 14, 8, 14)));
        aviso.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel lbl = new JLabel("La caja está cerrada. Abra un turno antes de registrar una venta.");
        lbl.setFont(pUtil.FONT_BOLD);
        lbl.setForeground(pUtil.WARNING_TEXT);
        aviso.add(lbl, BorderLayout.CENTER);

        JButton btnAbrir = pUtil.botonSecundario("Ir a abrir caja");
        btnAbrir.addActionListener(e -> pInicio.irA(pInicio.VISTA_CAJA));
        aviso.add(btnAbrir, BorderLayout.EAST);

        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.setBorder(new EmptyBorder(0, 0, 10, 0));
        envoltorio.add(aviso, BorderLayout.CENTER);
        return envoltorio;
    }

    private JPanel crearPanelCobro() {
        JPanel cardCobro = pUtil.tarjeta();
        cardCobro.setLayout(new BorderLayout(18, 0));

        JPanel izquierda = new JPanel();
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        izquierda.setOpaque(false);

        JPanel filaDescPago = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filaDescPago.setOpaque(false);
        filaDescPago.add(crearEtiqueta("Descuento:"));
        cbxDescuento = pUtil.estilizarCombo(new JComboBox<>(new String[] {"Sin descuento", "Monto (Bs)", "Porcentaje (%)"}));
        filaDescPago.add(cbxDescuento);
        tbxDescuento = pUtil.estilizarCampo(new JTextField(7));
        tbxDescuento.setPreferredSize(new Dimension(85, 34));
        tbxDescuento.setEnabled(false);
        filaDescPago.add(tbxDescuento);

        filaDescPago.add(Box.createHorizontalStrut(10));
        filaDescPago.add(crearEtiqueta("Método de pago:"));
        cbxPago = pUtil.estilizarCombo(new JComboBox<>(new String[] {"Efectivo", "Tarjeta", "QR"}));
        cbxPago.setPreferredSize(new Dimension(120, 34));
        filaDescPago.add(cbxPago);
        izquierda.add(filaDescPago);

        JPanel panelMetodos = new JPanel(new CardLayout());
        panelMetodos.setOpaque(false);

        JPanel panelEfectivo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelEfectivo.setOpaque(false);
        panelEfectivo.add(crearEtiqueta("Efectivo recibido (Bs):"));
        tbxRecibido = pUtil.estilizarCampo(new JTextField(10));
        panelEfectivo.add(tbxRecibido);
        lblCambio = new JLabel("Cambio: —");
        lblCambio.setFont(pUtil.FONT_SECTION);
        lblCambio.setForeground(pUtil.TEXT_SECONDARY);
        panelEfectivo.add(lblCambio);
        panelMetodos.add(panelEfectivo, "Efectivo");

        JPanel panelTarjeta = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelTarjeta.setOpaque(false);
        panelTarjeta.add(crearEtiqueta("Últimos 4 dígitos:"));
        tbxUltimos = pUtil.estilizarCampo(new JTextField(5));
        tbxUltimos.setPreferredSize(new Dimension(75, 34));
        panelTarjeta.add(tbxUltimos);
        cbxTarjeta = pUtil.estilizarCombo(new JComboBox<>(new String[] {"Débito", "Crédito"}));
        cbxTarjeta.setPreferredSize(new Dimension(105, 34));
        panelTarjeta.add(cbxTarjeta);
        panelTarjeta.add(crearEtiqueta("Nº autorización:"));
        tbxAutorizacion = pUtil.estilizarCampo(new JTextField(13));
        panelTarjeta.add(tbxAutorizacion);
        panelMetodos.add(panelTarjeta, "Tarjeta");

        JPanel panelQR = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelQR.setOpaque(false);
        panelQR.add(crearEtiqueta("Código de transacción:"));
        tbxTransaccion = pUtil.estilizarCampo(new JTextField(14));
        panelQR.add(tbxTransaccion);
        panelQR.add(crearEtiqueta("Banco origen:"));
        tbxBanco = pUtil.estilizarCampo(new JTextField(14));
        panelQR.add(tbxBanco);
        panelMetodos.add(panelQR, "QR");

        izquierda.add(panelMetodos);
        cardCobro.add(izquierda, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new BorderLayout(0, 10));
        derecha.setBackground(pUtil.PAPER_BG);
        derecha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(pUtil.BORDER_LIGHT, 1),
                new EmptyBorder(10, 16, 10, 16)));
        derecha.setPreferredSize(new Dimension(360, 128));

        JPanel resumen = new JPanel(new GridBagLayout());
        resumen.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(1, 4, 1, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblSubtotal = new JLabel("Bs 0.00");
        lblSubtotal.setFont(pUtil.FONT_BOLD);
        lblDescuento = new JLabel("Bs 0.00");
        lblDescuento.setFont(pUtil.FONT_BOLD);
        lblTotal = new JLabel("Bs 0.00");
        lblTotal.setFont(pUtil.FONT_TOTAL);
        lblTotal.setForeground(pUtil.PRIMARY);

        agregarFilaResumen(resumen, gbc, 0, "Subtotal:", lblSubtotal);
        agregarFilaResumen(resumen, gbc, 1, "Descuento:", lblDescuento);
        agregarFilaResumen(resumen, gbc, 2, "Total a pagar:", lblTotal);
        derecha.add(resumen, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        JButton btnVaciar = pUtil.botonSecundario("Vaciar carrito");
        btnVaciar.addActionListener(e -> {
            if (!carrito.isEmpty() && pUtil.confirmar(this, "¿Desea vaciar el carrito actual?")) {
                limpiar();
            }
        });
        acciones.add(btnVaciar);

        JButton btnCobrar = pUtil.botonExito("Cobrar y emitir");
        btnCobrar.addActionListener(e -> pUtil.validarEntrada(this, this::cobrar));
        acciones.add(btnCobrar);
        derecha.add(acciones, BorderLayout.SOUTH);

        cardCobro.add(derecha, BorderLayout.EAST);

        cbxPago.addActionListener(e -> {
            ((CardLayout) panelMetodos.getLayout()).show(panelMetodos, (String) cbxPago.getSelectedItem());
            actualizarImportes();
        });
        cbxDescuento.addActionListener(e -> {
            boolean activo = cbxDescuento.getSelectedIndex() > 0;
            tbxDescuento.setEnabled(activo);
            if (!activo) {
                tbxDescuento.setText("");
            }
            actualizarImportes();
        });
        observar(tbxDescuento);
        observar(tbxRecibido);

        return cardCobro;
    }

    private void agregarFilaResumen(JPanel panel, GridBagConstraints gbc, int fila, String titulo, JLabel valor) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(fila == 2 ? pUtil.FONT_SECTION : pUtil.FONT_SMALL);
        lbl.setForeground(fila == 2 ? pUtil.TEXT_PRIMARY : pUtil.TEXT_MUTED);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        valor.setHorizontalAlignment(JLabel.RIGHT);
        panel.add(valor, gbc);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(pUtil.FONT_BOLD);
        lbl.setForeground(pUtil.TEXT_SECONDARY);
        return lbl;
    }

    void alMostrar() {
        cargarPersonas();
        pInicio.notificarCambioCaja();
    }

    void actualizarAvisoCaja(boolean abierta) {
        panelAvisoCaja.setVisible(!abierta);
        revalidate();
        repaint();
    }

    private void actualizarAvisoFactura() {
        boolean faltaCliente = cbxComprobante.getSelectedIndex() == 1 && cbxCliente.getSelectedItem() == null;
        lblAvisoFactura.setVisible(faltaCliente);
    }

    private void cargarPersonas() {
        Cajero cajeroActual = (Cajero) cbxCajero.getSelectedItem();
        Cliente clienteActual = (Cliente) cbxCliente.getSelectedItem();
        pUtil.tarea(this, () -> Map.entry(pInicio.sistema.listarCajeros("", false),
                pInicio.sistema.listarClientes("")), personas -> {
            cbxCajero.removeAllItems();
            for (Cajero fila : personas.getKey()) {
                cbxCajero.addItem(fila);
                if (cajeroActual != null && fila.getIdPersona() == cajeroActual.getIdPersona()) {
                    cbxCajero.setSelectedItem(fila);
                }
            }
            cbxCliente.removeAllItems();
            cbxCliente.addItem(null);
            for (Cliente fila : personas.getValue()) {
                cbxCliente.addItem(fila);
                if (clienteActual != null && fila.getIdPersona() == clienteActual.getIdPersona()) {
                    cbxCliente.setSelectedItem(fila);
                }
            }
            actualizarAvisoFactura();
            tbxCodigo.requestFocusInWindow();
        });
    }

    private void abrirSelectorProducto() {
        Window padre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(padre, "Buscar producto en catálogo", JDialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(720, 460);
        dialogo.setLocationRelativeTo(this);

        JPanel cont = new JPanel(new BorderLayout(0, 10));
        cont.setBackground(pUtil.BG_APP);
        cont.setBorder(new EmptyBorder(14, 14, 14, 14));
        dialogo.setContentPane(cont);

        DefaultTableModel modCat = pUtil.modelo("Código", "Producto", "Precio (Bs)", "Stock");
        JTable tblCat = new JTable(modCat);
        pUtil.estilizarTabla(tblCat);
        tblCat.setAutoCreateRowSorter(true);
        tblCat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCat.getColumnModel().getColumn(1).setPreferredWidth(260);
        pUtil.alinearDerecha(tblCat, 2, 3);

        List<Producto> listaActual = new ArrayList<>();

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.add(crearEtiqueta("Buscar:"));
        JTextField tbxFiltro = pUtil.estilizarCampo(new JTextField(20));
        barra.add(tbxFiltro);

        Runnable cargarCat = () -> {
            String texto = tbxFiltro.getText();
            pUtil.tarea(dialogo, () -> pInicio.sistema.listarProductos(texto), datos -> {
                listaActual.clear();
                listaActual.addAll(datos);
                modCat.setRowCount(0);
                for (Producto p : datos) {
                    modCat.addRow(new Object[] {p.getCodigo(), p.getNombre(),
                            Venta.formatoMonto(p.getPrecioUnitario()), p.getStock()});
                }
            });
        };

        JButton btnBuscar = pUtil.botonPrimario("Buscar");
        btnBuscar.addActionListener(e -> cargarCat.run());
        tbxFiltro.addActionListener(e -> cargarCat.run());
        barra.add(btnBuscar);

        JButton btnLimpiar = pUtil.botonSecundario("Limpiar");
        btnLimpiar.addActionListener(e -> {
            tbxFiltro.setText("");
            cargarCat.run();
        });
        barra.add(btnLimpiar);

        JButton btnRefrescar = pUtil.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargarCat.run());
        barra.add(btnRefrescar);
        cont.add(barra, BorderLayout.NORTH);
        cont.add(pUtil.envolverTabla(tblCat), BorderLayout.CENTER);

        Runnable elegir = () -> {
            int fila = tblCat.getSelectedRow();
            if (fila < 0) {
                throw new IllegalArgumentException("Seleccione un producto de la lista.");
            }
            Producto p = listaActual.get(tblCat.convertRowIndexToModel(fila));
            tbxCodigo.setText(p.getCodigo());
            dialogo.dispose();
            tbxCantidad.requestFocusInWindow();
            tbxCantidad.selectAll();
        };

        tblCat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    pUtil.validarEntrada(dialogo, elegir);
                }
            }
        });

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.setOpaque(false);
        JButton btnCancelar = pUtil.botonSecundario("Cancelar");
        btnCancelar.addActionListener(e -> dialogo.dispose());
        pie.add(btnCancelar);
        JButton btnSeleccionar = pUtil.botonPrimario("Seleccionar");
        btnSeleccionar.addActionListener(e -> pUtil.validarEntrada(dialogo, elegir));
        pie.add(btnSeleccionar);
        cont.add(pie, BorderLayout.SOUTH);

        cargarCat.run();
        dialogo.setVisible(true);
    }

    private void agregarPorCodigo() {
        String codigo = tbxCodigo.getText();
        int cantidad = pUtil.entero(tbxCantidad.getText(), "Cantidad");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        pUtil.tarea(this, () -> pInicio.sistema.buscarProductoPorCodigo(codigo),
                producto -> agregar(producto, cantidad));
    }

    private void agregar(Producto producto, int cantidad) {
        DetalleVenta anterior = carrito.get(producto.getIdProducto());
        int total = anterior == null ? cantidad : Math.addExact(anterior.getCantidad(), cantidad);
        if (!producto.verificarStock(total)) {
            throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre()
                    + ". Disponible: " + producto.getStock() + ".");
        }
        carrito.put(producto.getIdProducto(), new DetalleVenta(producto, total));
        tbxCodigo.setText("");
        tbxCantidad.setText("1");
        actualizarCarrito();
        tbxCodigo.requestFocusInWindow();
    }

    private void quitar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Seleccione un producto del carrito para quitarlo.");
        }
        List<Integer> ids = new ArrayList<>(carrito.keySet());
        carrito.remove(ids.get(tabla.convertRowIndexToModel(fila)));
        actualizarCarrito();
    }

    private void actualizarCarrito() {
        modelo.setRowCount(0);
        for (DetalleVenta detalle : carrito.values()) {
            Producto producto = detalle.getProducto();
            modelo.addRow(new Object[] {producto.getCodigo(), producto.getNombre(), detalle.getCantidad(),
                    Venta.formatoMonto(detalle.getPrecioUnitario()), Venta.formatoMonto(detalle.getSubtotalLinea())});
        }
        actualizarImportes();
    }

    private Venta prepararVenta() {
        Cajero cajero = (Cajero) cbxCajero.getSelectedItem();
        if (cajero == null) {
            throw new IllegalArgumentException("Seleccione un cajero activo.");
        }
        Venta venta = new Venta((Cliente) cbxCliente.getSelectedItem(), cajero);
        carrito.values().forEach(venta::agregarDetalle);
        venta.setEmitirFactura(cbxComprobante.getSelectedIndex() == 1);
        venta.setDescuento(leerDescuento());
        venta.calcularTotal();
        return venta;
    }

    private IDescuento leerDescuento() {
        return switch (cbxDescuento.getSelectedIndex()) {
            case 1 -> new DescuentoMonto(pUtil.decimal(tbxDescuento.getText(), "Descuento"), "Monto fijo");
            case 2 -> new DescuentoPorcentaje(pUtil.decimal(tbxDescuento.getText(), "Descuento"), "Porcentaje");
            default -> null;
        };
    }

    private void actualizarImportes() {
        lblCambio.setText("Cambio: —");
        lblCambio.setForeground(pUtil.TEXT_SECONDARY);
        Venta venta;
        try {
            venta = prepararVenta();
        } catch (IllegalArgumentException e) {
            lblSubtotal.setText("Bs 0.00");
            lblDescuento.setText("Bs 0.00");
            lblTotal.setText(carrito.isEmpty() ? "Bs 0.00" : "Revise descuento");
            return;
        }
        lblSubtotal.setText(Venta.formatoMonto(venta.getSubtotal()));
        lblDescuento.setText(Venta.formatoMonto(venta.getTotalDescuento()));
        lblTotal.setText(Venta.formatoMonto(venta.getTotalFinal()));

        if (cbxPago.getSelectedIndex() == 0 && !tbxRecibido.getText().isBlank() && !carrito.isEmpty()) {
            try {
                PagoEfectivo pago = leerEfectivo(venta);
                if (pago.procesarPago()) {
                    lblCambio.setText("Cambio: " + Venta.formatoMonto(pago.getCambio()));
                    lblCambio.setForeground(pUtil.SUCCESS_TEXT);
                } else {
                    lblCambio.setText("Efectivo insuficiente");
                    lblCambio.setForeground(pUtil.DANGER_TEXT);
                }
            } catch (IllegalArgumentException e) {
                lblCambio.setText("Monto inválido");
                lblCambio.setForeground(pUtil.DANGER_TEXT);
            }
        }
    }

    private PagoEfectivo leerEfectivo(Venta venta) {
        return new PagoEfectivo(pUtil.decimal(tbxRecibido.getText(), "Monto recibido"), venta.getTotalFinal());
    }

    private void cobrar() {
        Venta venta = prepararVenta();
        if (carrito.isEmpty()) {
            throw new IllegalArgumentException("Agregue al menos un producto al carrito.");
        }
        IMetodoPago pago = switch (cbxPago.getSelectedIndex()) {
            case 1 -> new PagoTarjeta(tbxUltimos.getText(), (String) cbxTarjeta.getSelectedItem(),
                    tbxAutorizacion.getText());
            case 2 -> new PagoQR(tbxTransaccion.getText(), tbxBanco.getText());
            default -> leerEfectivo(venta);
        };
        venta.setMetodoPago(pago);
        venta.prepararRegistro();
        if (!(pago instanceof PagoEfectivo) && !pUtil.confirmar(this,
                "¿Confirmó el pago de " + Venta.formatoMonto(venta.getTotalFinal()) + " con tarjeta o QR?")) {
            return;
        }
        pUtil.tareaBloqueante(this, () -> {
            pInicio.sistema.registrarVenta(venta);
            return venta.emitirComprobante();
        }, this::mostrarComprobante);
    }

    private void mostrarComprobante(Comprobante comprobante) {
        limpiar();
        pInicio.notificarCambioCaja();
        pComprobante.mostrarDialogo(this, "Comprobante emitido · " + comprobante.getNumero(),
                comprobante.getNumero(), comprobante);
    }

    private void limpiar() {
        carrito.clear();
        cbxDescuento.setSelectedIndex(0);
        tbxDescuento.setText("");
        tbxRecibido.setText("");
        tbxUltimos.setText("");
        tbxAutorizacion.setText("");
        tbxTransaccion.setText("");
        tbxBanco.setText("");
        actualizarCarrito();
        tbxCodigo.requestFocusInWindow();
    }

    private void observar(JTextComponent campo) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarImportes(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarImportes(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarImportes(); }
        });
    }
}
