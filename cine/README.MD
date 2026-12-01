
# CineAndes

## 1. Descripción general del dominio

CineAndes es un sistema de gestión de venta de boletas de cine. Su dominio representa los elementos principales del negocio y contiene las reglas necesarias para consultar funciones, seleccionar sillas, calcular precios, construir compras, gestionar sus estados, procesar pagos y generar información sobre las ventas.

El dominio se desarrolló utilizando Java puro, sin depender de Spring Boot ni de componentes de infraestructura web. Esta decisión permite que las reglas de negocio funcionen independientemente de la forma en que el sistema sea utilizado, ya sea desde una aplicación de consola, una API REST u otra interfaz.

La arquitectura se construyó a partir de responsabilidades diferenciadas:

- **Cartelera:** administra el catálogo de salas, películas y funciones.
- **Taquilla:** coordina el proceso de venta y aplica las reglas comerciales.
- **CineAndes:** funciona como punto de acceso principal a las operaciones del negocio y coordina los subsistemas.
- **Compra:** representa la operación de adquisición de boletas y controla sus transiciones.
- **Funcion:** representa una proyección concreta y administra la disponibilidad de sus sillas.
- **Sala:** representa el espacio físico donde se realiza una proyección.
- **Tarifa y Combo:** representan componentes variables del cálculo del precio.
- **PasarelaPago:** establece la interfaz mediante la cual el dominio solicita los cobros.
- **ObservadorCompra:** permite comunicar los cambios de las compras a otros componentes.

El diseño busca mantener las responsabilidades separadas, reducir el acoplamiento y permitir que nuevas reglas comerciales puedan incorporarse sin modificar innecesariamente las clases existentes.

---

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

### 2.3 Uso de colecciones

El dominio utiliza principalmente `HashMap` y `ArrayList`, dependiendo de la responsabilidad de cada colección.

**HashMap**

Se utiliza cuando los elementos necesitan identificarse mediante una clave única y consultarse directamente.

| Clase | Mapa | Responsabilidad |
|---|---|---|
| `Cartelera` | `salas` | Buscar una sala mediante su identificador. |
| `Cartelera` | `peliculas` | Buscar una película mediante su identificador. |
| `Cartelera` | `funciones` | Buscar una función mediante su identificador. |
| `Cartelera` | `fabricas` | Obtener el creador correspondiente al tipo de sala. |
| `CineAndes` | `compras` | Consultar una compra mediante su identificador. |
| `Sala` | `sillas` | Buscar una silla mediante su código. |
| `Funcion` | `ocupadas` | Identificar las sillas ocupadas en esa función. |
| `Taquilla` | `combos` | Buscar el constructor de un decorador de combo. |
| `Taquilla` | `tarifas` | Obtener la estrategia de tarifa correspondiente. |

En promedio, `HashMap` permite búsquedas, inserciones y eliminaciones cercanas a O(1), siempre que la distribución de las claves sea adecuada.

Esto resulta conveniente cuando las operaciones habituales necesitan encontrar un elemento por su identificador, sin recorrer toda una colección.

**ArrayList**

Se utiliza cuando interesa conservar una colección recorrible y su orden de presentación.

Por ejemplo:

- `CineAndes` conserva una lista de observadores para notificarles los cambios.
- `Compra` conserva la lista de sillas seleccionadas.
- `Sala` conserva una lista ordenada de códigos de sillas para mostrar su distribución.
- `Taquilla` utiliza una lista temporal de decoradores para construir los combos.

En `Sala` se utiliza tanto un mapa como una lista porque cumplen responsabilidades distintas: el mapa permite localizar rápidamente una silla y la lista conserva el orden físico de los códigos.

Es importante tener en cuenta que `HashMap` no garantiza el orden de iteración. Por ello, `Cartelera` ordena las funciones por su hora de inicio cuando las lista.

---

## 3. Patrones de diseño implementados

El proyecto implementa siete patrones de diseño distribuidos en las tres categorías exigidas por el enunciado.

| Categoría | Patrón | Problema que resuelve |
|---|---|---|
| Creacional | Builder | Construcción de compras con varios datos obligatorios y opcionales. |
| Creacional | Factory Method | Creación de diferentes tipos de sala sin concentrar su construcción en una sola clase. |
| Estructural | Decorator | Combinación flexible de productos de confitería. |
| Estructural | Adapter | Adaptación de la interfaz de cobro propia a una pasarela externa. |
| Estructural | Facade | Simplificación del acceso a las operaciones del sistema. |
| Comportamiento | Strategy | Selección e intercambio de algoritmos de cálculo de tarifas. |
| Comportamiento | Observer | Comunicación de los cambios de una compra a los componentes interesados. |

Se cumple el mínimo de seis patrones solicitado por el profesor y la distribución requerida:

- Dos creacionales.
- Tres estructurales.
- Dos de comportamiento.

Los patrones no se implementan como ejercicios aislados, sino que colaboran en los procesos del dominio.

---

# 4. Patrones creacionales

## 4.1 Builder — Construcción de compras

### Problema identificado

Una compra necesita reunir varios datos para representar correctamente una operación de venta:

- Identificador de compra.
- Función.
- Sillas seleccionadas.
- Tarifa aplicada.
- Precio unitario de las boletas.
- Combos seleccionados.
- Edad del cliente, cuando corresponda.

Algunos datos son obligatorios y otros son opcionales.

Construir el objeto utilizando un constructor con muchos parámetros puede dificultar su lectura y aumentar la posibilidad de equivocaciones al pasar los argumentos.

También sería posible crear diferentes constructores para representar cada combinación de datos opcionales, pero esto produciría múltiples sobrecargas y complicaría el mantenimiento.

