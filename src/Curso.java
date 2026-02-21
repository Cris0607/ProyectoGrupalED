import java.time.LocalDate;

public class Curso {
    private ListaCompuesta<Estudiante, Entrega> estudiantesEntregas;
    private ListaCompuesta<Actividad, Entrega> actividadesEntregas;
    private ListaEnlazada<CalculoAgregado> calculos;

    public Curso() {
        estudiantesEntregas = new ListaCompuesta<>();
        actividadesEntregas = new ListaCompuesta<>();
        calculos = new ListaEnlazada<>();
    }

    public ListaCompuesta<Estudiante, Entrega> getEstudiantesEntregas() { return estudiantesEntregas; }
    public ListaCompuesta<Actividad, Entrega> getActividadesEntregas() { return actividadesEntregas; }
    public ListaEnlazada<CalculoAgregado> getCalculos() { return calculos; }

    public void addCalculo(CalculoAgregado c) {
        calculos.addLast(c);
    }


    //Buscadores
    public NodoCompuesto<Estudiante, Entrega> buscarEstudiantePorId(final String id) {
        return estudiantesEntregas.findPrincipal(new Criterio<Estudiante>() {
            @Override public boolean cumple(Estudiante e) { return e.getId().equals(id); }
        });
    }

    public NodoCompuesto<Actividad, Entrega> buscarActividadPorId(final String id) {
        return actividadesEntregas.findPrincipal(new Criterio<Actividad>() {
            @Override public boolean cumple(Actividad a) { return a.getId().equals(id); }
        });
    }

    public Double obtenerNotaActividad(String estudianteId, String actividadId) {
        NodoCompuesto<Estudiante, Entrega> est = buscarEstudiantePorId(estudianteId);
        if (est == null) return null;

        for (NodoLista<Entrega> i = est.getSecundaria().getHead(); i != null; i = i.getNext()) {
            Entrega e = i.getData();
            if (e.getActividadId().equals(actividadId)) return e.getNota(); // puede ser null
        }
        return null;
    }

    public boolean existeEntregaPara(String estudianteId, String actividadId) {
        NodoCompuesto<Estudiante, Entrega> est = buscarEstudiantePorId(estudianteId);
        if (est == null) return false;
        for (NodoLista<Entrega> i = est.getSecundaria().getHead(); i != null; i = i.getNext()) {
            Entrega e = i.getData();
            if (e.getActividadId().equals(actividadId)) return true;
        }
        return false;
    }


    //Funciones de consultas

    //Actividades que la fecha limite ya se acabo
    public ListaEnlazada<Actividad> actividadesVencidas(final LocalDate hoy) {
        return actividadesEntregas.filterPrincipals(new Criterio<Actividad>() {
            @Override public boolean cumple(Actividad a) { return a.getFechaLimite().isBefore(hoy); }
        });
    }

    //Actividades con entregas incompletas, cuando no cumple el estudiante
    public ListaEnlazada<Actividad> actividadesConEntregasIncompletas() {
        ListaEnlazada<Actividad> res = new ListaEnlazada<>();

        for (NodoCompuesto<Actividad, Entrega> actNode = actividadesEntregas.getHead(); actNode != null; actNode = actNode.getNext()) {
            Actividad act = actNode.getPrincipal();
            boolean incompleta = false;

            for (NodoCompuesto<Estudiante, Entrega> estNode = estudiantesEntregas.getHead(); estNode != null; estNode = estNode.getNext()) {
                if (!existeEntregaPara(estNode.getPrincipal().getId(), act.getId())) {
                    incompleta = true;
                    break;
                }
            }

            if (incompleta) res.addLast(act);
        }

        return res;
    }

    //Actividades donde la entrega calificada es menor a un valor
    public ListaEnlazada<Actividad> actividadesConNotasMenoresA(final double umbral) {
        return actividadesEntregas.filterPrincipalsBySecondary(new Criterio<Entrega>() {
            @Override public boolean cumple(Entrega e) { return e.getNota() != null && e.getNota() < umbral; }
        });
    }

