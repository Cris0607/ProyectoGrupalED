import java.time.LocalDate;

public class Actividad {
    private String id;
    private String nombre;
    private LocalDate fechaLimite;

    public Actividad(String id, String nombre, LocalDate fechaLimite) {
        this.id = id;
        this.nombre = nombre;
        this.fechaLimite = fechaLimite;
    }

    public String getId() {
        return id;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " (limite: " + fechaLimite + ")";
    }
}