### Patrón utilizado

Se utiliza **Builder**, implementado como una clase estática interna de `Compra`.

### Clases involucradas

| Clase | Responsabilidad |
|---|---|
| `Compra` | Producto que se construye. |
| `Compra.Builder` | Encapsula los datos y el proceso de construcción. |
| `Taquilla` | Utiliza el Builder cuando termina de preparar los datos de la venta. |

### Funcionamiento

El proceso comienza en `Taquilla.vender()`.

Una vez identificada la función, seleccionada la tarifa y construido el combo, se crea el Builder:

```java
Compra.Builder builder = new Compra.Builder(
    idCompra,
    funcion,
    sillas,
    tarifa,
    funcion.precioUnitario(precioBase)
).combos(combo);
```

El constructor del Builder recibe los datos obligatorios.

Los datos opcionales se agregan mediante métodos específicos:

```java
if (edad != null) {
    builder.edadCliente(edad);
}
```

Finalmente, se construye el objeto:

```java
Compra compra = builder.build();
```

El método `build()` crea la instancia de `Compra`, utilizando el contenido del Builder.

### ¿Por qué se utiliza?

El Builder permite:

1. Separar la construcción de la compra de la representación final del objeto.
2. Diferenciar los atributos obligatorios de los opcionales.
3. Evitar constructores con demasiados parámetros.
4. Facilitar la incorporación de nuevos datos opcionales.
5. Hacer más legible el proceso de creación.

### ¿Qué pasaría sin Builder?

La construcción tendría que realizarse mediante un constructor convencional con varios parámetros o mediante setters posteriores.

Esto dificultaría identificar qué datos son obligatorios y podría permitir que una compra se construyera parcialmente.

El Builder también permite centralizar parte de la preparación de los datos, como normalizar los códigos de las sillas y descartar códigos repetidos.

### Decisión de diseño

No se implementó un Director porque el proceso de construcción no requiere diferentes procedimientos predefinidos y reutilizables de ensamblaje.

La propia `Taquilla` conoce los datos necesarios y utiliza directamente el Builder.

Para este caso, agregar un Director introduciría una clase adicional sin aportar una responsabilidad suficientemente diferenciada.

---

## 4.2 Factory Method — Creación de salas

### Problema identificado

El sistema necesita crear diferentes tipos de sala, cada uno con características particulares.

Por ejemplo:

- Una sala estándar tiene una capacidad máxima y un recargo determinados.
- Una sala VIP tiene una capacidad máxima menor y un recargo diferente.

Si la construcción se realizara directamente dentro de `Cartelera`, esta clase tendría que conocer cómo instanciar cada tipo concreto de sala.

Al agregar nuevos tipos, sería necesario modificar repetidamente la lógica de creación.

### Patrón utilizado

Se utiliza **Factory Method** para delegar la creación de los productos concretos a creadores especializados.

### Clases involucradas

| Clase | Responsabilidad |
|---|---|
| `Sala` | Producto abstracto. |
| `SalaEstandar` | Producto concreto estándar. |
| `SalaVip` | Producto concreto VIP. |
| `ConstruirSala` | Creador abstracto. |
| `ConstruirSalaEstandar` | Creador concreto de salas estándar. |
| `ConstruirSalaVip` | Creador concreto de salas VIP. |
| `Cartelera` | Selecciona el creador correspondiente. |

### Funcionamiento

`Cartelera` mantiene un mapa de fábricas:

```java
private final Map<String, ConstruirSala> fabricas = new HashMap<>();
```

En el constructor registra los creadores disponibles:

```java
fabricas.put("estandar", new ConstruirSalaEstandar());
fabricas.put("vip", new ConstruirSalaVip());
```

Cuando se solicita crear una sala, el método `crearSala()` busca el creador correspondiente:

```java
ConstruirSala fabrica = fabricas.get(tipo.toLowerCase());
```

Si el tipo existe, delega la creación:

```java
salas.put(id, fabrica.crearSala(id, capacidad));
```

La clase abstracta `ConstruirSala` define el procedimiento general:

```java
public Sala crearSala(String id, int capacidad) {
    if (capacidad > capacidadMaxima()) {
        throw new IllegalArgumentException(
            "Este tipo de sala admite maximo "
            + capacidadMaxima() + " sillas"
        );
    }

    return construirSala(id, capacidad);
}
```

El método `construirSala()` es el Factory Method propiamente dicho:

```java
protected abstract Sala construirSala(
    String id,
    int capacidad
);
```

Cada creador concreto implementa ese método y devuelve su producto correspondiente.

Por ejemplo:

```java
protected Sala construirSala(String id, int capacidad) {
    return new SalaVip(id, capacidad);
}
```

### ¿Por qué se utiliza?

Factory Method permite:

1. Desacoplar la selección del producto de su construcción concreta.
2. Mantener las reglas de creación relacionadas con cada tipo.
3. Incorporar nuevos tipos de sala mediante nuevos creadores.
4. Evitar concentrar todas las instanciaciones en `Cartelera`.
5. Mantener un contrato común mediante la clase abstracta `Sala`.

### ¿Qué pasaría sin Factory Method?

`Cartelera` tendría que decidir directamente qué clase instanciar mediante condiciones y llamadas a constructores concretos.

Al agregar tipos de sala, la clase central tendría que modificarse y crecer progresivamente.

Con Factory Method, la creación concreta se encuentra delegada en los creadores especializados.

### Decisión de diseño: Factory Method y no Abstract Factory

Se eligió Factory Method porque el problema principal consiste en crear un producto de una jerarquía común: `Sala`.

