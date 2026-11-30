package estructuras;

import java.util.ArrayList;
import java.util.List;

/**
 * Pila Dinamica LIFO mediante nodos enlazados (Unidad 3 del Silabo).
 */
public class PilaDinamica<T> {
    private NodoSimple<T> cima;
    private int tamanio;

    public PilaDinamica() {
        this.cima = null;
        this.tamanio = 0;
    }

    public void push(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    public T pop() {
        if (estaVacia()) return null;
        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    /** Consulta la cima sin desapilar. */
    public T peek() {
        return estaVacia() ? null : cima.getDato();
    }

    public boolean estaVacia() { return cima == null; }
    public int getTamanio() { return tamanio; }

    public List<T> listarElementos() {
        List<T> lista = new ArrayList<>();
        NodoSimple<T> actual = cima;
        while (actual != null) {
            lista.add(actual.getDato());
            actual = actual.getSiguiente();
        }
        return lista;
    }
}
