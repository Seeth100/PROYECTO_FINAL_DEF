import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

public class Persona {

    protected String nombre;
    protected LocalDate fechaNacimiento;
    protected Sede sede;

    public Persona(String nombre, LocalDate fechaNacimiento, Sede sede) {
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
        this.sede = sede;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public int getEdad() {
        if (fechaNacimiento == null) return 0;
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public Sede getSede() {
        return sede;
    }

    public void setSede(Sede sede) {
        this.sede = sede;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fechaNacStr = (fechaNacimiento != null) ? fechaNacimiento.format(fmt) : "N/A";
        return "\nNombre: " + nombre + "\nFecha Nacimiento: " + fechaNacStr + " (Edad: " + getEdad() + ")" + "\nSede: " + (sede != null ? sede.getNombre() : "No asignada");
    }
}