No se necesita construir familias completas de objetos relacionados, como conjuntos de sillas, proyectores, sistemas de sonido y servicios asociados a cada sala.

Si en el futuro el sistema necesitara construir familias completas de componentes compatibles, podría evaluarse Abstract Factory.

---

# 5. Patrones estructurales

## 5.1 Decorator — Combos de confitería

### Problema identificado

Una compra puede incluir diferentes productos de confitería:

- Crispetas.
- Gaseosa.
- Combo de pareja.
- Otros productos que podrían agregarse posteriormente.

Estos productos modifican el precio y la descripción del combo.

El problema aparece cuando los productos pueden combinarse libremente.

Por ejemplo, un cliente puede solicitar crispetas y gaseosa, mientras otro puede solicitar únicamente gaseosa.

Una solución basada en crear una clase para cada combinación produciría muchas clases diferentes:

- ComboCrispetas.
- ComboGaseosa.
- ComboCrispetasGaseosa.
- ComboPareja.
- ComboParejaGaseosa.
- Etc.

Esta alternativa no escala bien porque la cantidad de combinaciones aumenta conforme se incorporan productos.

### Patrón utilizado

Se utiliza **Decorator**, que permite agregar responsabilidades y características a un objeto envolviéndolo con otros objetos que mantienen la misma interfaz.

### Clases involucradas

| Clase | Responsabilidad |
|---|---|
| `Combo` | Interfaz común. |
| `ComboBase` | Componente concreto inicial. |
| `ExtraCombo` | Decorador abstracto. |
| `ComboCrispetas` | Decorador que agrega crispetas. |
| `ComboGaseosa` | Decorador que agrega gaseosa. |
| `ComboPareja` | Decorador que agrega el combo de pareja. |
| `Taquilla` | Construye la combinación solicitada. |

### Funcionamiento

La interfaz `Combo` define dos operaciones:

```java
String descripcion();
double precio();
```

`ComboBase` representa un combo sin productos adicionales:

```java
public String descripcion() {
    return "Sin combos";
}

public double precio() {
    return 0.0;
}
```

La clase `ExtraCombo` conserva una referencia al objeto que está decorando:

```java
protected final Combo combo;
```

Por tanto, cada decorador recibe otro `Combo` en su constructor.

Por ejemplo, `ComboCrispetas` agrega su precio al objeto que envuelve:

```java
public double precio() {
    return combo.precio() + valor;
}
```

También agrega información a la descripción:

```java
public String descripcion() {
    return combo.descripcion() + " + Crispetas medianas";
}
```

### Ejemplo de composición

Supongamos que el cliente solicita:

- Crispetas medianas: $12.000.
- Gaseosa: $7.000.

El proceso comienza con:

```java
Combo pedido = new ComboBase();
```

Después se envuelve con el decorador de crispetas:

```java
pedido = new ComboCrispetas(pedido);
```

Finalmente, se envuelve con el decorador de gaseosa:

```java
pedido = new ComboGaseosa(pedido);
```

La estructura resultante es:

```text
ComboGaseosa
    |
    v
ComboCrispetas
    |
    v
ComboBase
```

Cuando se solicita el precio, cada objeto suma su propio valor:

```text
ComboBase       =      0
ComboCrispetas  = 12.000
ComboGaseosa    =  7.000
-----------------------
Total           = 19.000
```

La misma estructura permite construir otras combinaciones sin crear clases para cada posible mezcla.

### ¿Por qué se utiliza?

Decorator permite:

1. Combinar productos dinámicamente.
2. Evitar una clase por cada combinación posible.
3. Agregar nuevos productos sin modificar los decoradores existentes.
4. Mantener una interfaz común para todos los combos.
5. Calcular el precio y la descripción mediante composición de objetos.

### ¿Qué pasaría sin Decorator?

Sería necesario utilizar condiciones para sumar cada producto o crear clases específicas para las combinaciones.

Esto aumentaría el acoplamiento y dificultaría agregar nuevos productos.

---

## 5.2 Adapter — Integración con la pasarela de pago

### Problema identificado

El dominio necesita cobrar una compra mediante una interfaz sencilla:

```java
boolean cobrar(String referencia, double monto);
```

Sin embargo, la pasarela externa simulada utiliza otra interfaz:

```java
String procesarPago(
    String referencia,
    long centavos,
    String moneda
);
```

Existen dos diferencias principales:

1. El dominio maneja montos en pesos, mientras que la pasarela externa recibe centavos.
2. El dominio espera una respuesta booleana, mientras que la pasarela devuelve un texto como `"APROBADO"` o `"RECHAZADO"`.

Modificar directamente la pasarela externa no es una buena solución, especialmente porque representa un sistema de terceros.

### Patrón utilizado

Se utiliza **Adapter** para adaptar la interfaz externa al contrato que necesita el dominio.

### Clases involucradas

| Clase | Responsabilidad |
|---|---|
| `PasarelaPago` | Interfaz que utiliza el dominio. |
| `PasarelaExterna` | Sistema externo simulado. |
| `PasarelaPagoAdapter` | Traduce las llamadas y respuestas. |
| `PasarelaInterna` | Implementación alternativa de la interfaz propia. |
| `Compra` | Solicita el cobro mediante `PasarelaPago`. |
| `CineAndes` | Conserva la implementación de la pasarela utilizada. |

### Funcionamiento

La interfaz propia establece el contrato:

```java
public interface PasarelaPago {
    boolean cobrar(String referencia, double monto);
}
```

La clase externa no implementa esta interfaz y no necesita modificarse.

El Adapter implementa `PasarelaPago` y conserva una referencia a la pasarela externa:

