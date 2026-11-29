package Presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import Logica.IImprimible;

final class pUtil {
    static final Color BG_APP = new Color(241, 245, 249);
    static final Color BG_CARD = Color.WHITE;
    static final Color BG_SIDEBAR = new Color(15, 23, 42);
    static final Color BG_SIDEBAR_HOVER = new Color(30, 41, 59);
    static final Color BG_SIDEBAR_ACTIVE = new Color(37, 99, 235);
    static final Color BORDER_LIGHT = new Color(226, 232, 240);
    static final Color BORDER_INPUT = new Color(203, 213, 225);

    static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    static final Color TEXT_MUTED = new Color(100, 116, 139);
    static final Color TEXT_SIDEBAR_SECTION = new Color(148, 163, 184);

    static final Color PRIMARY = new Color(37, 99, 235);
    static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    static final Color SUCCESS = new Color(5, 150, 105);
    static final Color SUCCESS_HOVER = new Color(4, 120, 87);
    static final Color SUCCESS_BG = new Color(220, 252, 231);
    static final Color SUCCESS_TEXT = new Color(22, 101, 52);
    static final Color DANGER = new Color(220, 38, 38);
    static final Color DANGER_HOVER = new Color(185, 28, 28);
    static final Color DANGER_BG = new Color(254, 226, 226);
    static final Color DANGER_TEXT = new Color(153, 27, 27);
    static final Color WARNING_BG = new Color(254, 243, 199);
    static final Color WARNING_BORDER = new Color(245, 158, 11);
    static final Color WARNING_TEXT = new Color(146, 64, 14);
    static final Color NEUTRAL_BG = new Color(241, 245, 249);
    static final Color PAPER_BG = new Color(248, 250, 252);

    static final Color TABLE_HEADER_BG = new Color(248, 250, 252);
    static final Color TABLE_STRIPE = new Color(248, 250, 252);
    static final Color TABLE_SELECT_BG = new Color(219, 234, 254);
    static final Color TABLE_SELECT_FG = new Color(30, 58, 138);

    private static final String FAMILIA = "Segoe UI";
    static final Font FONT_TITLE = new Font(FAMILIA, Font.BOLD, 20);
    static final Font FONT_SUBTITLE = new Font(FAMILIA, Font.PLAIN, 12);
    static final Font FONT_SECTION = new Font(FAMILIA, Font.BOLD, 14);
    static final Font FONT_BODY = new Font(FAMILIA, Font.PLAIN, 13);
    static final Font FONT_BOLD = new Font(FAMILIA, Font.BOLD, 13);
    static final Font FONT_SMALL = new Font(FAMILIA, Font.PLAIN, 12);
    static final Font FONT_KPI = new Font(FAMILIA, Font.BOLD, 19);
    static final Font FONT_TOTAL = new Font(FAMILIA, Font.BOLD, 22);
    static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private static int tareasActivas = 0;

    private pUtil() {}

