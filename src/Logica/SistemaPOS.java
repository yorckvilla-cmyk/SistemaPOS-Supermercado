package Logica;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import Datos.dArchivoBinario;
import Datos.dArchivoTexto;
import Datos.dConexion;
import Datos.daoCaja;
import Datos.daoCajero;
import Datos.daoCierreCaja;
import Datos.daoCliente;
import Datos.daoComprobante;
import Datos.daoDetalleVenta;
import Datos.daoProducto;
import Datos.daoReporte;
import Datos.daoVenta;

public class SistemaPOS {
    private String nombreSupermercado;
    private final dConexion conexion = new dConexion();
    private final daoProducto productos = new daoProducto();
    private final daoCliente clientes = new daoCliente();
    private final daoCajero cajeros = new daoCajero();
    private final daoCaja cajas = new daoCaja();
    private final daoVenta ventas = new daoVenta();
    private final daoDetalleVenta detalles = new daoDetalleVenta();
    private final daoComprobante comprobantes = new daoComprobante();
    private final daoCierreCaja cierres = new daoCierreCaja();
    private final daoReporte reportes = new daoReporte();
    private final dArchivoBinario archivoBinario = new dArchivoBinario();

    public SistemaPOS(String nombreSupermercado) {
        this.nombreSupermercado = Venta.texto(nombreSupermercado, "Nombre del supermercado", 100);
    }

    public Producto buscarProductoPorCodigo(String codigo) throws SQLException {
        Producto producto = productos.buscarPorCodigo(Venta.texto(codigo, "Código de barras", 32));
        if (producto == null) {
            throw new IllegalArgumentException("No se encontró un producto activo con ese código.");
        }
        return producto;
    }

    public void registrarVenta(Venta venta) throws SQLException {
        if (venta.getIdVenta() != 0) {
            throw new IllegalStateException("Esta venta ya fue registrada.");
        }
        venta.prepararRegistro();
        try {
            conexion.transaccion(c -> {
                Caja caja = cajas.obtener(c, true);
                if (!caja.isEstadoAbierta()) {
                    throw new IllegalStateException("Abra la caja antes de cobrar.");
                }
                Cajero cajero = cajeros.buscarActivo(c, venta.getCajero().getIdPersona());
                if (cajero == null) {
                    throw new IllegalArgumentException("El cajero está inactivo. Actualice la lista.");
                }
                Cliente cliente = venta.getCliente();
                if (cliente != null && clientes.buscarActivo(c, cliente.getIdPersona()) == null) {
                    throw new IllegalArgumentException("El cliente está inactivo. Actualice la lista.");
                }
                Map<Integer, Integer> cantidades = new TreeMap<>();
                for (DetalleVenta detalle : venta.getDetalles()) {
                    cantidades.merge(detalle.getProducto().getIdProducto(), detalle.getCantidad(), Math::addExact);
                }
                for (var linea : cantidades.entrySet()) {
                    Producto producto = productos.buscarParaVenta(c, linea.getKey());
                    if (producto == null) {
                        throw new IllegalArgumentException("Un producto ya no está activo. Actualice el carrito.");
                    }
                    producto.descontarStock(linea.getValue());
                    productos.guardarStock(c, producto);
                }
                caja.agregarVenta(venta);
                venta.fijarFechaRegistro(LocalDateTime.now().withNano(0));
                int idVenta = ventas.insertar(c, caja.getIdApertura(), venta);
                for (DetalleVenta detalle : venta.getDetalles()) {
                    detalles.insertar(c, idVenta, detalle);
                }
                venta.setIdVenta(idVenta);
                Comprobante comprobante = venta.emitirComprobante();
                comprobante.setIdComprobante(comprobantes.insertar(c, idVenta, comprobante));
                return null;
            });
        } catch (SQLException | RuntimeException e) {
            venta.setIdVenta(0);
            throw e;
        }
    }

    public ReporteVentasCajero generarReporteCajero(Cajero cajero) throws SQLException {
        LocalDate hoy = LocalDate.now();
        return generarReporteCajero(cajero, hoy.withDayOfMonth(1), hoy);
    }

