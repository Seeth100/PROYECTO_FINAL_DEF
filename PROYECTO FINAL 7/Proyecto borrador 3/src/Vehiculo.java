public class Vehiculo {

    protected String placa;
    protected String modelo;
    protected String estado; // disponible, en ruta, mantenimiento

    public Vehiculo(String placa, String modelo, String estado) {
        this.placa = placa;
        this.modelo = modelo;
        this.estado = estado;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public String getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return "\nPlaca: " + placa + "\nModelo: " + modelo + "\nEstado: " + estado;
    }
}
