public class Ambulancia extends Vehiculo {

    private Chofer choferAsignado;
    private double kilometrosRecorridos;

    public Ambulancia(String placa, String modelo, String estado) {
        super(placa, modelo, estado);
        this.choferAsignado = null;
        this.kilometrosRecorridos = 0.0;
    }

    public void asignarChofer(Chofer chofer) {
        this.choferAsignado = chofer;
    }

    public void registrarKilometros(double km) {
        kilometrosRecorridos += km;
    }

    public Chofer getChoferAsignado() {
        return choferAsignado;
    }

    public double getKilometrosRecorridos() {
        return kilometrosRecorridos;
    }

    @Override
    public String toString() {
        String infoChofer = choferAsignado != null ? choferAsignado.toString() : "\nChofer: No asignado";
        return "\n===== AMBULANCIA =====" +
                super.toString() + "\nKilometros recorridos: " + kilometrosRecorridos +
                infoChofer;
    }
}
