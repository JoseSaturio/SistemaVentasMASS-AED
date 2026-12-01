# Sistema de Ventas e Inventario – Tienda MASS

Proyecto final del curso **Algoritmos y Estructuras de Datos (100000I53N)** – Universidad Tecnológica del Perú, 2026 – Ciclo 2.

**Integrantes:** Ramos Valverde, John · Saturio Salvatierra, José Luis
**Docente:** Anzelmo Aniceto Valenzuela Zegarra

Aplicación de escritorio en Java (Swing) para registrar ventas, controlar el inventario, gestionar clientes frecuentes, atender ventas por prioridad y generar reportes mensuales, aplicando las estructuras de datos de las cuatro unidades del sílabo, implementadas con nodos propios.

## Estructuras de datos por unidad

| Unidad | Estructura | Clase | Uso en la tienda |
|---|---|---|---|
| 1 | Arreglo y matriz `double[6][12]` | `GestorTiendaMASS` | Categorías y ventas por categoría y mes |
| 2 | Lista enlazada simple | `ListaEnlazadaSimple<T>` | Carrito de la venta (agregar, quitar, ordenar) |
| 2 | Lista doblemente enlazada | `ListaDoblementeEnlazada<T>` | Clientes e historial de ventas |
| 2 | Lista circular | `ListaCircular<T>` | Cajas en turno rotativo |
| 3 | Pila dinámica (LIFO) | `PilaDinamica<T>` | Movimientos y deshacer |
| 3 | Cola con prioridad | `ColaPrioridadDinamica<T>` | Atención preferencial / regular |
| 4 | Árbol AVL | `ArbolAVLProductos` | Catálogo por código: búsqueda O(log n), recorridos In/Pre/Post-Orden |

Algoritmos: QuickSort por precio, ordenamiento por inserción en la lista, búsqueda secuencial y en árbol.

## Estructura del proyecto

```
src/
├── principal/    Main (punto de entrada)
├── vista/        VentanaTiendaMASS (interfaz Swing, 5 pestañas)
├── servicio/     GestorTiendaMASS (lógica, validaciones, QuickSort, reportes, persistencia)
├── estructuras/  Nodos, listas, pila, cola con prioridad y árbol AVL
└── modelo/       Producto, Cliente, ItemVenta, RegistroVenta, MovimientoPila
```

## Cómo ejecutar

Requisito: JDK 17 o superior.

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin principal.Main
```

En Linux/macOS: `javac -encoding UTF-8 -d bin $(find src -name "*.java") && java -cp bin principal.Main`

### En NetBeans

1. **Archivo → Abrir proyecto** y seleccionar la carpeta del repositorio (NetBeans la reconoce como proyecto Maven por el `pom.xml`).
2. Pulsar **Run (F6)**: se ejecuta `principal.Main`.

### Con Maven

```powershell
mvn package      # genera target/TiendaMASS.jar
mvn exec:java    # ejecuta la aplicacion
```

## Datos de prueba

La primera ejecución crea la carpeta `datos/` con 30 productos en 6 categorías, 10 clientes frecuentes (datos ficticios) y las ventas de los meses anteriores del año. Para volver a los datos iniciales, cierre la aplicación y borre `datos/`.
