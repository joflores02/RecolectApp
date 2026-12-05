# RECOLECTAPP — ESPECIFICACIÓN MAESTRA DE IMPLEMENTACIÓN JAVA

## 1. Objetivo

Implementa en Java el núcleo funcional del sistema RecolectApp, correspondiente a un proyecto académico de la asignatura Ingeniería de Software I.

La implementación debe ser una materialización directa de un diseño orientado a objetos previamente elaborado. Todas las decisiones estructurales importantes ya están establecidas en esta especificación.

No debes rediseñar el sistema, reemplazar su arquitectura ni proponer una solución alternativa.

El objetivo principal es obtener código correcto, sencillo, ejecutable y fiel al diagrama de clases que se transcribe íntegramente en este documento.

Prioriza, en este orden:

1. Fidelidad al diseño.
2. Correctitud del comportamiento.
3. Preservación de las reglas de negocio.
4. Encapsulamiento y asignación de responsabilidades.
5. Simplicidad y legibilidad.
6. Facilidad de ejecución y verificación.

Trabaja autónomamente sobre el repositorio disponible. No te limites a mostrar fragmentos de código: crea los archivos, implementa las clases, compila el proyecto, ejecuta las pruebas y corrige los errores encontrados.

---

## 2. Contexto del dominio

RecolectApp es una plataforma destinada a facilitar la donación de alimentos e insumos entre comercios que generan excedentes y centros comunitarios que los necesitan.

Actualmente, la coordinación entre estas organizaciones se realiza informalmente, lo que dificulta encontrar donantes cercanos, conocer los productos disponibles y coordinar entregas oportunamente.

RecolectApp centraliza esta información.

Existen dos tipos de usuarios:

- Donantes: comercios que publican insumos disponibles para donar.
- Beneficiarios: organizaciones comunitarias que consultan y solicitan dichos insumos.

Un beneficiario puede consultar las ofertas de donantes ubicados dentro de un radio de búsqueda definido por él mismo, aplicar filtros por tipo de insumo y solicitar cantidades determinadas de uno o más productos pertenecientes a un mismo donante.

El donante puede aceptar o rechazar las solicitudes recibidas.

Cuando una solicitud es aceptada, se habilita un chat temporal para coordinar la entrega.

Cuando el donante confirma que la entrega se realizó, se registra su fecha y hora, y se cierra automáticamente el chat asociado.

---

## 3. Terminología

- Usuario: usuario registrado del sistema.
- Donante: comercio que ofrece alimentos o insumos excedentes.
- Beneficiario: organización comunitaria que solicita insumos.
- Insumo: producto publicado por un donante, con una cantidad disponible y unidad de medida.
- Oferta: conjunto de insumos ofertables de un donante. No constituye una clase independiente.
- Solicitud: petición realizada por un beneficiario a un donante.
- DetalleSolicitud: elemento que representa un insumo solicitado y su cantidad.
- Chat: canal de comunicación temporal asociado a una solicitud aceptada.
- Mensaje: contenido enviado por un usuario dentro de un chat.
- CoordinacionEntrega: información relativa a la fecha, hora y lugar acordados para una entrega, así como su realización efectiva.
- Donación: proceso general mediante el cual un donante proporciona insumos a un beneficiario. No constituye una clase independiente.

No crear clases denominadas Oferta, Donacion o Entrega, porque estos conceptos ya están representados mediante las clases y relaciones del diseño.

---

## 4. Restricciones técnicas

- Lenguaje: Java.
- Utilizar Java 17 o una versión posterior compatible con el entorno existente.
- Programación orientada a objetos.
- Almacenamiento exclusivamente en memoria.
- No implementar bases de datos.
- No implementar interfaces gráficas.
- No implementar servidores web ni API REST.
- No utilizar Spring Boot ni otros frameworks arquitectónicos.
- No introducir dependencias externas innecesarias.
- Utilizar las colecciones estándar de Java.
- Utilizar LocalDateTime para los atributos temporales indicados.
- Mantener los nombres de clases y operaciones establecidos en esta especificación.
- Mantener la terminología del dominio en español.
- No utilizar servicios externos de geolocalización, correo electrónico ni verificación de identidad.
- Utilizar datos ficticios para las demostraciones y pruebas.

La implementación debe poder ejecutarse localmente mediante herramientas estándar de Java.

Si existe una estructura de proyecto previa, respétala cuando sea compatible con estas restricciones.

---

## 5. Interpretación obligatoria del diagrama UML

La siguiente transcripción representa el diagrama de clases definitivo utilizado como base de la implementación.

Convenciones:

- El símbolo + representa visibilidad public.
- El símbolo - representa visibilidad private.
- El símbolo ~ representa visibilidad de paquete, package-private en Java.
- La multiplicidad [0..1] indica que el valor es opcional.
- Una multiplicidad 0..* indica una colección que puede estar vacía.
- Una multiplicidad 1..* indica una colección que debe contener al menos un elemento.
- Las asociaciones representan referencias entre objetos.
- Las generalizaciones se implementan mediante herencia.
- Las composiciones representan objetos cuyo ciclo de vida depende de su propietario.

Respeta estrictamente los tipos, nombres, firmas y niveles de visibilidad definidos.

Los atributos que materializan asociaciones pueden incorporarse aunque no aparezcan enumerados explícitamente en el compartimento de atributos del diagrama.

No dupliques una asociación mediante identificadores cuando el diseño exige referencias directas a objetos.

Las asociaciones bidireccionales deben mantener referencias al mismo objeto, no copias independientes.

Para representar atributos y parámetros opcionales utiliza null cuando resulte apropiado. No cambies los tipos de retorno a Optional si el diseño no lo establece.

---

## 6. Enumeraciones

Implementar exactamente las siguientes cinco enumeraciones.

### 6.1. EstadoSolicitud

```java
public enum EstadoSolicitud {
    PENDIENTE,
    ACEPTADA,
    RECHAZADA,
    ENTREGADA,
    CANCELADA,
    EXPIRADA
}
```

### 6.2. EstadoChat

```java
public enum EstadoChat {
    ABIERTO,
    CERRADO
}
```

### 6.3. EstadoOferta

```java
public enum EstadoOferta {
    ACTIVA,
    INACTIVA
}
```

### 6.4. EstadoVerificacionRUT

```java
public enum EstadoVerificacionRUT {
    PENDIENTE,
    VERIFICADO,
    RECHAZADO
}
```

### 6.5. ResultadoItem

```java
public enum ResultadoItem {
    VALIDA,
    CANTIDAD_INVALIDA,
    SIN_STOCK,
    NO_DISPONIBLE
}
```

No agregar estados adicionales ni modificar sus nombres.

---

## 7. Especificación exacta de las clases

### 7.1. RecolectApp

Clase principal del sistema.

Responsabilidades:

- Conocer a los usuarios registrados.
- Localizar beneficiarios y donantes por identificador.
- Gestionar el inicio de sesión.
- Coordinar la consulta de ofertas cercanas.
- Coordinar la confirmación de solicitudes.
- Utilizar ServicioNotificaciones para comunicar los eventos correspondientes.

