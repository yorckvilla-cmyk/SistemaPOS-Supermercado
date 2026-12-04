# Supermercado POS

Proyecto de escritorio para **Eclipse, JDK 21 y Swing**. El punto de entrada es `Presentacion.pInicio`. Los importes están en bolivianos (Bs).

## 1. Crear la base de datos

1. En XAMPP, inicia **MySQL**. Según la distribución de XAMPP, el servicio puede utilizar MariaDB.
2. En DBeaver, crea una conexión al servidor `localhost`, puerto `3306`, con las credenciales de tu instalación. El valor inicial de la app es el usuario `root` con contraseña vacía, habitual en un XAMPP local recién instalado.
3. Sobre esa conexión, abre el archivo `supermercado_pos.sql` con codificación UTF-8. Ejecuta el archivo completo con **SQL Editor → Execute SQL Script**. En una instalación nueva, el script crea y selecciona la base `supermercado_pos`. Ejecútalo una vez. Para ensayos posteriores usa los registros generados por el primer import.
4. Si usas la consola de XAMPP en Windows, abre `mysql.exe -u root` y ejecuta `SOURCE C:/ruta/SupermercadoPOS/supermercado_pos.sql;` dentro del cliente MySQL. Agrega `-p` al iniciar el cliente si tu usuario tiene contraseña.

El script incluye 25 productos, 6 clientes, 3 cajeros y 1 caja inicialmente cerrada. Carga 8 ventas, sus 8 comprobantes y 2 cierres históricos. Las ventas se ubican en los dos días previos a la ejecución del script, según la fecha del servidor.

## 2. Importar en Eclipse y vincular Connector/J

1. Extrae el ZIP completo. Debes ver `.project`, `.classpath`, `src`, `adds` y el SQL dentro de `SupermercadoPOS`.
2. En Eclipse, abre **Window → Preferences → Java → Installed JREs**. Pulsa **Add… → Standard VM** y selecciona la carpeta raíz de tu JDK 21. En **Java → Installed JREs → Execution Environments**, asocia tu instalación a **JavaSE-21**.
3. Abre **File → Import… → General → Existing Projects into Workspace**. En **Select root directory** selecciona la carpeta extraída `SupermercadoPOS`. Marca el proyecto detectado y pulsa **Finish**.
4. En **Project → Properties → Java Build Path → Libraries**, confirma que figuren **JRE System Library [JavaSE-21]** y `adds/mysql-connector-j-26.10.0.jar`. El ZIP ya trae el conector y su referencia. Si falta la referencia, selecciona **Classpath → Add JARs…**, abre el proyecto y elige el JAR de `adds`. Si sustituyes el JAR por otro, quita la entrada anterior para evitar duplicados.
5. `module-info.java` declara `java.desktop` y `java.sql`. Conserva el JDK en **Modulepath** y el conector en **Classpath**. La clase `Datos.dConexion` carga el driver por nombre. [Java Build Path de Eclipse](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/reference/ref-properties-build-path.htm)
6. Abre `src/Presentacion/pInicio.java`. Pulsa **Run As → Java Application**. Para editar la interfaz con WindowBuilder, abre cualquiera de las ventanas `p...` con **Open With → WindowBuilder Editor** y selecciona **Design**. WindowBuilder es un complemento de edición y la aplicación se puede ejecutar con Swing sin instalarlo.

Si cambiaste el servidor o sus credenciales, abre **Run → Run Configurations… → Java Application → pInicio → Arguments → VM arguments**. Puedes configurar los argumentos `-Dpos.db.url=jdbc:mysql://localhost:3306/supermercado_pos` y `-Dpos.db.usuario=root`. Si hay contraseña, añade `-Dpos.db.clave=TU_CLAVE` en tu configuración local. En Windows, si el valor contiene espacios, escribe el argumento completo entre comillas.

## 3. Prueba rápida

