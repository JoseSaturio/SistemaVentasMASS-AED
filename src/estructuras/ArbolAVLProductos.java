package estructuras;

import java.util.ArrayList;
import java.util.List;
import modelo.Producto;

/**
 * Arbol Binario de Busqueda Balanceado AVL (Unidad 4 del Silabo) para indexar
 * los productos de la tienda MASS por codigo y buscar en tiempo O(log n).
 */
public class ArbolAVLProductos {
    // Busqueda, insercion y eliminacion en O(log n) gracias al balanceo por rotaciones.
    private NodoAVL raiz;

    private int altura(NodoAVL n) {
        return (n == null) ? 0 : n.getAltura();
    }

    private int factorEquilibrio(NodoAVL n) {
        return (n == null) ? 0 : altura(n.getIzquierda()) - altura(n.getDerecha());
    }

    private NodoAVL rotacionDerecha(NodoAVL y) {
        NodoAVL x = y.getIzquierda();
        NodoAVL T2 = x.getDerecha();

        x.setDerecha(y);
        y.setIzquierda(T2);

        y.setAltura(Math.max(altura(y.getIzquierda()), altura(y.getDerecha())) + 1);
        x.setAltura(Math.max(altura(x.getIzquierda()), altura(x.getDerecha())) + 1);
        return x;
    }

    private NodoAVL rotacionIzquierda(NodoAVL x) {
        NodoAVL y = x.getDerecha();
        NodoAVL T2 = y.getIzquierda();

        y.setIzquierda(x);
        x.setDerecha(T2);

        x.setAltura(Math.max(altura(x.getIzquierda()), altura(x.getDerecha())) + 1);
        y.setAltura(Math.max(altura(y.getIzquierda()), altura(y.getDerecha())) + 1);
        return y;
    }

    public void insertar(Producto producto) {
        raiz = insertarRec(raiz, producto);
    }