Operaciones públicas definidas en el diagrama:

```java
public Map<Donante, List<Insumo>> consultarOfertasCercanas(
    int idBeneficiario,
    String tipoInsumo
);

public Solicitud confirmarSolicitud(
    int idBeneficiario,
    int idDonante,
    Map<Integer, Double> items
);

public Usuario iniciarSesion(
    String correo,
    String clave
);
```

El parámetro tipoInsumo es opcional.

El retorno de iniciarSesion puede ser null.

Asociaciones navegables:

- RecolectApp conoce cero o más usuarios.
- RecolectApp conoce exactamente una instancia de ServicioNotificaciones.

Representación propuesta de estas asociaciones:

```java
private List<Usuario> usuarios;
private ServicioNotificaciones servicioNotificaciones;
```

Utilizar una única colección de usuarios, desde la cual se obtienen las instancias de Donante y Beneficiario.

No es necesario mantener colecciones duplicadas de usuarios.

La inicialización y el registro de usuarios pueden resolverse mediante constructores y operaciones auxiliares mínimas, sin introducir una nueva arquitectura.

### 7.2. Usuario

Clase abstracta que representa las características comunes de los usuarios.

Atributos privados:

```java
private int idUsuario;
private String nombre;
private String correo;
private String credencialAcceso;
private String rut;
private String direccion;
private double latitud;
private double longitud;
private EstadoVerificacionRUT estadoVerificacionRUT;
```

Operaciones:

```java
public int idUsuario();

public double distanciaA(double lat, double lon);

boolean verificarCredencial(String clave);
```

Responsabilidades:

- Mantener la información general del usuario.
- Proporcionar su identificador.
- Verificar su credencial de acceso.
- Calcular la distancia geográfica desde sus coordenadas hasta otras coordenadas.

Donante y Beneficiario heredan de Usuario.

Usuario no debe instanciarse directamente.

### 7.3. Donante

Especialización de Usuario.

Atributos privados propios:

```java
private String nombreLocal;
private String tipoComercio;
```

Operaciones con visibilidad de paquete:

```java
boolean estaDentroDeRadio(
    double lat,
    double lon,
    double radio
);

List<Insumo> insumosOfertables(
    String tipo
);

Map.Entry<Insumo, ResultadoItem> insumoSolicitable(
    int idInsumo,
    double cantidad
);

Insumo publicarInsumo(
    String nombre,
    String tipo,
    double cantidad,
    String unidad
);
```

El parámetro tipo de insumosOfertables es opcional.

Asociaciones:

- Donante conoce cero o más Insumo que ha publicado.
- Donante mantiene una asociación bidireccional con cero o más Solicitud recibidas.
- Cada solicitud recibida corresponde a exactamente un Donante.

Referencias necesarias:

```java
private List<Insumo> insumos;
private List<Solicitud> solicitudesRecibidas;
```

Responsabilidades:

- Administrar los insumos publicados.
- Determinar si se encuentra dentro del radio de búsqueda.
- Obtener sus insumos ofertables.
- Buscar y validar un insumo solicitado.
- Crear nuevos insumos.
- Mantener referencias a sus solicitudes recibidas.

No debe conocer permanentemente a todos los beneficiarios registrados.

### 7.4. Beneficiario

Especialización de Usuario.

Atributos privados propios:

```java
private String nombreOrganizacion;
private double radioBusqueda;
```

Operaciones con visibilidad de paquete:

```java
double[] datosBusqueda();

Solicitud realizarSolicitud(
    Donante d,
    Map<Insumo, Double> pares
);

void actualizarRadioBusqueda(
    double radio
);
```

Asociaciones:

- Beneficiario mantiene una asociación bidireccional con cero o más Solicitud realizadas.
- Cada solicitud corresponde a exactamente un Beneficiario.

Referencia necesaria:

```java
private List<Solicitud> solicitudesRealizadas;
```

Responsabilidades:

- Conocer su ubicación y radio de búsqueda.
- Proporcionar los datos necesarios para una consulta geográfica.
- Crear solicitudes dirigidas a donantes determinados.
- Mantener referencias a sus propias solicitudes.
- Modificar su radio de búsqueda.

La operación datosBusqueda devuelve un arreglo con la siguiente convención:

```java
new double[] { latitud, longitud, radioBusqueda }
```

Esta convención concreta no está determinada en el diagrama, pero se establece aquí para utilizar consistentemente su firma double[].

No incorporar una colección permanente de todos los donantes o insumos del sistema.

### 7.5. Insumo

Atributos privados:

```java
private int idInsumo;
private String nombre;
private String tipo;
private double cantidadDisponible;
private String unidadMedida;
private LocalDateTime fechaPublicacion;
private EstadoOferta estadoOferta;
```

Operaciones:

```java
ResultadoItem admite(double cantidad);

boolean esOfertable(String tipo);

void reservarStock(double cantidad);

void liberarStock(double cantidad);

public double consultarStock();
```

Todas las operaciones excepto consultarStock tienen visibilidad de paquete.

El parámetro tipo de esOfertable es opcional.

Asociación:

- Cada Insumo es publicado por un único Donante.
- Un Insumo puede estar referenciado por cero o más DetalleSolicitud.

La navegabilidad Donante → Insumo y DetalleSolicitud → Insumo no exige que Insumo mantenga referencias inversas hacia Donante ni hacia DetalleSolicitud.

Responsabilidades:

- Mantener su información y cantidad disponible.
- Determinar si admite una cantidad solicitada.
- Determinar si puede mostrarse como una oferta disponible.
- Reservar y liberar stock.
- Consultar su stock actual.

### 7.6. Solicitud

Atributos privados:

```java
private int idSolicitud;
private LocalDateTime fechaSolicitud;
private EstadoSolicitud estado;
private LocalDateTime fechaAceptacion;
private LocalDateTime fechaExpiracion;
```

fechaAceptacion es opcional.

Operaciones con visibilidad de paquete:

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

Asociaciones:

- Solicitud conoce exactamente un Beneficiario.
- Solicitud conoce exactamente un Donante.
- Ambas asociaciones son bidireccionales.
- Solicitud contiene uno o más DetalleSolicitud mediante composición.
- Solicitud puede contener cero o un Chat mediante composición.
- Solicitud puede contener cero o una CoordinacionEntrega mediante composición.

Referencias necesarias:

```java
private Beneficiario beneficiario;
private Donante donante;
private List<DetalleSolicitud> detalles;
private Chat chat;
private CoordinacionEntrega coordinacionEntrega;
```

Responsabilidades:

- Representar una solicitud de insumos.
- Crear y administrar sus detalles.
- Mantener las referencias al beneficiario y donante correspondientes.
- Administrar su estado y transiciones.
- Coordinar la reserva de insumos.
- Controlar la aceptación, rechazo, cancelación y expiración.
- Habilitar el chat cuando corresponda.
- Registrar la entrega y cerrar el chat asociado.

La fecha de realización de la entrega se representa mediante CoordinacionEntrega.

No duplicar ese atributo en Solicitud.

### 7.7. DetalleSolicitud

Atributos privados:

```java
private double cantidadSolicitada;
private String nombreInsumo;
private String unidadMedida;
```

Operaciones con visibilidad de paquete:

```java
DetalleSolicitud(
    Insumo i,
    double cantidad
);

void reservar();

void liberar();
```

Asociaciones:

- Cada DetalleSolicitud pertenece a una única Solicitud.
- Cada DetalleSolicitud referencia exactamente un Insumo.
- Un mismo Insumo puede estar referenciado por múltiples detalles.

Referencia navegable necesaria:

```java
private Insumo insumo;
```

No incorporar una referencia inversa hacia Solicitud si no es necesaria.

Responsabilidades:

- Conservar la referencia al insumo solicitado.
- Mantener la cantidad solicitada.
- Conservar el nombre y unidad de medida del insumo en el momento de crear el detalle.
- Delegar en Insumo la reserva o liberación de su cantidad correspondiente.

Los atributos nombreInsumo y unidadMedida permiten conservar información histórica aunque posteriormente se modifiquen los datos del insumo.

### 7.8. Chat

Atributos privados:

```java
private int idChat;
private EstadoChat estadoChat;
private LocalDateTime fechaHoraApertura;
private LocalDateTime fechaHoraCierre;
```

fechaHoraCierre es opcional.

Operaciones con visibilidad de paquete:

```java
boolean estaAbierto();

Mensaje enviarMensaje(
    Usuario emisor,
    String texto
);

void cerrar();
```

Asociaciones:

- Cada Chat pertenece a una única Solicitud.
- Chat contiene cero o más Mensaje mediante composición.
- La navegabilidad hacia Mensaje es unidireccional.

Referencia necesaria:

```java
private List<Mensaje> mensajes;
```

Responsabilidades:

- Administrar el canal de comunicación asociado a una solicitud.
- Determinar si está abierto.
- Crear y almacenar mensajes.
- Registrar su cierre.

No agregar una referencia inversa hacia Solicitud, dado que el diagrama no establece esa navegabilidad.

La autorización de los participantes debe verificarse desde el contexto de la solicitud antes de delegar el envío del mensaje a Chat.

### 7.9. Mensaje

Atributos privados:

```java
private int idMensaje;
private String contenido;
private LocalDateTime fechaHoraEnvio;
```

Asociaciones:

- Cada Mensaje tiene exactamente un Usuario emisor.
- Un Usuario puede ser emisor de cero o más mensajes.
- Cada Mensaje pertenece a un único Chat.

Referencia navegable necesaria:

```java
private Usuario emisor;
```

Responsabilidades:

- Representar el contenido de un mensaje.
- Conservar su emisor.
- Registrar su fecha y hora de envío.

Mensaje no contiene operaciones de negocio explícitas en el diagrama.

Incorporar únicamente el constructor y los accesores mínimos necesarios.

No incorporar una referencia hacia Chat ni una colección inversa de mensajes en Usuario.

### 7.10. CoordinacionEntrega

Atributos privados:

```java
private LocalDateTime fechaHoraAcordada;
private String lugarEntrega;
private LocalDateTime fechaHoraEntrega;
```

Los tres atributos son opcionales.

Operaciones con visibilidad de paquete:

```java
void actualizarCoordinacion(
    LocalDateTime fecha,
    String lugar
);

void registrarEntrega(
    LocalDateTime ahora
);
```

Asociaciones:

- Cada CoordinacionEntrega pertenece a una única Solicitud.
- Una Solicitud puede contener cero o una CoordinacionEntrega.
- La relación es de composición y navegabilidad Solicitud → CoordinacionEntrega.

Responsabilidades:

- Mantener la fecha y hora acordadas.
- Mantener el lugar de entrega.
- Registrar la fecha y hora de realización efectiva.

No agregar una referencia inversa hacia Solicitud.

No es necesario que exista una fecha acordada para registrar una entrega que efectivamente se realizó.

### 7.11. ServicioNotificaciones

Clase de servicio utilizada por RecolectApp.

Operaciones públicas:

```java
public void notificarNuevaSolicitud(Solicitud s);

public void notificarAceptacion(Solicitud s);

public void notificarRechazo(Solicitud s);
```

Responsabilidades:

- Comunicar al donante la creación de una nueva solicitud.
- Comunicar al beneficiario la aceptación de su solicitud.
- Comunicar al beneficiario el rechazo de su solicitud.

No introducir una clase Notificacion adicional.

Las notificaciones pueden simularse mediante mensajes de consola o un mecanismo en memoria verificable mediante pruebas.

No implementar correo electrónico real.

---

## 8. Resumen obligatorio de asociaciones y navegabilidad

Implementar las siguientes relaciones:

| Origen | Destino | Multiplicidad del destino | Relación |
|---|---|---|---|
| RecolectApp | Usuario | 0..* | Asociación unidireccional |
| RecolectApp | ServicioNotificaciones | 1 | Asociación unidireccional |
| Donante | Usuario | — | Generalización |
| Beneficiario | Usuario | — | Generalización |
| Donante | Insumo | 0..* | Asociación unidireccional |
| Donante | Solicitud | 0..* | Asociación bidireccional |
| Solicitud | Donante | 1 | Asociación bidireccional |
| Beneficiario | Solicitud | 0..* | Asociación bidireccional |
| Solicitud | Beneficiario | 1 | Asociación bidireccional |
| Solicitud | DetalleSolicitud | 1..* | Composición |
| DetalleSolicitud | Insumo | 1 | Asociación unidireccional |
| Solicitud | Chat | 0..1 | Composición |
| Chat | Mensaje | 0..* | Composición |
| Mensaje | Usuario | 1 | Asociación unidireccional |
| Solicitud | CoordinacionEntrega | 0..1 | Composición |

Reglas estructurales:

- No introducir una asociación directa permanente entre Donante y Beneficiario.
- No introducir una asociación directa permanente entre Beneficiario e Insumo.
- No introducir una asociación directa entre Solicitud e Insumo que sustituya DetalleSolicitud.
- No agregar referencias inversas en composiciones unidireccionales.
- No duplicar objetos del dominio para mantener asociaciones.
- Las colecciones de solicitudes realizadas y recibidas contienen referencias a la misma instancia de Solicitud.
- Cada detalle pertenece exclusivamente a la solicitud que lo crea.
- Cada chat pertenece exclusivamente a su solicitud.
- Cada mensaje pertenece exclusivamente al chat que lo crea.
- Cada coordinación pertenece exclusivamente a su solicitud.

No mantener referencias redundantes cuando los objetos pueden obtenerse a través de las asociaciones establecidas.

---

## 9. Requisitos funcionales

Los requisitos del sistema completo son los siguientes.

### RF-01

Permitir el registro de información de los usuarios.

### RF-02

Ofrecer un canal de comunicación temporal entre el donante y el beneficiario de una solicitud aceptada, permitiendo coordinar fecha, hora y lugar de entrega.

### RF-03

Cerrar automáticamente el chat temporal cuando el donante confirma la entrega.

### RF-04

Permitir el inicio de sesión mediante correo y contraseña.

### RF-05

