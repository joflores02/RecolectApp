
# RecolectApp

Proyecto académico de Ingeniería de Software I que busca conectar comercios con excedentes de alimentos y centros comunitarios que los necesitan, facilitando las donaciones y contribuyendo a reducir el desperdicio de alimentos.

**Integrantes:** Natalia Contreras, Martín Lara, Jocabed López y Valentina Serón.

## Implementación

El núcleo del sistema está implementado en Java 21, siguiendo el diagrama de clases y los diagramas de secuencia de diseño. Se utiliza programación orientada a objetos, colecciones en memoria y la biblioteca estándar de Java, sin base de datos ni interfaz gráfica.

- `RecolectApp` coordina las operaciones y mantiene los usuarios registrados. `Donante` y `Beneficiario` heredan de `Usuario`.
- La consulta de ofertas (UC9) utiliza la fórmula de Haversine para determinar los donantes cercanos y filtra sus insumos por disponibilidad y tipo.
- La creación de solicitudes (UC1) valida los insumos y cantidades antes de crear `Solicitud` y sus objetos `DetalleSolicitud`. La misma instancia de solicitud queda asociada a ambos participantes.
- Las solicitudes pendientes tienen una vigencia de 24 horas. Su creación reserva todos los insumos de forma atómica. El rechazo, la cancelación o la expiración liberan la reserva.
- La aceptación conserva la reserva y habilita el chat. La confirmación de entrega registra su fecha y cierra automáticamente el chat, sin volver a descontar stock.
- Las notificaciones se simulan por consola. Las credenciales se protegen mediante PBKDF2 con sal. La verificación externa de RUT no está implementada.

El prompt utilizado para generar el código mediante inteligencia artificial se encuentra en [`codex/prompt.md`](codex/prompt.md). Los archivos fuente de los modelos se encuentran en [`modelos/`](modelos/).

## Ejecución

Requisitos: JDK 21 y Maven.

Desde la raíz del proyecto:

```sh
mvn test-compile
java -cp target/classes org.example.Main
```

La clase `Main` demuestra la consulta de ofertas, la creación de solicitudes, el ciclo de aceptación, coordinación y entrega, y la liberación de stock por cancelación.

## Verificación

Las pruebas automatizadas se ejecutan mediante la clase `PruebasRecolectApp`, sin requerir JUnit.

### Linux/macOS

```sh
java -cp target/classes:target/test-classes org.example.PruebasRecolectApp
```

### Windows

```powershell
java -cp "target/classes;target/test-classes" org.example.PruebasRecolectApp
```

La verificación de esta versión incluyó una compilación limpia con `javac` 21, la ejecución de `Main` y 177 comprobaciones satisfactorias distribuidas en seis grupos: consulta, creación, stock, estados, chat y entrega, y usuarios.