    private NodoAVL insertarRec(NodoAVL nodo, Producto producto) {
        if (nodo == null) return new NodoAVL(producto);

        int cmp = producto.getCodigo().compareToIgnoreCase(nodo.getProducto().getCodigo());
        if (cmp < 0) {
            nodo.setIzquierda(insertarRec(nodo.getIzquierda(), producto));
        } else if (cmp > 0) {
            nodo.setDerecha(insertarRec(nodo.getDerecha(), producto));
        } else {
            nodo.setProducto(producto);
            return nodo;
        }

        nodo.setAltura(1 + Math.max(altura(nodo.getIzquierda()), altura(nodo.getDerecha())));
        int balance = factorEquilibrio(nodo);
        String k = producto.getCodigo();

        if (balance > 1 && k.compareToIgnoreCase(nodo.getIzquierda().getProducto().getCodigo()) < 0) {
            return rotacionDerecha(nodo);
        }
        if (balance < -1 && k.compareToIgnoreCase(nodo.getDerecha().getProducto().getCodigo()) > 0) {
            return rotacionIzquierda(nodo);
        }
        if (balance > 1 && k.compareToIgnoreCase(nodo.getIzquierda().getProducto().getCodigo()) > 0) {
            nodo.setIzquierda(rotacionIzquierda(nodo.getIzquierda()));
            return rotacionDerecha(nodo);
        }
        if (balance < -1 && k.compareToIgnoreCase(nodo.getDerecha().getProducto().getCodigo()) < 0) {
            nodo.setDerecha(rotacionDerecha(nodo.getDerecha()));
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    public Producto buscar(String codigo) {
        NodoAVL actual = raiz;
        while (actual != null) {
            int cmp = codigo.trim().compareToIgnoreCase(actual.getProducto().getCodigo());
            if (cmp == 0) return actual.getProducto();
            actual = (cmp < 0) ? actual.getIzquierda() : actual.getDerecha();
        }
        return null;
    }

    public void eliminar(String codigo) {
        raiz = eliminarRec(raiz, codigo.trim());
    }

    private NodoAVL nodoMinimo(NodoAVL nodo) {
        NodoAVL actual = nodo;
        while (actual.getIzquierda() != null) actual = actual.getIzquierda();
        return actual;
    }

    private NodoAVL eliminarRec(NodoAVL nodo, String codigo) {
        if (nodo == null) return null;

        int cmp = codigo.compareToIgnoreCase(nodo.getProducto().getCodigo());
        if (cmp < 0) {
            nodo.setIzquierda(eliminarRec(nodo.getIzquierda(), codigo));
        } else if (cmp > 0) {
            nodo.setDerecha(eliminarRec(nodo.getDerecha(), codigo));
        } else {
            if ((nodo.getIzquierda() == null) || (nodo.getDerecha() == null)) {
                NodoAVL temp = (nodo.getIzquierda() != null) ? nodo.getIzquierda() : nodo.getDerecha();
                nodo = temp;
            } else {
                NodoAVL temp = nodoMinimo(nodo.getDerecha());
                nodo.setProducto(temp.getProducto());
                nodo.setDerecha(eliminarRec(nodo.getDerecha(), temp.getProducto().getCodigo()));
            }
        }

        if (nodo == null) return null;

        nodo.setAltura(Math.max(altura(nodo.getIzquierda()), altura(nodo.getDerecha())) + 1);
        int balance = factorEquilibrio(nodo);

        if (balance > 1 && factorEquilibrio(nodo.getIzquierda()) >= 0) return rotacionDerecha(nodo);
        if (balance > 1 && factorEquilibrio(nodo.getIzquierda()) < 0) {
            nodo.setIzquierda(rotacionIzquierda(nodo.getIzquierda()));
            return rotacionDerecha(nodo);
        }
        if (balance < -1 && factorEquilibrio(nodo.getDerecha()) <= 0) return rotacionIzquierda(nodo);
        if (balance < -1 && factorEquilibrio(nodo.getDerecha()) > 0) {
            nodo.setDerecha(rotacionDerecha(nodo.getDerecha()));
            return rotacionIzquierda(nodo);
        }
        return nodo;
    }

    public List<Producto> recorridoInOrden() {
        List<Producto> lista = new ArrayList<>();
        inOrdenRec(raiz, lista);
        return lista;
    }

    private void inOrdenRec(NodoAVL nodo, List<Producto> lista) {
        if (nodo != null) {
            inOrdenRec(nodo.getIzquierda(), lista);
            lista.add(nodo.getProducto());
            inOrdenRec(nodo.getDerecha(), lista);
        }
    }

    /** Recorrido Pre-Orden: raiz, izquierda, derecha. */
    public List<Producto> recorridoPreOrden() {
        List<Producto> lista = new ArrayList<>();
        preOrdenRec(raiz, lista);
        return lista;
    }

    private void preOrdenRec(NodoAVL nodo, List<Producto> lista) {
        if (nodo != null) {
            lista.add(nodo.getProducto());
            preOrdenRec(nodo.getIzquierda(), lista);
            preOrdenRec(nodo.getDerecha(), lista);
        }
    }

    /** Recorrido Post-Orden: izquierda, derecha, raiz. */
    public List<Producto> recorridoPostOrden() {
        List<Producto> lista = new ArrayList<>();
        postOrdenRec(raiz, lista);
        return lista;
    }

    private void postOrdenRec(NodoAVL nodo, List<Producto> lista) {
        if (nodo != null) {
            postOrdenRec(nodo.getIzquierda(), lista);
            postOrdenRec(nodo.getDerecha(), lista);
            lista.add(nodo.getProducto());
        }
    }

    public int contarNodos() { return contarRec(raiz); }

    private int contarRec(NodoAVL nodo) {
        return (nodo == null) ? 0 : 1 + contarRec(nodo.getIzquierda()) + contarRec(nodo.getDerecha());
    }

    public Producto getRaiz() { return (raiz == null) ? null : raiz.getProducto(); }

    public int getAltura() { return altura(raiz); }
}
