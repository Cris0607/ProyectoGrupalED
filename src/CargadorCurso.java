import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;

public class CargadorCurso {

    public static Curso cargarCurso(String archivoEstudiantes, String archivoActividades, String archivoEntregas) throws Exception {
        Curso curso = new Curso();

        cargarEstudiantes(curso, archivoEstudiantes);
        cargarActividades(curso, archivoActividades);
        cargarEntregas(curso, archivoEntregas);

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

                curso.getEstudiantes().addPrincipal(new Estudiante(id, nombre, apellido));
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

                curso.getActividades().addPrincipal(new Actividad(id, nombre, fecha));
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
                int nota = Integer.parseInt(p[3].trim());

                Entrega e = new Entrega(estId, actId, envio, nota);

                NodoCompuesto<Estudiante, Entrega> estNodo =
                        curso.getEstudiantes().buscarPrincipal(new Criterio<Estudiante>() {
                            @Override
                            public boolean cumple(Estudiante x) {
                                return x.getId().equals(estId);
                            }
                        });

                NodoCompuesto<Actividad, Entrega> actNodo =
                        curso.getActividades().buscarPrincipal(new Criterio<Actividad>() {
                            @Override
                            public boolean cumple(Actividad x) {
                                return x.getId().equals(actId);
                            }
                        });

                if (estNodo != null) curso.getEstudiantes().addToSecondary(estNodo, e);
                if (actNodo != null) curso.getActividades().addToSecondary(actNodo, e);
            }
        }
    }
}
