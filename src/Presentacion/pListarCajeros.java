package Presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import Logica.Cajero;

public class pListarCajeros extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTextField tbxBuscar;
    private JTable tabla;
    private JLabel lblResumen;
    private final DefaultTableModel modelo = pUtil.modelo("CI", "Nombre", "Código de empleado", "Turno");
    private List<Cajero> registros = List.of();

    public pListarCajeros() {
        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.BG_APP);

        JPanel cardBarra = pUtil.tarjeta();
        cardBarra.setLayout(new BorderLayout(10, 0));

        JPanel barraIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraIzq.setOpaque(false);
        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(pUtil.FONT_BOLD);
        lblBuscar.setForeground(pUtil.TEXT_SECONDARY);
        barraIzq.add(lblBuscar);

        tbxBuscar = pUtil.estilizarCampo(new JTextField(24));
        tbxBuscar.setToolTipText("Busque por CI, nombre, código o turno");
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
        add(cardBarra, BorderLayout.NORTH);

        JPanel cardTabla = pUtil.tarjeta();
        tabla = new JTable(modelo);
        pUtil.estilizarTabla(tabla);
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    pUtil.validarEntrada(pListarCajeros.this,
                            () -> new pCajero(pListarCajeros.this, seleccionado(), pListarCajeros.this::cargar).setVisible(true));
                }
            }
        });
        cardTabla.add(pUtil.envolverTabla(tabla), BorderLayout.CENTER);
        add(cardTabla, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        lblResumen = new JLabel("0 cajeros");
        lblResumen.setFont(pUtil.FONT_SMALL);
        lblResumen.setForeground(pUtil.TEXT_MUTED);
        pie.add(lblResumen, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        JButton btnNuevo = pUtil.botonPrimario("Nuevo cajero");
        btnNuevo.addActionListener(e -> new pCajero(this, null, this::cargar).setVisible(true));
        acciones.add(btnNuevo);

        JButton btnEditar = pUtil.botonSecundario("Editar");
        btnEditar.addActionListener(e -> pUtil.validarEntrada(this,
                () -> new pCajero(this, seleccionado(), this::cargar).setVisible(true)));
        acciones.add(btnEditar);

        JButton btnEliminar = pUtil.botonPeligro("Eliminar");
        btnEliminar.addActionListener(e -> pUtil.validarEntrada(this, this::eliminar));
        acciones.add(btnEliminar);
        pie.add(acciones, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);
    }

    void alMostrar() {
        cargar();
    }

    private void cargar() {
        String filtro = tbxBuscar.getText();
        pUtil.tarea(this, () -> pInicio.sistema.listarCajeros(filtro, false), datos -> {
            registros = datos;
            modelo.setRowCount(0);
            for (Cajero fila : registros) {
                modelo.addRow(new Object[] {fila.getCi(), fila.getNombre(), fila.getCodigoEmpleado(), fila.getTurno()});
            }
            lblResumen.setText(registros.size() + " cajero(s) activo(s) · Doble clic en una fila para editar");
        });
    }

    private Cajero seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Seleccione un cajero de la tabla.");
        }
        return registros.get(tabla.convertRowIndexToModel(fila));
    }

    private void eliminar() {
        Cajero fila = seleccionado();
        if (!pUtil.confirmar(this, "¿Desea eliminar a " + fila.getNombre() + " del catálogo?")) {
            return;
        }
        pUtil.tareaBloqueante(this, () -> {
            pInicio.sistema.eliminarCajero(fila.getIdPersona());
            return null;
        }, resultado -> cargar());
    }
}