    //Entregas enviadas luego de cierta fecha y SIN calificación
    public ListaEnlazada<Entrega> entregasDespuesYSinCalificar(final LocalDate fecha) {
        ListaEnlazada<Entrega> res = new ListaEnlazada<>();
        for (NodoCompuesto<Actividad, Entrega> actNode = actividadesEntregas.getHead(); actNode != null; actNode = actNode.getNext()) {
            for (NodoLista<Entrega> i = actNode.getSecundaria().getHead(); i != null; i = i.getNext()) {
                Entrega e = i.getData();
                if (e.getFechaEnvio().isAfter(fecha) && !e.estaCalificada()) res.addLast(e);
            }
        }
        return res;
    }

    //Estudiantes con % de entregas es mayor a porcentaje dado (actividades)
    public ListaEnlazada<Estudiante> estudiantesConPorcentajeEntregasMayorA(final double porcentaje) {
        final int totalActividades = actividadesEntregas.size();
        ListaEnlazada<Estudiante> res = new ListaEnlazada<>();
        if (totalActividades == 0) return res;

        for (NodoCompuesto<Estudiante, Entrega> estNode = estudiantesEntregas.getHead(); estNode != null; estNode = estNode.getNext()) {
            int entregadas = contarActividadesDistintas(estNode.getSecundaria());
            double p = (entregadas * 100.0) / totalActividades;
            if (p > porcentaje) res.addLast(estNode.getPrincipal());
        }
        return res;
    }

    //Estudiantes que no hicieron las actividades enviadas y ya expiraron (min 1 actividad vencida sin entrega)
    public ListaEnlazada<Estudiante> estudiantesConActividadVencidaSinEntregar(final LocalDate hoy) {
        ListaEnlazada<Estudiante> res = new ListaEnlazada<>();

        for (NodoCompuesto<Estudiante, Entrega> estNode = estudiantesEntregas.getHead(); estNode != null; estNode = estNode.getNext()) {
            boolean ok = false;
            for (NodoCompuesto<Actividad, Entrega> actNode = actividadesEntregas.getHead(); actNode != null; actNode = actNode.getNext()) {
                Actividad act = actNode.getPrincipal();
                if (act.getFechaLimite().isBefore(hoy) && !existeEntregaPara(estNode.getPrincipal().getId(), act.getId())) {
                    ok = true;
                    break;
                }
            }
            if (ok) res.addLast(estNode.getPrincipal());
        }

        return res;
    }

    //Estudiantes que tienen la misma nota en dos actividades diferentes (solo para calificados)
    public ListaEnlazada<Estudiante> estudiantesMismaNotaEnDosActividades() {
        ListaEnlazada<Estudiante> res = new ListaEnlazada<>();

        for (NodoCompuesto<Estudiante, Entrega> estNode = estudiantesEntregas.getHead(); estNode != null; estNode = estNode.getNext()) {
            ListaEnlazada<Entrega> list = estNode.getSecundaria();
            boolean found = false;

            for (NodoLista<Entrega> i = list.getHead(); i != null && !found; i = i.getNext()) {
                Entrega e1 = i.getData();
                if (!e1.estaCalificada()) continue;

                for (NodoLista<Entrega> j = i.getNext(); j != null; j = j.getNext()) {
                    Entrega e2 = j.getData();
                    if (!e2.estaCalificada()) continue;

                    if (!e1.getActividadId().equals(e2.getActividadId()) && e1.getNota().doubleValue() == e2.getNota().doubleValue()) {
                        res.addLast(estNode.getPrincipal());
                        found = true;
                        break;
                    }
                }
            }
        }

        return res;
    }

