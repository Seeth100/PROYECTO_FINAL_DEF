import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HistoriaClinica {
    private static int contador = 1;
    private int numeroHistoria;
    private List<String> observaciones;
    private List<String> tratamientos;

    public HistoriaClinica() {
        this.numeroHistoria = contador++;
        this.observaciones = new ArrayList<>();
        this.tratamientos = new ArrayList<>();
    }

    public void agregarObservacion(String observacion) {
        observaciones.add(LocalDate.now() + ": " + observacion);
    }

    public void agregarTratamiento(String tratamiento) {
        tratamientos.add(LocalDate.now() + ": " + tratamiento);
    }

    public int getNumeroHistoria() {
        return numeroHistoria;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- HISTORIA CLÍNICA #").append(numeroHistoria).append(" ---\n");
        sb.append("Observaciones:\n");
        if (observaciones.isEmpty()) sb.append("  (Sin registros)\n");
        else for (String obs : observaciones) sb.append("  - ").append(obs).append("\n");
        
        sb.append("Tratamientos:\n");
        if (tratamientos.isEmpty()) sb.append("  (Sin registros)\n");
        else for (String trat : tratamientos) sb.append("  - ").append(trat).append("\n");
        
        return sb.toString();
    }
}