    public ReporteVentasCajero generarReporteCajero(Cajero cajero, LocalDate inicio, LocalDate fin)
            throws SQLException {
        if (cajero == null) {
            throw new IllegalArgumentException("Seleccione un cajero.");
        }
        validarFecha(inicio);
        validarFecha(fin);
        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha inicial debe ser anterior o igual a la fecha final.");
        }
        return reportes.generar(cajero, inicio, fin);
    }

    public Caja obtenerCaja() throws SQLException {
        return conexion.transaccion(c -> {
            Caja caja = cajas.obtener(c, true);
            if (caja.getIdApertura() != 0) {
                caja.cargarVentas(ventas.listarPorApertura(c, caja.getIdApertura()));
            }
            return caja;
        });
    }

    public Caja abrirCaja(Cajero cajero, double montoInicial) throws SQLException {
        if (cajero == null) {
            throw new IllegalArgumentException("Seleccione el cajero que abrirá la caja.");
        }
        return conexion.transaccion(c -> {
            Caja caja = cajas.obtener(c, true);
            Cajero encargado = cajeros.buscarActivo(c, cajero.getIdPersona());
            if (encargado == null) {
                throw new IllegalArgumentException("El cajero está inactivo. Actualice la lista.");
            }
            caja.setMontoInicial(montoInicial);
            encargado.setCaja(caja);
            encargado.abrirCaja();
            int apertura = cajas.abrir(c, caja, encargado);
            caja.cargarApertura(apertura, caja.getFechaApertura(), encargado);
            return caja;
        });
    }

    public CierreCaja previsualizarCierre(Caja caja) {
        if (!caja.isEstadoAbierta()) {
            throw new IllegalStateException("La caja está cerrada.");
        }
        return new CierreCaja(0, LocalDateTime.now().withNano(0), caja, caja.getVentas());
    }

    public CierreCaja cerrarCaja(int idAperturaEsperada) throws SQLException {
        return conexion.transaccion(c -> {
            Caja caja = cajas.obtener(c, true);
            if (!caja.isEstadoAbierta() || caja.getIdApertura() != idAperturaEsperada) {
                throw new IllegalStateException("La apertura de caja cambió. Actualice el arqueo.");
            }
            caja.cargarVentas(ventas.listarPorApertura(c, caja.getIdApertura()));
            Cajero cajero = caja.getCajeroApertura();
            cajero.setCaja(caja);
            CierreCaja cierre = cajero.cerrarCaja();
            cierre.setIdCierre(cierres.insertar(c, caja, cierre));
            cajas.cerrar(c, caja);
            return cierre;
        });
    }

    public List<CierreCaja> listarCierres(LocalDate fecha) throws SQLException {
        validarFecha(fecha);
        return cierres.listar(fecha);
    }

    public IImprimible generarResumenDiario(LocalDate fecha, List<CierreCaja> cierresDelDia) {
        validarFecha(fecha);
        if (cierresDelDia.isEmpty()) {
            throw new IllegalArgumentException("Aún no hay cierres para esa fecha.");
        }
        double efectivo = cierresDelDia.stream().mapToDouble(CierreCaja::getTotalEfectivo).sum();
        double tarjeta = cierresDelDia.stream().mapToDouble(CierreCaja::getTotalTarjeta).sum();
        double qr = cierresDelDia.stream().mapToDouble(CierreCaja::getTotalQR).sum();
        String texto = "RESUMEN DIARIO DE CIERRES\n"
                + "Fecha de cierre: " + fecha
                + "\nAperturas cerradas: " + cierresDelDia.size()
                + "\n\nVentas en efectivo: " + Venta.formatoMonto(efectivo)
                + "\nVentas con tarjeta: " + Venta.formatoMonto(tarjeta)
                + "\nVentas por QR: " + Venta.formatoMonto(qr)
                + "\nTotal de ventas: " + Venta.formatoMonto(efectivo + tarjeta + qr) + "\n";
        return () -> texto;
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha == null || fecha.getYear() < 1000 || fecha.getYear() >= 9999) {
            throw new IllegalArgumentException("Ingrese una fecha válida entre los años 1000 y 9998.");
        }
    }

    public IImprimible buscarComprobante(String numero) throws SQLException {
        IImprimible comprobante = comprobantes.buscarPorNumero(Venta.texto(numero, "Número de comprobante", 24));
        if (comprobante == null) {
            throw new IllegalArgumentException("No se encontró un comprobante con ese número.");
        }
        return comprobante;
    }

    public void exportarTexto(Path destino, IImprimible documento) throws IOException {
        new dArchivoTexto().guardar(destino, documento);
    }

    public void guardarConfiguracion(Caja caja) throws IOException {
        archivoBinario.guardarConfiguracion(caja);
    }

    public Optional<dArchivoBinario.Configuracion> leerConfiguracion() throws IOException {
        return archivoBinario.leerConfiguracion();
    }

    public void respaldarCierre(CierreCaja cierre) throws IOException {
        archivoBinario.guardarCierre(cierre);
    }

    public IImprimible leerRespaldoCierre(int id) throws IOException {
        return archivoBinario.leerCierre(id);
    }

    public List<Producto> listarProductos(String buscar) throws SQLException { return productos.listar(buscar); }
    public List<Cliente> listarClientes(String buscar) throws SQLException { return clientes.listar(buscar); }
    public List<Cajero> listarCajeros(String buscar, boolean incluirInactivos) throws SQLException {
        return cajeros.listar(buscar, incluirInactivos);
    }

    public void guardarProducto(Producto producto, int stockAnterior) throws SQLException {
        if (producto.getIdProducto() == 0) {
            productos.insertar(producto);
        } else {
            productos.actualizar(producto, stockAnterior);
        }
    }

    public void guardarCliente(Cliente cliente) throws SQLException {
        if (cliente.getIdPersona() == 0) {
            clientes.insertar(cliente);
        } else {
            clientes.actualizar(cliente);
        }
    }

    public void guardarCajero(Cajero cajero) throws SQLException {
        if (cajero.getIdPersona() == 0) {
            cajeros.insertar(cajero);
        } else {
            cajeros.actualizar(cajero);
        }
    }

    public void eliminarProducto(int id) throws SQLException { productos.eliminar(id); }
    public void eliminarCliente(int id) throws SQLException { clientes.eliminar(id); }
    public void eliminarCajero(int id) throws SQLException { cajeros.eliminar(id); }

    public List<CierreCaja> listarTodosCierres() throws SQLException {
        return cierres.listarTodos();
    }

    public List<daoComprobante.Resumen> listarComprobantes(String buscar) throws SQLException {
        return comprobantes.listar(buscar);
    }

    public String getNombreSupermercado() { return nombreSupermercado; }
}
