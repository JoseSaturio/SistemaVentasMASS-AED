package estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Lista Doblemente Enlazada (Unidad 2 del Silabo) para recorrido bidireccional
 * de clientes frecuentes e historial de ventas de la tienda MASS.
 */
public class ListaDoblementeEnlazada<T> {
    private NodoDoble<T> cabeza;
    private NodoDoble<T> cola;
    private int tamanio;

    public ListaDoblementeEnlazada() {
        this.cabeza = null;
        this.cola = null;
        this.tamanio = 0;
    }

    /** Insercion al final en O(1) gracias al puntero cola. */
    public void insertarAlFinal(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);
        if (cabeza == null) {
            cabeza = cola = nuevo;
        } else {
            cola.setSiguiente(nuevo);
            nuevo.setAnterior(cola);
            cola = nuevo;
        }
        tamanio++;
    }

    /** Busqueda secuencial desde la cabeza. */
    public T buscar(Predicate<T> condicion) {
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            if (condicion.test(actual.getDato())) return actual.getDato();
            actual = actual.getSiguiente();
        }
        return null;
    }

    /** Eliminacion: reenlaza anterior y siguiente del nodo encontrado. */
    public boolean eliminar(Predicate<T> condicion) {
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            if (condicion.test(actual.getDato())) {
                if (actual.getAnterior() != null) actual.getAnterior().setSiguiente(actual.getSiguiente());
                else cabeza = actual.getSiguiente();
                if (actual.getSiguiente() != null) actual.getSiguiente().setAnterior(actual.getAnterior());
                else cola = actual.getAnterior();
                tamanio--;
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    public List<T> recorrerAdelante() {
        List<T> lista = new ArrayList<>();
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            lista.add(actual.getDato());
            actual = actual.getSiguiente();
        }
        return lista;
    }

    public List<T> recorrerAtras() {
        List<T> lista = new ArrayList<>();
        NodoDoble<T> actual = cola;
        while (actual != null) {
            lista.add(actual.getDato());
            actual = actual.getAnterior();
        }
        return lista;
    }

    public int getTamanio() { return tamanio; }
    public boolean estaVacia() { return cabeza == null; }
}
