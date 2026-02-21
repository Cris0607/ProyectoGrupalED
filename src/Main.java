import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;

public class Main {
    public static void main(String[] args) throws Exception {

        Path est = Path.of("estudiantes.csv");
        Path act = Path.of("actividades.csv");
        Path ent = Path.of("entregas.csv");

        Files.writeString(est,
                "E1,Ana,Perez\n" +
                        "E2,Luis,Gomez\n" +
                        "E3,Sofia,Ramos\n"
        );

        Files.writeString(act,
                "A1,Tarea 1,2024-01-10,100\n" +
                        "A2,Examen 1,2026-12-01,100\n" +
                        "A3,Proyecto,2024-05-01,100\n"
        );

        Files.writeString(ent,
                "E1,A1,2024-01-09,80\n" +
                        "E1,A3,2024-04-30,80\n" +
                        "E2,A1,2024-01-10,50\n" +
                        "E2,A2,2026-11-30,NA\n" +
                        "E3,A2,2026-11-29,100\n"
        );

        Curso curso = CargadorCurso.cargar("estudiantes.csv", "actividades.csv", "entregas.csv");

        System.out.println("Estudiantes -> Entregas");
        System.out.println(curso.getEstudiantesEntregas());

        System.out.println("Actividades -> Entregas");
        System.out.println(curso.getActividadesEntregas());


        //Parte 1


        Comparator<Estudiante> compEst = new Comparator<Estudiante>() {
            @Override
            public int compare(Estudiante e1, Estudiante e2) {
                return e1.getId().compareTo(e2.getId());
            }
        };

        curso.getEstudiantesEntregas()
                .reemplazarEnSecundariaSiPrincipalMenor(
                        new Estudiante("E3", "", ""),
                        new Entrega("E1","A1",LocalDate.now(),80.0),
                        new Entrega("E1","A1",LocalDate.now(),0.0),
                        compEst
                );

        System.out.println("Sustentacion Parte 1:");
        System.out.println(curso.getEstudiantesEntregas());



        //Parte 2
        curso.reemplazarNotasPorMes(1, 50, 70);

        System.out.println("Sustentacion Parte 2:");
        System.out.println(curso.getActividadesEntregas());



        curso.addCalculo(new CalculoAgregado("C1", "Promedio A1+A3", "( A1 + A3 ) / 2"));

        System.out.println("Consulta: Actividades vencidas (hoy=2025-01-01)");
        System.out.println(curso.actividadesVencidas(LocalDate.of(2025, 1, 1)));

        System.out.println("Consulta: Estudiantes misma nota en 2 actividades");
        System.out.println(curso.estudiantesMismaNotaEnDosActividades());

        System.out.println("Consulta: Actividades con entregas incompletas");
        System.out.println(curso.actividadesConEntregasIncompletas());

        System.out.println("Consulta: Actividades con notas menores a 60");
        System.out.println(curso.actividadesConNotasMenoresA(60));

        System.out.println("Consulta: Entregas después de 2026-11-01 y sin calificar");
        System.out.println(curso.entregasDespuesYSinCalificar(LocalDate.of(2026, 11, 1)));

        System.out.println("Consulta: Estudiantes con % entregas > 50");
        System.out.println(curso.estudiantesConPorcentajeEntregasMayorA(50));

        System.out.println("Consulta: Estudiantes con actividad vencida sin entregar (hoy=2025-01-01)");
        System.out.println(curso.estudiantesConActividadVencidaSinEntregar(LocalDate.of(2025, 1, 1)));

        System.out.println("Consulta: Cálculos no ejecutables (por faltantes)");
        System.out.println(curso.calculosNoEjecutables());

        System.out.println("Consulta: Cálculos que involucran A1");
        System.out.println(curso.calculosQueInvolucranActividad("A1"));

        ListaEnlazada<String> actsSel = new ListaEnlazada<>();
        actsSel.addLast("A1");
        actsSel.addLast("A3");

        ListaEnlazada<String> calsSel = new ListaEnlazada<>();
        calsSel.addLast("C1");

        System.out.println("Reporte (A1,A3 + C1)");
        System.out.println(curso.generarReporte(actsSel, calsSel));
    }
}