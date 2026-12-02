
# CineAndes

## 1. Descripción general del dominio

CineAndes es una aplicación desarrollada en Java y Spring Boot que permite gestionar la venta de boletas de cine mediante una API REST.

El sistema permite consultar la cartelera, conocer la disponibilidad de sillas, realizar compras con diferentes tarifas y combos de confitería, confirmar o cancelar compras y procesar pagos mediante una pasarela simulada.

La solución está organizada en diferentes capas para separar las responsabilidades del sistema. El dominio contiene las entidades, reglas de negocio y patrones de diseño implementados en Java puro; la configuración se encarga de crear y conectar los objetos necesarios; y la capa web expone las funcionalidades mediante endpoints REST.

### Ejecución

Desde la carpeta raíz del proyecto, ejecutar:

mvn spring-boot:run


La configuración inicial carga automáticamente películas, salas y funciones de ejemplo.

## 2. Arquitectura del sistema

El proyecto utiliza una arquitectura organizada en tres componentes principales: dominio, configuración y capa web.

### Dominio (`dominio`)

Contiene la lógica principal del negocio. Aquí se encuentran las clases encargadas de representar las películas, salas, funciones y compras, además de las reglas para gestionar la disponibilidad de sillas, calcular precios, validar compras, cambiar estados y procesar pagos.

También contiene las implementaciones de los patrones de diseño utilizados en el proyecto.

Esta capa está desarrollada en Java puro y no depende de las clases ni anotaciones de Spring Boot. De esta manera, sus reglas pueden ejecutarse y probarse independientemente de la API web.

### Configuración (`config`)

La clase `CineAndesConfig` se encarga de construir y conectar los objetos que necesita la aplicación mediante la configuración de beans de Spring.

También inicializa los datos de ejemplo, incluyendo las salas, películas y funciones. Adicionalmente, permite configurar parámetros como el día especial de descuentos, el tipo de pasarela de pago y la fecha y hora utilizadas por el sistema.

La configuración mantiene separada la creación de los objetos de la lógica del dominio.

### Capa web (`web`)

Es el punto de entrada de las solicitudes HTTP. La clase `CineAndesController` recibe las peticiones, invoca las operaciones correspondientes del dominio y devuelve las respuestas mediante DTO.

El `GlobalExceptionHandler` centraliza el tratamiento de errores y convierte las excepciones en respuestas HTTP con un formato JSON uniforme.

Los DTO permiten separar los objetos internos del dominio de la información que se expone al cliente de la API.

### Estructura del módulo `cine`