Notificar al donante cuando recibe una solicitud y al beneficiario cuando su solicitud es aceptada o rechazada.

### RF-06

Permitir al beneficiario solicitar uno o más insumos ofrecidos por un mismo donante, indicando sus cantidades.

### RF-07

Permitir consultar el listado de insumos ofrecidos por un local.

### RF-08

Permitir consultar el stock de insumos de un local.

### RF-09

Mostrar ofertas de donantes ubicados dentro del radio de búsqueda definido por el beneficiario, tomando como referencia las coordenadas de la dirección registrada.

### RF-10

Permitir filtrar ofertas por tipo de insumo.

### RF-11

Permitir al beneficiario consultar el estado de sus solicitudes.

### RF-12

Permitir al donante publicar, editar y eliminar los insumos ofrecidos.

### RF-13

Permitir al donante consultar un historial de solicitudes entregadas, incluyendo beneficiario, fecha e insumos.

### RF-14

Permitir consultar las solicitudes recibidas por un donante y sus estados.

### RF-15

Permitir al donante confirmar la entrega efectiva de una solicitud.

### RF-16

Permitir al donante aceptar o rechazar solicitudes.

### RF-17

Permitir al beneficiario cancelar solicitudes propias pendientes. Las solicitudes canceladas dejan de aparecer en los listados visibles.

Estos requisitos describen el sistema completo.

La implementación de referencia debe cubrir prioritariamente las operaciones presentes en el diagrama de clases y los dos escenarios principales descritos posteriormente.

Para funcionalidades secundarias que no poseen una operación explícita en el diagrama, utilizar únicamente mecanismos auxiliares mínimos compatibles con las responsabilidades y asociaciones existentes.

No inventar una API pública adicional para cubrir todos los requisitos a costa de alterar el diseño.

---

## 10. Casos de uso

UC1: Solicitar insumos.

UC2: Cancelar solicitud.

UC3: Registrar cuenta.

UC4: Iniciar sesión.

UC5: Publicar insumos.

UC6: Gestionar insumos publicados.

UC7: Consultar solicitudes e historial.

UC8: Responder solicitud.

UC9: Consultar y filtrar ofertas cercanas.

UC10: Consultar estado de mis solicitudes.

UC11: Coordinar entrega.

UC12: Confirmar entrega realizada.

UC13: Notificar usuario.

UC14: Consultar insumos y stock.

Relaciones:

- UC1 incluye UC13.
- UC8 incluye UC13.
- UC14 extiende UC9.

La notificación se realiza después de completar exitosamente la operación correspondiente.

La consulta de insumos de un local es una extensión opcional de la búsqueda de ofertas cercanas.

---

## 11. Escenario principal de consulta: UC9

### Operación de entrada

```java
RecolectApp.consultarOfertasCercanas(
    int idBeneficiario,
    String tipoInsumo
)
```

### Flujo de ejecución

1. RecolectApp localiza al usuario identificado mediante idBeneficiario.
2. Verifica que corresponda a una instancia de Beneficiario.
3. Invoca datosBusqueda() sobre el beneficiario.
4. Obtiene latitud, longitud y radio de búsqueda.
5. Recorre los usuarios registrados.
6. Selecciona únicamente las instancias de Donante.
7. Para cada donante, invoca estaDentroDeRadio(lat, lon, radio).
8. El donante utiliza distanciaA(lat, lon), heredado de Usuario.
9. Si la distancia se encuentra dentro del radio, RecolectApp invoca insumosOfertables(tipoInsumo).
10. Donante recorre sus propios insumos.
11. Invoca esOfertable(tipoInsumo) sobre cada insumo.
12. Reúne los insumos que cumplen las condiciones.
13. Si el donante tiene al menos un insumo ofertable, lo incorpora al resultado.
14. Retorna el mapa de donantes y sus correspondientes insumos.

Tipo de retorno:

```java
Map<Donante, List<Insumo>>
```

Las claves son referencias a objetos Donante existentes.

Los valores son listas de referencias a objetos Insumo existentes.

No crear copias de Donante ni Insumo.

No crear objetos Solicitud o DetalleSolicitud durante esta consulta.

### Cálculo de distancia

La búsqueda utiliza las coordenadas registradas de los usuarios.

Implementar la fórmula de Haversine para calcular la distancia geográfica entre dos puntos.

Convenciones:

- Latitud y longitud expresadas en grados decimales.
- Radio de búsqueda expresado en kilómetros.
- Distancia retornada por distanciaA expresada en kilómetros.
- Radio terrestre aproximado: 6371 kilómetros.
- Un donante se encuentra dentro del radio si distancia <= radio.

No utilizar distancia por carretera, ubicación GPS en tiempo real ni servicios externos.

Validar que las coordenadas y el radio sean valores finitos y se encuentren dentro de rangos válidos.

### Condiciones de oferta

Un insumo es ofertable cuando:

- estadoOferta es ACTIVA.
- cantidadDisponible es mayor que cero.
- El filtro de tipo coincide, si se proporciona.

Si tipo es null, no aplicar filtro de categoría.

Puede interpretarse una cadena vacía como ausencia de filtro.

Para simplificar la comparación de categorías, utilizar una comparación sin distinguir mayúsculas y minúsculas.

### Flujos alternativos

- Si no existen donantes cercanos, retornar un mapa vacío.
- Si los donantes cercanos no tienen insumos disponibles, retornar un mapa vacío.
- Si ningún insumo coincide con el filtro, retornar un mapa vacío.
- Si el beneficiario no existe o su identificador pertenece a otro tipo de usuario, rechazar la operación explícitamente.

La consulta no debe modificar el estado de los objetos del dominio.

---

## 12. Escenario principal de creación: UC1

### Operación de entrada

```java
RecolectApp.confirmarSolicitud(
    int idBeneficiario,
    int idDonante,
    Map<Integer, Double> items
)
```

El parámetro items representa:

- Clave: identificador del insumo.
- Valor: cantidad total solicitada del insumo.

Todos los insumos deben pertenecer al donante identificado mediante idDonante.

La selección previa realizada por el usuario se considera preparada antes de invocar esta operación.

No agregar clases Carrito, SeleccionTemporal o similares.

### Flujo de ejecución

1. RecolectApp localiza al beneficiario por idBeneficiario.
2. Localiza al donante por idDonante.
3. Comprueba que ambos usuarios existen y pertenecen a los tipos adecuados.
4. Verifica que items no sea null ni esté vacío.
5. Para cada entrada del mapa, obtiene idInsumo y cantidad.
6. Invoca donante.insumoSolicitable(idInsumo, cantidad).
7. Donante busca el insumo dentro de su propia colección.
8. Si el insumo no existe, retorna un resultado NO_DISPONIBLE.
9. Si existe, invoca insumo.admite(cantidad).
10. Donante retorna la referencia al insumo y el ResultadoItem correspondiente.
11. RecolectApp verifica que todos los resultados sean VALIDA.
12. Reúne los pares válidos en un Map<Insumo, Double>.
13. Si existe algún resultado inválido, rechaza la solicitud completa.
14. Si todos son válidos, invoca beneficiario.realizarSolicitud(donante, pares).
15. Beneficiario crea una instancia de Solicitud utilizando el constructor definido.
16. Solicitud inicializa sus atributos.
17. Solicitud crea un DetalleSolicitud por cada entrada del mapa de pares.
18. Cada detalle conserva la referencia al insumo, su cantidad, nombre y unidad de medida.
19. Solicitud incorpora los detalles a su colección interna.
20. Se establecen consistentemente las referencias bidireccionales con Beneficiario y Donante.
21. Beneficiario retorna la solicitud creada.
22. RecolectApp invoca servicioNotificaciones.notificarNuevaSolicitud(solicitud).
23. RecolectApp retorna la solicitud creada.