1. En **Apertura y estado de caja**, elige un cajero e ingresa **200,00** de monto inicial.
2. En **Punto de venta**, busca `7771000000019` (arroz) con cantidad **2**. El subtotal será **Bs 19.00**. Aplica **Bs 1,50** de descuento y cobra **Bs 20,00** en efectivo. El total debe ser **Bs 17.50** y el cambio **Bs 2.50**. Un ticket permite dejar el cliente vacío. Para una factura selecciona un cliente.
3. Al terminar la venta, exporta el comprobante como `.txt`. También puedes buscar comprobantes desde el menú por número, por ejemplo `T-000001` o `F-000002`.
4. Para registrar tarjeta, ingresa los cuatro últimos dígitos, el tipo y el número de autorización. Para QR, ingresa el código de transacción y el banco. La app registra pagos confirmados en el terminal o la aplicación bancaria por el cajero. Las facturas generadas son de demostración y carecen de validez fiscal.
5. En **Arqueo y cierre de caja**, consulta el efectivo esperado y los totales por método de pago. Confirma el cierre para guardarlo y generar su respaldo. Puedes consultar cada cierre por fecha, abrir el **Resumen del día**, exportar a texto o volver a guardar un respaldo.
6. En **Reporte por cajero**, filtra por rango inclusivo en formato `AAAA-MM-DD` y exporta el resultado. La selección predeterminada cubre los siete días anteriores y hoy. Para ver solo las ventas históricas de **Ana Choque**, filtra hasta ayer. Recién importados los datos, verás **3 ventas por Bs 77.20** para Ana.
7. Los listados de productos, clientes y cajeros permiten buscar, crear, editar y eliminar. Eliminar de un listado desactiva el registro para que los comprobantes y reportes históricos conserven sus referencias.

La aplicación escribe los archivos binarios en `%USERPROFILE%\SupermercadoPOS`. Guarda `configuracion-caja.dat` con el número de caja, el último monto inicial y la fecha de última apertura, y los respaldos en `cierres\cierre-<id>.dat`. Puedes cambiar esa carpeta con `-Dpos.dir=C:/ruta/local`. En **Apertura y estado de caja** se lee la configuración local. En **Arqueo y cierre de caja → Leer respaldo .dat** ingresa el número de cierre para abrir su copia local.

## 4. Exportar un Runnable JAR

1. Ejecuta `pInicio` una vez desde Eclipse para crear su configuración de lanzamiento.
2. Abre **File → Export… → Java → Runnable JAR file → Next**.
3. En **Launch configuration**, selecciona la configuración de `pInicio` del proyecto. En **Export destination**, guarda el archivo como `distribucion\SupermercadoPOS.jar`, dentro de una carpeta vacía.
4. En **Library handling**, elige **Copy required libraries into a sub-folder next to the generated JAR** y pulsa **Finish**. Eclipse genera el JAR y una carpeta de librerías junto a él. Distribuye los dos juntos, conservando sus nombres.
5. Desde la carpeta que contiene `distribucion`, prueba con `java -jar .\distribucion\SupermercadoPOS.jar` usando Java 21. El servicio de base de datos debe estar en ejecución para los módulos que guardan o consultan datos. [Exportador Runnable JAR de Eclipse](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/reference/ref-export-runnable-jar.htm)

## 5. Crear un .exe en Windows con JDK 21

Abre PowerShell en la carpeta que contiene `distribucion`. Comprueba que `jpackage --version` devuelve 21. Para generar una carpeta que incluye el ejecutable y Java, ejecuta:

```powershell
jpackage --type app-image --input .\distribucion --main-jar SupermercadoPOS.jar --main-class Presentacion.pInicio --name SupermercadoPOS --app-version 1.0.0 --add-modules java.desktop,java.sql,java.naming,java.management,jdk.charsets --dest .\publicacion
```

Abre `publicacion\SupermercadoPOS\SupermercadoPOS.exe`. Si lo llevas a otro equipo, copia la carpeta `publicacion\SupermercadoPOS` completa.

Si también quieres un **instalador .exe**, instala WiX Toolset 3.x en Windows, agrega al `PATH` el directorio que contiene `candle.exe` y `light.exe`, y ejecuta:

```powershell
jpackage --type exe --app-image .\publicacion\SupermercadoPOS --name SupermercadoPOS --app-version 1.0.0 --dest .\instalador
```

La carpeta de la aplicación incorpora Java. Para conectarla desde otro equipo, configura también el acceso a MySQL e importa el script cuando corresponda. [Guía de empaquetado de JDK 21](https://docs.oracle.com/en/java/javase/21/jpackage/packaging-overview.html)

## Organización

- `src/Logica` conserva las 18 clases y 3 interfaces del UML. Los constructores, accesores y operaciones de apoyo permiten conectar el modelo con JDBC y Swing.
- `src/Datos` contiene `dConexion`, consultas parametrizadas, los nueve DAO y los archivos locales. Una transacción guarda cada venta con sus líneas, existencias y comprobante.
- `src/Presentacion` contiene las ventanas `p...`, formularios Swing y listados `JTable`. Los errores de entrada, conexión y archivos se comunican en la interfaz.

```markdown
## Descarga del ejecutable (sin Eclipse)

Descarga la versión lista para Windows desde la sección de **Releases**:

- **Ejecutable Windows 64 bits:** [Descargar Supermercado POS v1.0.0](https://github.com/yorckvilla-cmyk/SistemaPOS-Supermercado/releases/latest)
- **Script de base de datos:** [`supermercado_pos.sql`](./supermercado_pos.sql)
```
