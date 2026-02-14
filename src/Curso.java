import java.time.LocalDate;

public class Curso {
    private ListaCompuesta<Estudiante, Entrega> estudiantes;
    private ListaCompuesta<Actividad, Entrega> actividades;

    public Curso() {
        estudiantes = new ListaCompuesta<>();
        actividades = new ListaCompuesta<>();
    }

    public ListaCompuesta<Estudiante, Entrega> getEstudiantes() {
        return estudiantes;
    }

    public ListaCompuesta<Actividad, Entrega> getActividades() {
        return actividades;
    }

    public ListaEnlazada<Actividad> actividadesVencidas(final LocalDate hoy) {
        return actividades.filtrarPrincipales(new Criterio<Actividad>() {
            @Override
            public boolean cumple(Actividad a) {
                return a.getFechaLimite().isBefore(hoy);
            }
        });
    }

    public ListaEnlazada<Estudiante> estudiantesConMismaNotaEnDosActividades() {
        ListaEnlazada<Estudiante> res = new ListaEnlazada<>();

        for (NodoCompuesto<Estudiante, Entrega> estNodo = estudiantes.getHead(); estNodo != null; estNodo = estNodo.getNext()) {
            ListaEnlazada<Entrega> entregas = estNodo.getSecundaria();

            boolean encontrado = false;

            for (NodoLista<Entrega> i = entregas.getHead(); i != null && !encontrado; i = i.getNext()) {
                Entrega e1 = i.getData();
                if (e1.getNota() < 0) continue;

                for (NodoLista<Entrega> j = i.getNext(); j != null; j = j.getNext()) {
                    Entrega e2 = j.getData();
                    if (e2.getNota() < 0) continue;

                    boolean distintaActividad = !e1.getActividadId().equals(e2.getActividadId());
                    boolean mismaNota = e1.getNota() == e2.getNota();

                    if (distintaActividad && mismaNota) {
                        res.addLast(estNodo.getPrincipal());
                        encontrado = true;
                        break;
                    }
                }
            }
        }

        return res;
    }
}