La lógica de creación debe distribuirse entre RecolectApp, Beneficiario, Solicitud y DetalleSolicitud.

No concentrar todo el procedimiento dentro de RecolectApp.

### Estado inicial de Solicitud

Al crear una solicitud válida:

```java
estado = EstadoSolicitud.PENDIENTE;
fechaSolicitud = LocalDateTime.now();
fechaAceptacion = null;
```

Generar un identificador único.

Establecer una fechaExpiracion posterior a fechaSolicitud.

Inicialmente:

```java
chat = null;
coordinacionEntrega = null;
```

La solicitud debe contener al menos un detalle.

### Validación mediante ResultadoItem

La operación:

```java
ResultadoItem Insumo.admite(double cantidad)
```

debe retornar:

- CANTIDAD_INVALIDA: si la cantidad no es finita o es menor o igual que cero.
- NO_DISPONIBLE: si el estado de la oferta es INACTIVA.
- SIN_STOCK: si la cantidad solicitada supera la cantidad disponible.
- VALIDA: si cumple todas las condiciones anteriores.

No modificar el stock durante admite().

La operación es una validación, no una reserva.

La operación:

```java
Map.Entry<Insumo, ResultadoItem> Donante.insumoSolicitable(
    int idInsumo,
    double cantidad
)
```

debe buscar exclusivamente en la colección de insumos pertenecientes a ese donante.

Si no encuentra el identificador, retornar una entrada con referencia null y ResultadoItem.NO_DISPONIBLE.

Utilizar una implementación de Map.Entry que permita una clave null, como AbstractMap.SimpleImmutableEntry. No utilizar Map.entry para el caso en que el insumo no existe.

### Tratamiento de errores

No crear ni registrar una solicitud parcialmente válida.

Reunir, cuando corresponda, los identificadores de insumos afectados y sus resultados.

Dado que confirmarSolicitud retorna Solicitud y no un objeto de resultado, utilizar excepciones estándar de Java para comunicar errores de validación.

Preferir IllegalArgumentException para parámetros inválidos o insumos que no pueden solicitarse.

No modificar la firma para retornar un DTO, wrapper o tipo de resultado diferente.

Los mensajes de error deben permitir identificar el problema y, cuando corresponda, los insumos afectados.

### Abandono antes de confirmar

Si el beneficiario abandona la operación antes de invocar confirmarSolicitud:

- No se crea ninguna solicitud.
- No se crean detalles definitivos.
- No se modifica el stock.
- No se envían notificaciones.

No es necesario implementar una operación explícita de abandono, dado que este flujo pertenece a la interacción previa a la confirmación.

---

## 13. Gestión del stock

El sistema debe mantener la integridad de las cantidades disponibles.

### Convención de implementación

El diagrama establece operaciones para reservar y liberar stock, pero no determina por sí solo el momento exacto de la reserva.

Para esta implementación se adopta la siguiente convención, consistente con la necesidad de volver a comprobar la disponibilidad al aceptar una solicitud:

- Crear una solicitud pendiente no reserva ni descuenta stock.
- Aceptar una solicitud reserva los insumos correspondientes.
- Las cantidades reservadas dejan de formar parte de cantidadDisponible.
- Confirmar la entrega no vuelve a descontar las cantidades ya reservadas.
- Rechazar, cancelar o expirar una solicitud pendiente no modifica el stock porque todavía no existe una reserva.
- No se permite cancelar solicitudes aceptadas en el alcance actual.

### Operaciones de Insumo

```java
void reservarStock(double cantidad);
```

Debe:

1. Comprobar la validez de la cantidad.
2. Comprobar que el insumo se encuentra disponible.
3. Comprobar que existe stock suficiente.
4. Restar la cantidad de cantidadDisponible.

```java
void liberarStock(double cantidad);
```

Debe:

1. Verificar que la cantidad sea válida.
2. Restituir la cantidad correspondiente al stock disponible.

No permitir cantidades negativas, infinitas o NaN.

El stock nunca puede quedar por debajo de cero.

### Operaciones de DetalleSolicitud

```java
void reservar();
```

Debe delegar en:

```java
insumo.reservarStock(cantidadSolicitada);
```

```java
void liberar();
```

Debe delegar en:

```java
insumo.liberarStock(cantidadSolicitada);
```

### Operación de Solicitud

```java
void reservarInsumos();
```

Debe:

1. Verificar todos los detalles antes de modificar el stock.
2. Reservar las cantidades correspondientes mediante DetalleSolicitud.reservar().
3. Evitar reservas parciales si algún insumo no se encuentra disponible.
4. Si ocurre un fallo durante la reserva, revertir únicamente las reservas efectivamente realizadas mediante liberar().

La reserva completa debe comportarse de manera atómica desde la perspectiva del dominio.

La implementación es de referencia y puede ser monohilo. No es necesario diseñar mecanismos de concurrencia distribuida.

Sin embargo, debe impedir que dos solicitudes aceptadas comprometan las mismas unidades de stock.

---

## 14. Ciclo de vida de una solicitud

Estados y transiciones válidas:

| Estado inicial | Operación | Estado final |
|---|---|---|
| Creación | Solicitud válida | PENDIENTE |
| PENDIENTE | aceptar() | ACEPTADA |
| PENDIENTE | rechazar() | RECHAZADA |
| PENDIENTE | cancelar() | CANCELADA |
| PENDIENTE | expirar() | EXPIRADA |
| ACEPTADA | confirmarEntrega() | ENTREGADA |

No permitir transiciones adicionales.

Los estados RECHAZADA, CANCELADA, EXPIRADA y ENTREGADA se consideran terminales.

### aceptar(Donante actor)

Precondiciones:

- actor es el donante asociado a la solicitud.
- La solicitud está PENDIENTE.
- La solicitud no ha expirado.
- Todos los insumos siguen siendo reservables.

Comportamiento:

1. Verificar autorización.
2. Verificar estado y vigencia.
3. Invocar reservarInsumos().
4. Cambiar estado a ACEPTADA únicamente después de una reserva exitosa.
5. Establecer fechaAceptacion.
6. Crear un Chat asociado a la solicitud.
7. Inicializar el chat como ABIERTO.

La notificación de aceptación debe ejecutarse desde el contexto de la aplicación después de completar la transición.

No introducir una asociación Solicitud → ServicioNotificaciones.

### rechazar(Donante actor)

Precondiciones:

