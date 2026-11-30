package servicio;

import estructuras.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import modelo.*;

/**
 * Controlador del Sistema de Ventas e Inventario para la Tienda MASS.
 * Integra:
 * - Arreglo de categorias y matriz bidimensional de ventas por categoria y mes (Unidad 1)
 * - Lista Enlazada Simple, Lista Doblemente Enlazada y Lista Circular (Unidad 2)
 * - Pila Dinamica LIFO y Cola Dinamica con Prioridad (Unidad 3)
 * - Arbol AVL (insercion, eliminacion, busqueda y recorridos) y QuickSort (Unidad 4)
 */
public class GestorTiendaMASS {
    public static final String[] MESES = {
        "Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Set", "Oct", "Nov", "Dic"
    };

    private final String[] categorias = {
        "Abarrotes", "Lacteos y Huevos", "Bebidas", "Limpieza", "Cuidado Personal", "Conservas"
    };

    private final ArbolAVLProductos arbolProductos;
    private final ListaDoblementeEnlazada<Cliente> listaClientes;
    private final ListaDoblementeEnlazada<RegistroVenta> historialVentas;
    private final ListaEnlazadaSimple<ItemVenta> carritoVenta;
    private final ListaCircular<String> cajasEnTurno;
    private final ColaPrioridadDinamica<RegistroVenta> colaAtencion;
    private final PilaDinamica<MovimientoPila> pilaMovimientos;
    private final double[][] matrizVentasMes;

    private int correlativoVenta = 101;
    private final String carpeta;
    private final String rutaProductos;
    private final String rutaClientes;
    private final String rutaMatriz;

    public GestorTiendaMASS() {
        this("datos");
    }

    public GestorTiendaMASS(String carpetaDatos) {
        carpeta = carpetaDatos;
        rutaProductos = carpeta + "/productos_mass.txt";
        rutaClientes = carpeta + "/clientes_mass.txt";
        rutaMatriz = carpeta + "/ventas_mes_mass.txt";

        arbolProductos = new ArbolAVLProductos();
        listaClientes = new ListaDoblementeEnlazada<>();
        historialVentas = new ListaDoblementeEnlazada<>();
        carritoVenta = new ListaEnlazadaSimple<>();
        colaAtencion = new ColaPrioridadDinamica<>();
        pilaMovimientos = new PilaDinamica<>();
        matrizVentasMes = new double[categorias.length][MESES.length];

        cajasEnTurno = new ListaCircular<>();
        cajasEnTurno.insertar("Caja 1");
        cajasEnTurno.insertar("Caja 2");
        cajasEnTurno.insertar("Caja 3");

        cargarDatos();
    }

    public String[] getCategorias() { return categorias.clone(); }

    // ------------------------------------------------------------------ Persistencia

