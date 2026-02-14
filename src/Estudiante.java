public class Estudiante {
    private String id;
    private String nombre;
    private String apellido;

    public Estudiante(String id, String nombre, String apellido) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " " + apellido;
    }
}
