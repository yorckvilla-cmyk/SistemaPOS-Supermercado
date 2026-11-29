package Presentacion;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import Logica.Caja;
import Logica.SistemaPOS;
import Logica.Venta;

public class pInicio extends JFrame {
    private static final long serialVersionUID = 1L;
    static final SistemaPOS sistema = new SistemaPOS("Supermercado POS");

    static final String VISTA_VENTA = "VENTA";
    static final String VISTA_CAJA = "CAJA";
    static final String VISTA_CIERRE = "CIERRE";
    static final String VISTA_PRODUCTOS = "PRODUCTOS";
    static final String VISTA_CLIENTES = "CLIENTES";
    static final String VISTA_CAJEROS = "CAJEROS";
    static final String VISTA_COMPROBANTES = "COMPROBANTES";
    static final String VISTA_REPORTE = "REPORTE";

    private static pInicio instancia;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelContenido = new JPanel(cardLayout);
    private final Map<String, BotonNav> botonesNav = new LinkedHashMap<>();
    private final Map<String, Runnable> alEntrar = new LinkedHashMap<>();
    private final Map<String, String[]> encabezados = new LinkedHashMap<>();

    private JLabel lblTituloModulo;
    private JLabel lblSubtituloModulo;
    private JLabel lblBadgeCaja;
    private String vistaActual = VISTA_VENTA;

