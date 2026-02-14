public class ListaCompuesta<P, S> {
    private NodoCompuesto<P, S> head, tail;
    private int size;

    public ListaCompuesta() {
        head = tail = null;
        size = 0;
    }

    public NodoCompuesto<P, S> getHead() {
        return head;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public NodoCompuesto<P, S> addPrincipal(P p) {
        NodoCompuesto<P, S> nuevo = new NodoCompuesto<>(p);
        if (isEmpty()) {
            head = tail = nuevo;
        } else {
            tail.setNext(nuevo);
            tail = nuevo;
        }
        size++;
        return nuevo;
    }

    public void addToSecondary(NodoCompuesto<P, S> nodo, S s) {
        if (nodo == null) return;
        nodo.getSecundaria().addLast(s);
    }

    public NodoCompuesto<P, S> buscarPrincipal(Criterio<P> criterio) {
        for (NodoCompuesto<P, S> i = head; i != null; i = i.getNext()) {
            if (criterio.cumple(i.getPrincipal())) return i;
        }
        return null;
    }

    public ListaEnlazada<P> filtrarPrincipales(Criterio<P> criterio) {
        ListaEnlazada<P> res = new ListaEnlazada<>();
        for (NodoCompuesto<P, S> i = head; i != null; i = i.getNext()) {
            if (criterio.cumple(i.getPrincipal())) {
                res.addLast(i.getPrincipal());
            }
        }
        return res;
    }

    public ListaEnlazada<P> filtrarPrincipalesPorSecundaria(Criterio<S> criterioSecundaria) {
        ListaEnlazada<P> res = new ListaEnlazada<>();
        for (NodoCompuesto<P, S> i = head; i != null; i = i.getNext()) {
            boolean cumple = false;
            for (NodoLista<S> j = i.getSecundaria().getHead(); j != null; j = j.getNext()) {
                if (criterioSecundaria.cumple(j.getData())) {
                    cumple = true;
                    break;
                }
            }
            if (cumple) res.addLast(i.getPrincipal());
        }
        return res;
    }

    public ListaEnlazada<S> unionSecundariasSinRepetidos(NodoCompuesto<P, S> a, NodoCompuesto<P, S> b, CriterioIgualdad<S> eq) {
        ListaEnlazada<S> res = new ListaEnlazada<>();
        if (a != null) agregarSinRepetir(res, a.getSecundaria(), eq);
        if (b != null) agregarSinRepetir(res, b.getSecundaria(), eq);
        return res;
    }

    public ListaEnlazada<S> interseccionSecundarias(NodoCompuesto<P, S> a, NodoCompuesto<P, S> b, CriterioIgualdad<S> eq) {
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

    private void agregarSinRepetir(ListaEnlazada<S> destino, ListaEnlazada<S> origen, CriterioIgualdad<S> eq) {
        for (NodoLista<S> i = origen.getHead(); i != null; i = i.getNext()) {
            if (!contiene(destino, i.getData(), eq)) {
                destino.addLast(i.getData());
            }
        }
    }

    private boolean contiene(ListaEnlazada<S> lista, S x, CriterioIgualdad<S> eq) {
        for (NodoLista<S> i = lista.getHead(); i != null; i = i.getNext()) {
            if (eq.iguales(i.getData(), x)) return true;
        }
        return false;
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
