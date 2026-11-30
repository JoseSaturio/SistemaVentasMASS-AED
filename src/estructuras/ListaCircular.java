package estructuras;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista Circular Simple (Unidad 2 del Silabo). El ultimo nodo apunta a la cabeza.
 * En la tienda MASS se usa para asignar las ventas a las cajas en turno rotativo
 * (Caja 1 -> Caja 2 -> Caja 3 -> Caja 1 ...).
 */
public class ListaCircular<T> {
    private NodoSimple<T> ultimo;   // ultimo.siguiente == primero
    private NodoSimple<T> actual;   // puntero de turno
    private int tamanio;

    public void insertar(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (ultimo == null) {
            nuevo.setSiguiente(nuevo);
        } else {
            nuevo.setSiguiente(ultimo.getSiguiente());
            ultimo.setSiguiente(nuevo);
        }
        ultimo = nuevo;
        tamanio++;
    }

    /** Devuelve el elemento en turno y avanza el puntero de forma circular. */
    public T siguienteTurno() {
        if (ultimo == null) return null;
        actual = (actual == null) ? ultimo.getSiguiente() : actual.getSiguiente();
        return actual.getDato();
    }

    /** Recorrido de una vuelta completa empezando por el primero. */
    public List<T> recorrer() {
        List<T> lista = new ArrayList<>();
        if (ultimo == null) return lista;
        NodoSimple<T> nodo = ultimo.getSiguiente();
        do {
            lista.add(nodo.getDato());
            nodo = nodo.getSiguiente();
        } while (nodo != ultimo.getSiguiente());
        return lista;
    }

    public int getTamanio() { return tamanio; }
}
