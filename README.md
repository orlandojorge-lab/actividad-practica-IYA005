# Trabajo Practico de Programación. Materia IYA005

Programa en Java que simula las finanzas personales de un jugador a lo largo de 12 años. Permite registrar ingresos, egresos y contratos, y calcula automáticamente impuestos, ahorro, inversiones y eventos del año (bonos, multas y donaciones). Incluye una vista de estado en una ventana (Swing) con tablas de ingresos y egresos.

## Estudiante

* Orlando José Jorge de la Cruz
* Profesora: Patricia Soledad Morantes Ventura

## Guía de uso (usuario)

1) Ejecutar el programa

    Compilar (desde la carpeta del proyecto):

    ```bash
    javac -d bin src\App.java src\classes\*.java src\utils\*.java
    ```

    Ejecutar:

    ```bash
    java -cp bin App
    ```

2) Menu principal

    Al iniciar se muestra el año (1 a 12) y el estado actual. Luego se habilitan estas opciones:

    * `1. Ingresar un ingreso`
    * `2. Ingresar un egreso`
    * `3. Ingresar un contrato`
    * `4. Ver el estado de las finanzas` (abre una ventana con resumen + tablas)
    * `5. Ver contratos vigentes`
    * `6. Avanzar al siguiente anio`
    * `7. Retroceder al anio anterior`
    * `8. Salir`

3) Registrar un ingreso

    Tipos disponibles:

    * Contrato
    * Bono
    * Ahorro
    * Inversion

    Datos solicitados:

    * Monto (numero entero positivo)
    * Descripcion
    * Año (fecha) del ingreso

    Si el ingreso es de tipo `Contrato` o `Bono`, el programa permite (opcionalmente) asignar porcentajes del ingreso para:

    * Ahorro
    * Inversion
    * Gastos de manutención

    Reglas:

    * Los porcentajes van de 0 a 100 (si presionas Enter quedan en 0%).
    * La suma de porcentajes no puede superar el 100%.

4) Registrar un egreso

    Tipos disponibles:

    * Multas
    * Lesiones
    * Inversiones

    Reglas importantes:
    * `Lesiones`: el monto se calcula automáticamente como 15% de las ganancias netas de contratos del anio ingresado.
    * `Multas`: el monto se calcula automáticamente como 5% de la suma de pagos anuales de los contratos de equipo vigentes en ese anio.
    * `Inversion`: se registra con monto/descripcion/anio ingresados por el usuario.

5) Registrar un contrato

    Tipos disponibles:
    * Contrato con un equipo
    * Contrato de publicidad

    Datos solicitados:
    * Pagos anuales
    * Descripcion
    * Anio de firma
    * Duracion (en años). Si presionas Enter, dura 1 anio.

    Al registrar un contrato, el programa puede generar automáticamente el cobro del anio actual (si corresponde) al "inicio del anio".

6) Avanzar/retroceder anio

    * El programa simula desde el anio 1 hasta el 12.
    * Al avanzar de anio, se ejecutan procesos automáticos del inicio de anio: cobros de contratos, bonos, multas, rendimientos de inversiones y donaciones.

    Si el saldo queda negativo, el programa avisa y abre la ventana de estado.

---

## Documentación técnica (del programa)

### 1) Estructura del proyecto

* `src\App.java`: clase principal (entrada del programa). Maneja el menu, el avance de años y la vista Swing.
* `src\classes\*`: modelo de dominio (Ingreso, Egreso, Contrato, etc.).
* `src\utils\*`: lógica/cálculos auxiliares (saldo, rendimiento, validaciones).

### 2) Modelo de dominio (paquete `classes`)

* `Transaccion`
  * Clase base (monto, descripcion, fecha/anio).
  * Heredada por `Ingreso` y `Egreso`.

* `Ingreso`
  * Tipos: `CONTRATO`, `PUBLICIDAD`, `CAMPEON`, `BONO`, `AHORRO`, `INVERSION`.
  * Puede generar automáticamente un `Egreso` de impuesto cuando el tipo es `CONTRATO` o `PUBLICIDAD` (35% del monto).
  * Permite distribuir el ingreso con porcentajes a: ahorro, inversión y gastos de manutención.
  * Métodos clave:
    * `calcularDisponibilidadFinanciera()`: monto disponible luego de aplicar porcentajes.
    * `calcularMontoAhorro()`, `calcularMontoInversion()`, `calcularMontoGastosManutencion()`.

* `Egreso`
  * Tipos: `IMPUESTO`, `MULTAS`, `LESIONES`, `DONACIONES`, `INVERSION`.
  * Puede guardar un `porcentaje` (por ejemplo, impuesto 0.35, multa 0.05, lesion 0.15).

* `Contrato` (abstracta)
  * Datos: pagos anuales, descripcion, fecha de firma y finalización, pagos restantes/realizados.
  * `hacerPago(fecha)`: crea un `Ingreso` por pago anual (tipo `CONTRATO`), descuenta pagos restantes y asocia el contrato al ingreso.
  * Permite configurar porcentajes (ahorro/inversion/manutención) para que los pagos del contrato se distribuyan automáticamente.

* `ContratoEquipo` / `ContratoPublicidad`
  * Especializaciones de `Contrato`.
  * `ContratoEquipo` referencia a `Equipo`.

* `Ahorro` / `Inversion`
  * Representan depósitos en un año con un monto.
  * Los rendimientos se calculan en `utils`.

### 3) Utilidades (paquete `utils`)

* `EntradaUtils`
  * Helpers de lectura por consola con validaciones (no vacio, entero mínimo, entero opcional, porcentaje opcional 0..100).

* `FinanzasUtils`
  * `calcularSaldoAlAnio(ingresos, egresos, anio)`: suma disponibilidades de ingresos y resta egresos hasta ese anio.
  * `calcularGananciasContratosDelAnio(...)`: usado para lesiones.
  * Flags de eventos por anio (por ejemplo, años de campeon, goleador, multas, etc.).

* `AhorroUtils`
  * Rendimiento anual del ahorro:
    * años 1..6: 3%
    * años 7..12: 4%
  * `calcularAhorroTotalAlAnio(...)`: capitaliza el ahorro aplicando rendimiento anio por anio.

* `InversionUtils`
  * Define rendimiento por anio y calcula:
    * capital depositado hasta un anio
    * capital al inicio real del anio
    * ganancia anual (capital * rendimiento)

* `ContratoUtils`
  * `contratoEstaVigente(contrato, fechaActual)`.

* `LogicaApp`
  * `agregarIngreso(...)`: agrega el ingreso y, si corresponde, agrega también el egreso de impuesto asociado.
  * `agregarEgreso(...)`: agrega un egreso.

### 4) Procesos automáticos al inicio de cada año (en `src\App.java`)

El método `procesarInicioDeAnio(anio)` centraliza la simulación anual:
    - Cobra contratos vigentes si todavía no se cobró ese año.
    - Genera bonos según eventos (`FinanzasUtils`) y los registra como ingresos.
    - Aplica una multa automática (5% de contratos de equipo) si corresponde.
    - Calcula ganancia por inversiones del año y la capitaliza (reinversión).
    - Calcula una donación anual en base a ingresos netos acumulados (5% + 3% extra si fue campeón).
    - Distribuye ahorro/inversión de los ingresos del año (si tienen porcentajes).

### 5) Vista de estado (Swing)

`mostrarEstado()` abre una ventana con:

* Resumen del año actual: ingresos, egresos, saldo, ahorro acumulado, inversiones acumuladas y patrimonio total.
* Tabla de ingresos (incluye porcentajes de distribución).
* Tabla de egresos.
