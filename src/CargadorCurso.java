import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;

public class CargadorCurso {

    public static Curso cargar(String estudiantesFile, String actividadesFile, String entregasFile) throws Exception {
        Curso curso = new Curso();
        cargarEstudiantes(curso, estudiantesFile);
        cargarActividades(curso, actividadesFile);
        cargarEntregas(curso, entregasFile);
        return curso;
    }

    private static void cargarEstudiantes(Curso curso, String path) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] p = line.split(",");
                String id = p[0].trim();
                String nombre = p[1].trim();
                String apellido = p[2].trim();

                curso.getEstudiantesEntregas().addPrincipal(new Estudiante(id, nombre, apellido));
            }
        }
    }

    private static void cargarActividades(Curso curso, String path) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] p = line.split(",");
                String id = p[0].trim();
                String nombre = p[1].trim();
                LocalDate fecha = LocalDate.parse(p[2].trim());
                double total = Double.parseDouble(p[3].trim());

                curso.getActividadesEntregas().addPrincipal(new Actividad(id, nombre, fecha, total));
            }
        }
    }

    private static void cargarEntregas(Curso curso, String path) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] p = line.split(",");
                String estId = p[0].trim();
                String actId = p[1].trim();
                LocalDate envio = LocalDate.parse(p[2].trim());

                Double nota = null;
                String ns = p[3].trim();
                if (!ns.equalsIgnoreCase("NA")) nota = Double.parseDouble(ns);

                Entrega e = new Entrega(estId, actId, envio, nota);

                NodoCompuesto<Estudiante, Entrega> estNode = curso.buscarEstudiantePorId(estId);
                NodoCompuesto<Actividad, Entrega> actNode = curso.buscarActividadPorId(actId);

                if (estNode != null) curso.getEstudiantesEntregas().addToSecondary(estNode, e);
                if (actNode != null) curso.getActividadesEntregas().addToSecondary(actNode, e);
            }
        }
    }
}