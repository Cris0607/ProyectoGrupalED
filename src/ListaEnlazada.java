public class ListaEnlazada<T> {
    private NodoLista<T> head, tail;
    private int size;

    public ListaEnlazada() {
        head = tail = null;
        size = 0;
    }

    public NodoLista<T> getHead() { return head; }
    public int size() { return size; }
    public boolean isEmpty() { return head == null; }

    public void addLast(T data) {
        NodoLista<T> n = new NodoLista<>(data);
        if (isEmpty()) {
            head = tail = n;
        } else {
            tail.setNext(n);
            tail = n;
        }
        size++;
    }

    public T getFirstOrNull() {
        return head == null ? null : head.getData();
    }

    public boolean contains(T x, Igualdad<T> eq) {
        for (NodoLista<T> i = head; i != null; i = i.getNext()) {
            if (eq.iguales(i.getData(), x)) return true;
        }
        return false;
    }

    public ListaEnlazada<T> filter(Criterio<T> c) {
        ListaEnlazada<T> res = new ListaEnlazada<>();
        for (NodoLista<T> i = head; i != null; i = i.getNext()) {
            if (c.cumple(i.getData())) res.addLast(i.getData());
        }
        return res;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        NodoLista<T> i = head;
        while (i != null) {
            sb.append(i.getData());
            if (i.getNext() != null) sb.append(", ");
            i = i.getNext();
        }
        sb.append("]");
        return sb.toString();
    }
}