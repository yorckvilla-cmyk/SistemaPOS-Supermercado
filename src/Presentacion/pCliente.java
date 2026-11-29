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

import Logica.Cliente;

public class pCliente extends JDialog {
    private static final long serialVersionUID = 1L;
    private JTextField tbxCI;
    private JTextField tbxNombre;
    private JTextField tbxNit;
    private JTextField tbxRazonSocial;
    private Cliente actual;
    private Runnable alGuardar = () -> {};

    public pCliente() {
        this((Window) null);
    }

    private pCliente(Window padre) {
        super(padre, "Nuevo cliente", ModalityType.APPLICATION_MODAL);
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
        tbxNit = pUtil.estilizarCampo(new JTextField(20));
        tbxRazonSocial = pUtil.estilizarCampo(new JTextField(20));

        agregarCampo(card, gbc, 0, "CI:", tbxCI);
        agregarCampo(card, gbc, 1, "Nombre:", tbxNombre);
        agregarCampo(card, gbc, 2, "NIT:", tbxNit);
        agregarCampo(card, gbc, 3, "Razón social:", tbxRazonSocial);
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

    public pCliente(Component origen, Cliente actual, Runnable alGuardar) {
        this(origen instanceof Window w ? w : SwingUtilities.getWindowAncestor(origen));
        this.actual = actual;
        this.alGuardar = alGuardar;
        if (actual != null) {
            setTitle("Editar cliente");
            tbxCI.setText(actual.getCi());
            tbxNombre.setText(actual.getNombre());
            tbxNit.setText(actual.getNit());
            tbxRazonSocial.setText(actual.getRazonSocial());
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
        Cliente nuevo = new Cliente(id, tbxCI.getText(),
                tbxNombre.getText(),
                tbxNit.getText(),
                tbxRazonSocial.getText());
        pUtil.tareaBloqueante(this, () -> {
            pInicio.sistema.guardarCliente(nuevo);
            return nuevo;
        }, guardado -> {
            dispose();
            alGuardar.run();
        });
    }
}
