package estructuras;

import modelo.Producto;

public class NodoAVL {
    private Producto producto;
    private NodoAVL izquierda;
    private NodoAVL derecha;
    private int altura;

    public NodoAVL(Producto producto) {
        this.producto = producto;
        this.altura = 1;
    }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public NodoAVL getIzquierda() { return izquierda; }
    public void setIzquierda(NodoAVL izquierda) { this.izquierda = izquierda; }

    public NodoAVL getDerecha() { return derecha; }
    public void setDerecha(NodoAVL derecha) { this.derecha = derecha; }

    public int getAltura() { return altura; }
    public void setAltura(int altura) { this.altura = altura; }
}
