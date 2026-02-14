public class NodoCompuesto<P, S> {
    private P principal;
    private ListaEnlazada<S> secundaria;
    private NodoCompuesto<P, S> next;

    public NodoCompuesto(P principal) {
        this.principal = principal;
        this.secundaria = new ListaEnlazada<>();
        this.next = null;
    }

    public P getPrincipal() {
        return principal;
    }

    public ListaEnlazada<S> getSecundaria() {
        return secundaria;
    }

    public NodoCompuesto<P, S> getNext() {
        return next;
    }

    public void setNext(NodoCompuesto<P, S> next) {
        this.next = next;
    }
}
