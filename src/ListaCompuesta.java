import java.util.Comparator;

public class ListaCompuesta<P, S> {
    private NodoCompuesto<P, S> head, tail;
    private int size;

    public ListaCompuesta() {
        head = tail = null;
        size = 0;
    }

    public NodoCompuesto<P, S> getHead() { return head; }
    public int size() { return size; }
    public boolean isEmpty() { return head == null; }

    public NodoCompuesto<P, S> addPrincipal(P p) {
        NodoCompuesto<P, S> n = new NodoCompuesto<>(p);
        if (isEmpty()) {
            head = tail = n;
        } else {
            tail.setNext(n);
            tail = n;
        }
        size++;
        return n;
    }

    public void addToSecondary(NodoCompuesto<P, S> nodo, S s) {
        if (nodo == null) return;
        nodo.getSecundaria().addLast(s);
    }

    public NodoCompuesto<P, S> findPrincipal(Criterio<P> criterio) {
        for (NodoCompuesto<P, S> i = head; i != null; i = i.getNext()) {
            if (criterio.cumple(i.getPrincipal())) return i;
        }
        return null;
    }

    public ListaEnlazada<P> filterPrincipals(Criterio<P> criterio) {
        ListaEnlazada<P> res = new ListaEnlazada<>();
        for (NodoCompuesto<P, S> i = head; i != null; i = i.getNext()) {
            if (criterio.cumple(i.getPrincipal())) res.addLast(i.getPrincipal());
        }
        return res;
    }

    public ListaEnlazada<P> filterPrincipalsBySecondary(Criterio<S> criterioSec) {
        ListaEnlazada<P> res = new ListaEnlazada<>();
        for (NodoCompuesto<P, S> i = head; i != null; i = i.getNext()) {
            boolean ok = false;
            for (NodoLista<S> j = i.getSecundaria().getHead(); j != null; j = j.getNext()) {
                if (criterioSec.cumple(j.getData())) { ok = true; break; }
            }
            if (ok) res.addLast(i.getPrincipal());
        }
        return res;
    }

    public ListaEnlazada<S> unionSecondaryNoDup(NodoCompuesto<P, S> a, NodoCompuesto<P, S> b, Igualdad<S> eq) {
        ListaEnlazada<S> res = new ListaEnlazada<>();
        if (a != null) agregarSinRepetir(res, a.getSecundaria(), eq);
        if (b != null) agregarSinRepetir(res, b.getSecundaria(), eq);
        return res;
    }

    public ListaEnlazada<S> intersectionSecondary(NodoCompuesto<P, S> a, NodoCompuesto<P, S> b, Igualdad<S> eq) {
        ListaEnlazada<S> res = new ListaEnlazada<>();
        if (a == null || b == null) return res;

        for (NodoLista<S> i = a.getSecundaria().getHead(); i != null; i = i.getNext()) {
            S x = i.getData();
            if (contiene(b.getSecundaria(), x, eq) && !contiene(res, x, eq)) {
                res.addLast(x);
            }
        }
        return res;
    }

    private void agregarSinRepetir(ListaEnlazada<S> destino, ListaEnlazada<S> origen, Igualdad<S> eq) {
        for (NodoLista<S> i = origen.getHead(); i != null; i = i.getNext()) {
            if (!contiene(destino, i.getData(), eq)) destino.addLast(i.getData());
        }
    }

    private boolean contiene(ListaEnlazada<S> lista, S x, Igualdad<S> eq) {
        for (NodoLista<S> i = lista.getHead(); i != null; i = i.getNext()) {
            if (eq.iguales(i.getData(), x)) return true;
        }
        return false;
    }

    public void reemplazarEnSecundariaSiPrincipalMenor(P a, S b, S c, Comparator<P> comp) {
        for (NodoCompuesto<P, S> i = this.head; i != null; i = i.getNext()) {
            if (comp.compare(i.getPrincipal(), a) < 0) {
                for (NodoLista<S> j = i.getSecundaria().getHead(); j != null; j = j.getNext()) {
                    S dato = j.getData();
                    if (dato == null ? b == null : dato.equals(b)) {
                        j.setData(c);
                    }
                }
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (NodoCompuesto<P, S> i = head; i != null; i = i.getNext()) {
            sb.append(i.getPrincipal()).append(" -> ").append(i.getSecundaria()).append("\n");
        }
        return sb.toString();
    }
}