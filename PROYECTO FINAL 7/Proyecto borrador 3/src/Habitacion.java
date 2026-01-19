import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class Habitacion {

    private int numero;
    private TipoHabitacion tipo;
    private boolean ocupada;
    private Paciente pacienteActual;
    private LocalDate fechaOcupacion;
    private LocalDate fechaLiberacion;

    public Habitacion(int numero, TipoHabitacion tipo) {
        this.numero = numero;
        this.tipo = tipo;
        this.ocupada = false;
        this.pacienteActual = null;
        this.fechaOcupacion = null;
        this.fechaLiberacion = null;
    }

    public int getNumero() {
        return numero;
    }

    public TipoHabitacion getTipo() {
        return tipo;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    public Paciente getPacienteActual() {
        return pacienteActual;
    }

    public LocalDate getFechaOcupacion() {
        return fechaOcupacion;
    }

    public LocalDate getFechaLiberacion() {
        return fechaLiberacion;
    }

    public void ocupar(Paciente paciente) {
        this.ocupada = true;
        this.pacienteActual = paciente;
        this.fechaOcupacion = LocalDate.now();
        this.fechaLiberacion = null;
    }

    public void liberar() {
        this.ocupada = false;
        this.fechaLiberacion = LocalDate.now();
        this.pacienteActual = null;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Locale spanishLocale = new Locale("es", "ES");
        
        String estado = ocupada ? "OCUPADA" : "DISPONIBLE";
        String infoPaciente = ocupada && pacienteActual != null
                ? pacienteActual.toString()
                : "\nSin paciente asignado";
        String fechas = "";
        if (fechaOcupacion != null) {
            String diaInicio = fechaOcupacion.getDayOfWeek().getDisplayName(TextStyle.FULL, spanishLocale);
            fechas += "\nFecha ingreso: " + fechaOcupacion.format(fmt) + " (" + diaInicio + ")";
        }
        if (fechaLiberacion != null && !ocupada) {
             String diaFin = fechaLiberacion.getDayOfWeek().getDisplayName(TextStyle.FULL, spanishLocale);
             fechas += "\nUltima salida: " + fechaLiberacion.format(fmt) + " (" + diaFin + ")";
        }
        
        return "\n===== HABITACION =====" +
                "\nNumero: " + numero + "\nTipo: " + tipo +
                "\nEstado: " + estado +
                fechas +
                infoPaciente;
    }
}