    static void aplicarTema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Mantiene el Look & Feel predeterminado si el sistema no responde.
        }
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("TabbedPane.font", FONT_BOLD);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BOLD);
        UIManager.put("Panel.background", BG_APP);
    }

    static class BotonPlano extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color fondo;
        private final Color fondoHover;
        private final Color borde;
        private final Color texto;

        BotonPlano(String titulo, Color fondo, Color fondoHover, Color texto, Color borde) {
            super(titulo);
            this.fondo = fondo;
            this.fondoHover = fondoHover;
            this.texto = texto;
            this.borde = borde;
            setFont(FONT_BOLD);
            setForeground(texto);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(7, 15, 7, 15));
            setBorder(new EmptyBorder(7, 15, 7, 15));
            setRolloverEnabled(true);
        }

        @Override
        public void setEnabled(boolean habilitado) {
            super.setEnabled(habilitado);
            setForeground(habilitado ? texto : new Color(148, 163, 184));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color actual;
            if (!isEnabled()) {
                actual = new Color(226, 232, 240);
            } else if (getModel().isPressed()) {
                actual = fondoHover.darker();
            } else if (getModel().isRollover()) {
                actual = fondoHover;
            } else {
                actual = fondo;
            }
            int w = getWidth();
            int h = getHeight();
            g2.setColor(actual);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            if (borde != null && isEnabled()) {
                g2.setColor(borde);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static JButton botonPrimario(String texto) {
        return new BotonPlano(texto, PRIMARY, PRIMARY_HOVER, Color.WHITE, null);
    }

    static JButton botonExito(String texto) {
        return new BotonPlano(texto, SUCCESS, SUCCESS_HOVER, Color.WHITE, null);
    }

    static JButton botonPeligro(String texto) {
        return new BotonPlano(texto, DANGER, DANGER_HOVER, Color.WHITE, null);
    }

    static JButton botonSecundario(String texto) {
        return new BotonPlano(texto, Color.WHITE, NEUTRAL_BG, TEXT_PRIMARY, BORDER_INPUT);
    }

    static JTextField estilizarCampo(JTextField campo) {
        campo.setFont(FONT_BODY);
        campo.setForeground(TEXT_PRIMARY);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        Dimension pref = campo.getPreferredSize();
        campo.setPreferredSize(new Dimension(Math.max(pref.width, 90), 34));
        return campo;
    }

    static <T> JComboBox<T> estilizarCombo(JComboBox<T> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_PRIMARY);
        Dimension pref = combo.getPreferredSize();
        combo.setPreferredSize(new Dimension(Math.max(pref.width, 130), 34));
        return combo;
    }

    static JPanel tarjeta() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(14, 16, 14, 16)));
        return panel;
    }

    static JPanel tarjetaKpi(String titulo, JLabel lblValor, Color acento) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_CARD);
        Border bordeIzq = BorderFactory.createMatteBorder(0, 4, 0, 0, acento);
        Border bordeExt = BorderFactory.createLineBorder(BORDER_LIGHT, 1);
        card.setBorder(BorderFactory.createCompoundBorder(
                bordeExt,
                BorderFactory.createCompoundBorder(bordeIzq, new EmptyBorder(10, 12, 10, 12))));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FONT_SMALL);
        lblTitulo.setForeground(TEXT_MUTED);
        lblValor.setFont(FONT_KPI);
        lblValor.setForeground(TEXT_PRIMARY);
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    static JScrollPane envolverTabla(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    static void estilizarTabla(JTable tabla) {
        tabla.setFont(FONT_BODY);
        tabla.setForeground(TEXT_PRIMARY);
        tabla.setBackground(Color.WHITE);
        tabla.setRowHeight(32);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(BORDER_LIGHT);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(TABLE_SELECT_BG);
        tabla.setSelectionForeground(TABLE_SELECT_FG);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_SECONDARY);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, column);
                lbl.setBackground(TABLE_HEADER_BG);
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setFont(FONT_BOLD);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                        new EmptyBorder(0, 10, 0, 10)));
                return lbl;
            }
        });

        DefaultTableCellRenderer renderBase = crearRenderCelda(SwingConstants.LEFT);
        tabla.setDefaultRenderer(Object.class, renderBase);
    }

    static void alinearDerecha(JTable tabla, int... columnas) {
        DefaultTableCellRenderer renderDer = crearRenderCelda(SwingConstants.RIGHT);
        for (int col : columnas) {
            if (col >= 0 && col < tabla.getColumnModel().getColumnCount()) {
                tabla.getColumnModel().getColumn(col).setCellRenderer(renderDer);
            }
        }
    }

    private static DefaultTableCellRenderer crearRenderCelda(int alineacion) {
        return new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                lbl.setHorizontalAlignment(alineacion);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_STRIPE);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(TABLE_SELECT_BG);
                    lbl.setForeground(TABLE_SELECT_FG);
                }
                return lbl;
            }
        };
    }

    static JScrollPane envolverRecibo(JTextArea area) {
        area.setEditable(false);
        area.setFont(FONT_MONO);
        area.setBackground(PAPER_BG);
        area.setForeground(TEXT_PRIMARY);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        return scroll;
    }

    static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    static void validarEntrada(Component padre, Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException | ArithmeticException e) {
            error(padre, e);
        }
    }

    static <T> void tarea(Component origen, Callable<T> trabajo, Consumer<T> alTerminar) {
        tarea(origen, trabajo, alTerminar, fallo -> error(origen, fallo));
    }

    static <T> void tarea(Component origen, Callable<T> trabajo, Consumer<T> alTerminar,
                          Consumer<Throwable> alFallar) {
        ejecutarWorker(origen, false, trabajo, alTerminar, alFallar);
    }

    static <T> void tareaBloqueante(Component origen, Callable<T> trabajo, Consumer<T> alTerminar) {
        ejecutarWorker(origen, true, trabajo, alTerminar, fallo -> error(origen, fallo));
    }

    private static <T> void ejecutarWorker(Component origen, boolean bloquear, Callable<T> trabajo,
                                           Consumer<T> alTerminar, Consumer<Throwable> alFallar) {
        Window ventana = origen instanceof Window w ? w : SwingUtilities.getWindowAncestor(origen);
        if (bloquear && ventana != null) {
            if (!ventana.isEnabled()) {
                return;
            }
            ventana.setEnabled(false);
        }
        tareasActivas++;
        if (ventana != null) {
            ventana.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            protected void done() {
                tareasActivas = Math.max(0, tareasActivas - 1);
                if (ventana != null) {
                    if (tareasActivas == 0) {
                        ventana.setCursor(Cursor.getDefaultCursor());
                    }
                    if (bloquear) {
                        ventana.setEnabled(true);
                    }
                }
                if (ventana != null && !ventana.isDisplayable()) {
                    return;
                }
                try {
                    alTerminar.accept(get());
                } catch (ExecutionException e) {
                    alFallar.accept(e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    alFallar.accept(e);
                } catch (RuntimeException e) {
                    alFallar.accept(e);
                }
            }
        }.execute();
    }

    static void error(Component padre, Throwable error) {
        String mensaje;
        if (error instanceof NumberFormatException) {
            mensaje = "Ingrese números válidos. Use una coma o un punto para los decimales.";
        } else if (error instanceof DateTimeParseException) {
            mensaje = "Ingrese una fecha válida con el formato AAAA-MM-DD.";
        } else if (error instanceof SQLException sql) {
            String estado = sql.getSQLState();
            if (sql.getCause() instanceof ClassNotFoundException) {
                mensaje = "No se encontró MySQL Connector/J. Revise el Build Path de Eclipse.";
            } else if (estado != null && estado.startsWith("08")) {
                mensaje = "No se pudo comunicar con MySQL. Revise XAMPP y la conexión. Si estaba cobrando, consulte el comprobante antes de repetir.";
            } else if ("28000".equals(estado)) {
                mensaje = "MySQL rechazó las credenciales. Revise el usuario y la contraseña.";
            } else if (sql.getErrorCode() == 1049 || "42S02".equals(estado)) {
                mensaje = "Falta la base de datos o una tabla. Importe supermercado_pos.sql.";
            } else if (sql.getErrorCode() == 1062) {
                mensaje = "Ya existe un registro con ese código, número o CI.";
            } else if ("40001".equals(estado) || sql.getErrorCode() == 1205) {
                mensaje = "Otra operación está usando esos datos. Refresque la vista e inténtelo otra vez.";
            } else {
                mensaje = "MySQL no pudo completar la operación (código " + sql.getErrorCode() + ").";
            }
        } else if (error instanceof NoSuchFileException) {
            mensaje = "El archivo local solicitado no existe todavía para ese cierre.";
        } else if (error instanceof IOException) {
            mensaje = "No se pudo leer o guardar el archivo. " + error.getMessage();
        } else if (error instanceof IllegalArgumentException || error instanceof IllegalStateException) {
            mensaje = error.getMessage();
        } else if (error instanceof ArithmeticException) {
            mensaje = "La cantidad supera el límite permitido.";
        } else {
            mensaje = "Ocurrió un error inesperado. Puede volver a intentar la operación.";
            System.getLogger(pUtil.class.getName()).log(System.Logger.Level.ERROR, mensaje, error);
        }
        JOptionPane.showMessageDialog(padre, mensaje, "Supermercado POS", JOptionPane.WARNING_MESSAGE);
    }

    static int entero(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Complete el campo " + campo + ".");
        }
        return Integer.parseInt(texto.strip());
    }

    static double decimal(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Complete el campo " + campo + ".");
        }
        String limpio = texto.strip();
        if (!limpio.matches("[+-]?[0-9]+([.,][0-9]{1,2})?")) {
            throw new NumberFormatException(campo);
        }
        return Double.parseDouble(limpio.replace(',', '.'));
    }

    static LocalDate fecha(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Complete el campo de fecha (AAAA-MM-DD).");
        }
        return LocalDate.parse(texto.strip());
    }

    static boolean confirmar(Component padre, String texto) {
        return JOptionPane.showConfirmDialog(padre, texto, "Supermercado POS",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static void avisar(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Supermercado POS", JOptionPane.INFORMATION_MESSAGE);
    }

    static void exportar(Component origen, String nombre, IImprimible documento) {
        if (documento == null) {
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar como texto");
        selector.setFileFilter(new FileNameExtensionFilter("Archivo de texto (*.txt)", "txt"));
        selector.setSelectedFile(Path.of(nombre + ".txt").toFile());
        if (selector.showSaveDialog(origen) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path elegido = selector.getSelectedFile().toPath();
        Path destino = elegido.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")
                ? elegido : elegido.resolveSibling(elegido.getFileName() + ".txt");
        if (Files.exists(destino) && !confirmar(origen, "El archivo ya existe. ¿Desea reemplazarlo?")) {
            return;
        }
        tareaBloqueante(origen, () -> {
            pInicio.sistema.exportarTexto(destino, documento);
            return destino;
        }, guardado -> avisar(origen, "Archivo guardado en:\n" + guardado.toAbsolutePath()));
    }
}