```java
private final PasarelaExterna externa;
```

Cuando se solicita un cobro, realiza las conversiones:

```java
String respuesta = externa.procesarPago(
    referencia,
    (long) (monto * 100),
    "COP"
);
```

Finalmente, transforma la respuesta:

```java
return respuesta.equals("APROBADO");
```

Así, el dominio no necesita conocer el formato particular de la pasarela externa.

### ¿Por qué se utiliza?

Adapter permite:

1. Integrar sistemas con contratos diferentes.
2. Evitar modificar componentes externos.
3. Mantener una interfaz uniforme dentro del dominio.
4. Sustituir la implementación del proveedor sin cambiar la lógica de `Compra`.
5. Separar la lógica de negocio de los detalles de comunicación con el proveedor.

### ¿Qué pasaría sin Adapter?

La clase `Compra` tendría que conocer los parámetros y respuestas específicos de la pasarela externa.

Esto aumentaría el acoplamiento y dificultaría sustituir el proveedor.

### Consideración técnica

La conversión actual utiliza `double` y un cast a `long`:

```java
(long) (monto * 100)
```

Para un sistema financiero real sería preferible utilizar `BigDecimal`, evitando errores de precisión propios de los números de punto flotante.

La implementación actual es una adaptación simplificada para la simulación académica.

---

## 5.3 Facade — Coordinación del sistema CineAndes

### Problema identificado

El proceso de venta involucra diferentes clases y responsabilidades:

- Consultar funciones.
- Validar disponibilidad.
- Seleccionar una tarifa.
- Construir combos.
- Crear una compra.
- Reservar sillas.
- Confirmar o cancelar.
- Procesar pagos.
- Notificar cambios.

Si un cliente tuviera que utilizar directamente todas estas clases, necesitaría conocer el funcionamiento interno del dominio y el orden correcto de las operaciones.

Esto aumentaría el acoplamiento entre quien utiliza el sistema y sus subsistemas internos.

### Patrón utilizado

Se utiliza **Facade** mediante la clase `CineAndes`.

### Clases involucradas

| Clase | Responsabilidad |
|---|---|
| `CineAndes` | Fachada principal del dominio. |
| `Taquilla` | Coordina la venta y sus reglas comerciales. |
| `Cartelera` | Administra salas, películas y funciones. |
| `Compra` | Representa y controla la compra. |
| `PasarelaPago` | Proporciona el contrato para realizar cobros. |
| `ObservadorCompra` | Define el mecanismo de notificación. |

### Funcionamiento

`CineAndes` conserva referencias a los subsistemas que necesita:

```java
private final Taquilla taquilla;
private final PasarelaPago pasarela;
```

También mantiene un mapa de compras:

```java
private final Map<String, Compra> compras = new HashMap<>();
```

El cliente utiliza métodos de alto nivel como:

```java
crearCompra(...)
confirmar(...)
cancelar(...)
pagar(...)
usar(...)
compra(...)
```

Por ejemplo, para crear una compra, el cliente no necesita construir directamente el objeto ni reservar las sillas.

Llama a:

```java
Compra compra = taquilla.vender(
    id,
    idFuncion,
    sillas,
    combos,
    tipoCliente,
    edad
);
```

La fachada delega el trabajo a `Taquilla`, conserva la compra y notifica el evento.

### Diferencia entre CineAndes, Cartelera y Taquilla

Aunque las tres clases coordinan operaciones, sus responsabilidades son diferentes.

**CineAndes: fachada principal**

Es el punto de acceso a las operaciones del sistema. Coordina las compras, sus estados, los pagos y las notificaciones.

No calcula directamente los precios ni valida la disponibilidad de las sillas.

**Cartelera: administración del catálogo**

Mantiene las salas, películas y funciones. Su responsabilidad es registrar y localizar esos elementos.

También selecciona el creador concreto cuando se solicita crear una sala.

No es la fachada principal del sistema porque no coordina todo el proceso de venta.

**Taquilla: coordinación comercial**

Es el subsistema encargado de ejecutar el proceso de venta.

Consulta la función, selecciona la tarifa, construye los combos, prepara la compra, aplica las validaciones y reserva las sillas.

No sustituye a `CineAndes`: se concentra en la operación comercial que la fachada necesita delegar.

### ¿Por qué se utiliza?

Facade permite:

1. Ofrecer una interfaz de alto nivel.
2. Reducir el acoplamiento del cliente con los subsistemas.
3. Centralizar la coordinación de las operaciones principales.
4. Evitar que la capa externa tenga que conocer todos los detalles internos.
5. Facilitar el uso del dominio desde diferentes interfaces.

### ¿Qué pasaría sin Facade?

La capa que utilice el dominio tendría que conocer cómo interactúan `Taquilla`, `Cartelera`, `Compra`, la pasarela y los observadores.

Esto trasladaría responsabilidades internas hacia los consumidores del sistema y haría más difícil modificar el flujo de negocio.

---

# 6. Patrones de comportamiento

## 6.1 Strategy — Cálculo de tarifas

### Problema identificado

El sistema necesita calcular el precio de las boletas según diferentes condiciones comerciales.

Por ejemplo:

- Tarifa general.
- Tarifa de estudiante.
- Tarifa de socio.
- Tarifa del día del cine.

Cada modalidad aplica un cálculo diferente.

Si todos los cálculos se implementaran directamente dentro de `Taquilla` o `Compra`, aparecerían condiciones que decidirían qué operación matemática ejecutar.

A medida que se agregaran nuevas tarifas, esas clases tendrían que modificarse continuamente.

### Patrón utilizado

