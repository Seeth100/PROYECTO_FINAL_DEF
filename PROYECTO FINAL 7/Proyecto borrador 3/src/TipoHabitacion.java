public class TipoHabitacion {
    private String nombre;

    public TipoHabitacion(String nombre) {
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
    public static TipoHabitacion[] obtenerLista() {
        return new TipoHabitacion[] {
            new TipoHabitacion("General"),
            new TipoHabitacion("Pediatría"),
            new TipoHabitacion("Cuidados Intensivos"),
            new TipoHabitacion("Urgencias"),
            new TipoHabitacion("Maternidad"),
            new TipoHabitacion("Quirófano")
        };
    }
}
