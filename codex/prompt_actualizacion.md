# RecolectApp — Actualización de la implementación al diseño definitivo

## Objetivo

La implementación Java existente de RecolectApp fue generada a partir de una versión preliminar de los artefactos de diseño. El equipo ha actualizado el esquema conceptual y establecido las reglas definitivas del sistema.

Tu tarea consiste en modificar la implementación existente para alinearla con la especificación actualizada que se presenta a continuación.

No regeneres el proyecto desde cero. La implementación actual ya fue revisada y presenta una alta correspondencia estructural con el diagrama de clases.

Realiza únicamente las modificaciones necesarias para corregir las diferencias de comportamiento.

## 1. Restricciones

- Mantener Java 21.
- Mantener la estructura actual del proyecto y sus paquetes.
- Mantener las once clases y cinco enumeraciones existentes.
- Respetar los atributos, firmas, tipos de retorno y visibilidades del diagrama de clases.
- Mantener las asociaciones, composiciones, multiplicidades y navegabilidad actuales.
- No introducir nuevas clases del dominio ni patrones arquitectónicos.
- No incorporar bases de datos, interfaces gráficas ni dependencias innecesarias.
- No modificar los diagramas, el esquema conceptual ni otros artefactos de diseño.
- No sobrescribir el prompt original utilizado para generar el proyecto.
- Se permite incorporar métodos y atributos privados o de paquete estrictamente necesarios para preservar las invariantes del dominio.

Las reglas especificadas en este prompt prevalecen sobre cualquier instrucción contradictoria del prompt de implementación anterior.

## 2. Regla definitiva de reserva de stock

El esquema conceptual definitivo establece expresamente:

"Las cantidades solicitadas deben ser positivas y no superar el stock disponible. Al crear la solicitud, se reserva el stock de todos los insumos o de ninguno. La reserva se libera si la solicitud es rechazada, cancelada o expira."

La implementación actual reserva el stock al aceptar la solicitud. Este comportamiento debe corregirse.

La política definitiva es la siguiente:

- El stock se reserva al crear exitosamente una solicitud.
- Las solicitudes pendientes ya poseen una reserva de stock.
- La reserva reduce inmediatamente la cantidad disponible de cada insumo.
- La aceptación mantiene la reserva existente.
- El rechazo libera la reserva.
- La cancelación libera la reserva.
- La expiración libera la reserva.
- La confirmación de entrega consolida definitivamente la reserva, sin descontar nuevamente el stock.
- Una solicitud aceptada no puede cancelarse ni expirar.

No permitir reservas parciales, descuentos duplicados ni liberaciones duplicadas.

## 3. Flujo definitivo de creación de solicitudes — UC1

Mantener la operación pública:

```java
public Solicitud confirmarSolicitud(
    int idBeneficiario,
    int idDonante,
    Map<Integer, Double> items
);
```

El flujo debe ser el siguiente:

1. RecolectApp localiza al beneficiario y al donante registrados.
2. Comprueba que la selección contiene al menos un insumo.
3. Para cada insumo solicitado, invoca Donante.insumoSolicitable(idInsumo, cantidad).
4. Donante localiza el insumo dentro de su propia colección.
5. Insumo.admite(cantidad) determina si la cantidad solicitada es válida y existe disponibilidad.
6. Si algún insumo no es solicitable, se rechaza la operación completa.
7. Si todos los insumos son válidos, RecolectApp reúne los pares correspondientes en un Map<Insumo, Double>.
8. RecolectApp invoca Beneficiario.realizarSolicitud(donante, pares).
9. Beneficiario crea una instancia de Solicitud mediante el constructor existente.
10. Solicitud crea sus objetos DetalleSolicitud.
11. Solicitud inicializa sus atributos, incluido su estado PENDIENTE y fecha de expiración.
12. Solicitud reserva atómicamente todos los insumos correspondientes.
13. Una vez realizada exitosamente la reserva, se registra la misma instancia de Solicitud en Beneficiario y Donante.
14. RecolectApp invoca ServicioNotificaciones.notificarNuevaSolicitud(solicitud).
15. RecolectApp retorna la solicitud registrada.

La responsabilidad de reservar los insumos debe mantenerse dentro de Solicitud y sus objetos asociados.

No trasladar esta responsabilidad a RecolectApp.

Si la reserva falla:

- No registrar la solicitud.
- No enviar notificaciones.
- No dejar reservas parciales.
- No modificar permanentemente el stock de ningún insumo.
- Informar el fallo utilizando los mecanismos de validación y excepciones existentes.

## 4. Modificaciones específicas de Solicitud

Conservar las operaciones modeladas:

```java
Solicitud(
    Beneficiario b,
    Donante d,
    Map<Insumo, Double> pares
);

void reservarInsumos();

void aceptar(Donante actor);

void rechazar(Donante actor);

void cancelar(Beneficiario actor);

void expirar();

void confirmarEntrega(Donante actor);
```

Todas deben conservar su visibilidad de paquete.

### 4.1. Constructor

Modificar el constructor para que realice la reserva de stock antes de registrar la solicitud en las colecciones de Beneficiario y Donante.

El orden debe garantizar que una solicitud solamente se registra cuando:

- Sus participantes son válidos.
- Contiene al menos un detalle.
- Todos sus insumos pertenecen al mismo donante.
- Todas sus cantidades son válidas.
- Todos los insumos han sido reservados exitosamente.

Conservar la inicialización del identificador, las fechas y el estado PENDIENTE.

Mantener la vigencia de 24 horas utilizada actualmente, puesto que el diseño no establece una duración numérica diferente.

Conservar el mecanismo Clock existente para permitir pruebas deterministas de expiración.

### 4.2. reservarInsumos()

Esta operación debe ejecutarse durante la creación de la solicitud.

Actualmente existe un atributo privado denominado aceptando que restringe la reserva al proceso de aceptación.

Eliminar o sustituir ese mecanismo por uno coherente con la nueva política de reserva.

La operación debe:

1. Comprobar la disponibilidad de todos los detalles antes de modificar el stock.
2. Invocar DetalleSolicitud.reservar() sobre cada detalle.
3. Garantizar que se reservan todos los insumos o ninguno.
4. Revertir cualquier modificación parcial si ocurre un fallo.
5. Impedir una segunda reserva sobre la misma solicitud.

La reversión de una reserva fallida debe restaurar el stock previo, incluyendo cuando existan cantidades decimales.

### 4.3. aceptar(Donante actor)

Modificar esta operación para que no vuelva a reservar los insumos.

Precondiciones:

- El actor corresponde al donante de la solicitud.
- La solicitud está pendiente.
- La solicitud todavía está vigente.
- La solicitud posee una reserva válida.

Comportamiento:

- Cambiar el estado a ACEPTADA.
- Establecer fechaAceptacion.
- Crear el Chat asociado e inicializarlo como ABIERTO.
- Conservar la reserva previamente efectuada.
- No modificar nuevamente cantidadDisponible.

No volver a utilizar Insumo.admite() para comprobar las cantidades ya reservadas contra el stock disponible restante. Esas cantidades ya fueron separadas del stock cuando se creó la solicitud.

RecolectApp debe continuar notificando al beneficiario después de una aceptación exitosa.

### 4.4. rechazar(Donante actor)

Mantener las validaciones de autorización, estado y vigencia.

Cuando el rechazo sea válido:

1. Liberar todos los insumos reservados.
2. Cambiar el estado a RECHAZADA.
3. Conservar la solicitud como registro interno.
4. No crear un chat.

RecolectApp debe continuar notificando al beneficiario después del rechazo exitoso.

### 4.5. cancelar(Beneficiario actor)

Únicamente el beneficiario propietario puede cancelar una solicitud pendiente y vigente.

Cuando la cancelación sea válida:

1. Liberar todos los insumos reservados.
2. Cambiar el estado a CANCELADA.
3. Conservar la solicitud internamente.
4. Excluirla de los listados visibles de ambos usuarios.

No enviar notificaciones por cancelación.

No permitir cancelar solicitudes aceptadas.

### 4.6. expirar()

Una solicitud pendiente expira cuando la fecha actual es igual o posterior a fechaExpiracion.

Cuando ocurra la expiración:

1. Liberar todos los insumos reservados.
2. Cambiar el estado a EXPIRADA.
3. Conservar la solicitud internamente.
4. Excluirla de los listados visibles.
5. No enviar notificaciones.

La expiración debe ser idempotente: invocarla repetidamente no debe liberar nuevamente los insumos.

Una solicitud aceptada no expira.

### 4.7. confirmarEntrega(Donante actor)

Conservar el comportamiento existente:

