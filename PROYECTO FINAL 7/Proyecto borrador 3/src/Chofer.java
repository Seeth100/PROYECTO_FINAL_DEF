import java.time.LocalDate;

public class Chofer extends Persona {

    private String identificador;
    private String horario;

    public Chofer(String identificador, String nombre, LocalDate fechaNacimiento, String horario, Sede sede) {
        super(nombre, fechaNacimiento, sede);
        this.identificador = identificador;
        this.horario = horario;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getHorario() {
        return horario;
    }

    @Override
    public String toString() {
        return "\n===== CHOFER =====" + "\nID: " + identificador + super.toString() +
                "\nHorario: " + horario;
    }
}