- actor es el donante correspondiente.
- La solicitud se encuentra pendiente y vigente.

Comportamiento:

- Cambiar estado a RECHAZADA.
- No crear chat.
- No modificar el stock.
- Notificar posteriormente al beneficiario mediante ServicioNotificaciones.

### cancelar(Beneficiario actor)

Precondiciones:

- actor es el beneficiario propietario.
- La solicitud está PENDIENTE y vigente.

Comportamiento:

- Cambiar estado a CANCELADA.
- Conservar internamente el registro.
- Excluirla de los listados visibles.

No permitir cancelar una solicitud aceptada.

### expirar()

Solo una solicitud pendiente puede expirar.

Cuando la fecha actual es igual o posterior a fechaExpiracion:

- Cambiar estado a EXPIRADA.
- No crear chat.
- No modificar stock.
- Excluirla de los listados visibles.

No expirar solicitudes aceptadas, rechazadas, entregadas o canceladas.

La comprobación de expiración puede realizarse cuando se intenta responder, cancelar o consultar una solicitud. No es necesario implementar procesos en segundo plano.

Como duración de referencia, utilizar 24 horas, centralizadas en una constante privada fácilmente modificable.

La duración concreta de 24 horas constituye una decisión técnica de referencia, no un valor establecido por el diagrama.

### confirmarEntrega(Donante actor)

Precondiciones:

- actor es el donante correspondiente.
- La solicitud está ACEPTADA.

Comportamiento:

1. Crear CoordinacionEntrega si todavía no existe.
2. Invocar coordinacionEntrega.registrarEntrega(LocalDateTime.now()).
3. Cerrar el chat asociado mediante cerrar().
4. Cambiar el estado de la solicitud a ENTREGADA.

No volver a descontar stock.

No exigir una confirmación adicional del beneficiario.

No exigir que el beneficiario haya cerrado previamente el chat.

No exigir que exista una fecha o lugar acordados para registrar una entrega efectivamente realizada.

---

## 15. Chat y coordinación

Un Chat solo se crea cuando se acepta la solicitud correspondiente.

Estado inicial:

```java
estadoChat = EstadoChat.ABIERTO;
fechaHoraApertura = LocalDateTime.now();
fechaHoraCierre = null;
```

Generar un identificador único.

### estaAbierto()

Retorna true si estadoChat es ABIERTO.

### enviarMensaje(Usuario emisor, String texto)

Debe:

- Comprobar que el chat está abierto.
- Comprobar que el emisor no es null.
- Comprobar que el texto no es null ni está vacío.
- Crear un objeto Mensaje.
- Asignar un identificador único.
- Conservar la referencia al emisor.
- Registrar la fecha y hora actual.
- Incorporar el mensaje a la colección del chat.
- Retornar el mensaje creado.

La restricción de que el emisor debe corresponder al donante o beneficiario de la solicitud debe verificarse antes de invocar enviarMensaje, desde la Solicitud o una operación auxiliar de coordinación de RecolectApp.

No agregar una asociación inversa Chat → Solicitud únicamente para resolver esta validación.

No proporcionar acceso público indiscriminado a los objetos internos que permita omitir la comprobación.

### cerrar()

Debe:

- Cambiar estadoChat a CERRADO.
- Establecer fechaHoraCierre.
- Impedir nuevos mensajes.

Una llamada repetida no debe modificar la fecha original de cierre.

Los mensajes anteriores se conservan.

### actualizarCoordinacion(LocalDateTime fecha, String lugar)

Actualizar los atributos fechaHoraAcordada y lugarEntrega.

La coordinación debe realizarse en el contexto de una solicitud aceptada.

No introducir un procedimiento adicional de aprobación formal de las condiciones de entrega.

### registrarEntrega(LocalDateTime ahora)

Registrar fechaHoraEntrega.

No alterar innecesariamente los datos previamente acordados.

---

## 16. Publicación y gestión de insumos

### publicarInsumo(...)

La operación Donante.publicarInsumo debe:

1. Validar nombre, tipo y unidad.
2. Validar que cantidad sea finita y no negativa.
3. Crear una instancia de Insumo.
4. Generar un identificador único.
5. Establecer fechaPublicacion.
6. Establecer estadoOferta como ACTIVA.
7. Incorporar el insumo a la colección del donante.
8. Retornar el insumo creado.

Un insumo con stock cero no es ofertable, aunque su estado sea ACTIVA.

Si se incluyen operaciones auxiliares de edición y eliminación, deben respetar las siguientes restricciones:

- Solo el donante propietario puede gestionar el insumo.
- No permitir stock negativo.
- No eliminar físicamente objetos referenciados por solicitudes históricas.
- Representar la eliminación lógica mediante EstadoOferta.INACTIVA cuando sea necesario conservar referencias.
- Los detalles históricos conservan nombre, cantidad y unidad de medida.

No incorporar una clase Oferta independiente.

---

## 17. Registro e inicio de sesión

RecolectApp mantiene una colección de usuarios registrados.

Cada usuario debe tener un identificador único.

Los usuarios concretos son instancias de Donante o Beneficiario.

No registrar correos duplicados.

El método:

```java
public Usuario iniciarSesion(String correo, String clave)
```

debe:

1. Buscar el usuario correspondiente al correo.
2. Invocar verificarCredencial(clave).
3. Retornar el usuario si la credencial es válida.
4. Retornar null cuando no exista o la credencial sea incorrecta.

Mantener credencialAcceso como atributo privado.

No exponer credenciales mediante accesores públicos, toString ni mensajes de consola.

Utilizar un mecanismo estándar de almacenamiento y verificación de credenciales que no requiera dependencias externas y evitar almacenar contraseñas reales en texto plano.

No implementar servidores de autenticación, JWT ni gestores de sesiones adicionales.

Para la implementación de referencia, las operaciones de negocio que reciben identificadores representan llamadas efectuadas desde un contexto previamente autenticado.

No afirmar que esto constituye un sistema completo de autenticación y autorización para producción.

La verificación de RUT se representa mediante EstadoVerificacionRUT.

No realizar verificaciones reales contra organismos externos.

---

## 18. Notificaciones

RecolectApp debe utilizar su instancia asociada de ServicioNotificaciones.

Eventos:

- Solicitud creada exitosamente: notificarNuevaSolicitud(s).
- Solicitud aceptada exitosamente: notificarAceptacion(s).
- Solicitud rechazada exitosamente: notificarRechazo(s).

El destinatario se obtiene desde las asociaciones de Solicitud:

- Nueva solicitud: donante.
- Aceptación: beneficiario.
- Rechazo: beneficiario.

No emitir notificaciones para operaciones inválidas.

No notificar cancelaciones o expiraciones, dado que esos eventos no están definidos en ServicioNotificaciones.

Como las operaciones de aceptación y rechazo no aparecen en la API pública de RecolectApp, pueden utilizarse operaciones auxiliares de paquete para coordinar la transición y la correspondiente notificación.

Estas operaciones no deben alterar la API pública modelada ni trasladar las responsabilidades de Solicitud al controlador.

La implementación puede utilizar la consola como simulación verificable de las notificaciones.

---

