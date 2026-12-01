# Introducción a JDBC con PostgreSQL

Primera práctica de JDBC para 2.º DAM en el módulo de Acceso a Datos. Cada clase tiene su propio `main` y sus constantes de conexión para poder leerla y ejecutarla por separado.

## Requisitos previos

- JDK 21 y Maven.
- Git para clonar el repositorio.
- Docker y Docker Compose.
- DBeaver Community.
- VS Code con soporte para Java y Maven, por ejemplo, con la extensión *Extension Pack for Java*.

## Verificar la instalación

Abre una terminal y ejecuta estos comandos. En Windows o macOS, abre Docker Desktop antes de comprobar el motor con `docker info`.

| Comando | Resultado esperado |
| --- | --- |
| `java -version` | Muestra Java 21. |
| `javac -version` | Muestra `javac 21` o `javac 21.x`. Confirma que el compilador del JDK está disponible. |
| `mvn -version` | Muestra la versión de Maven y `Java version: 21...`. Si Maven usa otra versión, revisa `JAVA_HOME` y `PATH`. |
| `git --version` | Muestra la versión de Git. |
| `docker --version` | Muestra la versión del cliente de Docker. |
| `docker compose version` | Muestra la versión de Docker Compose. |
| `docker info` | Muestra la información del servidor Docker. Si indica que no puede conectarse, comprueba que el motor esté en marcha. |
| `code --version` | Muestra la versión de VS Code y confirma que puedes abrir el proyecto con `code .`. |

En VS Code, abre **Extensiones** y comprueba que **Extension Pack for Java** esté instalado y habilitado, o que tengas extensiones equivalentes para ejecutar Java e importar proyectos Maven. Abre también **DBeaver Community** y comprueba que puedes seleccionar **PostgreSQL** al crear una conexión. La conexión se prueba después de arrancar el contenedor.

## Puesta en marcha

1. Copia la URL del repositorio compartido y ejecútala en el comando `git clone <URL_DEL_REPOSITORIO> java-introduccion-jdbc`, sustituyendo `<URL_DEL_REPOSITORIO>` por la URL. Entra en la carpeta con `cd java-introduccion-jdbc`.
2. Si utilizas Windows o macOS, abre Docker Desktop y espera a que arranque.
3. Levanta PostgreSQL con `docker compose up -d`.
4. Comprueba el estado del servicio con `docker compose ps`.
5. Ejecuta `docker compose exec postgres pg_isready -h 127.0.0.1 -U dam -d jdbc_demo` y espera a que indique que acepta conexiones. La opción `-h` comprueba el servidor por TCP y evita confundirlo con el servidor temporal de inicialización. Para verificar también el esquema, ejecuta `docker compose exec postgres psql -U dam -d jdbc_demo -c "SELECT id, nombre, categoria_id FROM productos ORDER BY id;"`. En una base nueva deben aparecer cinco filas.
6. Abre el proyecto con `code .`.
7. Espera a que VS Code importe el proyecto Maven. Puedes ejecutar `mvn compile` desde la terminal para descargar las dependencias y compilar las clases.
8. Abre una clase de `src/main/java/com/cesur/jdbc/ejemplos` y pulsa **Run** encima de su método `main`. Sigue el orden indicado más abajo y haz los ejercicios antes del ejemplo 04 si quieres comparar con los datos iniciales. La [guía de teoría JDBC](src/main/java/com/cesur/jdbc/ejemplos/README.md) acompaña los ejemplos.

## Conexión desde DBeaver

Crea una conexión de tipo PostgreSQL con estos valores y pulsa **Test Connection**.

| Campo | Valor |
| --- | --- |
| Host | `localhost` |
| Puerto | `5432` |
| Base de datos | `jdbc_demo` |
| Usuario | `dam` |
| Contraseña | `dam123` |

Estas credenciales son de uso exclusivo para la práctica local. Abre un editor SQL asociado a la conexión y ejecuta la siguiente consulta. Vuelve a ejecutarla después de cada modificación para ver los cambios.

```sql
SELECT * FROM productos ORDER BY id;
```

## Conceptos básicos

