import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws Exception {

        Path estudiantes = Path.of("estudiantes.csv");
        Path actividades = Path.of("actividades.csv");
        Path entregas = Path.of("entregas.csv");

        Files.writeString(estudiantes,
                "E1,Ana,Perez\n" +
                        "E2,Luis,Gomez\n" +
                        "E3,Sofia,Ramos\n"
        );

        Files.writeString(actividades,
                "A1,Tarea 1,2024-01-10\n" +
                        "A2,Examen 1,2026-12-01\n" +
                        "A3,Proyecto,2024-05-01\n"
        );

        Files.writeString(entregas,
                "E1,A1,2024-01-09,80\n" +
                        "E1,A3,2024-04-30,80\n" +   // misma nota (80) en A1 y A3 -> E1 debe salir en consulta 2
                        "E2,A1,2024-01-10,50\n" +
                        "E2,A2,2026-11-30,-1\n" +   // sin calificar
                        "E3,A2,2026-11-29,100\n"
        );

        Curso curso = CargadorCurso.cargarCurso("estudiantes.csv", "actividades.csv", "entregas.csv");

        System.out.println("=== ListaCompuesta Estudiantes -> Entregas ===");
        System.out.println(curso.getEstudiantes());

        System.out.println("=== ListaCompuesta Actividades -> Entregas ===");
        System.out.println(curso.getActividades());

        System.out.println("=== Consulta 1: Actividades vencidas (hoy=2025-01-01) ===");
        System.out.println(curso.actividadesVencidas(LocalDate.of(2025, 1, 1)));

        System.out.println("=== Consulta 2: Estudiantes con misma nota en dos actividades diferentes ===");
        System.out.println(curso.estudiantesConMismaNotaEnDosActividades());
    }
}