```text
cine/
├── src/
│   ├── main/
│   │   ├── java/edu/modelos/cine/
│   │   │   ├── config/
│   │   │   │   └── CineAndesConfig.java
│   │   │   ├── dominio/
│   │   │   │   ├── adapter/
│   │   │   │   │   ├── PasarelaExterna.java
│   │   │   │   │   ├── PasarelaInterna.java
│   │   │   │   │   ├── PasarelaPago.java
│   │   │   │   │   └── PasarelaPagoAdapter.java
│   │   │   │   ├── builder/
│   │   │   │   │   └── Compra.java
│   │   │   │   ├── decorator/
│   │   │   │   │   ├── Combo.java
│   │   │   │   │   ├── ComboBase.java
│   │   │   │   │   ├── ComboCrispetas.java
│   │   │   │   │   ├── ComboGaseosa.java
│   │   │   │   │   ├── ComboPareja.java
│   │   │   │   │   └── ExtraCombo.java
│   │   │   │   ├── factorymethod/
│   │   │   │   │   ├── ConstruirSala.java
│   │   │   │   │   ├── ConstruirSalaEstandar.java
│   │   │   │   │   ├── ConstruirSalaVip.java
│   │   │   │   │   ├── Sala.java
│   │   │   │   │   ├── SalaEstandar.java
│   │   │   │   │   ├── SalaVip.java
│   │   │   │   │   └── Silla.java
│   │   │   │   ├── observer/
│   │   │   │   │   ├── ObservadorCompra.java
│   │   │   │   │   └── ResumenVentas.java
│   │   │   │   ├── strategy/
│   │   │   │   │   ├── Formato.java
│   │   │   │   │   ├── Formato2D.java
│   │   │   │   │   ├── Formato3D.java
│   │   │   │   │   ├── Tarifa.java
│   │   │   │   │   ├── TarifaEstudiante.java
│   │   │   │   │   ├── TarifaGeneral.java
│   │   │   │   │   ├── TarifaPorDia.java
│   │   │   │   │   └── TarifaSocio.java
│   │   │   │   ├── Cartelera.java
│   │   │   │   ├── CineAndes.java
│   │   │   │   ├── Funcion.java
│   │   │   │   ├── Pelicula.java
│   │   │   │   ├── ReglaNegocioException.java
│   │   │   │   └── Taquilla.java
│   │   │   ├── web/
│   │   │   │   ├── dto/
│   │   │   │   │   ├── CompraResponse.java
│   │   │   │   │   ├── CrearCompraRequest.java
│   │   │   │   │   ├── ErrorResponse.java
│   │   │   │   │   ├── FuncionResponse.java
│   │   │   │   │   └── ResumenResponse.java
│   │   │   │   ├── CineAndesController.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── CineApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── target/
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## 3. Patrones de diseño implementados

El proyecto implementa seis patrones de diseño distribuidos entre las tres categorías exigidas por el enunciado.

| Categoría | Patrón | Problema que resuelve | Clases principales |
|---|---|---|---|
| Creacional | Builder | Construcción de compras con atributos obligatorios y opcionales. | `Compra`, `Compra.Builder` |
| Creacional | Factory Method | Creación de salas con características y capacidades diferentes. | `ConstruirSala`, `ConstruirSalaEstandar`, `ConstruirSalaVip`, `SalaEstandar`, `SalaVip` |
| Estructural | Decorator | Combinación flexible de productos de confitería, agregando precios y descripciones. | `Combo`, `ComboBase`, `ExtraCombo`, `ComboCrispetas`, `ComboGaseosa`, `ComboPareja` |
| Estructural | Adapter | Adaptación de la interfaz propia de pagos al formato de una pasarela externa. | `PasarelaPago`, `PasarelaPagoAdapter`, `PasarelaExterna` |
| Comportamiento | Strategy | Selección de diferentes políticas de cálculo de tarifas y formatos de proyección. | `Tarifa`, `TarifaGeneral`, `TarifaEstudiante`, `TarifaSocio`, `TarifaPorDia`, `Formato`, `Formato2D`, `Formato3D` |
| Comportamiento | Observer | Notificación de cambios en las compras para mantener actualizado el resumen de ventas. | `ObservadorCompra`, `ResumenVentas`, `CineAndes`[cite: 1] |

### Ubicación de los patrones

| Patrón | Ubicación dentro del proyecto |
|---|---|
| Builder | `dominio/builder/Compra.java` |
| Factory Method | `dominio/factorymethod/` |
| Decorator | `dominio/decorator/` |
| Adapter | `dominio/adapter/` |
| Strategy | `dominio/strategy/` |
| Observer | `dominio/observer/` |

Los patrones se implementan dentro del dominio, sin utilizar anotaciones de Spring para sustituir sus responsabilidades.
Ademas si bien no se tuvo la decisión de diseño implementar el patron, `CineAndes` actúa como una fachada porque unifica y simplifica el acceso a varias piezas del dominio —como `Taquilla`, `PasarelaPago`, el registro de compras y los observadores— detrás de operaciones claras como crear, confirmar, pagar o cancelar una compra[cite: 1].

---

## 4. Justificación de las decisiones de diseño

### 4.1 Builder — Construcción de compras

**Problema identificado:**
Una compra contiene diferentes atributos, algunos necesarios para su creación y otros opcionales, como los combos de confitería y la edad del cliente. Construir una compra mediante un constructor con muchos parámetros puede dificultar su lectura y mantenimiento.

**Decisión de diseño:**
Se implementó el patrón Builder mediante una clase interna estática `Compra.Builder`, encargada de reunir los datos necesarios y construir finalmente el objeto `Compra`.

Se establecieron como obligatorios el identificador, la función, las sillas, la tarifa y el precio de la boleta. Los combos y la edad del cliente se manejan como atributos opcionales.

El Builder también normaliza los códigos de las sillas a mayúsculas, evita códigos repetidos y comprueba que se seleccione al menos una silla.

**Clases participantes:**
- `Compra`: producto que se construye.
- `Compra.Builder`: constructor encargado de reunir y validar los atributos.

**Justificación:**
Este patrón permite construir compras de manera organizada sin necesitar múltiples constructores con diferentes combinaciones de parámetros. Además, facilita incorporar nuevos atributos opcionales sin modificar la forma principal de construcción del objeto.

Sin este patrón, la creación de compras tendría mayor complejidad y podría producir constructores difíciles de mantener[cite: 1, 4].

### 4.2 Factory Method — Creación de salas

**Problema identificado:**

El sistema necesita crear salas con distintas características —como su categoría, capacidad máxima y recargo adicional—, de modo que cada tipo de sala tenga sus propias reglas. Si toda esa creación se resolviera directamente desde la cartelera, esta tendría que conocer los detalles de construcción de cada sala.

Además, se decidió separar la creación de las salas del formato de proyección: en la práctica, una sala (por ejemplo, VIP o estándar) puede proyectar tanto en 2D como en 3D. Mezclar ambos conceptos en los tipos de sala obligaría a crear combinaciones como `Vip2D` o `Vip3D`, generando una explosión de clases innecesaria.

**Decisión de diseño:**

Se implementó Factory Method mediante la clase abstracta `ConstruirSala`, que define el método de fábrica `construirSala()` y centraliza la operación general de creación mediante `crearSala()`.

Las fábricas concretas `ConstruirSalaEstandar` y `ConstruirSalaVip` implementan la creación de sus respectivos productos: `SalaEstandar` y `SalaVip`.

La clase `Cartelera` mantiene un registro de las fábricas disponibles y las utiliza para crear las salas solicitadas.

**Clases participantes:**

- `ConstruirSala`: creador abstracto.
- `ConstruirSalaEstandar`: creador concreto.
- `ConstruirSalaVip`: creador concreto.
- `Sala`: producto abstracto.
- `SalaEstandar` y `SalaVip`: productos concretos.
- `Cartelera`: utiliza las fábricas para registrar las salas.

**Justificación:**

Este patrón evita que la cartelera tenga que construir directamente cada tipo de sala. Las particularidades de creación quedan delegadas en sus respectivas fábricas.

Si se necesita incorporar otro tipo de sala, se pueden agregar una nueva fábrica y una nueva clase de sala, manteniendo separadas las responsabilidades de creación.

## 2. Decisiones generales de diseño

### 2.1 Separación entre sala y formato de proyección

Una decisión central del modelo consiste en representar el tipo de sala y el formato de proyección como conceptos independientes.

Aunque el enunciado menciona salas estándar 2D, salas 3D y salas VIP, se decidió no interpretar que cada formato de proyección debe representar necesariamente un tipo de sala.

En el dominio cinematográfico, el espacio físico y la tecnología de proyección representan características diferentes:

- **Tipo de sala:** describe el espacio físico, sus condiciones, capacidad, características y recargos comerciales.
- **Formato de proyección:** describe la tecnología utilizada para proyectar la película, por ejemplo, 2D o 3D.

Una sala VIP puede ofrecer una función 2D o 3D. De igual manera, una sala con tecnología 4D puede utilizar proyección 3D. Por tanto, crear clases como `SalaVip2D`, `SalaVip3D` o `SalaEstandar3D` mezclaría dos dimensiones independientes del dominio.

La implementación representa esta separación mediante dos jerarquías:

**Jerarquía de salas:**

- `Sala`
- `SalaEstandar`
- `SalaVip`

**Jerarquía de formatos:**

- `Formato`
- `Formato2D`
- `Formato3D`

La clase `Funcion` recibe ambas referencias de manera independiente:

- Una referencia a `Sala`.
- Una referencia a `Formato`.

De esta forma, una función puede combinar una sala VIP con formato 2D o una sala estándar con formato 3D, sin necesidad de crear una clase específica para cada combinación.

Esta decisión aporta:

1. Menor cantidad de clases.
2. Menor acoplamiento entre características físicas y tecnológicas.
3. Mayor facilidad para incorporar nuevos formatos.
4. Mayor facilidad para incorporar nuevos tipos de sala.
5. Evita duplicar comportamientos y atributos en clases que representarían combinaciones de características.

Por ejemplo, si se incorpora un formato IMAX, bastaría con implementar una nueva clase que cumpla el contrato de `Formato`. No sería necesario crear una nueva clase para cada tipo de sala.

De igual manera, si se incorpora una sala 4D, se podría agregar una implementación de `Sala` y su correspondiente creador concreto, sin modificar la jerarquía de formatos.

**Justificación:** se aplica el principio de separación de responsabilidades y se evita representar mediante herencia una relación que realmente corresponde a una combinación de objetos independientes.

### 4.3 Decorator — Combos de confitería

**Problema identificado:**

Los clientes pueden seleccionar diferentes productos de confitería y combinarlos en una misma compra. Cada producto adicional modifica tanto el precio como la descripción del combo.

Una implementación basada en una clase para cada combinación posible produciría una gran cantidad de clases.

**Decisión de diseño:**

Se implementó Decorator mediante la interfaz `Combo`, que define las operaciones `descripcion()` y `precio()`.

La clase `ComboBase` representa una compra sin productos adicionales. La clase abstracta `ExtraCombo` permite envolver un objeto `Combo`, mientras que los decoradores concretos agregan sus propios valores y descripciones.

Se implementaron los siguientes decoradores:

- `ComboCrispetas`: agrega crispetas medianas por $12.000.
- `ComboGaseosa`: agrega gaseosa por $7.000.
- `ComboPareja`: agrega combo pareja por $28.000.

**Clases participantes:**

`Combo`, `ComboBase`, `ExtraCombo`, `ComboCrispetas`, `ComboGaseosa` y `ComboPareja`.

**Justificación:**

Este patrón permite combinar diferentes productos de manera dinámica, sin tener que crear una clase para cada combinación posible.

Además, permite incorporar nuevos productos mediante nuevos decoradores, sin modificar los existentes ni la lógica general de cálculo de la compra.

### 4.4 Adapter — Integración con la pasarela de pagos

**Problema identificado:**

El dominio utiliza una operación de pago que recibe un monto en pesos y devuelve un resultado booleano. Sin embargo, la pasarela externa simulada utiliza una operación diferente: recibe el valor en centavos, una referencia y la moneda, y devuelve una respuesta textual.

Esta diferencia de interfaces dificulta utilizar directamente el servicio externo desde el dominio.

**Decisión de diseño:**

Se implementó Adapter mediante la interfaz `PasarelaPago`, que establece el contrato de pago utilizado por el sistema.

La clase `PasarelaPagoAdapter` implementa esta interfaz y se encarga de convertir el monto de pesos a centavos, indicar la moneda COP y traducir las respuestas textuales de la pasarela externa a un resultado booleano.

La clase `PasarelaExterna` representa el sistema de terceros simulado y no necesita modificarse para integrarse con nuestra aplicación.

También se dispone de `PasarelaInterna`, que implementa directamente la interfaz propia.

**Clases participantes:**

- `PasarelaPago`: interfaz esperada por el dominio.
- `PasarelaPagoAdapter`: adaptador.
- `PasarelaExterna`: servicio externo.
- `PasarelaInterna`: implementación alternativa.

**Justificación:**

El patrón permite integrar un servicio con una interfaz incompatible sin modificar el código de la pasarela externa ni introducir sus particularidades en las clases del dominio.

De esta manera, el proceso de compra trabaja con una interfaz uniforme y puede utilizar diferentes implementaciones de pago.

### 4.5 Strategy — Cálculo de tarifas y formatos

**Problema identificado:**

El precio de una boleta puede variar según el tipo de cliente, el día de la función, el tipo de sala y el formato de proyección.

Implementar todas estas variaciones directamente dentro de una única clase generaría condiciones y cálculos difíciles de mantener.

**Decisión de diseño:**

Se implementó Strategy para encapsular las diferentes políticas de cálculo.

Para las tarifas se utiliza la interfaz `Tarifa`, con las siguientes implementaciones:

- `TarifaGeneral`: mantiene el subtotal sin descuento.
- `TarifaEstudiante`: aplica un descuento del 10 %.
- `TarifaSocio`: aplica un descuento del 20 %.
- `TarifaPorDia`: aplica un descuento del 50 %.

La selección de la tarifa se realiza en `Taquilla`, teniendo prioridad la tarifa especial cuando la función se programa para el día del cine configurado.

También se utiliza una estrategia independiente para los formatos de proyección mediante la interfaz `Formato`:

- `Formato2D`: no agrega recargo.
- `Formato3D`: agrega un recargo de $2.000.

**Clases participantes:**

`Tarifa`, `TarifaGeneral`, `TarifaEstudiante`, `TarifaSocio`, `TarifaPorDia`, `Formato`, `Formato2D` y `Formato3D`.

**Justificación:**

Este patrón permite encapsular cada política de cálculo en una clase independiente. Así, se pueden agregar nuevas tarifas o formatos sin modificar la lógica principal de cálculo.

Además, separa el descuento aplicado a las boletas del recargo correspondiente al formato de proyección.

### 4.6 Strategy — Cálculo de tarifas y formatos

**Problema identificado:**

El precio de una boleta puede variar según el tipo de cliente, el día de la función, el tipo de sala y el formato de proyección.

Implementar todas estas variaciones directamente dentro de una única clase generaría condiciones y cálculos difíciles de mantener.

**Decisión de diseño:**

Se implementó Strategy para encapsular las diferentes políticas de cálculo.

Para las tarifas se utiliza la interfaz `Tarifa`, con las siguientes implementaciones:

- `TarifaGeneral`: mantiene el subtotal sin descuento.
- `TarifaEstudiante`: aplica un descuento del 10 %.
- `TarifaSocio`: aplica un descuento del 20 %.
- `TarifaPorDia`: aplica un descuento del 50 %.

La selección de la tarifa se realiza en `Taquilla`, teniendo prioridad la tarifa especial cuando la función se programa para el día del cine configurado.

También se utiliza una estrategia independiente para los formatos de proyección mediante la interfaz `Formato`:

- `Formato2D`: no agrega recargo.
- `Formato3D`: agrega un recargo de $2.000.

**Clases participantes:**

`Tarifa`, `TarifaGeneral`, `TarifaEstudiante`, `TarifaSocio`, `TarifaPorDia`, `Formato`, `Formato2D` y `Formato3D`.

**Justificación:**

Este patrón permite encapsular cada política de cálculo en una clase independiente. Así, se pueden agregar nuevas tarifas o formatos sin modificar la lógica principal de cálculo.

Además, separa el descuento aplicado a las boletas del recargo correspondiente al formato de proyección.

### 2.2 Diferencia entre una sala y una función

Una sala representa un espacio físico permanente del cine. Una función representa una proyección específica que ocurre en una fecha y hora determinadas.

Por ejemplo, una misma sala puede tener:

- Una función de una película a las 2:00 p. m.
- Otra función de una película diferente a las 5:00 p. m.
- Otra función a las 8:00 p. m.

Aunque las tres funciones utilizan la misma sala física, cada una debe tener su propia disponibilidad de sillas.

Por esta razón, la disponibilidad no se almacena directamente en `Sala`, sino en `Funcion`.

La sala conserva el inventario físico de sillas, mientras que cada función administra cuáles de esas sillas están ocupadas para su respectiva proyección.

Esto evita que reservar una silla en una función afecte incorrectamente la disponibilidad de otra función que utiliza la misma sala en un horario diferente.

## Reglas de negocio

Las reglas de negocio se encuentran principalmente en las clases `Taquilla`, `Compra`, `Funcion` y `Sala`. Su objetivo es garantizar que las operaciones de venta, reserva, confirmación y pago respeten las condiciones establecidas para el funcionamiento del cine.

### 5.1 Reglas relacionadas con las salas y las sillas


1. La capacidad de las salas debe ser múltiplo de 10, ya que cada fila contiene diez sillas.
2. Las salas estándar admiten un máximo de 100 sillas.
3. Las salas VIP admiten un máximo de 40 sillas.
4. Una silla que ya se encuentre ocupada no puede venderse nuevamente.

### 5.2 Reglas relacionadas con las compras
1. Una compra puede incluir diferentes combos de confitería o no incluir ninguno.
2. Una compra no puede superar el máximo de cuatro boletas.
3. Si una película tiene una clasificación de edad mínima, el cliente debe informar su edad y cumplir con dicha restricción.
4. No se reserva ninguna silla cuando la validación de la compra falla.


### 5.3 Reglas relacionadas con el tiempo de venta

1. La venta de una función se cierra 15 minutos antes de su hora de inicio.
2. Una vez alcanzado el momento de cierre, no se permiten nuevas compras para esa función.
3. El sistema utiliza un reloj configurable. Si no se establece una fecha y hora específica, utiliza la hora real del equipo.
4. El día especial de descuentos se configura mediante propiedades de la aplicación. Por defecto, corresponde al martes.

### 5.4 Reglas relacionadas con las tarifas y los precios

1. El precio base de cada boleta es de $2.000.
2. Las salas estándar agregan un recargo de $8.000.
3. Las salas VIP agregan un recargo de $10.000.
4. Las funciones en formato 2D no agregan recargo.
5. Las funciones en formato 3D agregan un recargo de $2.000.
6. La tarifa general no aplica descuentos.
7. La tarifa de estudiante aplica un descuento del 10 %.
8. La tarifa de socio aplica un descuento del 20 %.
9. La tarifa del día del cine aplica un descuento del 50 % y tiene prioridad cuando la función corresponde al día especial configurado.
10. Los descuentos de las tarifas se aplican al subtotal de las boletas, mientras que los combos de confitería se suman posteriormente al total.

### 5.5 Reglas relacionadas con los estados de las compras

Una compra comienza en estado `pendiente` y debe respetar las siguientes transiciones:

| Estado actual | Operación | Estado resultante |
|---|---|---|
| pendiente | Confirmar | confirmada |
| pendiente | Cancelar | cancelada |
| confirmada | Cancelar | cancelada |
| confirmada | Usar | utilizada |

Adicionalmente:

1. No se puede confirmar una compra que ya esté confirmada, cancelada o utilizada.
2. No se puede cancelar una compra que ya esté cancelada o utilizada.
3. No se puede utilizar una compra que no esté confirmada.
4. El pago solamente se permite cuando la compra está confirmada.
5. Una compra no puede pagarse más de una vez.
6. Si la pasarela rechaza el pago, la compra no se marca como pagada.
7. La cancelación libera las sillas asociadas a la compra.

### 5.6 Reglas relacionadas con los errores

El sistema centraliza el tratamiento de excepciones mediante `GlobalExceptionHandler` y devuelve respuestas JSON con el atributo `error`.

- HTTP 400: solicitudes mal formadas o datos inválidos.
- HTTP 404: recursos que no existen, como una función o compra.
- HTTP 409: operaciones que incumplen una regla de negocio, como seleccionar una silla ocupada o intentar confirmar una compra cancelada.


## 6. Rutas de la API REST

La aplicación expone sus funcionalidades mediante endpoints REST bajo el prefijo `/api`.

| Método | Ruta | Descripción | Respuestas posibles |
|---|---|---|---|
| GET | `/api/funciones` | Lista las funciones disponibles, ordenadas por fecha y hora. | 200 |
| GET | `/api/funciones?dia=2026-12-02` | Consulta las funciones programadas para un día específico. | 200, 400 |
| GET | `/api/funciones/{id}` | Consulta una función específica y sus sillas disponibles. | 200, 404 |
| POST | `/api/compras` | Crea una compra con las sillas, tarifa y combos seleccionados. | 201, 400, 404, 409 |
| GET | `/api/compras/{id}` | Consulta la información de una compra. | 200, 404 |
| POST | `/api/compras/{id}/confirmar` | Confirma una compra pendiente. | 200, 404, 409 |
| POST | `/api/compras/{id}/cancelar` | Cancela una compra y libera sus sillas. | 200, 404, 409 |
| POST | `/api/compras/{id}/pagar` | Procesa el pago de una compra confirmada. | 200, 404, 409 |
| POST | `/api/compras/{id}/usar` | Registra la utilización de una compra confirmada. | 200, 404, 409 |
| GET | `/api/resumen` | Consulta el resumen de compras, boletas e ingresos. | 200 |

### Formato de respuesta de error

Cuando ocurre un error, la aplicación devuelve un objeto JSON con el mensaje correspondiente.

Ejemplo:

```json
{
  "error": "Silla ocupada: A1"
}
```

Los códigos HTTP se determinan según el tipo de excepción:

- `IllegalArgumentException`: 400 Bad Request.
- `NoSuchElementException`: 404 Not Found.
- `ReglaNegocioException`: 409 Conflict.


# 7. Diagrama de clases del dominio

El siguiente diagrama representa las principales relaciones entre las clases y las estructuras utilizadas para implementar los patrones.

```mermaid
classDiagram
    class CineAndes {
        -Taquilla taquilla
        -PasarelaPago pasarela
        -Map compras
        -List observadores
        -int ultimoNumero
        +crearCompra()
        +compra()
        +confirmar()
        +cancelar()
        +pagar()
        +usar()
        +suscribir()
        -notificar()
    }

    class Cartelera {
        -Map salas
        -Map peliculas
        -Map funciones
        -Map fabricas
        +crearSala()
        +agregarPelicula()
        +programarFuncion()
        +funcion()
        +listarFunciones()
    }

    class Taquilla {
        -Cartelera cartelera
        -Map combos
        -Map tarifas
        -Tarifa tarifaPorDia
        +vender()
        -elegirTarifa()
        -armarCombos()
        -validar()
    }

    class Compra {
        -String id
        -Funcion funcion
        -List sillas
        -Tarifa tarifa
        -double precioBoleta
        -Combo combos
        -String estado
        -boolean pagada
        +calcularTotal()
        +confirmar()
        +cancelar()
        +pagar()
        +usar()
    }

    class Builder {
        -String id
        -Funcion funcion
        -Tarifa tarifa
        -double precioBoleta
        +combos()
        +edadCliente()
        +build()
    }

    class Funcion {
        -String id
        -Pelicula pelicula
        -Sala sala
        -Formato formato
        -LocalDateTime inicio
        -Map ocupadas
        +estaLibre()
        +ocupar()
        +liberar()
        +precioUnitario()
        +disponibles()
        +mostrarSala()
    }

    class Sala {
        <<abstract>>
        -String id
        -Map sillas
        -List codigos
        +categoria()
        +recargo()
        +buscarSilla()
        +codigos()
    }

    class SalaEstandar
    class SalaVip

    class Silla {
        +char fila
        +int numero
        +codigo()
    }

    class Formato {
        <<interface>>
        +recargo()
        +nombre()
    }

    class Formato2D
    class Formato3D

    class Pelicula {
        +String titulo
        +int duracionMinutos
        +int edadMinima
    }

    class ConstruirSala {
        <<abstract>>
        +crearSala()
        +capacidadMaxima()
        +construirSala()
    }

    class ConstruirSalaEstandar
    class ConstruirSalaVip

    class Combo {
        <<interface>>
        +descripcion()
        +precio()
    }

    class ComboBase
    class ExtraCombo {
        <<abstract>>
        -Combo combo
    }
    class ComboCrispetas
    class ComboGaseosa
    class ComboPareja

    class Tarifa {
        <<interface>>
        +aplicar()
        +nombre()
    }

    class TarifaGeneral
    class TarifaEstudiante
    class TarifaSocio
    class TarifaPorDia

    class PasarelaPago {
        <<interface>>
        +cobrar()
    }

    class PasarelaExterna {
        +procesarPago()
    }

    class PasarelaPagoAdapter {
        -PasarelaExterna externa
        +cobrar()
    }

    class PasarelaInterna

    class ObservadorCompra {
        <<interface>>
        +alCambiar()
    }

    class ResumenVentas {
        -int compras
        -int boletas
        -double ingresos
        +alCambiar()
    }

    CineAndes o-- Taquilla
    CineAndes o-- PasarelaPago
    CineAndes *-- Compra
    CineAndes o-- ObservadorCompra

    Taquilla o-- Cartelera
    Taquilla ..> Compra : construye
    Taquilla ..> Combo : construye
    Taquilla o-- Tarifa

    Compra *-- Builder : clase interna
    Compra o-- Funcion
    Compra o-- Tarifa
    Compra o-- Combo

    Cartelera *-- ConstruirSala
    Cartelera o-- Sala
    Cartelera o-- Pelicula
    Cartelera o-- Funcion

    ConstruirSala <|-- ConstruirSalaEstandar
    ConstruirSala <|-- ConstruirSalaVip
    ConstruirSala ..> Sala : crea

    Sala <|-- SalaEstandar
    Sala <|-- SalaVip
    Sala *-- Silla

    Funcion o-- Sala
    Funcion o-- Pelicula
    Funcion o-- Formato
    Funcion o-- Silla : sillas ocupadas

    Formato <|.. Formato2D
    Formato <|.. Formato3D

    Combo <|.. ComboBase
    Combo <|.. ExtraCombo
    ExtraCombo o-- Combo : envuelve
    ExtraCombo <|-- ComboCrispetas
    ExtraCombo <|-- ComboGaseosa
    ExtraCombo <|-- ComboPareja

    Tarifa <|.. TarifaGeneral
    Tarifa <|.. TarifaEstudiante
    Tarifa <|.. TarifaSocio
    Tarifa <|.. TarifaPorDia

    PasarelaPago <|.. PasarelaPagoAdapter
    PasarelaPago <|.. PasarelaInterna
    PasarelaPagoAdapter o-- PasarelaExterna

    ObservadorCompra <|.. ResumenVentas
