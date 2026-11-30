package estructuras;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Lista Enlazada Simple (Unidad 2 del Silabo) para gestionar los items de una venta.
 * Operaciones: insercion (inicio/final), eliminacion, recorrido, busqueda y ordenamiento.
 */
public class ListaEnlazadaSimple<T> {
    private NodoSimple<T> cabeza;
    private int tamanio;

    public ListaEnlazadaSimple() {
        this.cabeza = null;
        this.tamanio = 0;
    }

    /** Insercion al inicio: O(1). */
    public void insertarAlInicio(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        nuevo.setSiguiente(cabeza);
        cabeza = nuevo;
        tamanio++;
    }

    /** Insercion al final: O(n), recorre hasta el ultimo nodo. */
    public void insertarAlFinal(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            NodoSimple<T> actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevo);
        }
        tamanio++;
    }

    /** Busqueda secuencial: retorna el primer dato que cumple la condicion o null. */
    public T buscar(Predicate<T> condicion) {
        NodoSimple<T> actual = cabeza;
        while (actual != null) {
            if (condicion.test(actual.getDato())) return actual.getDato();
            actual = actual.getSiguiente();
        }
        return null;
    }

    /** Eliminacion por posicion (0..n-1). Reenlaza el nodo anterior con el siguiente. */
    public T eliminarEnPosicion(int pos) {
        if (pos < 0 || pos >= tamanio) return null;
        T dato;
        if (pos == 0) {
            dato = cabeza.getDato();
            cabeza = cabeza.getSiguiente();
        } else {
            NodoSimple<T> anterior = cabeza;
            for (int i = 0; i < pos - 1; i++) anterior = anterior.getSiguiente();
            NodoSimple<T> objetivo = anterior.getSiguiente();
            dato = objetivo.getDato();
            anterior.setSiguiente(objetivo.getSiguiente());
        }
        tamanio--;
        return dato;
    }

    /** Eliminacion del primer dato que cumple la condicion. */
    public boolean eliminar(Predicate<T> condicion) {
        NodoSimple<T> anterior = null;
        NodoSimple<T> actual = cabeza;
        while (actual != null) {
            if (condicion.test(actual.getDato())) {
                if (anterior == null) cabeza = actual.getSiguiente();
                else anterior.setSiguiente(actual.getSiguiente());
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    /** Ordenamiento por insercion sobre los nodos (intercambia datos). O(n^2). */
    public void ordenar(Comparator<T> comparador) {
        if (cabeza == null) return;
        for (NodoSimple<T> i = cabeza.getSiguiente(); i != null; i = i.getSiguiente()) {
            for (NodoSimple<T> j = cabeza; j != i; j = j.getSiguiente()) {
                if (comparador.compare(i.getDato(), j.getDato()) < 0) {
                    T aux = i.getDato();
                    i.setDato(j.getDato());
                    j.setDato(aux);
                }
            }
        }
    }

    public NodoSimple<T> getCabeza() { return cabeza; }
    public int getTamanio() { return tamanio; }
    public boolean estaVacia() { return cabeza == null; }

    public void limpiar() {
        cabeza = null;
        tamanio = 0;
    }

    /** Recorrido completo de la lista. */
    public List<T> aLista() {
        List<T> lista = new ArrayList<>();
        NodoSimple<T> actual = cabeza;
        while (actual != null) {
            lista.add(actual.getDato());
            actual = actual.getSiguiente();
        }
        return lista;
    }
}