    //Calculos que no se pueden ejecutar porque faltan calificaciones (para algún estudiante)
    public ListaEnlazada<CalculoAgregado> calculosNoEjecutables() {
        ListaEnlazada<CalculoAgregado> res = new ListaEnlazada<>();

        for (NodoLista<CalculoAgregado> c = calculos.getHead(); c != null; c = c.getNext()) {
            CalculoAgregado calc = c.getData();
            String postfix = calc.toPostfix();

            boolean ok = true;
            for (NodoCompuesto<Estudiante, Entrega> estNode = estudiantesEntregas.getHead(); estNode != null; estNode = estNode.getNext()) {
                Double v = calc.evaluarParaEstudiante(postfix, this, estNode.getPrincipal().getId());
                if (v == null) { ok = false; break; }
            }
            if (!ok) res.addLast(calc);
        }
        return res;
    }

    //Calculos que involucren una actividad dada
    public ListaEnlazada<CalculoAgregado> calculosQueInvolucranActividad(final String actividadId) {
        return calculos.filter(new Criterio<CalculoAgregado>() {
            @Override public boolean cumple(CalculoAgregado c) { return c.involucraActividad(actividadId); }
        });
    }


    //Reporte (selección de actividades y cálculos)
    public String generarReporte(ListaEnlazada<String> actividadesSeleccionadas, ListaEnlazada<String> calculosSeleccionados) {
        StringBuilder sb = new StringBuilder();

        sb.append("Reporte\n");
        sb.append("Actividades: ").append(actividadesSeleccionadas).append("\n");
        sb.append("Calculos: ").append(calculosSeleccionados).append("\n\n");

        for (NodoCompuesto<Estudiante, Entrega> estNode = estudiantesEntregas.getHead(); estNode != null; estNode = estNode.getNext()) {
            Estudiante est = estNode.getPrincipal();
            sb.append(est).append("\n");

            for (NodoLista<String> a = actividadesSeleccionadas.getHead(); a != null; a = a.getNext()) {
                String actId = a.getData();
                Double n = obtenerNotaActividad(est.getId(), actId);
                sb.append("  ").append(actId).append(": ").append(n == null ? "NA" : n).append("\n");
            }

            for (NodoLista<String> csel = calculosSeleccionados.getHead(); csel != null; csel = csel.getNext()) {
                String calcId = csel.getData();
                CalculoAgregado calc = buscarCalculoPorId(calcId);
                if (calc == null) {
                    sb.append("  ").append(calcId).append(": ").append("No existe\n");
                } else {
                    String postfix = calc.toPostfix();
                    Double v = calc.evaluarParaEstudiante(postfix, this, est.getId());
                    sb.append("  ").append(calc.getNombre()).append(": ").append(v == null ? "No ejecutable" : v).append("\n");
                }
            }

            sb.append("\n");
        }

        return sb.toString();
    }

    private CalculoAgregado buscarCalculoPorId(String id) {
        for (NodoLista<CalculoAgregado> i = calculos.getHead(); i != null; i = i.getNext()) {
            if (i.getData().getId().equals(id)) return i.getData();
        }
        return null;
    }

    private int contarActividadesDistintas(ListaEnlazada<Entrega> entregas) {
        //cuenta actividadId distintos sin usar estructuras prohibidas
        ListaEnlazada<String> vistos = new ListaEnlazada<>();
        Igualdad<String> eq = new Igualdad<String>() {
            @Override public boolean iguales(String a, String b) { return a.equals(b); }
        };

        for (NodoLista<Entrega> i = entregas.getHead(); i != null; i = i.getNext()) {
            String id = i.getData().getActividadId();
            if (!vistos.contains(id, eq)) vistos.addLast(id);
        }
        return vistos.size();
    }


    public void reemplazarNotasPorMes(int mes, double notaActual, double notaNueva) {
        for (NodoCompuesto<Actividad, Entrega> a = actividadesEntregas.getHead(); a != null; a = a.getNext()) {
            Actividad act = a.getPrincipal();
            if (act.getFechaLimite().getMonthValue() == mes) {
                for (NodoLista<Entrega> e = a.getSecundaria().getHead(); e != null; e = e.getNext()) {
                    Entrega ent = e.getData();
                    if (ent.getNota() != null && Double.compare(ent.getNota(), notaActual) == 0) {
                        ent.setNota(notaNueva);
                    }
                }
            }
        }
    }
}