# RecolectApp

Proyecto académico de Ingeniería de Software I que conecta comercios con excedentes de alimentos y centros comunitarios que los necesitan.

## Implementación

El núcleo del sistema está implementado en Java 21, siguiendo el diagrama de clases y los diagramas de secuencia de diseño. Se utiliza programación orientada a objetos, colecciones en memoria y la biblioteca estándar de Java, sin base de datos ni interfaz gráfica.

- `RecolectApp` coordina las operaciones y mantiene los usuarios registrados. `Donante` y `Beneficiario` heredan de `Usuario`.
- La consulta de ofertas (UC9) utiliza la fórmula de Haversine y filtra los insumos por distancia, disponibilidad y tipo.
- La creación de solicitudes (UC1) valida los insumos y cantidades antes de crear `Solicitud` y sus `DetalleSolicitud`. La misma solicitud queda asociada a ambos participantes.
- Las solicitudes pendientes tienen una vigencia de 24 horas. La creación reserva todos los insumos de forma atómica. Rechazar, cancelar o expirar libera la reserva. La aceptación conserva la reserva y habilita el chat. La entrega registra su fecha y cierra el chat sin volver a descontar stock.
- Las notificaciones se simulan por consola. Las credenciales se derivan mediante PBKDF2 con sal; la verificación externa de RUT no está implementada.

El prompt utilizado para generar el código con IA se encuentra en [`codex/prompt.md`](codex/prompt.md). Los modelos disponibles se encuentran en [`modelos/`](modelos/).

## Ejecución

Requisitos: JDK 21 y Maven. Desde la raíz del proyecto:

```sh
mvn test-compile
java -cp target/classes org.example.Main
```

`Main` demuestra la consulta de ofertas, la creación de solicitudes y el ciclo de aceptación, coordinación y entrega, además de la liberación de stock por cancelación.

## Verificación

Las pruebas se ejecutan mediante la clase `PruebasRecolectApp` (no requieren JUnit).

```sh
# Linux/macOS
java -cp target/classes:target/test-classes org.example.PruebasRecolectApp
```

```powershell
# Windows
java -cp "target/classes;target/test-classes" org.example.PruebasRecolectApp
```

La revisión de esta versión incluyó compilación limpia con `javac` 21, ejecución de `Main` y 177 comprobaciones satisfactorias distribuidas en seis grupos: consulta, creación, stock, estados, chat y entrega, y usuarios.
