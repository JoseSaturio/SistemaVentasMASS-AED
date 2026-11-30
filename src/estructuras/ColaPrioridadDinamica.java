package estructuras;

import java.util.ArrayList;
import java.util.List;

/**
 * Cola Dinamica con Prioridad (Unidad 3 del Silabo) para la atencion y entrega
 * de ventas en la tienda MASS (prioridad 1 antes que prioridad 2).
 */
public class ColaPrioridadDinamica<T extends Comparable<T>> {
    private NodoSimple<T> frente;
    private int tamanio;

    public ColaPrioridadDinamica() {
        this.frente = null;
        this.tamanio = 0;
    }

    public void enqueue(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (frente == null || dato.compareTo(frente.getDato()) < 0) {
            nuevo.setSiguiente(frente);
            frente = nuevo;
        } else {
            NodoSimple<T> actual = frente;
            while (actual.getSiguiente() != null && actual.getSiguiente().getDato().compareTo(dato) <= 0) {
                actual = actual.getSiguiente();
            }
            nuevo.setSiguiente(actual.getSiguiente());
            actual.setSiguiente(nuevo);
        }
        tamanio++;
    }

    public T dequeue() {
        if (estaVacia()) return null;
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        tamanio--;
        return dato;
    }

    public boolean estaVacia() { return frente == null; }
    public int getTamanio() { return tamanio; }

    public List<T> listarCola() {
        List<T> lista = new ArrayList<>();
        NodoSimple<T> actual = frente;
        while (actual != null) {
            lista.add(actual.getDato());
            actual = actual.getSiguiente();
        }
        return lista;
    }
}