```
## 8. Diagrama de componentes

```mermaid
flowchart LR
    CLIENTE["Cliente HTTP<br/>Postman / curl / navegador"]

    subgraph APP["Aplicación CineAndes - Spring Boot"]

        WEB["Componente Web<br/>CineAndesController<br/>DTO<br/>GlobalExceptionHandler"]

        CONFIG["Componente Configuración<br/>CineAndesConfig<br/>Creación de beans<br/>Datos de ejemplo"]

        DOM["Componente Dominio<br/>CineAndes<br/>Taquilla<br/>Cartelera<br/>Compra<br/>Funcion<br/>Patrones de diseño"]

        OBS["Componente de Observación<br/>ObservadorCompra<br/>ResumenVentas"]

        ADAPTER["Componente Adaptador de Pago<br/>PasarelaPago<br/>PasarelaPagoAdapter<br/>PasarelaInterna"]
    end

    PROPS[("application.properties")]

    EXTERNA["PasarelaExterna<br/>Sistema de terceros simulado"]

    CLIENTE -->|"HTTP + JSON<br/>API REST"| WEB

    WEB -->|"Solicita operaciones<br/>y consulta información"| DOM

    WEB -->|"Consulta resumen"| OBS

    CONFIG -.->|"Construye y conecta beans"| DOM
    CONFIG -.->|"Registra el observador"| OBS
    CONFIG -.->|"Selecciona la implementación"| ADAPTER
    PROPS -.->|"Parámetros configurables"| CONFIG

    DOM -->|"Notifica eventos"| OBS

    DOM -->|"Utiliza interfaz<br/>PasarelaPago"| ADAPTER

    ADAPTER -->|"Adapta la solicitud<br/>de cobro"| EXTERNA

