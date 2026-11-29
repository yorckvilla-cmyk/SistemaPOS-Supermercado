package Presentacion;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import Logica.Caja;
import Logica.Cajero;
import Logica.Venta;

public class pCaja extends JPanel {
    private static final long serialVersionUID = 1L;
    private JLabel lblEstado;
    private JLabel lblApertura;
    private JLabel lblSaldo;
    private JLabel lblInstruccion;
    private JLabel lblLocal;
    private JTextField tbxMontoInicial;
    private JComboBox<Cajero> cbxCajero;
    private JButton btnAbrir;
    private Caja caja;

    public pCaja() {
        setLayout(new BorderLayout(0, 14));
        setBackground(pUtil.BG_APP);

        JPanel kpis = new JPanel(new GridLayout(1, 3, 14, 0));
        kpis.setOpaque(false);
        lblEstado = new JLabel("Consultando…");
        lblApertura = new JLabel("—");
        lblSaldo = new JLabel("—");
        kpis.add(pUtil.tarjetaKpi("Estado de caja Nº 1", lblEstado, pUtil.PRIMARY));
        kpis.add(pUtil.tarjetaKpi("Última apertura", lblApertura, pUtil.TEXT_SECONDARY));
        kpis.add(pUtil.tarjetaKpi("Efectivo esperado en caja", lblSaldo, pUtil.SUCCESS));
        lblApertura.setFont(pUtil.FONT_BOLD);
        add(kpis, BorderLayout.NORTH);

        JPanel cardCentral = pUtil.tarjeta();
        cardCentral.setLayout(new BorderLayout(0, 14));

        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setOpaque(false);
        JLabel lblTit = new JLabel("Apertura de turno");
        lblTit.setFont(pUtil.FONT_SECTION);
        lblTit.setForeground(pUtil.TEXT_PRIMARY);
        lblInstruccion = new JLabel("Cargando estado actual de la caja…");
        lblInstruccion.setFont(pUtil.FONT_BODY);
        lblInstruccion.setForeground(pUtil.TEXT_SECONDARY);
        encabezado.add(lblTit);
        encabezado.add(Box.createVerticalStrut(4));
        encabezado.add(lblInstruccion);
        cardCentral.add(encabezado, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        formulario.setOpaque(false);
        JLabel lblCajero = new JLabel("Cajero responsable:");
        lblCajero.setFont(pUtil.FONT_BOLD);
        lblCajero.setForeground(pUtil.TEXT_SECONDARY);
        formulario.add(lblCajero);

        cbxCajero = pUtil.estilizarCombo(new JComboBox<>());
        cbxCajero.setPreferredSize(new Dimension(210, 34));
        formulario.add(cbxCajero);

        JLabel lblMonto = new JLabel("Monto inicial (Bs):");
        lblMonto.setFont(pUtil.FONT_BOLD);
        lblMonto.setForeground(pUtil.TEXT_SECONDARY);
        formulario.add(lblMonto);

        tbxMontoInicial = pUtil.estilizarCampo(new JTextField(10));
        formulario.add(tbxMontoInicial);

        btnAbrir = pUtil.botonExito("Abrir caja");
        btnAbrir.setEnabled(false);
        btnAbrir.addActionListener(e -> pUtil.validarEntrada(this, this::abrirCaja));
        formulario.add(btnAbrir);

        JPanel centroEnvoltorio = new JPanel(new BorderLayout());
        centroEnvoltorio.setOpaque(false);
        centroEnvoltorio.add(formulario, BorderLayout.NORTH);
        cardCentral.add(centroEnvoltorio, BorderLayout.CENTER);

        lblLocal = new JLabel("Respaldo local (.dat): consultando…");
        lblLocal.setFont(pUtil.FONT_SMALL);
        lblLocal.setForeground(pUtil.TEXT_MUTED);
        lblLocal.setBorder(new EmptyBorder(6, 0, 0, 0));
        cardCentral.add(lblLocal, BorderLayout.SOUTH);

        add(cardCentral, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        JButton btnRefrescar = pUtil.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> consultar());
        acciones.add(btnRefrescar);

        JButton btnIrCierre = pUtil.botonPrimario("Ir a arqueo y cierre");
        btnIrCierre.addActionListener(e -> pInicio.irA(pInicio.VISTA_CIERRE));
        acciones.add(btnIrCierre);
        add(acciones, BorderLayout.SOUTH);
    }

    void alMostrar() {
        consultar();
    }

    private void consultar() {
        pUtil.tarea(this, () -> pInicio.sistema.leerConfiguracion(), configuracion -> {
            lblLocal.setText(configuracion.map(c -> "Configuración local (.dat): Caja Nº " + c.numeroCaja()
                    + " · " + Venta.formatoMonto(c.montoInicial()) + " · "
                    + c.fechaApertura().toString().replace('T', ' '))
                    .orElse("Configuración local (.dat): se guarda automáticamente al abrir caja."));
            consultarBase();
        }, error -> {
            lblLocal.setText("Configuración local (.dat): archivo ilegible.");
            consultarBase();
        });
    }

    private void consultarBase() {
        pUtil.tarea(this, () -> Map.entry(pInicio.sistema.obtenerCaja(),
                pInicio.sistema.listarCajeros("", false)), estado -> {
            cbxCajero.removeAllItems();
            for (Cajero fila : estado.getValue()) {
                cbxCajero.addItem(fila);
            }
            mostrar(estado.getKey());
        });
    }

    private void mostrar(Caja resultado) {
        caja = resultado;
        if (caja.isEstadoAbierta()) {
            lblEstado.setText("ABIERTA");
            lblEstado.setForeground(pUtil.SUCCESS_TEXT);
            lblInstruccion.setText("La caja se encuentra abierta. Para iniciar un nuevo turno, cierre primero el turno actual desde Arqueo y cierres.");
        } else {
            lblEstado.setText("CERRADA");
            lblEstado.setForeground(pUtil.DANGER_TEXT);
            lblInstruccion.setText("Seleccione el cajero responsable e ingrese el fondo inicial en efectivo para abrir la caja.");
        }
        String cajeroTexto = caja.getCajeroApertura() == null ? "" : " · " + caja.getCajeroApertura().getNombre();
        lblApertura.setText(caja.getFechaApertura() == null ? "Sin registros"
                : caja.getFechaApertura().toString().replace('T', ' ') + cajeroTexto);
        lblSaldo.setText(caja.isEstadoAbierta() ? Venta.formatoMonto(caja.calcularTotalCaja()) : "—");
        tbxMontoInicial.setText(String.valueOf(caja.getMontoInicial()));
        tbxMontoInicial.setEnabled(!caja.isEstadoAbierta());
        cbxCajero.setEnabled(!caja.isEstadoAbierta());
        btnAbrir.setEnabled(!caja.isEstadoAbierta() && cbxCajero.getItemCount() > 0);
    }

    private void abrirCaja() {
        Cajero cajero = (Cajero) cbxCajero.getSelectedItem();
        double monto = pUtil.decimal(tbxMontoInicial.getText(), "Monto inicial");
        pUtil.tareaBloqueante(this, () -> pInicio.sistema.abrirCaja(cajero, monto), resultado -> {
            mostrar(resultado);
            pInicio.notificarCambioCaja();
            guardarLocalAutomatico(resultado);
        });
    }

    private void guardarLocalAutomatico(Caja actual) {
        pUtil.tarea(this, () -> {
            pInicio.sistema.guardarConfiguracion(actual);
            return actual;
        }, guardada -> {
            lblLocal.setText("Configuración local (.dat) actualizada: Caja Nº " + guardada.getNumeroCaja()
                    + " · " + Venta.formatoMonto(guardada.getMontoInicial())
                    + " · " + guardada.getFechaApertura().toString().replace('T', ' '));
            pUtil.avisar(this, "Caja Nº " + guardada.getNumeroCaja() + " abierta correctamente.");
        });
    }
}