- Verificar que el actor corresponde al donante.
- Verificar que la solicitud está aceptada.
- Crear CoordinacionEntrega si no existe.
- Registrar la fecha y hora efectiva de entrega.
- Cerrar automáticamente el chat.
- Cambiar el estado a ENTREGADA.

No reservar ni liberar stock al confirmar la entrega.

Las cantidades reservadas durante la creación se consideran definitivamente entregadas.

## 5. Expiración y disponibilidad de insumos

La nueva política de reserva introduce una consideración importante.

Una solicitud pendiente expirada puede mantener temporalmente cantidades descontadas del stock si su expiración todavía no se ha comprobado.

Esto produciría resultados incorrectos en las consultas de ofertas y en la creación de nuevas solicitudes.

Por lo tanto, garantizar que las reservas expiradas se liberen antes de realizar operaciones que dependan de la disponibilidad actual.

Comprobar las expiraciones pertinentes antes de:

- Consultar ofertas cercanas.
- Consultar los insumos disponibles de un donante.
- Validar la disponibilidad para una nueva solicitud.
- Intentar aceptar, rechazar o cancelar una solicitud.
- Consultar los listados de solicitudes.

Utilizar las asociaciones existentes entre Donante y Solicitud para acceder a las solicitudes recibidas.

Pueden incorporarse métodos auxiliares de paquete para actualizar las expiraciones de un donante.

No crear una colección global adicional de solicitudes.

No introducir referencias inversas desde Insumo hacia Solicitud o Donante.

La implementación puede continuar utilizando expiración diferida, sin hilos ni tareas en segundo plano, siempre que las operaciones anteriores reflejen correctamente el stock liberado.

Si una operación intenta aceptar, rechazar o cancelar una solicitud cuyo periodo de vigencia ya terminó, debe procesarse su expiración y rechazarse la operación solicitada.

Evitar recursiones entre la comprobación de disponibilidad y la liberación de reservas.

## 6. DetalleSolicitud e Insumo

Mantener las operaciones existentes de DetalleSolicitud:

```java
void reservar();

void liberar();
```

Estas deben continuar delegando respectivamente en:

```java
insumo.reservarStock(cantidadSolicitada);

insumo.liberarStock(cantidadSolicitada);
```

Mantener las operaciones modeladas de Insumo:

```java
ResultadoItem admite(double cantidad);

boolean esOfertable(String tipo);

void reservarStock(double cantidad);

void liberarStock(double cantidad);

public double consultarStock();
```

Preservar las siguientes invariantes:

- El stock nunca es negativo.
- Las cantidades deben ser finitas.
- No se pueden reservar cantidades menores o iguales a cero.
- No se puede reservar más stock del disponible.
- La reserva disminuye la cantidad disponible.
- La liberación restituye la cantidad correspondiente.
- Cada reserva puede liberarse como máximo una vez.
- No debe perderse stock ni generarse stock artificialmente.

Conservar las medidas existentes para manejar la precisión de cantidades decimales.

Mantener nombreInsumo y unidadMedida como información histórica del DetalleSolicitud.

Los insumos retirados permanecen como objetos del dominio con EstadoOferta.INACTIVA.

La desactivación no debe eliminar sus referencias históricas ni impedir que una reserva existente sea liberada.

Una liberación no debe reactivar automáticamente un insumo retirado.

## 7. Estados definitivos

Mantener exclusivamente los estados existentes:

- PENDIENTE
- ACEPTADA
- RECHAZADA
- ENTREGADA
- CANCELADA
- EXPIRADA

Las transiciones válidas y sus efectos sobre el stock son:

| Origen | Destino | Efecto |
|---|---|---|
| Creación | PENDIENTE | Reserva de todos los insumos |
| PENDIENTE | ACEPTADA | Mantener reserva |
| PENDIENTE | RECHAZADA | Liberar reserva |
| PENDIENTE | CANCELADA | Liberar reserva |
| PENDIENTE | EXPIRADA | Liberar reserva |
| ACEPTADA | ENTREGADA | Consolidar reserva sin descontar nuevamente |

No permitir ninguna otra transición.

No modificar el stock ante operaciones inválidas o realizadas por actores no autorizados, salvo la actualización legítima de una expiración ya ocurrida en las comprobaciones autorizadas.

## 8. Reglas del diseño que deben conservarse

No modificar innecesariamente el resto de la implementación.

Deben mantenerse las siguientes características del diseño actual:

- Usuario es una clase abstracta especializada por Donante y Beneficiario.
- RecolectApp mantiene una colección común de usuarios registrados.
- RecolectApp conoce una instancia de ServicioNotificaciones.
- Donante administra sus propios insumos.
- Donante y Beneficiario mantienen referencias a la misma instancia de Solicitud.
- Solicitud contiene uno o más DetalleSolicitud.
- Cada DetalleSolicitud referencia un único Insumo.
- Solicitud puede contener cero o un Chat.
- Solicitud puede contener cero o una CoordinacionEntrega.
- Chat contiene sus Mensaje.
- Mensaje referencia a su Usuario emisor.
- Las asociaciones unidireccionales no deben adquirir referencias inversas innecesarias.
- Los mensajes solo pueden ser enviados por los participantes de una solicitud aceptada cuyo chat esté abierto.
- La fecha efectiva de entrega se registra en CoordinacionEntrega.
- Los datos históricos del insumo se conservan en DetalleSolicitud.
- Las solicitudes canceladas y expiradas se ocultan de los listados, pero permanecen almacenadas.
- Las notificaciones se delegan a ServicioNotificaciones.
- La consulta de ofertas utiliza Haversine, un radio expresado en kilómetros y las coordenadas registradas.
- Los resultados de consulta solo contienen insumos activos, con stock disponible y compatibles con el filtro indicado.
- El inicio de sesión y el tratamiento de credenciales mantienen su comportamiento actual.

No introducir regresiones en funcionalidades que ya se encuentran correctamente implementadas.

## 9. Actualización de las pruebas

Revisar PruebasRecolectApp.java y modificar las expectativas que dependían de la política anterior.

En particular, la implementación actual contempla pruebas que permiten crear varias solicitudes pendientes por las mismas unidades y solamente rechazan la segunda aceptación.

Este comportamiento ya no corresponde al diseño definitivo.

Sustituir esas expectativas por pruebas que comprueben la reserva durante la creación.

### Escenario A: reserva inicial

Stock inicial: 10 unidades.

Crear una solicitud de 6 unidades.

Resultado esperado:

- Solicitud pendiente.
- Stock disponible: 4 unidades.

Aceptar la solicitud.

Resultado esperado:

- Solicitud aceptada.
- Stock disponible: 4 unidades.

Confirmar la entrega.

Resultado esperado:

- Solicitud entregada.
- Stock disponible: 4 unidades.

### Escenario B: solicitudes incompatibles

Stock inicial: 10 unidades.

Crear una solicitud pendiente de 6 unidades.

Intentar crear una segunda solicitud de 5 unidades sobre el mismo insumo.

Resultado esperado:

- La segunda solicitud es rechazada durante su creación.
- El stock disponible permanece en 4 unidades.
- No se registra la segunda solicitud.
- No se envía una notificación por el intento fallido.

### Escenario C: rechazo

Stock inicial: 10 unidades.

Crear una solicitud de 6 unidades.

Rechazarla mediante el donante correspondiente.

Resultado esperado:

- Solicitud rechazada.
- Stock disponible: 10 unidades.
- Sin chat.
- Notificación de rechazo al beneficiario.

### Escenario D: cancelación

Stock inicial: 10 unidades.

Crear una solicitud de 6 unidades.

Cancelarla mediante el beneficiario propietario.

Resultado esperado:

- Solicitud cancelada.
- Stock disponible: 10 unidades.
- Solicitud excluida de los listados visibles.
- Sin notificación.

### Escenario E: expiración

Stock inicial: 10 unidades.

Crear una solicitud de 6 unidades.

Avanzar el reloj de prueba hasta alcanzar su fecha de expiración.

Consultar las ofertas del donante o intentar crear una nueva solicitud.

Resultado esperado:

- La solicitud anterior pasa a EXPIRADA.
- Se liberan las 6 unidades.
- El stock disponible vuelve a ser 10.
- La solicitud expirada desaparece de los listados visibles.
- No se envía una notificación.

Comprobar también que nuevas consultas o llamadas a expirar() no vuelven a incrementar el stock.

### Escenario F: reserva atómica

Preparar una solicitud con varios insumos, de los cuales al menos uno no puede reservarse.

Resultado esperado:

- No se registra la solicitud.
- Ningún insumo pierde stock.
- No quedan reservas parciales.
- No se envían notificaciones.