# 14. Aspectos técnicos y mejoras identificadas

El diseño actual cumple una separación clara de responsabilidades y utiliza los patrones seleccionados de manera colaborativa. Sin embargo, existen aspectos que deben considerarse para una implementación más robusta.

| Aspecto | Situación actual | Mejora posible |
|---|---|---|
| Manejo de dinero | Se utiliza `double`. | Utilizar `BigDecimal` para evitar errores de precisión. |
| Concurrencia | La disponibilidad se consulta y después se reservan las sillas. | Hacer atómica la validación y reserva para evitar ventas simultáneas de una misma silla. |
| Identificador de compra | Se utiliza un contador entero en `CineAndes`. | Proteger la generación ante solicitudes concurrentes. |
| Eventos | Los eventos se representan mediante cadenas de texto. | Utilizar un `enum` para evitar errores de escritura. |
| Estados | Se utilizan cadenas de texto. | Utilizar un `enum` para representar los estados permitidos. |
| Cancelación | Se permite cancelar una compra pendiente o confirmada. | Definir explícitamente la política de cancelación y devolución cuando existe un pago aprobado. |
| Uso de boletas | Se permite utilizar una compra confirmada. | Si el negocio exige pago previo al ingreso, verificar también que la compra esté pagada. |
| Registro en mapas | Las inserciones pueden reemplazar elementos con el mismo identificador. | Validar identificadores duplicados antes de registrar elementos. |
| Normalización | Se utiliza `toLowerCase()` y `toUpperCase()`. | Usar `Locale.ROOT` para normalización independiente de la configuración regional. |
| Validaciones | Se concentran en `Taquilla`. | Separarlas si el número de reglas o la complejidad de los flujos aumenta. |

