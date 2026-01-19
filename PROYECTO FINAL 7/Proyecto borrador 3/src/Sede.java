import java.util.ArrayList;
import java.util.List;

public class Sede {

    private String codigo;
    private String nombre;
    private List<Paciente> pacientes;
    private List<Medico> medicos;
    private List<Chofer> choferes;
    private List<Habitacion> habitaciones;
    private List<Ambulancia> ambulancias;

    public Sede(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.pacientes = new ArrayList<>();
        this.medicos = new ArrayList<>();
        this.choferes = new ArrayList<>();
        this.habitaciones = new ArrayList<>();
        this.ambulancias = new ArrayList<>();
    }

    // Getters for lists
    public List<Paciente> getPacientes() { return pacientes; }
    public List<Medico> getMedicos() { return medicos; }
    public List<Chofer> getChoferes() { return choferes; }
    public List<Habitacion> getHabitaciones() { return habitaciones; }
    public List<Ambulancia> getAmbulancias() { return ambulancias; }

    // Methods to add items
    public void agregarPaciente(Paciente p) { this.pacientes.add(p); }
    public void agregarMedico(Medico m) { this.medicos.add(m); }
    public void agregarChofer(Chofer c) { this.choferes.add(c); }
    public void agregarHabitacion(Habitacion h) { this.habitaciones.add(h); }
    public void agregarAmbulancia(Ambulancia a) { this.ambulancias.add(a); }


    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return "\n===== SEDE =====" +
                "\nCodigo: " + codigo + "\nNombre: " + nombre;
    }
}