Se utiliza **Strategy**, que permite encapsular diferentes algoritmos detrás de una interfaz común.

### Clases involucradas

| Clase | Responsabilidad |
|---|---|
| `Tarifa` | Contrato común de cálculo. |
| `TarifaGeneral` | Aplica el precio sin descuento. |
| `TarifaEstudiante` | Aplica un descuento del 10 %. |
| `TarifaSocio` | Aplica un descuento del 20 %. |
| `TarifaPorDia` | Aplica un descuento del 50 %. |
| `Taquilla` | Selecciona la estrategia correspondiente. |
| `Compra` | Utiliza la estrategia para calcular el total de las boletas. |

### Funcionamiento

La interfaz `Tarifa` define:

```java
double aplicar(double subtotal);
String nombre();
```

Cada implementación contiene su propio algoritmo.

Por ejemplo, `TarifaEstudiante`:

```java
public double aplicar(double subtotal) {
    return subtotal * 0.90;
}
```

`TarifaSocio`:

```java
public double aplicar(double subtotal) {
    return subtotal * 0.80;
}
```

`TarifaPorDia`:

```java
public double aplicar(double subtotal) {
    return subtotal * 0.50;
}
```

La selección se realiza en `Taquilla.elegirTarifa()`.

La clase mantiene un mapa de estrategias:

```java
private final Map<String, Tarifa> tarifas = new HashMap<>();
```

Cuando se inicializa, registra las estrategias disponibles.

Posteriormente, obtiene la tarifa correspondiente al tipo de cliente.

Si la función se realiza durante el día del cine configurado, se selecciona `TarifaPorDia`, que tiene prioridad sobre las demás tarifas.

La selección de la estrategia se realiza en `Taquilla`, pero el cálculo se ejecuta en la implementación concreta.

Finalmente, `Compra.calcularTotal()` utiliza la estrategia recibida:

```java
public double calcularTotal() {
    return tarifa.aplicar(
        sillas.size() * precioBoleta
    ) + combos.precio();
}
```

### ¿Por qué se utiliza?

Strategy permite:

1. Encapsular los diferentes algoritmos de cálculo.
2. Sustituir una estrategia por otra sin cambiar `Compra`.
3. Agregar nuevas tarifas mediante nuevas implementaciones.
4. Evitar concentrar todos los cálculos en una sola clase.
5. Mantener separada la selección de una tarifa de su ejecución.

### ¿Qué pasaría sin Strategy?

`Compra` o `Taquilla` tendrían que contener condiciones para calcular cada descuento.

Esto aumentaría el tamaño de las clases y haría más difícil incorporar nuevas modalidades comerciales.

### Decisión de diseño: prioridad de tarifas

Actualmente, `Taquilla.elegirTarifa()` aplica la siguiente regla:

1. Identifica la tarifa correspondiente al tipo de cliente.
2. Comprueba si la función ocurre en el día del cine configurado.
3. Si es el día del cine, utiliza `TarifaPorDia`.
4. En caso contrario, utiliza la tarifa del cliente.

Por tanto, los descuentos no se acumulan. La tarifa del día del cine sustituye a la tarifa general, estudiante o socio.

Esta prioridad es una regla comercial que debe documentarse para evitar interpretaciones diferentes del cálculo.

---

## 6.2 Observer — Notificación de cambios en las compras

### Problema identificado

Cuando una compra cambia, otros componentes del sistema necesitan conocer ese cambio.

Por ejemplo, el resumen de ventas necesita actualizar:

- Cantidad de compras.
- Cantidad de boletas.
- Ingresos registrados.

Si `Compra` tuviera que conocer directamente todas las clases que necesitan recibir información, quedaría acoplada a ellas.

Además, cada nuevo componente interesado obligaría a modificar la clase que representa la compra.

### Patrón utilizado

Se utiliza **Observer**, que permite notificar cambios a diferentes objetos interesados sin que el objeto observado necesite conocer sus implementaciones concretas.

### Clases involucradas

| Clase | Responsabilidad |
|---|---|
| `ObservadorCompra` | Interfaz común de los observadores. |
| `ResumenVentas` | Observador concreto que actualiza las estadísticas. |
| `CineAndes` | Mantiene los observadores y coordina las notificaciones. |
| `Compra` | Representa el objeto cuyos cambios generan eventos. |

### Funcionamiento

La interfaz define el método que deben implementar los observadores:

```java
void alCambiar(Compra compra, String evento);
```

`ResumenVentas` implementa esta interfaz.

Cuando recibe un evento, identifica qué actualización debe realizar:

- `"creada"`: aumenta la cantidad de compras y boletas.
- `"cancelada"`: disminuye la cantidad de boletas.
- `"pagada"`: aumenta los ingresos.

`CineAndes` conserva una lista de observadores:

```java
private final List<ObservadorCompra> observadores =
    new ArrayList<>();
```

El método `suscribir()` permite registrar nuevos observadores:

```java
public void suscribir(ObservadorCompra observador) {
    observadores.add(observador);
}
```

El método `notificar()` recorre la lista y comunica el evento:

```java
private void notificar(Compra compra, String evento) {
    for (ObservadorCompra observador : observadores) {
        observador.alCambiar(compra, evento);
    }
}
```

Por ejemplo, cuando se crea una compra:

```java
notificar(compra, "creada");
```

Cuando se paga:

```java
notificar(compra, "pagada");
```

El resumen recibe la notificación y actualiza sus datos sin que `CineAndes` tenga que conocer los detalles internos de su implementación.

### ¿Por qué se utiliza?

Observer permite:

1. Separar la operación de negocio de las estadísticas.
2. Notificar a varios componentes sobre un mismo evento.
3. Agregar nuevos observadores sin modificar la clase `Compra`.
4. Reducir el acoplamiento entre quien genera el evento y quien lo recibe.
5. Mantener actualizado el resumen a partir de los cambios del sistema.

### ¿Qué pasaría sin Observer?

La lógica de actualización del resumen tendría que invocarse directamente desde diferentes operaciones.

Esto haría que las clases encargadas de vender, pagar o cancelar conocieran los detalles del componente estadístico.

Al utilizar Observer, los cambios se comunican mediante un contrato común.

### Consideración sobre los eventos

El resumen actual interpreta los eventos de la siguiente manera:

| Evento | Compras | Boletas | Ingresos |
|---|---:|---:|---:|
| Creada | +1 | +cantidad de sillas | Sin cambio |
| Cancelada | Sin cambio | -cantidad de sillas | Sin cambio |
| Pagada | Sin cambio | Sin cambio | +total de compra |

La cantidad de compras representa las compras creadas históricamente, mientras que las boletas representan las boletas que no han sido liberadas por una cancelación.

Los ingresos representan el acumulado de compras pagadas.

Si en el futuro se permite cancelar compras pagadas, será necesario definir el tratamiento de devoluciones y generar un evento que revierta los ingresos correspondientes.

---

# 7. Flujo de colaboración entre patrones

Los patrones se integran principalmente en el proceso de creación y gestión de una compra.

## 7.1 Creación de una compra

El flujo comienza cuando se solicita una compra a través de `CineAndes`.

```text
Cliente del dominio
        |
        v
    CineAndes
        |
        v
     Taquilla
        |
        +--------------------------+
        |                          |
        v                          v
    Cartelera                  Strategy
        |                          |
        v                          v
   Obtener función           Elegir tarifa
        |                          |
        +------------+-------------+
                     |
                     v
                  Decorator
                     |
                     v
              Construir combos
                     |
                     v
                   Builder
                     |
                     v
              Construir Compra
                     |
                     v
                Validaciones
                     |
                     v
              Reservar sillas
                     |
                     v
               Regresar compra
                     |
                     v
                 CineAndes
                     |
             +-------+-------+
             |               |
             v               v
       Guardar compra     Observer
                             |
                             v
                       ResumenVentas
```

### Explicación del flujo

1. `CineAndes` recibe la solicitud y prepara un identificador.
2. Delega el proceso comercial a `Taquilla`.
3. `Taquilla` consulta `Cartelera` para obtener la función.
4. Selecciona una estrategia de tarifa.
5. Construye los combos utilizando Decorator.
6. Utiliza Builder para construir la compra.
7. Ejecuta las validaciones de negocio.
8. Si las validaciones son correctas, reserva las sillas.
9. Devuelve la compra a `CineAndes`.
10. `CineAndes` registra la compra y notifica a los observadores.

Cada patrón interviene en una responsabilidad diferente del mismo caso de uso.

## 7.2 Confirmación de una compra

El cliente solicita confirmar una compra mediante `CineAndes`.

1. Se busca la compra por su identificador.
2. Se invoca `Compra.confirmar()`.
3. La compra verifica que se encuentre pendiente.
4. Cambia su estado a confirmada.
5. La fachada notifica el evento a los observadores.

## 7.3 Pago de una compra

El flujo de pago utiliza Facade y Adapter:

1. `CineAndes` localiza la compra.
2. Invoca `Compra.pagar()`.
3. `Compra` verifica que se encuentre confirmada y no esté pagada.
4. Solicita el cobro mediante `PasarelaPago`.
5. Si se utiliza la pasarela externa, la llamada llega a `PasarelaPagoAdapter`.
6. El Adapter convierte el monto y transforma la respuesta.
7. Si el pago es aprobado, `Compra` actualiza su indicador de pago.
8. `CineAndes` notifica el evento `"pagada"`.
9. `ResumenVentas` actualiza los ingresos.

---

# 8. Reglas de negocio implementadas

Las reglas de negocio se encuentran principalmente en `Taquilla`, `Funcion` y `Compra`.

| Regla | Implementación | Descripción |
|---|---|---|
| Capacidad válida | `Sala` | La capacidad debe ser positiva y múltiplo de diez. |
| Capacidad máxima por tipo | `ConstruirSala` | Cada creador establece la capacidad máxima de su tipo de sala. |
| Existencia de función | `Cartelera` | La función debe existir para poder vender boletas. |
| Existencia de sillas | `Sala.buscarSilla()` | Solo se pueden seleccionar sillas pertenecientes a la sala. |
| Sillas disponibles | `Funcion.estaLibre()` | Una silla ocupada no puede volver a venderse en esa función. |
| Máximo de boletas | `Taquilla.validar()` | Una compra puede incluir máximo cuatro boletas. |
| Cierre de venta | `Taquilla.validar()` | La venta cierra quince minutos antes del inicio de la función. |
| Clasificación por edad | `Taquilla.validar()` | Se exige la edad del cliente cuando la película tiene una edad mínima. |
| Estado de compra | `Compra` | Solo se permiten determinadas transiciones. |
| Pago único | `Compra.pagar()` | Una compra no puede pagarse dos veces. |
| Pago aprobado | `PasarelaPago` | La compra solo queda marcada como pagada cuando el cobro es aprobado. |

### 8.1 Capacidad de las salas

La clase `Sala` genera las sillas a partir de la capacidad recibida.

La implementación considera diez sillas por fila.

Por ejemplo, una capacidad de veinte sillas genera:

```text
A1 A2 A3 A4 A5 A6 A7 A8 A9 A10
B1 B2 B3 B4 B5 B6 B7 B8 B9 B10
```

