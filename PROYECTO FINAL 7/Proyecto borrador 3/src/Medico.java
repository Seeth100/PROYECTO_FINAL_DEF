import java.time.LocalDate;

public class Medico extends Persona {

    private String codigo;
    private Especialidad especialidad;

    public Medico(String codigo, String nombre, LocalDate fechaNacimiento, Especialidad especialidad, Sede sede) {
        super(nombre, fechaNacimiento, sede);
        this.codigo = codigo;
        this.especialidad = especialidad;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    @Override
    public String toString() {
        return "\n===== MEDICO =====" +
                "\nCodigo: " + codigo + super.toString() + "\nEspecialidad: " + especialidad;
    }
}