    private pVenta vistaVenta;
    private pCaja vistaCaja;
    private pCierreCaja vistaCierre;
    private pListarProductos vistaProductos;
    private pListarClientes vistaClientes;
    private pListarCajeros vistaCajeros;
    private pComprobante vistaComprobante;
    private pReporteCajero vistaReporte;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            pUtil.aplicarTema();
            pInicio ventana = new pInicio();
            ventana.setVisible(true);
        });
    }

    public pInicio() {
        instancia = this;
        setTitle(sistema.getNombreSupermercado() + " — Punto de Venta y Facturación");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 740);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(pUtil.BG_APP);
        setContentPane(raiz);

        raiz.add(crearSidebar(), BorderLayout.WEST);

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(pUtil.BG_APP);
        derecha.add(crearHeader(), BorderLayout.NORTH);

        panelContenido.setBackground(pUtil.BG_APP);
        panelContenido.setBorder(new EmptyBorder(16, 18, 16, 18));
        registrarVistas();
        derecha.add(panelContenido, BorderLayout.CENTER);
        raiz.add(derecha, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                mostrarVista(VISTA_VENTA);
                refrescarEstadoCaja();
            }
        });
    }

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(pUtil.BG_SIDEBAR);
        sidebar.setBorder(new EmptyBorder(18, 12, 16, 12));

        JPanel marca = new JPanel();
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setOpaque(false);
        marca.setBorder(new EmptyBorder(2, 10, 18, 10));
        JLabel lblMarca = new JLabel("Supermercado POS");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblMarca.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Punto de Venta y Facturación");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(pUtil.TEXT_SIDEBAR_SECTION);
        marca.add(lblMarca);
        marca.add(Box.createVerticalStrut(3));
        marca.add(lblSub);
        sidebar.add(marca, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);

        agregarSeccion(menu, "OPERACIÓN");
        agregarItem(menu, VISTA_VENTA, "Punto de venta");
        agregarItem(menu, VISTA_CAJA, "Caja y apertura");
        agregarItem(menu, VISTA_CIERRE, "Arqueo y cierres");

        menu.add(Box.createVerticalStrut(12));
        agregarSeccion(menu, "CATÁLOGOS");
        agregarItem(menu, VISTA_PRODUCTOS, "Productos");
        agregarItem(menu, VISTA_CLIENTES, "Clientes");
        agregarItem(menu, VISTA_CAJEROS, "Cajeros");

        menu.add(Box.createVerticalStrut(12));
        agregarSeccion(menu, "CONSULTAS");
        agregarItem(menu, VISTA_COMPROBANTES, "Comprobantes");
        agregarItem(menu, VISTA_REPORTE, "Reporte por cajero");

        sidebar.add(menu, BorderLayout.CENTER);

        BotonNav btnSalir = new BotonNav("Salir del sistema");
        btnSalir.addActionListener(e -> {
            if (pUtil.confirmar(this, "¿Desea cerrar Supermercado POS?")) {
                dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
            }
        });
        sidebar.add(btnSalir, BorderLayout.SOUTH);
        return sidebar;
    }

    private void agregarSeccion(JPanel contenedor, String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(pUtil.TEXT_SIDEBAR_SECTION);
        lbl.setBorder(new EmptyBorder(6, 12, 6, 8));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        contenedor.add(lbl);
    }

    private void agregarItem(JPanel contenedor, String clave, String etiqueta) {
        BotonNav btn = new BotonNav(etiqueta);
        btn.addActionListener(e -> mostrarVista(clave));
        botonesNav.put(clave, btn);
        contenedor.add(btn);
        contenedor.add(Box.createVerticalStrut(4));
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 66));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, pUtil.BORDER_LIGHT),
                new EmptyBorder(10, 20, 10, 20)));

        JPanel titulos = new JPanel();
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.setOpaque(false);
        lblTituloModulo = new JLabel("Punto de venta");
        lblTituloModulo.setFont(pUtil.FONT_TITLE);
        lblTituloModulo.setForeground(pUtil.TEXT_PRIMARY);
        lblSubtituloModulo = new JLabel("Escanee o busque productos, aplique descuentos y emita comprobantes.");
        lblSubtituloModulo.setFont(pUtil.FONT_SUBTITLE);
        lblSubtituloModulo.setForeground(pUtil.TEXT_MUTED);
        titulos.add(lblTituloModulo);
        titulos.add(lblSubtituloModulo);
        header.add(titulos, BorderLayout.WEST);

        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        panelEstado.setOpaque(false);
        lblBadgeCaja = new JLabel("Consultando caja…");
        lblBadgeCaja.setOpaque(true);
        lblBadgeCaja.setFont(pUtil.FONT_BOLD);
        lblBadgeCaja.setBackground(pUtil.NEUTRAL_BG);
        lblBadgeCaja.setForeground(pUtil.TEXT_SECONDARY);
        lblBadgeCaja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(pUtil.BORDER_LIGHT, 1, true),
                new EmptyBorder(6, 12, 6, 12)));
        lblBadgeCaja.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblBadgeCaja.setToolTipText("Haga clic para administrar la apertura o estado de caja");
        lblBadgeCaja.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarVista(VISTA_CAJA);
            }
        });
        panelEstado.add(lblBadgeCaja);
        header.add(panelEstado, BorderLayout.EAST);

        return header;
    }

    private void registrarVistas() {
        vistaVenta = new pVenta();
        vistaCaja = new pCaja();
        vistaCierre = new pCierreCaja();
        vistaProductos = new pListarProductos();
        vistaClientes = new pListarClientes();
        vistaCajeros = new pListarCajeros();
        vistaComprobante = new pComprobante();
        vistaReporte = new pReporteCajero();

        agregarVista(VISTA_VENTA, vistaVenta, vistaVenta::alMostrar,
                "Punto de venta", "Escanee o busque productos, aplique descuentos y emita tickets o facturas.");
        agregarVista(VISTA_CAJA, vistaCaja, vistaCaja::alMostrar,
                "Caja y apertura", "Consulte el estado actual de la caja Nº 1 e inicie un nuevo turno.");
        agregarVista(VISTA_CIERRE, vistaCierre, vistaCierre::alMostrar,
                "Arqueo y cierres de caja", "Revise el arqueo en vivo del turno actual o consulte cierres anteriores.");
        agregarVista(VISTA_PRODUCTOS, vistaProductos, vistaProductos::alMostrar,
                "Catálogo de productos", "Administre códigos de barras, precios unitarios y stock disponible.");
        agregarVista(VISTA_CLIENTES, vistaClientes, vistaClientes::alMostrar,
                "Catálogo de clientes", "Gestione datos personales, NIT y razón social para facturación.");
        agregarVista(VISTA_CAJEROS, vistaCajeros, vistaCajeros::alMostrar,
                "Catálogo de cajeros", "Administre los cajeros habilitados, códigos de empleado y turnos.");
        agregarVista(VISTA_COMPROBANTES, vistaComprobante, vistaComprobante::alMostrar,
                "Consulta de comprobantes", "Revise facturas y tickets emitidos y expórtelos en formato texto.");
        agregarVista(VISTA_REPORTE, vistaReporte, vistaReporte::alMostrar,
                "Reporte de ventas por cajero", "Analice las ventas por cajero en un rango de fechas y exporte el resumen.");
    }

    private void agregarVista(String clave, JPanel panel, Runnable recarga, String titulo, String subtitulo) {
        panelContenido.add(panel, clave);
        alEntrar.put(clave, recarga);
        encabezados.put(clave, new String[] {titulo, subtitulo});
    }

    void mostrarVista(String clave) {
        vistaActual = clave;
        cardLayout.show(panelContenido, clave);
        for (var entry : botonesNav.entrySet()) {
            entry.getValue().setActivo(entry.getKey().equals(clave));
        }
        String[] textos = encabezados.get(clave);
        if (textos != null) {
            lblTituloModulo.setText(textos[0]);
            lblSubtituloModulo.setText(textos[1]);
        }
        Runnable recarga = alEntrar.get(clave);
        if (recarga != null) {
            recarga.run();
        }
    }

    void refrescarEstadoCaja() {
        pUtil.tarea(this, () -> sistema.obtenerCaja(), this::pintarBadgeCaja, error -> {
            lblBadgeCaja.setText("Sin conexión a MySQL");
            lblBadgeCaja.setBackground(pUtil.DANGER_BG);
            lblBadgeCaja.setForeground(pUtil.DANGER_TEXT);
        });
    }

    private void pintarBadgeCaja(Caja caja) {
        if (caja.isEstadoAbierta()) {
            lblBadgeCaja.setText("● Caja Nº " + caja.getNumeroCaja() + " ABIERTA · Efectivo: "
                    + Venta.formatoMonto(caja.calcularTotalCaja()));
            lblBadgeCaja.setBackground(pUtil.SUCCESS_BG);
            lblBadgeCaja.setForeground(pUtil.SUCCESS_TEXT);
        } else {
            lblBadgeCaja.setText("● Caja Nº " + caja.getNumeroCaja() + " CERRADA");
            lblBadgeCaja.setBackground(pUtil.DANGER_BG);
            lblBadgeCaja.setForeground(pUtil.DANGER_TEXT);
        }
        if (vistaVenta != null) {
            vistaVenta.actualizarAvisoCaja(caja.isEstadoAbierta());
        }
    }

    static void irA(String clave) {
        if (instancia != null) {
            instancia.mostrarVista(clave);
        }
    }

    static void notificarCambioCaja() {
        if (instancia != null) {
            instancia.refrescarEstadoCaja();
        }
    }

    static String getVistaActual() {
        return instancia == null ? VISTA_VENTA : instancia.vistaActual;
    }

    private static class BotonNav extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean activo;

        BotonNav(String texto) {
            super(texto);
            setFont(pUtil.FONT_BOLD);
            setForeground(new Color(226, 232, 240));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(210, 40));
            setAlignmentX(LEFT_ALIGNMENT);
            setRolloverEnabled(true);
        }

        void setActivo(boolean activo) {
            this.activo = activo;
            setForeground(activo ? Color.WHITE : new Color(203, 213, 225));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (activo) {
                g2.setColor(pUtil.BG_SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            } else if (getModel().isRollover()) {
                g2.setColor(pUtil.BG_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
