package Datos;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;

import Logica.Caja;
import Logica.CierreCaja;
import Logica.IImprimible;

public class dArchivoBinario {
    private static final int VERSION = 1;
    private static final int CONFIGURACION = 0x504F5343;
    private static final int CIERRE = 0x504F5358;
    private final Path carpeta = Path.of(System.getProperty("pos.dir",
            Path.of(System.getProperty("user.home"), "SupermercadoPOS").toString()));

    public record Configuracion(int numeroCaja, double montoInicial, LocalDateTime fechaApertura) {}

    @FunctionalInterface
    private interface Escritura {
        void escribir(DataOutputStream archivo) throws IOException;
    }

    public void guardarConfiguracion(Caja caja) throws IOException {
        guardar(carpeta.resolve("configuracion-caja.dat"), CONFIGURACION, archivo -> {
            archivo.writeInt(caja.getNumeroCaja());
            archivo.writeDouble(caja.getMontoInicial());
            archivo.writeUTF(caja.getFechaApertura().toString());
        });
    }

    public Optional<Configuracion> leerConfiguracion() throws IOException {
        Path ruta = carpeta.resolve("configuracion-caja.dat");
        if (Files.notExists(ruta)) {
            return Optional.empty();
        }
        try (DataInputStream archivo = new DataInputStream(Files.newInputStream(ruta))) {
            verificar(archivo, CONFIGURACION);
            int numero = archivo.readInt();
            double monto = archivo.readDouble();
            return Optional.of(new Configuracion(numero, monto, LocalDateTime.parse(archivo.readUTF())));
        } catch (DateTimeParseException e) {
            throw new IOException("La fecha de la configuración local está dañada.", e);
        }
    }

    public void guardarCierre(CierreCaja cierre) throws IOException {
        int id = cierre.getIdCierre();
        guardar(rutaCierre(id), CIERRE, archivo -> {
            archivo.writeInt(id);
            archivo.writeUTF(cierre.generarFormatoTexto());
        });
    }

    public IImprimible leerCierre(int id) throws IOException {
        try (DataInputStream archivo = new DataInputStream(Files.newInputStream(rutaCierre(id)))) {
            verificar(archivo, CIERRE);
            if (archivo.readInt() != id) {
                throw new IOException("El respaldo no corresponde al cierre solicitado.");
            }
            String texto = archivo.readUTF();
            return () -> texto;
        }
    }

    private Path rutaCierre(int id) {
        return carpeta.resolve("cierres").resolve("cierre-" + id + ".dat");
    }

    private void verificar(DataInputStream archivo, int formato) throws IOException {
        if (archivo.readInt() != formato || archivo.readInt() != VERSION) {
            throw new IOException("El archivo local no tiene un formato reconocido.");
        }
    }

    private void guardar(Path destino, int formato, Escritura escritura) throws IOException {
        Path directorio = Files.createDirectories(destino.getParent());
        Path temporal = Files.createTempFile(directorio, "pos-", ".tmp");
        try {
            try (DataOutputStream archivo = new DataOutputStream(Files.newOutputStream(temporal))) {
                archivo.writeInt(formato);
                archivo.writeInt(VERSION);
                escritura.escribir(archivo);
            }
            try {
                Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
}