La capacidad también está limitada por el creador concreto:

- Sala estándar: máximo 100 sillas.
- Sala VIP: máximo 40 sillas.

### 8.2 Disponibilidad de sillas

La disponibilidad se administra por función.

`Funcion` mantiene un mapa de sillas ocupadas:

```java
private final Map<String, Silla> ocupadas =
    new HashMap<>();
```

Cuando se realiza una compra válida, `Taquilla` llama a:

```java
funcion.ocupar(compra.getSillas());
```

Cuando se cancela una compra, `Compra.cancelar()` libera las sillas:

```java
funcion.liberar(sillas);
```

De esta manera, las sillas vuelven a estar disponibles para esa función.

### 8.3 Cierre de venta

El cierre de venta se calcula restando quince minutos al inicio de la función:

```java
LocalDateTime cierre =
    funcion.getInicio().minusMinutes(minutosCierre);
```

La venta se rechaza cuando la hora actual proporcionada por el reloj alcanza o supera ese límite.

El reloj se recibe mediante `Supplier<LocalDateTime>`, lo que permite controlar la fuente de tiempo utilizada por `Taquilla` y facilita las pruebas del dominio.

### 8.4 Clasificación por edad

La película contiene un atributo `edadMinima`.

Cuando ese valor es mayor que cero, la compra debe incluir la edad del cliente.

Si no se proporciona o es inferior a la edad mínima, la operación se rechaza.

### 8.5 Estados de una compra

La clase `Compra` utiliza un atributo `estado` para representar la situación de la operación.

Los estados utilizados son:

- `pendiente`
- `confirmada`
- `cancelada`
- `utilizada`

Las transiciones implementadas son:

```text
                 confirmar
    Pendiente ----------------> Confirmada
        |                           |
        |                           |
        | cancelar                  | cancelar
        v                           v
    Cancelada <---------------- Cancelada

    Confirmada ----------------> Utilizada
                   usar
```

La implementación también mantiene un atributo booleano `pagada`, separado del estado.

Esto permite distinguir el estado de la compra de la condición de pago.

Las reglas actuales son:

| Operación | Condición |
|---|---|
| Confirmar | Solo desde pendiente. |
| Cancelar | Desde pendiente o confirmada. |
| Usar | Solo desde confirmada. |
| Pagar | Solo desde confirmada y si todavía no está pagada. |

**Nota de diseño:** el control de estados está implementado directamente en `Compra` mediante condiciones. Aunque se reconoce el problema de las transiciones de estado, no se implementó el patrón State como una jerarquía de estados independientes.

---

# 9. Excepciones del dominio

El dominio utiliza excepciones para representar operaciones inválidas y errores relacionados con las reglas de negocio.

Se distinguen principalmente:

- `IllegalArgumentException`: se utiliza para argumentos inválidos, tipos inexistentes, capacidades incorrectas o sillas que no pertenecen a una sala.
- `NoSuchElementException`: se utiliza cuando se busca un elemento que no existe en los mapas de catálogo o compras.
- `ReglaNegocioException`: representa una operación que no puede ejecutarse porque incumple una regla del negocio.

Por ejemplo, una compra no puede confirmarse si ya fue cancelada.

La clase `ReglaNegocioException` permite identificar este tipo de situaciones y mantener la lógica de validación dentro del dominio.

La transformación de estas excepciones en respuestas HTTP corresponde a la capa web, no al dominio.

---

# 10. Patrones considerados, pero no implementados

El diseño no busca incorporar todos los patrones existentes. Se seleccionaron aquellos que resuelven problemas concretos del dominio y que aportan una separación real de responsabilidades.

El enunciado permite elegir los patrones que se consideren adecuados. Los patrones candidatos de su banco de problemas son orientaciones de diseño, no una obligación de implementar todos.

Por esta razón, se decidió no incorporar algunos patrones que podrían aumentar la complejidad sin representar una necesidad suficientemente importante en la implementación actual.

| Patrón | Motivo por el que no se seleccionó |
|---|---|
| Singleton | No se consideró necesario restringir globalmente la creación de los componentes del dominio. Las dependencias se reciben mediante constructores y el consecutivo se administra en `CineAndes`. |
| Abstract Factory | El problema actual consiste en crear un producto de una jerarquía común (`Sala`), no familias completas de productos relacionados. Factory Method resulta suficiente. |
| Prototype | No existe una necesidad relevante de clonar objetos complejos de salas, funciones o compras. |
| Composite | Los combos actuales agregan productos mediante decoradores, pero no existe una estructura jerárquica de paquetes que contengan otros paquetes. |
| Proxy | No se está consultando un distribuidor externo lento ni existe una necesidad de controlar el acceso a un recurso remoto mediante una representación sustituta. |
| Chain of Responsibility | Las validaciones actuales se ejecutan en un procedimiento centralizado de `Taquilla`. No se consideró necesario introducir una cadena de objetos validadores para el alcance actual. |
| State | Las transiciones actuales son pocas y se controlan directamente en `Compra`. No se consideró necesario crear una clase independiente para cada estado. |
| Template Method | No existen varios reportes que compartan un algoritmo fijo con pasos variables. |
| Command / Memento | No se requiere actualmente deshacer operaciones ni restaurar estados anteriores. |

### 10.1 Sobre Chain of Responsibility

El problema de las validaciones se resuelve actualmente mediante el método `validar()` de `Taquilla`.

Este método comprueba:

1. El cierre de venta.
2. El máximo de boletas.
3. La edad del cliente.
4. La disponibilidad de las sillas.

