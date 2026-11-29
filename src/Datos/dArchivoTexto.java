package Datos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import Logica.IImprimible;

public class dArchivoTexto {
    public void guardar(Path destino, IImprimible documento) throws IOException {
        Files.writeString(destino, documento.generarFormatoTexto(), StandardCharsets.UTF_8);
    }
}
