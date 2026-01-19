import java.time.LocalDate;

public class Paciente extends Persona {

    private String cedula;
    private String telefono;
    private boolean tieneSeguro;
    private Medico medicoAsignado;
    private HistoriaClinica historiaClinica;

    public Paciente(String cedula, String nombre, LocalDate fechaNacimiento, String telefono,
                    boolean tieneSeguro, Medico medicoAsignado, Sede sede) {
        super(nombre, fechaNacimiento, sede);
        this.cedula = cedula;
        this.telefono = telefono;
        this.tieneSeguro = tieneSeguro;
        this.medicoAsignado = medicoAsignado;
        this.historiaClinica = new HistoriaClinica();
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setTieneSeguro(boolean tieneSeguro) {
        this.tieneSeguro = tieneSeguro;
    }
    
    public void setMedicoAsignado(Medico medicoAsignado) {
        this.medicoAsignado = medicoAsignado;
    }

    public String getCedula() {
        return cedula;
    }

    public String getTelefono() {
        return telefono;
    }

    public boolean isTieneSeguro() {
        return tieneSeguro;
    }
    
    public Medico getMedicoAsignado() {
        return medicoAsignado;
    }
    
    public HistoriaClinica getHistoriaClinica() {
        return historiaClinica;
    }

    @Override
    public String toString() {
        String medInfo = (medicoAsignado != null) ? medicoAsignado.getNombre() + " (" + medicoAsignado.getEspecialidad() + ")" : "Sin asignar";
        return "\n===== PACIENTE =====" +
                "\nCedula: " + cedula + super.toString() + "\nTelefono: " + telefono +
                "\nTiene seguro: " + (tieneSeguro ? "SI" : "NO") +
                "\nMédico Tratante: " + medInfo +
                historiaClinica.toString();
    }
}
