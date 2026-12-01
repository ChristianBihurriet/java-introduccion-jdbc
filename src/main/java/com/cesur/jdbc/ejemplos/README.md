# JDBC en Java 21

Este cuaderno acompaña los seis ejemplos de la primera clase. El primero comprueba la conexión y los demás trabajan con la tabla `productos` de PostgreSQL. Para preparar la base de datos y ejecutar las clases, consulta el [README del proyecto](../../../../../../../README.md).

## JDBC, el driver y la conexión

**JDBC** es la API de Java para conectarse a bases de datos, enviar sentencias SQL y leer resultados. El **driver de PostgreSQL** implementa esa API para comunicarse con el servidor. Maven añade el driver al proyecto y JDBC lo detecta automáticamente cuando está disponible al ejecutar la aplicación.

`DriverManager.getConnection(URL, USER, PASSWORD)` selecciona el driver a partir de la URL y devuelve una `Connection`, que representa una sesión abierta con la base de datos. En este proyecto, `jdbc:postgresql://localhost:5432/jdbc_demo` indica el motor, el servidor, el puerto y la base de datos.

```java
try (Connection cn = DriverManager.getConnection(URL, USER, PASSWORD)) {
    System.out.println(cn.isValid(5));
} catch (SQLException e) {
    System.err.printf("Error JDBC (SQLState %s): %s%n", e.getSQLState(), e.getMessage());
}
```

`isValid(5)` devuelve un booleano y usa un tiempo límite de cinco segundos para comprobar la conexión. Si falla la apertura de la conexión, JDBC lanza una `SQLException`. El mensaje describe el problema y `getSQLState()` devuelve el código de estado SQL cuando está disponible. [Ejemplo 01](Ejemplo01Conexion.java)

## PreparedStatement y parámetros

`cn.prepareStatement(sql)` crea un `PreparedStatement` asociado a la conexión. Puedes usarlo tanto con SQL fijo como con SQL parametrizado.

```java
String sql = """
        SELECT * FROM productos
        WHERE precio <= ? AND stock >= ?
        """;

try (PreparedStatement ps = cn.prepareStatement(sql)) {
    ps.setBigDecimal(1, new BigDecimal("80.00"));
    ps.setInt(2, 10);
    // Ejecutar la sentencia después de vincular los parámetros.
}
```

Cada `?` representa un valor. Las posiciones empiezan en **1** y se cuentan de izquierda a derecha. Aquí el parámetro 1 es el precio máximo y el 2 es el stock mínimo. Vincula todos los parámetros antes de ejecutar la sentencia.

La notación `setTipo()` representa una familia de métodos. Elige el que corresponda al tipo del valor, como `setString()` o `setInt()`. Para buscar por nombre se escribe `WHERE nombre = ?` sin comillas alrededor del marcador y se vincula el valor con `ps.setString(1, "Teclado")`. Al vincular un valor, el driver lo trata como dato, lo que evita la inyección SQL a través de ese parámetro. Los marcadores se usan para valores. Los nombres de tablas y columnas forman parte de la sentencia. [Ejemplo 03](Ejemplo03SelectParametros.java)

| Columna | Tipo PostgreSQL | Tipo Java | Vincular un parámetro | Leer una columna |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | `long` | `setLong(1, 1L)` | `getLong("id")` |
| `nombre` | `VARCHAR(100)` | `String` | `setString(1, "Teclado")` | `getString("nombre")` |
| `precio` | `NUMERIC(10, 2)` | `BigDecimal` | `setBigDecimal(1, new BigDecimal("59.99"))` | `getBigDecimal("precio")` |
| `stock` | `INTEGER` | `int` | `setInt(1, 10)` | `getInt("stock")` |
| `categoria_id` | `BIGINT` | `long` | `setLong(4, 3L)` | `getLong("categoria_id")` |

Los índices de la tabla son orientativos. El índice real depende de dónde aparezca el marcador en cada sentencia. Para los precios, construye el `BigDecimal` a partir de texto para conservar el valor decimal exacto.

## executeQuery() y ResultSet

Usa `ps.executeQuery()` para ejecutar un `SELECT`. Devuelve un `ResultSet`, cuyo cursor empieza **antes de la primera fila**. Cada llamada a `rs.next()` avanza el cursor y devuelve `true` si hay una fila disponible. Si devuelve `false`, se han agotado las filas o la consulta no devolvió ninguna. Lee las columnas de la fila actual después de que `next()` devuelva `true`.

```java
try (ResultSet rs = ps.executeQuery()) {
    while (rs.next()) {
        System.out.printf("%d | %s | %s | stock %d | categoría %d%n",
                rs.getLong("id"), rs.getString("nombre"),
                rs.getBigDecimal("precio"), rs.getInt("stock"),
                rs.getLong("categoria_id"));
    }
}
```

Usa `while (rs.next())` cuando puedan aparecer varias filas, como al listar productos o buscar por nombre. Usa `if (rs.next())` cuando esperes como máximo una fila, como al buscar por el ID, que es la clave primaria de `productos`. En ese caso, el `else` sirve para avisar de que el producto no existe. [Ejemplo 02](Ejemplo02Select.java) · [Ejemplo 03](Ejemplo03SelectParametros.java)

## executeUpdate() y filas afectadas

| Método | Sentencias de la práctica | Devuelve |
| --- | --- | --- |
| `executeQuery()` | `SELECT` | Un `ResultSet` que se recorre con `next()`. |
| `executeUpdate()` | `INSERT`, `UPDATE`, `DELETE` | Un `int` con el número de filas afectadas. |

```java
String sql = "UPDATE productos SET precio = ? WHERE id = ?";

try (PreparedStatement ps = cn.prepareStatement(sql)) {
    ps.setBigDecimal(1, new BigDecimal("55.00"));
    ps.setLong(2, 1L);
    int filasAfectadas = ps.executeUpdate();
    System.out.println(filasAfectadas);
}
```

- **INSERT.** Insertar un producto devuelve `1`. PostgreSQL genera el ID del producto porque la columna es de identidad. El cuarto parámetro es el ID de la categoría Audio (3). La clave foránea exige que esa categoría exista. Cada ejecución añade otro producto. [Ejemplo 04](Ejemplo04Insert.java)
- **UPDATE por ID.** Devuelve `1` si el producto coincide con el ID, incluso si ya tenía el precio indicado. Devuelve `0` si no existe. [Ejemplo 05](Ejemplo05Update.java)
- **DELETE por ID.** Devuelve `1` cuando se elimina el producto. Si repites la operación sobre el mismo ID, normalmente devuelve `0`. [Ejemplo 06](Ejemplo06Delete.java)

Los cambios de estos ejemplos se guardan automáticamente. Puedes comprobarlos ejecutando de nuevo el listado o consultando la tabla desde DBeaver.

## Try-with-resources y SQLException

Declara `Connection`, `PreparedStatement` y `ResultSet` como recursos de un `try`. Java los cierra automáticamente al salir del bloque, incluso si se produce una excepción. Cuando se declaran en el mismo bloque, se cierran en orden inverso: primero el resultado, luego la sentencia y finalmente la conexión.

Si necesitas vincular parámetros, abre primero la conexión y la sentencia, llama a los métodos `set...` y después abre el `ResultSet` en un `try` interior. Para un `SELECT` fijo puedes declarar los tres recursos en el mismo bloque. Captura `SQLException` para mostrar el mensaje del error, por ejemplo, si el servidor no está disponible, falla la autenticación o la consulta contiene un error. [Ejemplo 02](Ejemplo02Select.java) · [Ejemplo 03](Ejemplo03SelectParametros.java)
