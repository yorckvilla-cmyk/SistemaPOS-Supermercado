package Presentacion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import Logica.Cajero;

public class pCajero extends JDialog {
    private static final long serialVersionUID = 1L;
    private JTextField tbxCI;
    private JTextField tbxNombre;
    private JTextField tbxCodigo;
    private JTextField tbxTurno;
    private Cajero actual;
    private Runnable alGuardar = () -> {};

    public pCajero() {
        this((Window) null);
    }

    private pCajero(Window padre) {
        super(padre, "Nuevo cajero", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(480, 320);
        setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(pUtil.BG_APP);
        raiz.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(raiz);

        JPanel card = pUtil.tarjeta();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tbxCI = pUtil.estilizarCampo(new JTextField(20));
        tbxNombre = pUtil.estilizarCampo(new JTextField(20));
        tbxCodigo = pUtil.estilizarCampo(new JTextField(20));
        tbxTurno = pUtil.estilizarCampo(new JTextField(20));

        agregarCampo(card, gbc, 0, "CI:", tbxCI);
        agregarCampo(card, gbc, 1, "Nombre:", tbxNombre);
        agregarCampo(card, gbc, 2, "Código de empleado:", tbxCodigo);
        agregarCampo(card, gbc, 3, "Turno:", tbxTurno);
        raiz.add(card, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        JButton btnCancelar = pUtil.botonSecundario("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        acciones.add(btnCancelar);

        JButton btnGuardar = pUtil.botonPrimario("Guardar");
        btnGuardar.addActionListener(e -> pUtil.validarEntrada(this, this::guardar));
        acciones.add(btnGuardar);
        raiz.add(acciones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnGuardar);
    }

    public pCajero(Component origen, Cajero actual, Runnable alGuardar) {
        this(origen instanceof Window w ? w : SwingUtilities.getWindowAncestor(origen));
        this.actual = actual;
        this.alGuardar = alGuardar;
        if (actual != null) {
            setTitle("Editar cajero");
            tbxCI.setText(actual.getCi());
            tbxNombre.setText(actual.getNombre());
            tbxCodigo.setText(actual.getCodigoEmpleado());
            tbxTurno.setText(actual.getTurno());
        }
        setLocationRelativeTo(origen);
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JTextField campo) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(pUtil.FONT_BOLD);
        lbl.setForeground(pUtil.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(campo, gbc);
    }

    private void guardar() {
        int id = actual == null ? 0 : actual.getIdPersona();
        Cajero nuevo = new Cajero(id, tbxCI.getText(),
                tbxNombre.getText(),
                tbxCodigo.getText(),
                tbxTurno.getText());
        pUtil.tareaBloqueante(this, () -> {
            pInicio.sistema.guardarCajero(nuevo);
            return nuevo;
        }, guardado -> {
            dispose();
            alGuardar.run();
        });
    }
}