Verificar tanto los fallos de validación inicial como la reversión de reservas parcialmente realizadas si ocurre un fallo durante el proceso.

### Escenario G: operaciones repetidas o no autorizadas

Comprobar que:

- Aceptar dos veces no vuelve a descontar stock.
- Rechazar dos veces no vuelve a liberar stock.
- Cancelar dos veces no vuelve a liberar stock.
- Expirar dos veces no vuelve a liberar stock.
- Confirmar dos veces no modifica el stock.
- Un usuario ajeno no puede liberar reservas.
- Una solicitud aceptada no puede cancelarse ni expirar.

### Escenario H: insumos retirados

Crear una solicitud pendiente que reserve un insumo.

Desactivar el insumo.

Cancelar, rechazar o expirar la solicitud.

Resultado esperado:

- La reserva se libera correctamente.
- El insumo permanece INACTIVO.
- No aparece nuevamente como oferta.
- Se preservan las referencias y los datos históricos.

### Escenario I: cantidades decimales

Comprobar reservas, liberaciones y reversiones de cantidades decimales, evitando cantidades negativas, pérdida acumulada de stock o liberaciones superiores a las cantidades reservadas.

Mantener todas las pruebas anteriores que siguen siendo compatibles con el diseño definitivo.

No eliminar pruebas para ocultar errores ni modificar expectativas ajenas a la nueva política de reserva.

## 10. Actualización de Main

Adaptar la demostración existente para mostrar claramente el nuevo ciclo de vida del stock:

1. Stock disponible antes de crear una solicitud.
2. Creación y reserva de insumos.
3. Stock disponible mientras la solicitud está pendiente.
4. Aceptación sin un segundo descuento.
5. Coordinación y confirmación de entrega.
6. Stock final sin un segundo descuento.

Agregar una demostración breve de cancelación o rechazo que permita observar la liberación de una reserva.

No implementar menús, interfaces adicionales ni una demostración innecesariamente extensa.

## 11. Actualización del README

Mantener el README breve.

Actualizar exclusivamente las descripciones afectadas por la modificación de la implementación.

Eliminar las afirmaciones que indiquen que el stock se reserva al aceptar.

Describir correctamente que:

- Los insumos se reservan durante la creación de una solicitud.
- La reserva se libera al rechazar, cancelar o expirar.
- La aceptación habilita el chat y conserva la reserva.
- La entrega no vuelve a descontar stock.

Actualizar la cantidad de comprobaciones automatizadas únicamente después de ejecutar realmente las pruebas.

No redactar un informe académico ni modificar los documentos de diseño.

## 12. Procedimiento obligatorio de verificación

Antes de finalizar:

1. Inspeccionar la implementación actual.
2. Identificar todas las operaciones y pruebas afectadas por la política anterior.
3. Realizar las modificaciones necesarias.
4. Compilar el proyecto desde cero.
5. Ejecutar PruebasRecolectApp.
6. Ejecutar Main.
7. Revisar los resultados.
8. Corregir cualquier error.
9. Volver a ejecutar todas las comprobaciones.
10. Comparar las clases y firmas resultantes con las existentes antes de la modificación.
11. Revisar el diff final para comprobar que no se realizaron cambios innecesarios.

Utilizar Maven si se encuentra disponible. En caso contrario, utilizar javac y java para compilar y ejecutar directamente los archivos fuente.

No considerar suficiente que el código compile.

La modificación solo estará terminada cuando el nuevo comportamiento de reserva esté verificado y las funcionalidades anteriores que no han cambiado continúen funcionando correctamente.

Trabaja autónomamente y realiza todas las iteraciones necesarias.

## 13. Resultado esperado

Modificar directamente los archivos del repositorio.

El resultado debe incluir:

- Implementación Java actualizada.
- Pruebas actualizadas y ejecutadas.
- Main actualizado.
- README actualizado.

No generar nuevos diagramas, informes académicos, matrices de trazabilidad ni propuestas arquitectónicas.

Al finalizar, entregar un resumen breve indicando:

- Archivos modificados.
- Cambios de comportamiento realizados.
- Resultado real de compilación.
- Resultado real de las pruebas.
- Cualquier limitación o diferencia restante respecto de la especificación.

La prioridad absoluta es preservar la estructura del diseño existente y alinear su comportamiento con las reglas definitivas del esquema conceptual.

Comienza la modificación ahora.