## 19. Consultas de solicitudes e historial

Las consultas de solicitudes deben utilizar las asociaciones existentes:

- Beneficiario → solicitudesRealizadas.
- Donante → solicitudesRecibidas.

No mantener una colección central adicional de solicitudes en RecolectApp.

Las solicitudes canceladas y expiradas se conservan internamente, pero se excluyen de los listados visibles.

El beneficiario puede consultar las solicitudes:

- PENDIENTE.
- ACEPTADA.
- RECHAZADA.
- ENTREGADA.

El donante puede consultar las solicitudes recibidas pendientes, aceptadas y rechazadas.

El historial de entregas corresponde a las solicitudes en estado ENTREGADA.

Debe ser posible recuperar:

- Beneficiario correspondiente.
- Fecha y hora de entrega desde CoordinacionEntrega.
- Insumos solicitados.
- Cantidades y unidades de medida desde DetalleSolicitud.

Las consultas auxiliares no deben exponer colecciones internas modificables directamente.

---

## 20. Requisitos no funcionales y alcance académico

El sistema completo contempla requisitos de usabilidad, seguridad, persistencia, adaptación a dispositivos móviles, verificación de usuarios y protección de datos.

No implementar infraestructura ajena al alcance de esta entrega.

En particular:

- La persistencia se simula mediante objetos y colecciones en memoria.
- Las notificaciones se simulan.
- Las coordenadas se proporcionan directamente.
- La verificación externa de RUT no se implementa.
- No se desarrolla una interfaz gráfica.
- No se requiere conexión a Internet.

Mantener mecanismos básicos de encapsulamiento, validación y autorización según las reglas de negocio.

No afirmar que la implementación inicial satisface requisitos de infraestructura que quedan expresamente fuera del alcance.

---

## 21. Reglas generales de implementación

### Identificadores

Los identificadores deben ser enteros y únicos dentro del tipo correspondiente.

Utilizar mecanismos sencillos de generación incremental en memoria.

No introducir clases de infraestructura únicamente para generar identificadores.

### Fechas

Utilizar LocalDateTime.

Las fechas opcionales permanecen en null hasta que ocurra el evento correspondiente.

Para facilitar las pruebas de expiración puede utilizarse un mecanismo interno sencillo de control temporal, sin alterar las firmas del diseño.

### Colecciones

Utilizar List, Map y las implementaciones estándar necesarias.

Inicializar las colecciones durante la construcción de los objetos.

Nunca retornar colecciones internas modificables si ello permite violar las invariantes del dominio.

### Cantidades

Utilizar double, tal como establece el diagrama de clases.

Rechazar valores NaN e infinitos.

No reemplazar double por int o BigDecimal.

Tener en cuenta las limitaciones de precisión de punto flotante al realizar comprobaciones de stock.

### Encapsulamiento

Respetar los atributos privados y la visibilidad de paquete de los métodos.

No convertir todos los métodos en public por conveniencia.

No generar indiscriminadamente getters y setters para todos los atributos.

Agregar únicamente accesores y operaciones auxiliares necesarios para que las colaboraciones del diseño puedan realizarse.

### Constructores y métodos auxiliares

El diagrama no especifica todos los constructores de los objetos existentes ni todos los métodos auxiliares de acceso.

Se permite incorporar:

- Constructores necesarios para inicializar objetos válidos.
- Accesores mínimos.
- Métodos privados de búsqueda y validación.
- Métodos de paquete para mantener asociaciones bidireccionales.
- Métodos de paquete necesarios para coordinar operaciones que no poseen una entrada pública explícita.

Estas incorporaciones no deben:

- Cambiar las firmas de los métodos modelados.
- Introducir nuevas responsabilidades fundamentales.
- Agregar asociaciones no contempladas.
- Alterar las multiplicidades.
- Introducir clases adicionales del dominio.
- Permitir modificar arbitrariamente el estado de los objetos.

Utilizar preferentemente un paquete común para las clases del dominio, de manera que las operaciones package-private puedan colaborar según el diseño.

### Integridad

Toda operación inválida debe preservar el estado anterior de los objetos afectados.

Una solicitud inválida no debe quedar registrada parcialmente.

Una aceptación inválida no debe reservar parcialmente insumos.

Una confirmación de entrega inválida no debe cerrar el chat.

No ocultar errores mediante bloques catch vacíos.

No utilizar implementaciones provisionales, retornos arbitrarios, TODO ni UnsupportedOperationException para las operaciones de negocio modeladas.

---

## 22. Demostración ejecutable

Incluir una clase Main.

Main es únicamente un punto de entrada para demostrar el funcionamiento y no constituye una entidad adicional del dominio.

Debe preparar datos ficticios que incluyan:

- Al menos dos beneficiarios.
- Al menos tres donantes.
- Donantes ubicados dentro y fuera del radio de búsqueda.
- Insumos de diferentes categorías.
- Insumos con stock suficiente.
- Insumos sin stock.
- Insumos inactivos.

Demostrar como mínimo:

### Escenario 1: Consulta

- Buscar ofertas cercanas sin filtro.
- Buscar ofertas filtradas por tipo.
- Excluir donantes fuera del radio.
- Excluir insumos inactivos o sin stock.

### Escenario 2: Creación

- Registrar una solicitud válida con varios insumos.
- Mostrar su identificador, estado y detalles.
- Comprobar la fecha de expiración.
- Mostrar la notificación al donante.
- Intentar una solicitud inválida.

### Escenario 3: Ciclo de vida

- Aceptar una solicitud válida.
- Comprobar la modificación del stock.
- Comprobar la creación del chat.
- Enviar mensajes autorizados.
- Registrar una coordinación de entrega.
- Confirmar la entrega.
- Comprobar el cierre automático del chat.
- Comprobar que el stock no se descuenta nuevamente.

No implementar menús interactivos complejos.

Una demostración reproducible mediante datos preparados es suficiente.

---

## 23. Pruebas de correctitud

Incluye pruebas automatizadas para verificar el comportamiento de la implementación.

Pueden utilizarse mecanismos de prueba sencillos compatibles con Java estándar o con las herramientas de pruebas existentes en el repositorio.

No agregar dependencias innecesarias únicamente para ejecutar pruebas.

Las pruebas deben realizar comprobaciones efectivas y producir un fallo detectable cuando el comportamiento no sea correcto.

No limitarse a imprimir resultados.

### Consulta geográfica

Verificar:

1. Usuario ubicado en las mismas coordenadas.
2. Cálculo de distancia entre coordenadas conocidas.
3. Donante dentro del radio.
4. Donante exactamente en el límite del radio.
5. Donante fuera del radio.
6. Consulta sin filtro.
7. Consulta con filtro de tipo.
8. Exclusión de insumos inactivos.
9. Exclusión de insumos sin stock.
10. Resultado vacío cuando no existen coincidencias.
11. Identificador de beneficiario inválido.
12. Ausencia de modificaciones al dominio durante la consulta.

### Creación de solicitudes

Verificar:

