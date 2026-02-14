public class ListaEnlazada<T> {
    private NodoLista<T> head, tail;
    private int size;

    public ListaEnlazada() {
        head = tail = null;
        size = 0;
    }

    public NodoLista<T> getHead() {
        return head;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public void addLast(T data) {
        NodoLista<T> nuevo = new NodoLista<>(data);
        if (isEmpty()) {
            head = tail = nuevo;
        } else {
            tail.setNext(nuevo);
            tail = nuevo;
        }
        size++;
    }

    public void addLastNode(NodoLista<T> nodo) {
        if (nodo == null) return;
        nodo.setNext(null);
        if (isEmpty()) {
            head = tail = nodo;
        } else {
            tail.setNext(nodo);
            tail = nodo;
        }
        size++;
    }

    public T getFirstOrNull() {
        return head == null ? null : head.getData();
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