    private BufferedReader lector(File f) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
    }

    private PrintWriter escritor(String ruta) throws IOException {
        return new PrintWriter(new OutputStreamWriter(new FileOutputStream(ruta), StandardCharsets.UTF_8));
    }

    private void cargarDatos() {
        File dir = new File(carpeta);
        if (!dir.exists()) dir.mkdirs();

        File fProd = new File(rutaProductos);
        if (fProd.exists()) {
            try (BufferedReader br = lector(fProd)) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] d = linea.split(";");
                    if (d.length >= 6) {
                        Producto p = new Producto(d[0], d[1], d[2], Double.parseDouble(d[3]), Integer.parseInt(d[4]));
                        p.setUnidadesVendidas(Integer.parseInt(d[5]));
                        arbolProductos.insertar(p);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error cargando productos: " + e.getMessage());
            }
        } else {
            cargarProductosDeEjemplo();
            guardarProductos();
        }

        File fCli = new File(rutaClientes);
        if (fCli.exists()) {
            try (BufferedReader br = lector(fCli)) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] c = linea.split(";");
                    if (c.length >= 5) {
                        Cliente cli = new Cliente(c[0], c[1], c[2]);
                        cli.setMontoAcumulado(Double.parseDouble(c[3]));
                        cli.setComprasRealizadas(Integer.parseInt(c[4]));
                        listaClientes.insertarAlFinal(cli);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error cargando clientes: " + e.getMessage());
            }
        } else {
            cargarClientesDeEjemplo();
            guardarClientes();
        }

        File fMat = new File(rutaMatriz);
        if (fMat.exists()) {
            try (BufferedReader br = lector(fMat)) {
                for (int i = 0; i < categorias.length; i++) {
                    String linea = br.readLine();
                    if (linea == null) break;
                    String[] v = linea.split(";");
                    for (int j = 0; j < MESES.length && j < v.length; j++) {
                        matrizVentasMes[i][j] = Double.parseDouble(v[j]);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error cargando matriz de ventas: " + e.getMessage());
            }
        } else {
            cargarMatrizDeEjemplo();
            guardarMatriz();
        }
    }

    // ------------------------------------------------------------------ Datos de prueba

    /** Catalogo de ejemplo: 30 productos en las 6 categorias (codigo, nombre, categoria, precio, stock, vendidos). */
    private void cargarProductosDeEjemplo() {
        Object[][] datos = {
            {"MASS-01", "Arroz Costeno Superior 5kg", "Abarrotes", 22.50, 40, 38},
            {"MASS-02", "Azucar Rubia Paramonga 1kg", "Abarrotes", 4.20, 65, 52},
            {"MASS-03", "Aceite Vegetal Primor 1L", "Abarrotes", 8.80, 50, 41},
            {"MASS-04", "Leche Evaporada Gloria Tarro", "Lacteos y Huevos", 4.10, 90, 120},
            {"MASS-05", "Agua San Mateo 2.5L", "Bebidas", 3.50, 70, 64},
            {"MASS-06", "Detergente Bolivar 900g", "Limpieza", 11.40, 35, 22},
            {"MASS-07", "Jabon Spa Camay 125g", "Cuidado Personal", 3.80, 55, 30},
            {"MASS-08", "Atun Florida Filete 170g", "Conservas", 6.50, 45, 36},
            {"MASS-09", "Fideo Spaghetti Don Vittorio 1kg", "Abarrotes", 5.90, 60, 33},
            {"MASS-10", "Avena Quaker 900g", "Abarrotes", 7.50, 30, 18},
            {"MASS-11", "Sal de Mesa Emsal 1kg", "Abarrotes", 1.80, 80, 25},
            {"MASS-12", "Lenteja Bebe 500g", "Abarrotes", 5.20, 40, 15},
            {"MASS-13", "Huevos Pardos x 15 und", "Lacteos y Huevos", 9.90, 25, 47},
            {"MASS-14", "Yogurt Laive Fresa 1L", "Lacteos y Huevos", 6.80, 32, 21},
            {"MASS-15", "Mantequilla Gloria 200g", "Lacteos y Huevos", 7.20, 20, 12},
            {"MASS-16", "Queso Fresco Bonle 500g", "Lacteos y Huevos", 12.90, 15, 9},
            {"MASS-17", "Gaseosa Inca Kola 1.5L", "Bebidas", 6.50, 48, 70},
            {"MASS-18", "Gaseosa Coca Cola 1.5L", "Bebidas", 6.50, 44, 62},
            {"MASS-19", "Cifrut Naranja 1.5L", "Bebidas", 3.90, 36, 28},
            {"MASS-20", "Cerveza Cristal Lata 355ml", "Bebidas", 3.80, 96, 85},
            {"MASS-21", "Lejia Clorox 1L", "Limpieza", 4.50, 40, 19},
            {"MASS-22", "Lavavajilla Ayudin 900g", "Limpieza", 8.90, 25, 14},
            {"MASS-23", "Papel Higienico Elite x 4", "Limpieza", 6.20, 50, 40},
            {"MASS-24", "Shampoo Head & Shoulders 375ml", "Cuidado Personal", 18.90, 18, 8},
            {"MASS-25", "Pasta Dental Colgate 90g", "Cuidado Personal", 5.50, 42, 26},
            {"MASS-26", "Desodorante Rexona 150ml", "Cuidado Personal", 14.50, 20, 11},
            {"MASS-27", "Leche Condensada Nestle 393g", "Conservas", 6.90, 30, 17},
            {"MASS-28", "Durazno en Almibar Aconcagua 820g", "Conservas", 9.50, 22, 10},
            {"MASS-29", "Sardina Campomar 425g", "Conservas", 5.80, 35, 20},
            {"MASS-30", "Filete de Caballa A-1 170g", "Conservas", 4.90, 4, 31},
        };
        for (Object[] d : datos) {
            Producto p = new Producto((String) d[0], (String) d[1], (String) d[2], (Double) d[3], (Integer) d[4]);
            p.setUnidadesVendidas((Integer) d[5]);
            arbolProductos.insertar(p);
        }
    }

    /** Clientes frecuentes de ejemplo (datos ficticios). */
    private void cargarClientesDeEjemplo() {
        Object[][] datos = {
            {"45127890", "John Ramos Valverde", "987654321", 845.60, 23},
            {"71234568", "Rosa Quispe Huaman", "998877665", 1240.30, 31},
            {"40112233", "Carmen Salas Rojas", "955443322", 312.80, 9},
            {"46789012", "Luis Mendoza Cardenas", "912345678", 578.40, 15},
            {"72345671", "Ana Torres Paredes", "934567812", 96.50, 3},
            {"41239876", "Pedro Huaman Ccori", "976543210", 1530.90, 42},
            {"70981234", "Maria Flores Chavez", "945612378", 420.00, 12},
            {"43567890", "Jorge Castillo Rivera", "923456781", 210.70, 6},
            {"74561239", "Lucia Vargas Soto", "961237845", 688.25, 19},
            {"42876543", "Miguel Rojas Apaza", "987123456", 55.80, 2},
        };
        for (Object[] d : datos) {
            Cliente c = new Cliente((String) d[0], (String) d[1], (String) d[2]);
            c.setMontoAcumulado((Double) d[3]);
            c.setComprasRealizadas((Integer) d[4]);
            listaClientes.insertarAlFinal(c);
        }
    }

    /** Ventas historicas de ejemplo (S/) por categoria para los meses ya transcurridos del anio. */
    private void cargarMatrizDeEjemplo() {
        double[] base = {1850, 1120, 980, 640, 520, 410}; // venta mensual promedio por categoria
        int mesActual = Calendar.getInstance().get(Calendar.MONTH);
        for (int i = 0; i < categorias.length; i++) {
            for (int j = 0; j < mesActual; j++) {
                double variacion = 0.80 + 0.04 * ((i * 7 + j * 5) % 11) + (j == 6 ? 0.25 : 0); // julio: fiestas patrias
                matrizVentasMes[i][j] = Math.round(base[i] * variacion * 10) / 10.0;
            }
        }
    }

    public void guardarProductos() {
        try (PrintWriter pw = escritor(rutaProductos)) {
            for (Producto p : arbolProductos.recorridoInOrden()) pw.println(p.toCSV());
        } catch (IOException e) {
            System.err.println("Error guardando productos: " + e.getMessage());
        }
    }

    public void guardarClientes() {
        try (PrintWriter pw = escritor(rutaClientes)) {
            for (Cliente c : listaClientes.recorrerAdelante()) pw.println(c.toCSV());
        } catch (IOException e) {
            System.err.println("Error guardando clientes: " + e.getMessage());
        }
    }

    private void guardarMatriz() {
        try (PrintWriter pw = escritor(rutaMatriz)) {
            for (double[] fila : matrizVentasMes) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < fila.length; j++) {
                    if (j > 0) sb.append(';');
                    sb.append(fila[j]);
                }
                pw.println(sb);
            }
        } catch (IOException e) {
            System.err.println("Error guardando matriz: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ Productos (Arbol AVL)

    /** Valida y registra (o actualiza) un producto. Retorna "OK" o el mensaje de error. */
    public String registrarProducto(Producto p) {
        if (p.getCodigo().isEmpty() || p.getNombre().isEmpty()) return "Codigo y nombre son obligatorios.";
        if (p.getCodigo().contains(";") || p.getNombre().contains(";")) return "No use el caracter ';' en los campos.";
        if (p.getPrecio() <= 0) return "El precio debe ser mayor a 0.";
        if (p.getStock() < 0) return "El stock no puede ser negativo.";

        Producto anterior = arbolProductos.buscar(p.getCodigo());
        if (anterior == null) {
            arbolProductos.insertar(p);
            pilaMovimientos.push(new MovimientoPila("REGISTRO_PROD",
                    "Nuevo " + p.getCodigo() + " - " + p.getNombre(), p.getCodigo(), p.getStock(), null));
        } else {
            // Se actualiza el MISMO objeto del arbol: asi los items que ya estan en el
            // carrito siguen apuntando al producto correcto y la venta descuenta su stock.
            Producto respaldo = anterior.copiar();
            anterior.copiarDatosDe(p);
            pilaMovimientos.push(new MovimientoPila("ACTUALIZA_PROD",
                    "Actualizado " + p.getCodigo() + " - " + p.getNombre(), p.getCodigo(), p.getStock(), respaldo));
        }
        guardarProductos();
        return "OK";
    }

    public Producto buscarProducto(String codigo) {
        return arbolProductos.buscar(codigo);
    }

    public boolean reponerStock(String codigo, int cantidad) {
        Producto p = arbolProductos.buscar(codigo);
        if (p != null && cantidad > 0) {
            p.setStock(p.getStock() + cantidad);
            pilaMovimientos.push(new MovimientoPila("REPOSICION",
                    "+" + cantidad + " unds en " + p.getNombre(), p.getCodigo(), cantidad));
            guardarProductos();
            return true;
        }
        return false;
    }

    public boolean eliminarProducto(String codigo) {
        Producto p = arbolProductos.buscar(codigo);
        if (p != null) {
            arbolProductos.eliminar(codigo);
            while (carritoVenta.eliminar(it -> it.getProducto().getCodigo().equalsIgnoreCase(p.getCodigo()))) { }
            pilaMovimientos.push(new MovimientoPila("ELIMINACION",
                    "Eliminado " + p.getCodigo() + " (" + p.getNombre() + ")", p.getCodigo(), p.getStock(), p.copiar()));
            guardarProductos();
            return true;
        }
        return false;
    }

    public List<Producto> listarProductosAVL() { return arbolProductos.recorridoInOrden(); }
    public List<Producto> listarProductosPreOrden() { return arbolProductos.recorridoPreOrden(); }
    public List<Producto> listarProductosPostOrden() { return arbolProductos.recorridoPostOrden(); }
    public int getAlturaAVL() { return arbolProductos.getAltura(); }
    public int getTotalProductos() { return arbolProductos.contarNodos(); }
    public Producto getRaizAVL() { return arbolProductos.getRaiz(); }

    /** Copia el recorrido In-Orden a un arreglo y lo ordena por precio con QuickSort. */
    public Producto[] ordenarProductosPorPrecio(boolean ascendente) {
        Producto[] arr = arbolProductos.recorridoInOrden().toArray(new Producto[0]);
        quickSort(arr, 0, arr.length - 1, ascendente);
        return arr;
    }

    private void quickSort(Producto[] arr, int bajo, int alto, boolean asc) {
        if (bajo < alto) {
            int pi = particion(arr, bajo, alto, asc);
            quickSort(arr, bajo, pi - 1, asc);
            quickSort(arr, pi + 1, alto, asc);
        }
    }

    private int particion(Producto[] arr, int bajo, int alto, boolean asc) {
        double pivote = arr[alto].getPrecio();
        int i = bajo - 1;
        for (int j = bajo; j < alto; j++) {
            boolean ok = asc ? (arr[j].getPrecio() <= pivote) : (arr[j].getPrecio() >= pivote);
            if (ok) {
                i++;
                Producto aux = arr[i];
                arr[i] = arr[j];
                arr[j] = aux;
            }
        }
        Producto aux = arr[i + 1];
        arr[i + 1] = arr[alto];
        arr[alto] = aux;
        return i + 1;
    }

    // ------------------------------------------------------------------ Clientes (Lista Doble)

    public String registrarCliente(Cliente c) {
        if (!c.getDni().matches("\\d{8}")) return "El DNI debe tener 8 digitos.";
        if (c.getNombres().isEmpty()) return "Ingrese el nombre del cliente.";
        if (c.getNombres().contains(";") || c.getTelefono().contains(";")) return "No use el caracter ';' en los campos.";
        Cliente actual = buscarCliente(c.getDni());
        if (actual != null) {
            actual.setNombres(c.getNombres());
            actual.setTelefono(c.getTelefono());
        } else {
            listaClientes.insertarAlFinal(c);
        }
        pilaMovimientos.push(new MovimientoPila("CLIENTE",
                "Cliente registrado: " + c.getNombres() + " (" + c.getDni() + ")", c.getDni(), 0));
        guardarClientes();
        return "OK";
    }

    public Cliente buscarCliente(String dni) {
        String clave = dni.trim();
        return listaClientes.buscar(c -> c.getDni().equalsIgnoreCase(clave));
    }

    public List<Cliente> getClientesAdelante() { return listaClientes.recorrerAdelante(); }
    public List<Cliente> getClientesAtras() { return listaClientes.recorrerAtras(); }

    // ------------------------------------------------------------------ Venta (Lista Simple)

    /** Agrega un item al carrito; si el producto ya esta, valida el stock acumulado. */
    public String agregarItemVenta(String codigoProd, int cantidad) {
        Producto p = arbolProductos.buscar(codigoProd);
        if (p == null) return "Producto no encontrado.";
        if (cantidad <= 0) return "Cantidad debe ser mayor a 0.";
        int yaEnCarrito = 0;
        for (ItemVenta it : carritoVenta.aLista()) {
            if (it.getProducto().getCodigo().equals(p.getCodigo())) yaEnCarrito += it.getCantidad();
        }
        if (p.getStock() < yaEnCarrito + cantidad) {
            return "Stock insuficiente. Disponible: " + (p.getStock() - yaEnCarrito);
        }
        carritoVenta.insertarAlFinal(new ItemVenta(p, cantidad));
        return "OK";
    }

    public boolean quitarItemVenta(int posicion) { return carritoVenta.eliminarEnPosicion(posicion) != null; }

    public void ordenarCarritoPorSubtotal() {
        carritoVenta.ordenar((a, b) -> Double.compare(b.getSubtotal(), a.getSubtotal()));
    }

    public void limpiarCarrito() { carritoVenta.limpiar(); }
    public List<ItemVenta> getItemsCarrito() { return carritoVenta.aLista(); }

    public double calcularTotalCarrito() {
        double total = 0;
        for (ItemVenta item : carritoVenta.aLista()) total += item.getSubtotal();
        return total;
    }

    public RegistroVenta confirmarVenta(String dniCliente, boolean atencionPreferencial) {
        if (carritoVenta.estaVacia()) return null;
        String dni = dniCliente.trim().isEmpty() ? "00000000" : dniCliente.trim();
        Cliente cli = buscarCliente(dni);
        if (cli == null) {
            cli = new Cliente(dni, "Cliente Mostrador", "-");
            listaClientes.insertarAlFinal(cli);
        }

        double total = calcularTotalCarrito();
        StringBuilder sb = new StringBuilder();
        int mes = Calendar.getInstance().get(Calendar.MONTH);

        for (ItemVenta item : carritoVenta.aLista()) {
            Producto p = item.getProducto();
            p.registrarVentaUnidad(item.getCantidad());
            if (sb.length() > 0) sb.append(", ");
            sb.append(p.getNombre()).append(" (x").append(item.getCantidad()).append(")");
            int fila = indiceCategoria(p.getCategoria());
            if (fila >= 0) matrizVentasMes[fila][mes] += item.getSubtotal();
        }

        cli.acumularCompra(total);
        int prio = atencionPreferencial ? 1 : 2;
        String codVenta = "VTA-" + (correlativoVenta++);
        RegistroVenta reg = new RegistroVenta(codVenta, cli, sb.toString(), total, prio);
        reg.setCaja(cajasEnTurno.siguienteTurno());

        colaAtencion.enqueue(reg);
        historialVentas.insertarAlFinal(reg);
        pilaMovimientos.push(new MovimientoPila("VENTA",
                "Venta " + codVenta + " por S/ " + String.format("%.2f", total), codVenta, 1));

        carritoVenta.limpiar();
        guardarProductos();
        guardarClientes();
        guardarMatriz();
        return reg;
    }

    /** Busqueda secuencial en el arreglo de categorias. */
    private int indiceCategoria(String categoria) {
        for (int i = 0; i < categorias.length; i++) {
            if (categorias[i].equalsIgnoreCase(categoria)) return i;
        }
        return -1;
    }

    // ------------------------------------------------------------------ Cola y Pila

    public RegistroVenta atenderSiguienteVenta() {
        RegistroVenta reg = colaAtencion.dequeue();
        if (reg != null) {
            reg.setEstadoAtencion("ATENDIDO");
            pilaMovimientos.push(new MovimientoPila("ATENCION",
                    "Atendida venta " + reg.getCodigoVenta(), reg.getCodigoVenta(), 1));
        }
        return reg;
    }

    /** Desapila el ultimo movimiento (LIFO) y revierte su efecto cuando es posible. */
    public String deshacerUltimoMovimiento() {
        MovimientoPila mov = pilaMovimientos.pop();
        if (mov == null) return "No hay movimientos en la pila.";
        switch (mov.getTipo()) {
            case "REPOSICION": {
                Producto p = arbolProductos.buscar(mov.getCodigoProducto());
                if (p != null) {
                    p.setStock(Math.max(0, p.getStock() - mov.getCantidad()));
                    guardarProductos();
                    return "Deshecha reposicion de " + mov.getCantidad() + " unidades en " + p.getNombre();
                }
                break;
            }
            case "REGISTRO_PROD":
                arbolProductos.eliminar(mov.getCodigoProducto());
                guardarProductos();
                return "Deshecho registro: se retiro " + mov.getCodigoProducto() + " del Arbol AVL.";
            case "ACTUALIZA_PROD": {
                Producto actual = arbolProductos.buscar(mov.getCodigoProducto());
                if (actual != null && mov.getRespaldo() != null) {
                    actual.copiarDatosDe(mov.getRespaldo());
                    guardarProductos();
                    return "Restaurado " + mov.getCodigoProducto() + " a sus datos anteriores.";
                }
                break;
            }
            case "ELIMINACION":
                if (mov.getRespaldo() != null) {
                    arbolProductos.insertar(mov.getRespaldo().copiar());
                    guardarProductos();
                    return "Restaurado " + mov.getCodigoProducto() + " a su estado anterior en el Arbol AVL.";
                }
                break;
            default:
                break;
        }
        return "Desapilado (solo registro, no modifica datos): " + mov;
    }

    public List<RegistroVenta> getColaAtencion() { return colaAtencion.listarCola(); }
    public List<RegistroVenta> getHistorialVentas() { return historialVentas.recorrerAtras(); }
    public List<MovimientoPila> getMovimientosPila() { return pilaMovimientos.listarElementos(); }
    public List<String> getCajasEnTurno() { return cajasEnTurno.recorrer(); }

    // ------------------------------------------------------------------ Reportes (Matriz 2D)

    /** Devuelve una copia (clonacion) de la matriz para no exponer la original. */
    public double[][] getMatrizVentasMes() {
        double[][] copia = new double[matrizVentasMes.length][];
        for (int i = 0; i < matrizVentasMes.length; i++) copia[i] = matrizVentasMes[i].clone();
        return copia;
    }

    /** Recorrido por filas: total vendido por categoria. */
    public double[] totalesPorCategoria() {
        double[] t = new double[categorias.length];
        for (int i = 0; i < categorias.length; i++)
            for (int j = 0; j < MESES.length; j++) t[i] += matrizVentasMes[i][j];
        return t;
    }

    /** Recorrido por columnas: total vendido por mes. */
    public double[] totalesPorMes() {
        double[] t = new double[MESES.length];
        for (int j = 0; j < MESES.length; j++)
            for (int i = 0; i < categorias.length; i++) t[j] += matrizVentasMes[i][j];
        return t;
    }

    public String categoriaMasVendida() {
        double[] t = totalesPorCategoria();
        int mayor = 0;
        for (int i = 1; i < t.length; i++) if (t[i] > t[mayor]) mayor = i;
        return t[mayor] == 0 ? "-" : categorias[mayor] + String.format(" (S/ %.2f)", t[mayor]);
    }
}
