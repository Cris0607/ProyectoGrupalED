import java.time.LocalDate;

public class Actividad {
    private String id;
    private String nombre;
    private LocalDate fechaLimite;
    private double total; // escala: sobre cuánto vale

    public Actividad(String id, String nombre, LocalDate fechaLimite, double total) {
        this.id = id;
        this.nombre = nombre;
        this.fechaLimite = fechaLimite;
        this.total = total;
    }

    public String getId() { return id; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public double getTotal() { return total; }

    @Override
    public String toString() {
        return id + " - " + nombre + " (limite: " + fechaLimite + ", total:" + total + ")";
    }
}