13. Creación de una solicitud válida.
14. Creación de varios detalles.
15. Identificación correcta del beneficiario y donante.
16. Cantidad cero.
17. Cantidad negativa.
18. Cantidad NaN o infinita.
19. Cantidad superior al stock.
20. Insumo inexistente.
21. Insumo de otro donante.
22. Insumo inactivo.
23. Selección vacía.
24. Selección con varios insumos y uno inválido.
25. Estado inicial pendiente.
26. Fecha de expiración correctamente establecida.
27. Notificación de nueva solicitud.
28. Ausencia de notificación ante un fallo.
29. Registro consistente en ambos participantes.
30. Ausencia de modificaciones al stock durante la creación pendiente.

### Gestión de stock

Verificar:

31. Reserva exitosa.
32. Liberación de stock.
33. Imposibilidad de obtener stock negativo.
34. Dos solicitudes pendientes por las mismas unidades.
35. Aceptación de una solicitud que consume las unidades disponibles.
36. Imposibilidad de aceptar otra solicitud si ya no existe stock suficiente.
37. Ausencia de reservas parciales ante un fallo.

### Estados y autorizaciones

Verificar:

38. Aceptación válida.
39. Rechazo válido.
40. Cancelación por beneficiario propietario.
41. Rechazo de cancelación por otro beneficiario.
42. Rechazo de aceptación por otro donante.
43. Imposibilidad de cancelar una solicitud aceptada.
44. Expiración de una solicitud pendiente.
45. Imposibilidad de aceptar una solicitud expirada.
46. Imposibilidad de confirmar una solicitud pendiente.
47. Imposibilidad de repetir una aceptación.
48. Imposibilidad de repetir una entrega.
49. Conservación de registros cancelados y expirados.
50. Exclusión de dichos registros de los listados visibles.

### Chat y entrega

Verificar:

51. Ausencia de chat en solicitudes pendientes.
52. Creación de chat al aceptar.
53. Envío de un mensaje por un participante autorizado.
54. Rechazo del envío por un usuario ajeno.
55. Rechazo de mensajes vacíos.
56. Registro de fecha y emisor.
57. Registro de coordinación.
58. Confirmación de entrega.
59. Registro de fecha y hora de entrega.
60. Cierre automático del chat.
61. Rechazo de mensajes posteriores al cierre.
62. Conservación de los mensajes anteriores.
63. Ausencia de un segundo descuento de stock durante la entrega.

### Inicio de sesión y usuarios

Verificar:

64. Inicio de sesión válido.
65. Contraseña incorrecta.
66. Correo inexistente.
67. Imposibilidad de registrar correos duplicados.
68. Validación de radio de búsqueda.
69. Identificadores únicos.

Priorizar los escenarios directamente relacionados con los métodos del diagrama.

No implementar funcionalidades ajenas al diseño únicamente para satisfacer una prueba.

---

## 24. Organización del código

Utilizar una estructura sencilla, equivalente a:

```text
RecolectApp/
    src/
        main/
            java/
                recolectapp/
                    RecolectApp.java
                    Usuario.java
                    Donante.java
                    Beneficiario.java
                    Insumo.java
                    Solicitud.java
                    DetalleSolicitud.java
                    Chat.java
                    Mensaje.java
                    CoordinacionEntrega.java
                    ServicioNotificaciones.java
                    EstadoSolicitud.java
                    EstadoChat.java
                    EstadoOferta.java
                    EstadoVerificacionRUT.java
                    ResultadoItem.java
                    Main.java
        test/
            java/
                recolectapp/
                    archivos de pruebas
```

Adaptar las rutas si el repositorio utiliza una estructura Java ya establecida.

Las once clases del diseño y las cinco enumeraciones deben encontrarse claramente identificadas.

No crear paquetes controller, service, repository, dto o entity por mera convención arquitectónica.

No modificar los archivos originales de modelado que existan en el repositorio.

No sobrescribir trabajo previo ajeno a esta implementación.

---

## 25. Procedimiento de ejecución

Realiza el trabajo siguiendo este procedimiento:

1. Lee esta especificación completa.
2. Inspecciona el repositorio y las herramientas disponibles.
3. Comprende todas las relaciones entre las clases antes de escribir código.
4. Planifica internamente las dependencias y el orden de implementación.
5. Implementa las enumeraciones.
6. Implementa las clases del dominio y sus asociaciones.
7. Implementa las operaciones respetando las firmas exactas.
8. Implementa los escenarios de consulta y creación.
9. Implementa el ciclo de vida de las solicitudes.
10. Implementa las pruebas automatizadas.
11. Compila el proyecto completo.
12. Ejecuta la demostración.
13. Ejecuta todas las pruebas disponibles.
14. Corrige los errores detectados.
15. Vuelve a ejecutar la compilación y las pruebas.
16. Revisa el código comparándolo nuevamente con la especificación.
17. Corrige cualquier desviación estructural o de comportamiento.

No finalices la tarea inmediatamente después de generar el código.

No consideres que una implementación es correcta únicamente porque compila.

No debilites las pruebas ni modifiques los resultados esperados para conseguir que pasen.

No elimines funcionalidades requeridas para resolver errores de compilación.

Trabaja iterativamente hasta cumplir las condiciones de aceptación o encontrar un bloqueo real que impida continuar.

Prioriza la correctitud por sobre la velocidad.

---

## 26. Criterios finales de aceptación

El trabajo estará terminado cuando:

- Las once clases modeladas estén implementadas.
- Las cinco enumeraciones estén implementadas con sus valores exactos.
- Los atributos coincidan con los tipos y nombres del diseño.
- Todas las operaciones modeladas estén implementadas.
- Las firmas y visibilidades coincidan con las establecidas.
- Las asociaciones respeten la navegabilidad.
- Las multiplicidades e invariantes se preserven.
- Las composiciones estén correctamente representadas.
- El escenario de consulta UC9 funcione correctamente.
- El escenario de creación UC1 funcione correctamente.
- Las solicitudes mantengan transiciones de estado válidas.
- El stock se administre consistentemente.
- El chat se habilite y cierre en los momentos correspondientes.
- Las notificaciones se produzcan después de las operaciones exitosas.
- El código compile sin errores.
- La demostración sea ejecutable.
- Las pruebas automatizadas se ejecuten satisfactoriamente.
- No existan desviaciones conocidas e injustificadas respecto del diseño.

No inventes resultados de compilación o pruebas.

Si una prueba no puede ejecutarse por limitaciones del entorno, indícalo brevemente.

---

## 27. Resultado esperado

Entrega exclusivamente:

- Código fuente Java completo.
- Enumeraciones.
- Clase Main.
- Pruebas automatizadas.
- Archivos de configuración estrictamente necesarios para compilar y ejecutar el proyecto.

No generes informes académicos.

No generes diagramas nuevos.

No generes matrices de trazabilidad.

No generes diagnósticos extensos.

No propongas arquitecturas alternativas.

Al finalizar, proporciona únicamente un resumen breve de los archivos implementados, el resultado real de compilación, el resultado de las pruebas y las instrucciones necesarias para ejecutar el código.

La prioridad absoluta es que la implementación represente fielmente el diseño establecido en este documento.

Comienza la implementación ahora.