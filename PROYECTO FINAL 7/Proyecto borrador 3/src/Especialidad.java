public class Especialidad {
    private String nombre;

    public Especialidad(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }

    // Método estático para simular el menú de opciones
    public static Especialidad[] obtenerLista() {
        return new Especialidad[] {
            new Especialidad("Medicina General"),
            new Especialidad("Cardiología"),
            new Especialidad("Pediatría"),
            new Especialidad("Neurología"),
            new Especialidad("Traumatología"),
            new Especialidad("Ginecología"),
            new Especialidad("Oncología"),
            new Especialidad("Urgencias")
        };
    }
}
