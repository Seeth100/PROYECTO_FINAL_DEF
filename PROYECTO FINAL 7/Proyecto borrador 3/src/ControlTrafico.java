import java.util.List;

public class ControlTrafico {

    private Sede sede;

    public ControlTrafico(Sede sede) {
        this.sede = sede;
    }

    public void registrarSalidaAmbulancia(String placa) {
        Ambulancia a = buscarAmbulanciaPorPlaca(placa);
        if (a == null) throw new IllegalArgumentException("Ambulancia no encontrada.");
        if (a.getChoferAsignado() == null) throw new IllegalArgumentException("La ambulancia no tiene chofer asignado.");
        
        if (!a.getEstado().equalsIgnoreCase("Disponible")) {
            throw new IllegalArgumentException("La ambulancia no está disponible para salir (Estado: " + a.getEstado() + ").");
        }

        a.setEstado("Ocupada");
    }

    public void registrarLlegadaAmbulancia(String placa, double km) {
        Ambulancia a = buscarAmbulanciaPorPlaca(placa);
        if (a == null) throw new IllegalArgumentException("Ambulancia no encontrada.");
        
        if (!a.getEstado().equalsIgnoreCase("Ocupada") && !a.getEstado().equalsIgnoreCase("En Ruta")) {
            throw new IllegalArgumentException("La ambulancia no está registrada como 'Ocupada' o 'En Ruta'.");
        }
        
        if (km < 0) throw new IllegalArgumentException("Kilómetros inválidos.");

        a.registrarKilometros(km);
        a.setEstado("Disponible");
    }

    public void asignarChoferAAmbulancia(String placa, String idChofer) {
        Ambulancia a = buscarAmbulanciaPorPlaca(placa);
        if (a == null) throw new IllegalArgumentException("Ambulancia no encontrada.");
        
        if (!a.getEstado().equalsIgnoreCase("Disponible")) {
             throw new IllegalArgumentException("No se puede asignar chofer. La ambulancia no está disponible (Estado: " + a.getEstado() + ").");
        }

        Chofer ch = buscarChoferPorId(idChofer);
        if (ch == null) throw new IllegalArgumentException("Chofer no encontrado.");

        // Verificar si el chofer ya maneja OTRA ambulancia
        for (Ambulancia amb : sede.getAmbulancias()) {
            if (amb.getChoferAsignado() != null && amb.getChoferAsignado().getIdentificador().equals(idChofer)) {
                if (amb.getPlaca().equalsIgnoreCase(placa)) {
                    throw new IllegalArgumentException("El chofer ya está asignado a esta misma ambulancia.");
                } else {
                    throw new IllegalArgumentException("El chofer ya está conduciendo la ambulancia placa: " + amb.getPlaca());
                }
            }
        }

        a.asignarChofer(ch);
    }

    private Ambulancia buscarAmbulanciaPorPlaca(String placa) {
        for (Ambulancia a : sede.getAmbulancias()) if (a.getPlaca().equalsIgnoreCase(placa)) return a;
        return null;
    }

    private Chofer buscarChoferPorId(String id) {
        for (Chofer c : sede.getChoferes()) if (c.getIdentificador().equalsIgnoreCase(id)) return c;
        return null;
    }
}
