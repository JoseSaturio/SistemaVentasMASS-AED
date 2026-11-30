package vista;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import modelo.*;
import servicio.GestorTiendaMASS;

public class VentanaTiendaMASS extends JFrame {
    private final GestorTiendaMASS gestor;
    private final JTabbedPane tabs;

    private DefaultTableModel modeloProd, modeloCarrito, modeloCola, modeloCli, modeloHist, modeloMatriz;
    private JTable tablaCarrito;
    private JTextField txtBuscarCod, txtCodP, txtNomP, txtPrecP, txtStockP, txtReponerP;
    private JComboBox<String> cmbCatP, cmbOrdenP;
    private JLabel lblAlturaAVL, lblTotalV, lblResumenReporte;

    private JTextField txtDniV, txtCodV, txtCantV;
    private JCheckBox chkPrioridad;

    private JTextField txtDniC, txtNomC, txtTelC;
    private JTextArea txtPila;

    public VentanaTiendaMASS() {
        this(new GestorTiendaMASS());
    }

    public VentanaTiendaMASS(GestorTiendaMASS gestor) {
        this.gestor = gestor;
        setTitle("Sistema de Ventas e Inventario - Tienda MASS (AED - UTP)");
        setSize(1400, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(28, 40, 51));
        header.setBorder(new EmptyBorder(12, 18, 12, 18));
        JLabel lblTit = new JLabel("TIENDA MASS  |  Sistema de Ventas e Inventario con Estructuras de Datos");
        lblTit.setForeground(Color.WHITE);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 21));
        header.add(lblTit, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tabs.addTab("1. Ventas (Lista Simple)", panelVentas());
        tabs.addTab("2. Inventario (Arbol AVL + QuickSort)", panelInventario());
        tabs.addTab("3. Atencion (Cola Prioridad + Lista Circular)", panelCola());
        tabs.addTab("4. Clientes (Lista Doble + Pila LIFO)", panelClientesPila());
        tabs.addTab("5. Reportes (Arreglos y Matriz)", panelReportes());
        add(tabs, BorderLayout.CENTER);

        refrescarTodo();
    }

    /** Permite seleccionar una pestana desde fuera (demostraciones y capturas). */
    public void seleccionarPestana(int indice) { tabs.setSelectedIndex(indice); }

    /** Tabla con filas y encabezado mas altos para la letra grande. */
    private JTable crearTabla(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setRowHeight(26);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        return t;
    }

    private void mensaje(String texto) { JOptionPane.showMessageDialog(this, texto); }

    private JPanel panelVentas() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setBorder(BorderFactory.createTitledBorder("Registro de Venta"));
        txtDniV = new JTextField("45127890", 9);
        txtCodV = new JTextField("MASS-01", 9);
        txtCantV = new JTextField("1", 5);
        chkPrioridad = new JCheckBox("Atencion Preferencial");

        JButton btnAdd = new JButton("Agregar Producto");
        btnAdd.addActionListener(e -> {
            try {
                String res = gestor.agregarItemVenta(txtCodV.getText(), Integer.parseInt(txtCantV.getText().trim()));
                if ("OK".equals(res)) refrescarCarrito();
                else mensaje(res);
            } catch (NumberFormatException ex) {
                mensaje("Cantidad invalida.");
            }
        });

        JButton btnQuitar = new JButton("Quitar Item");
        btnQuitar.addActionListener(e -> {
            int fila = tablaCarrito.getSelectedRow();
            if (fila < 0) {
                mensaje("Seleccione un item del carrito.");
            } else {
                gestor.quitarItemVenta(fila);
                refrescarCarrito();
            }
        });

        JButton btnOrdenar = new JButton("Ordenar por Subtotal");
        btnOrdenar.addActionListener(e -> {
            gestor.ordenarCarritoPorSubtotal();
            refrescarCarrito();
        });

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> {
            gestor.limpiarCarrito();
            refrescarCarrito();
        });

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        fila1.add(new JLabel("DNI Cliente:")); fila1.add(txtDniV);
        fila1.add(new JLabel("Cod. Producto:")); fila1.add(txtCodV);
        fila1.add(new JLabel("Cantidad:")); fila1.add(txtCantV);
        fila1.add(chkPrioridad);
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        fila2.add(btnAdd);
        fila2.add(btnQuitar);
        fila2.add(btnOrdenar);
        fila2.add(btnLimpiar);
        top.setLayout(new GridLayout(2, 1));
        top.add(fila1);
        top.add(fila2);
        p.add(top, BorderLayout.NORTH);

        modeloCarrito = new DefaultTableModel(new String[]{"Codigo", "Producto", "Categoria", "Precio", "Cant.", "Subtotal"}, 0);
        tablaCarrito = crearTabla(modeloCarrito);
        p.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);

        JPanel bot = new JPanel(new BorderLayout());
        bot.setBorder(new EmptyBorder(8, 10, 8, 10));
        lblTotalV = new JLabel("TOTAL: S/ 0.00");
        lblTotalV.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalV.setPreferredSize(new Dimension(360, 34));

        JButton btnConfirmar = new JButton("Registrar Venta y Encolar");
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnConfirmar.addActionListener(e -> {
            RegistroVenta rv = gestor.confirmarVenta(txtDniV.getText(), chkPrioridad.isSelected());
            if (rv == null) {
                mensaje("Agregue al menos un producto a la venta.");
            } else {
                mensaje("Venta registrada: " + rv.getCodigoVenta() + " | " + rv.getCaja()
                        + " | Total: S/ " + String.format("%.2f", rv.getImporteTotal()));
                refrescarTodo();
            }
        });

        bot.add(lblTotalV, BorderLayout.WEST);
        bot.add(btnConfirmar, BorderLayout.EAST);
        p.add(bot, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelInventario() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setBorder(BorderFactory.createTitledBorder("Busqueda en Arbol AVL, Recorridos y Ordenamiento"));
        txtBuscarCod = new JTextField(9);
        JButton btnBuscar = new JButton("Buscar por Codigo (AVL)");
        btnBuscar.addActionListener(e -> {
            Producto prod = gestor.buscarProducto(txtBuscarCod.getText());
            mensaje(prod != null ? "Producto encontrado:\n" + prod : "Producto no encontrado.");
        });

        cmbOrdenP = new JComboBox<>(new String[]{
            "In-Orden AVL (Por Codigo)",
            "Pre-Orden AVL",
            "Post-Orden AVL",
            "QuickSort: Precio Menor a Mayor",
            "QuickSort: Precio Mayor a Menor"
        });
        cmbOrdenP.addActionListener(e -> refrescarProductos());

        lblAlturaAVL = new JLabel("Altura AVL: 0");
        top.add(new JLabel("Codigo:")); top.add(txtBuscarCod); top.add(btnBuscar);
        top.add(new JLabel("Vista:")); top.add(cmbOrdenP); top.add(lblAlturaAVL);
        p.add(top, BorderLayout.NORTH);

        modeloProd = new DefaultTableModel(new String[]{"Codigo", "Nombre", "Categoria", "Precio (S/)", "Stock", "Vendidos"}, 0);
        JTable tablaP = crearTabla(modeloProd);
        p.add(new JScrollPane(tablaP), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(2, 1, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Gestion de Productos y Stock"));

        JPanel f1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        txtCodP = new JTextField(7);
        txtNomP = new JTextField(15);
        cmbCatP = new JComboBox<>(gestor.getCategorias());
        txtPrecP = new JTextField(6);
        txtStockP = new JTextField(5);
        JButton btnSave = new JButton("Guardar Producto");
        btnSave.addActionListener(e -> {
            try {
                Producto prod = new Producto(txtCodP.getText(), txtNomP.getText(), (String) cmbCatP.getSelectedItem(),
                        Double.parseDouble(txtPrecP.getText().trim()), Integer.parseInt(txtStockP.getText().trim()));
                String res = gestor.registrarProducto(prod);
                if ("OK".equals(res)) refrescarTodo();
                else mensaje(res);
            } catch (NumberFormatException ex) {
                mensaje("Precio y stock deben ser numericos.");
            }
        });
        f1.add(new JLabel("Cod:")); f1.add(txtCodP);
        f1.add(new JLabel("Nombre:")); f1.add(txtNomP);
        f1.add(new JLabel("Cat:")); f1.add(cmbCatP);
        f1.add(new JLabel("Precio:")); f1.add(txtPrecP);
        f1.add(new JLabel("Stock:")); f1.add(txtStockP);
        f1.add(btnSave);

        JPanel f2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        txtReponerP = new JTextField("10", 5);
        JButton btnRep = new JButton("Reponer Stock");
        btnRep.addActionListener(e -> {
            int row = tablaP.getSelectedRow();
            String cod = (row >= 0) ? modeloProd.getValueAt(row, 0).toString() : txtCodP.getText();
            try {
                if (gestor.reponerStock(cod, Integer.parseInt(txtReponerP.getText().trim()))) refrescarTodo();
                else mensaje("Seleccione un producto (o ingrese un codigo valido) y una cantidad mayor a 0.");
            } catch (NumberFormatException ex) {
                mensaje("Cantidad invalida.");
            }
        });

        JButton btnDel = new JButton("Eliminar Seleccionado");
        btnDel.addActionListener(e -> {
            int row = tablaP.getSelectedRow();
            if (row < 0) {
                mensaje("Seleccione un producto de la tabla.");
                return;
            }
            String cod = modeloProd.getValueAt(row, 0).toString();
            int op = JOptionPane.showConfirmDialog(this, "Eliminar el producto " + cod + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                gestor.eliminarProducto(cod);
                refrescarTodo();
            }
        });
        f2.add(new JLabel("Cantidad a reponer:")); f2.add(txtReponerP); f2.add(btnRep); f2.add(btnDel);

        form.add(f1); form.add(f2);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelCola() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(8, 10, 8, 10));
        top.add(new JLabel("<html>Cola de Prioridad: primero ventas PREFERENCIALES (1) y luego REGULARES (2); "
                + "en la misma prioridad se respeta el orden de llegada (FIFO).<br>"
                + "Cajas en turno (Lista Circular): " + String.join(" -> ", gestor.getCajasEnTurno()) + " -> ...</html>"),
                BorderLayout.CENTER);
        JButton btnAtender = new JButton("Atender Siguiente Venta (Dequeue)");
        btnAtender.addActionListener(e -> {
            RegistroVenta rv = gestor.atenderSiguienteVenta();
            if (rv == null) {
                mensaje("No hay ventas pendientes en cola.");
            } else {
                mensaje("Atendida: " + rv);
                refrescarTodo();
            }
        });
        top.add(btnAtender, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        modeloCola = new DefaultTableModel(new String[]{"Codigo", "Prioridad", "Caja", "Cliente", "Detalle", "Total (S/)", "Estado", "Fecha"}, 0);
        p.add(new JScrollPane(crearTabla(modeloCola)), BorderLayout.CENTER);
        return p;
    }

    private JPanel panelClientesPila() {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel izq = new JPanel(new BorderLayout(6, 6));
        izq.setBorder(BorderFactory.createTitledBorder("Clientes (Lista Doblemente Enlazada)"));
        JPanel fCli = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtDniC = new JTextField(8);
        txtNomC = new JTextField(12);
        txtTelC = new JTextField(8);
        JButton btnAddC = new JButton("Registrar");
        btnAddC.addActionListener(e -> {
            String res = gestor.registrarCliente(new Cliente(txtDniC.getText(), txtNomC.getText(), txtTelC.getText()));
            if ("OK".equals(res)) refrescarTodo();
            else mensaje(res);
        });
        fCli.add(new JLabel("DNI:")); fCli.add(txtDniC);
        fCli.add(new JLabel("Nombre:")); fCli.add(txtNomC);
        fCli.add(new JLabel("Tel:")); fCli.add(txtTelC);
        fCli.add(btnAddC);

        modeloCli = new DefaultTableModel(new String[]{"DNI", "Cliente", "Telefono", "Acumulado", "Compras"}, 0);
        izq.add(fCli, BorderLayout.NORTH);
        izq.add(new JScrollPane(crearTabla(modeloCli)), BorderLayout.CENTER);

        JPanel der = new JPanel(new GridLayout(2, 1, 8, 8));
        JPanel pHist = new JPanel(new BorderLayout());
        pHist.setBorder(BorderFactory.createTitledBorder("Historial de Ventas (Lista Doble, recorrido hacia atras)"));
        modeloHist = new DefaultTableModel(new String[]{"Codigo", "Cliente", "Prioridad", "Total (S/)", "Estado"}, 0);
        pHist.add(new JScrollPane(crearTabla(modeloHist)), BorderLayout.CENTER);

        JPanel pPila = new JPanel(new BorderLayout(5, 5));
        pPila.setBorder(BorderFactory.createTitledBorder("Pila de Movimientos (LIFO) - la cima esta arriba"));
        txtPila = new JTextArea();
        txtPila.setEditable(false);
        JButton btnPop = new JButton("Deshacer Ultimo Movimiento (Pop)");
        btnPop.addActionListener(e -> {
            mensaje(gestor.deshacerUltimoMovimiento());
            refrescarTodo();
        });
        pPila.add(new JScrollPane(txtPila), BorderLayout.CENTER);
        pPila.add(btnPop, BorderLayout.SOUTH);

        der.add(pHist);
        der.add(pPila);

        p.add(izq);
        p.add(der);
        return p;
    }

    private JPanel panelReportes() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        lblResumenReporte = new JLabel();
        lblResumenReporte.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblResumenReporte.setBorder(new EmptyBorder(4, 6, 4, 6));
        p.add(lblResumenReporte, BorderLayout.NORTH);

        String[] cols = new String[GestorTiendaMASS.MESES.length + 2];
        cols[0] = "Categoria";
        System.arraycopy(GestorTiendaMASS.MESES, 0, cols, 1, GestorTiendaMASS.MESES.length);
        cols[cols.length - 1] = "TOTAL";
        modeloMatriz = new DefaultTableModel(cols, 0);
        JTable tabla = crearTabla(modeloMatriz);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(140);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createTitledBorder("Matriz de ventas (S/) por categoria x mes - double[6][12]"));
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    private void refrescarCarrito() {
        modeloCarrito.setRowCount(0);
        for (ItemVenta it : gestor.getItemsCarrito()) {
            modeloCarrito.addRow(new Object[]{
                it.getProducto().getCodigo(), it.getProducto().getNombre(), it.getProducto().getCategoria(),
                String.format("%.2f", it.getProducto().getPrecio()), it.getCantidad(), String.format("%.2f", it.getSubtotal())
            });
        }
        lblTotalV.setText("TOTAL: S/ " + String.format("%.2f", gestor.calcularTotalCarrito()));
    }

    private void filaProducto(Producto pr) {
        modeloProd.addRow(new Object[]{
            pr.getCodigo(), pr.getNombre(), pr.getCategoria(),
            String.format("%.2f", pr.getPrecio()), pr.getStock(), pr.getUnidadesVendidas()
        });
    }

    private void refrescarProductos() {
        modeloProd.setRowCount(0);
        int idx = cmbOrdenP.getSelectedIndex();
        List<Producto> lista;
        switch (idx) {
            case 1: lista = gestor.listarProductosPreOrden(); break;
            case 2: lista = gestor.listarProductosPostOrden(); break;
            case 3: lista = List.of(gestor.ordenarProductosPorPrecio(true)); break;
            case 4: lista = List.of(gestor.ordenarProductosPorPrecio(false)); break;
            default: lista = gestor.listarProductosAVL(); break;
        }
        for (Producto pr : lista) filaProducto(pr);
        Producto raiz = gestor.getRaizAVL();
        lblAlturaAVL.setText("Altura AVL: " + gestor.getAlturaAVL() + "  |  Nodos: " + gestor.getTotalProductos()
                + "  |  Raiz: " + (raiz == null ? "-" : raiz.getCodigo()));
    }

    private void refrescarReportes() {
        modeloMatriz.setRowCount(0);
        String[] cats = gestor.getCategorias();
        double[][] m = gestor.getMatrizVentasMes();
        double[] totCat = gestor.totalesPorCategoria();
        for (int i = 0; i < cats.length; i++) {
            Object[] fila = new Object[GestorTiendaMASS.MESES.length + 2];
            fila[0] = cats[i];
            for (int j = 0; j < GestorTiendaMASS.MESES.length; j++) fila[j + 1] = String.format("%.2f", m[i][j]);
            fila[fila.length - 1] = String.format("%.2f", totCat[i]);
            modeloMatriz.addRow(fila);
        }
        double[] totMes = gestor.totalesPorMes();
        Object[] filaTot = new Object[GestorTiendaMASS.MESES.length + 2];
        filaTot[0] = "TOTAL MES";
        double general = 0;
        for (int j = 0; j < totMes.length; j++) {
            filaTot[j + 1] = String.format("%.2f", totMes[j]);
            general += totMes[j];
        }
        filaTot[filaTot.length - 1] = String.format("%.2f", general);
        modeloMatriz.addRow(filaTot);
        lblResumenReporte.setText(String.format("Venta acumulada: S/ %.2f   |   Categoria mas vendida: %s",
                general, gestor.categoriaMasVendida()));
    }

    private void refrescarTodo() {
        refrescarCarrito();
        refrescarProductos();
        refrescarReportes();

        modeloCola.setRowCount(0);
        for (RegistroVenta rv : gestor.getColaAtencion()) {
            modeloCola.addRow(new Object[]{
                rv.getCodigoVenta(), rv.getDescripcionPrioridad(), rv.getCaja(), rv.getCliente().getNombres(),
                rv.getResumenProductos(), String.format("%.2f", rv.getImporteTotal()), rv.getEstadoAtencion(), rv.getFechaRegistro()
            });
        }

        modeloCli.setRowCount(0);
        for (Cliente c : gestor.getClientesAdelante()) {
            modeloCli.addRow(new Object[]{
                c.getDni(), c.getNombres(), c.getTelefono(),
                String.format("S/ %.2f", c.getMontoAcumulado()), c.getComprasRealizadas()
            });
        }

        modeloHist.setRowCount(0);
        for (RegistroVenta rv : gestor.getHistorialVentas()) {
            modeloHist.addRow(new Object[]{
                rv.getCodigoVenta(), rv.getCliente().getNombres(), rv.getDescripcionPrioridad(),
                String.format("%.2f", rv.getImporteTotal()), rv.getEstadoAtencion()
            });
        }

        StringBuilder sb = new StringBuilder();
        for (MovimientoPila mp : gestor.getMovimientosPila()) {
            sb.append("-> ").append(mp).append("\n");
        }
        txtPila.setText(sb.toString());
    }
}