Chain of Responsibility sería útil si las validaciones necesitaran configurarse, agregarse, eliminarse o reordenarse de manera independiente, o si diferentes flujos utilizaran cadenas distintas.

Sin embargo, para el alcance actual, una secuencia centralizada permite comprender fácilmente qué condiciones debe cumplir una compra.

### 10.2 Sobre State

El estado de una compra tiene un conjunto limitado de transiciones.

La implementación actual utiliza un atributo `String` y métodos que verifican las transiciones permitidas.

State sería conveniente si cada estado comenzara a tener comportamientos y reglas propios más complejos, de forma que mantener todas las condiciones dentro de `Compra` dificultara su mantenimiento.

En el alcance actual se priorizó una implementación directa, evitando introducir una jerarquía de clases que no aporta una ventaja proporcional a su complejidad.

**Conclusión:** no implementar estos patrones no representa una omisión frente al requisito académico. La selección de patrones debe responder a problemas reales del dominio y no a la intención de utilizar la mayor cantidad posible.

---

# 11. Tabla general de patrones y clases

La siguiente tabla resume los patrones implementados, el problema que resuelven y las clases que participan directamente en cada uno.

| Categoría | Patrón | Problema resuelto | Clases involucradas |
|---|---|---|---|
| Creacional | Builder | Construir compras con atributos obligatorios y opcionales. | `Compra`, `Compra.Builder`, `Taquilla`. |
| Creacional | Factory Method | Crear distintos tipos de sala mediante creadores especializados. | `ConstruirSala`, `ConstruirSalaEstandar`, `ConstruirSalaVip`, `Sala`, `SalaEstandar`, `SalaVip`, `Cartelera`. |
| Estructural | Decorator | Combinar productos de confitería dinámicamente. | `Combo`, `ComboBase`, `ExtraCombo`, `ComboCrispetas`, `ComboGaseosa`, `ComboPareja`, `Taquilla`. |
| Estructural | Adapter | Adaptar el contrato de una pasarela externa. | `PasarelaPago`, `PasarelaExterna`, `PasarelaPagoAdapter`, `PasarelaInterna`, `Compra`, `CineAndes`. |
| Estructural | Facade | Proporcionar un acceso simplificado al dominio. | `CineAndes`, `Taquilla`, `Cartelera`, `Compra`, `PasarelaPago`, `ObservadorCompra`. |
| Comportamiento | Strategy | Seleccionar diferentes algoritmos de cálculo de tarifas. | `Tarifa`, `TarifaGeneral`, `TarifaEstudiante`, `TarifaSocio`, `TarifaPorDia`, `Taquilla`, `Compra`. |
| Comportamiento | Observer | Comunicar los cambios de las compras a los componentes interesados. | `ObservadorCompra`, `ResumenVentas`, `CineAndes`, `Compra`. |

---

# 12. Diagrama de clases del dominio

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

### Interpretación de las relaciones

- **Herencia:** se utiliza cuando una clase extiende una clase abstracta, como `SalaVip` respecto a `Sala`.
- **Realización:** se utiliza cuando una clase implementa una interfaz, como `TarifaEstudiante` respecto a `Tarifa`.
- **Composición:** se utiliza cuando una clase crea y administra objetos que forman parte de su estructura, como `Sala` con sus sillas.
- **Agregación:** se utiliza cuando una clase conserva referencias a objetos que recibe o que tienen una existencia independiente.
- **Dependencia:** se utiliza cuando una clase emplea otra para ejecutar una operación, sin conservar necesariamente una referencia permanente.

La representación debe mantenerse sincronizada con el código. Si se modifica la forma en que se construye o conserva un objeto, también debe revisarse la relación mostrada en el diagrama.

---

# 13. Decisiones de diseño y principios aplicados

### 13.1 Responsabilidad única

Se intenta que cada clase tenga una responsabilidad claramente identificable.

Por ejemplo:

- `Cartelera` administra el catálogo.
- `Taquilla` coordina la venta.
- `Compra` administra los datos y transiciones de una compra.
- `ResumenVentas` calcula las estadísticas a partir de los eventos.
- `PasarelaPagoAdapter` adapta la comunicación con el proveedor externo.

Esto evita concentrar toda la lógica en una sola clase.

### 13.2 Abierto/cerrado

El diseño permite incorporar diferentes implementaciones sin modificar necesariamente las clases que utilizan sus contratos.

Ejemplos:

- Agregar una nueva tarifa implementando `Tarifa`.
- Agregar un nuevo formato implementando `Formato`.
- Agregar un nuevo decorador implementando la estructura de `Combo`.
- Agregar un observador implementando `ObservadorCompra`.
- Agregar un tipo de sala creando un producto y su creador concreto.

La extensión se realiza mediante implementaciones concretas y su registro en los puntos de configuración correspondientes.

### 13.3 Inversión de dependencias

Algunas clases dependen de abstracciones en lugar de implementaciones concretas.

Por ejemplo:

- `Compra` recibe `PasarelaPago`, no necesita conocer directamente `PasarelaExterna`.
- `Compra` utiliza `Tarifa`, no necesita conocer todas las tarifas concretas.
- Los combos trabajan mediante la interfaz `Combo`.
- Los observadores se registran mediante `ObservadorCompra`.

Esto reduce el acoplamiento y permite sustituir implementaciones.

### 13.4 Encapsulamiento

Los atributos de las clases se mantienen privados cuando corresponde y las operaciones se exponen mediante métodos.

Por ejemplo, `Compra.getSillas()` devuelve una copia inmutable de la lista:

```java
return List.copyOf(sillas);
```

De esta manera, otros componentes pueden consultar las sillas de una compra sin modificar directamente su colección interna.

---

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
