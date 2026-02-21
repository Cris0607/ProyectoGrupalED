import java.time.LocalDate;

public class Entrega {
    private String estudianteId;
    private String actividadId;
    private LocalDate fechaEnvio;
    private Double nota; // null = sin calificar

    public Entrega(String estudianteId, String actividadId, LocalDate fechaEnvio, Double nota) {
        this.estudianteId = estudianteId;
        this.actividadId = actividadId;
        this.fechaEnvio = fechaEnvio;
        this.nota = nota;
    }

    public String getEstudianteId() { return estudianteId; }
    public String getActividadId() { return actividadId; }
    public LocalDate getFechaEnvio() { return fechaEnvio; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }

    public boolean estaCalificada() { return nota != null; }

    @Override
    public String toString() {
        return "(" + estudianteId + "," + actividadId + ",envio:" + fechaEnvio + ",nota:" + (nota==null?"NA":nota) + ")";
    }
}