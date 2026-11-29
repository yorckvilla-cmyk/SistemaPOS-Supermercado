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

import Logica.Producto;
import Logica.Venta;

public class pListarProductos extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTextField tbxBuscar;
    private JTable tabla;
    private JLabel lblResumen;
    private final DefaultTableModel modelo = pUtil.modelo("Código de barras", "Nombre", "Precio unitario (Bs)", "Stock");
    private List<Producto> registros = List.of();

    public pListarProductos() {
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
        tbxBuscar.setToolTipText("Busque por código de barras o nombre del producto");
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
        tabla.getColumnModel().getColumn(0).setPreferredWidth(155);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
        pUtil.alinearDerecha(tabla, 2, 3);
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    pUtil.validarEntrada(pListarProductos.this,
                            () -> new pProducto(pListarProductos.this, seleccionado(), pListarProductos.this::cargar).setVisible(true));
                }
            }
        });
        cardTabla.add(pUtil.envolverTabla(tabla), BorderLayout.CENTER);
        add(cardTabla, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        lblResumen = new JLabel("0 productos");
        lblResumen.setFont(pUtil.FONT_SMALL);
        lblResumen.setForeground(pUtil.TEXT_MUTED);
        pie.add(lblResumen, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        JButton btnNuevo = pUtil.botonPrimario("Nuevo producto");
        btnNuevo.addActionListener(e -> new pProducto(this, null, this::cargar).setVisible(true));
        acciones.add(btnNuevo);

        JButton btnEditar = pUtil.botonSecundario("Editar");
        btnEditar.addActionListener(e -> pUtil.validarEntrada(this,
                () -> new pProducto(this, seleccionado(), this::cargar).setVisible(true)));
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
        pUtil.tarea(this, () -> pInicio.sistema.listarProductos(filtro), datos -> {
            registros = datos;
            modelo.setRowCount(0);
            for (Producto fila : registros) {
                modelo.addRow(new Object[] {fila.getCodigo(), fila.getNombre(),
                        Venta.formatoMonto(fila.getPrecioUnitario()), fila.getStock()});
            }
            lblResumen.setText(registros.size() + " producto(s) encontrado(s) · Doble clic en una fila para editar");
        });
    }

    private Producto seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Seleccione un producto de la tabla.");
        }
        return registros.get(tabla.convertRowIndexToModel(fila));
    }

    private void eliminar() {
        Producto fila = seleccionado();
        if (!pUtil.confirmar(this, "¿Desea eliminar " + fila.getNombre() + " del catálogo?")) {
            return;
        }
        pUtil.tareaBloqueante(this, () -> {
            pInicio.sistema.eliminarProducto(fila.getIdProducto());
            return null;
        }, resultado -> cargar());
    }
}