| Concepto | Qué hace |
| --- | --- |
| JDBC | API de Java para conectarse a bases de datos y trabajar con SQL. |
| Driver de PostgreSQL | Implementa JDBC para PostgreSQL y se comunica con el servidor. Maven lo incorpora al proyecto. |
| `DriverManager` | Selecciona el driver a partir de la URL JDBC y abre la conexión. |
| `Connection` | Representa la conexión abierta con la base de datos. |
| `PreparedStatement` | Representa una sentencia SQL que puede recibir parámetros. |
| `ResultSet` | Permite recorrer el resultado fila a fila con `next()` y leer sus columnas. |
| Parámetros SQL | Cada `?` representa un valor que se vincula mediante un método como `setString()`. Los índices empiezan en 1 y siguen el orden de los marcadores. Al separar los valores de la sentencia se evita la inyección SQL a través de esos parámetros. |
| Try-with-resources | Cierra automáticamente la conexión, la sentencia y el resultado declarados como recursos, incluso si ocurre un error. |
| `SQLException` | Informa de fallos de acceso a la base de datos y ofrece detalles como el mensaje y el código SQLState. |

| Método | Cuándo se usa | Qué devuelve |
| --- | --- | --- |
| `executeQuery()` | Para un `SELECT` | Un `ResultSet` con las filas devueltas. |
| `executeUpdate()` | Para `INSERT`, `UPDATE` y `DELETE` | Un `int` con el número de filas afectadas. |

| Columna | Tipo PostgreSQL | Tipo Java | Lectura JDBC |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `long` | `getLong()` |
| `nombre` | `VARCHAR(100)` | `String` | `getString()` |
| `precio` | `NUMERIC(10, 2)` | `BigDecimal` | `getBigDecimal()` |
| `stock` | `INTEGER` | `int` | `getInt()` |
| `categoria_id` | `BIGINT` | `long` | `getLong()` |

Los precios se construyen con cadenas como `new BigDecimal("59.99")` para conservar exactamente el valor decimal.

## Productos y categorías

Cada producto pertenece a una categoría. La columna `productos.categoria_id` es obligatoria y referencia `categorias.id`. Una categoría puede agrupar varios productos. Los datos iniciales incluyen Perifericos (1), Pantallas (2) y Audio (3). Puedes consultar sus IDs con `SELECT * FROM categorias ORDER BY id;` en DBeaver.

## Orden recomendado de ejecución

1. `Ejemplo01Conexion` abre la conexión y comprueba su validez.
2. `Ejemplo02Select` lista todos los productos y muestra cómo recorrer un `ResultSet`.
3. `Ejemplo03SelectParametros` busca por ID, por nombre y por una combinación de precio máximo y stock mínimo.
4. `Ejemplo04Insert` inserta un `Microfono` en la categoría Audio. PostgreSQL genera el ID del producto y cada ejecución añade una fila.
5. `Ejemplo05Update` cambia a `55.00` el precio del producto con ID 1.
6. `Ejemplo06Delete` elimina el producto con ID 5. Una segunda ejecución normalmente afecta a cero filas.

**Los ejemplos INSERT, UPDATE y DELETE modifican permanentemente los datos de prueba.** Puedes comprobar cada cambio en DBeaver.

## Ejercicios de la primera clase

Abre las clases de `src/main/java/com/cesur/jdbc/ejercicios`, sustituye el mensaje provisional por tu código y ejecuta cada `main` desde VS Code.

1. **Ejercicio01Conexion.** Abre y valida una conexión. Puedes hacerlo después del ejemplo 01.
2. **Ejercicio02BuscarPorStock.** Lista los productos que alcanzan un stock mínimo mediante una consulta parametrizada. Hazlo después del ejemplo 03, antes de modificar los datos de prueba, para comparar el resultado con el esperado.

## Gestión del contenedor

| Comando | Efecto |
| --- | --- |
| `docker compose up -d` | Arranca el servicio PostgreSQL en segundo plano. |
| `docker compose ps` | Muestra el estado del servicio y su puerto. |
| `docker compose logs` | Muestra los mensajes del servicio. |
| `docker compose stop` | Detiene el contenedor y conserva sus datos. |
| `docker compose down` | Elimina el contenedor y la red del proyecto y conserva el volumen de datos. |
| `docker compose down -v` | Elimina también el volumen persistente y todos sus datos. |

La imagen de PostgreSQL ejecuta `sql/init.sql` únicamente al inicializar el directorio de datos de un volumen nuevo. Reiniciar el servicio conserva el esquema y los datos. Si reutilizas un volumen anterior a la incorporación de las categorías, seguirá con el esquema antiguo y los ejemplos que usan `categoria_id` fallarán. Para un volumen de práctica que puedas descartar, usa el procedimiento de reinicio de abajo.

**Atención. El primer comando elimina todos los datos persistentes de esta práctica.** Para recuperar las categorías y los cinco productos originales, ejecuta desde la carpeta del proyecto:

```bash
docker compose down -v
docker compose up -d
```