Estas mejoras no implican que sea necesario introducir más patrones. Representan oportunidades de robustecimiento técnico que pueden evaluarse según las necesidades del sistema.

---

# 15. Conclusión

El dominio de CineAndes se diseñó mediante la separación de responsabilidades y la aplicación de siete patrones de diseño que resuelven problemas concretos del proceso de venta de boletas.

Los patrones creacionales permiten controlar la construcción de compras y salas; los estructurales facilitan la composición de combos, la adaptación de sistemas externos y la simplificación del acceso al dominio; y los patrones de comportamiento permiten intercambiar algoritmos de tarifas y comunicar los cambios de las compras.

Una decisión importante fue separar el tipo de sala del formato de proyección, debido a que representan características independientes del negocio. Esta separación permite combinar diferentes espacios físicos con diferentes tecnologías de proyección sin generar clases para cada combinación.

Asimismo, se evitó implementar patrones adicionales únicamente para aumentar su cantidad. State y Chain of Responsibility, por ejemplo, podrían ser útiles si las reglas y transiciones aumentaran de complejidad, pero no se consideraron necesarios para el alcance actual.

En conclusión, el objetivo del diseño no es acumular patrones, sino utilizarlos como soluciones a problemas reales del dominio, manteniendo un sistema comprensible, extensible y con responsabilidades bien delimitadas.
