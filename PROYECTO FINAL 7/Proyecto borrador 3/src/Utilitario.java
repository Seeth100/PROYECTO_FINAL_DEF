import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Utilitario {

    private List<Sede> sedes;

    public Utilitario() {
        sedes = new ArrayList<>();
    }

    private boolean esValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    // ================= GESTION DE SEDES =================
    public Sede crearSede(String codigo, String nombre) {
        if (!esValido(codigo) || !esValido(nombre)) throw new IllegalArgumentException("Código y nombre obligatorios.");
        if (buscarSedePorCodigo(codigo) != null) throw new IllegalArgumentException("Ya existe sede con código: " + codigo);
        Sede s = new Sede(codigo, nombre);
        sedes.add(s);
        return s;
    }

    public Sede buscarSedePorCodigo(String codigo) {
        for (Sede s : sedes) if (s.getCodigo().equalsIgnoreCase(codigo)) return s;
        return null;
    }

    public Sede obtenerSedePorNumero(int numeroOpcion) {
        if (numeroOpcion < 1 || numeroOpcion > sedes.size()) return null;
        return sedes.get(numeroOpcion - 1);
    }

    // ================= GESTION DE PERSONAS =================
    public Paciente crearPaciente(String cedula, String nombre, LocalDate fechaNac, String telefono,
                                  boolean tieneSeguro, String codigoMedico, Sede sede) {
        if (!validarCedula(cedula)) throw new IllegalArgumentException("Cédula inválida (solo dígitos, 6-12 caracteres).");
        if (!esValido(nombre)) throw new IllegalArgumentException("Nombre obligatorio.");
        if (fechaNac == null) throw new IllegalArgumentException("Fecha nacimiento obligatoria.");
        if (fechaNac.isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        if (!esValido(telefono)) throw new IllegalArgumentException("Teléfono obligatorio.");
        
        if (buscarPacientePorCedula(cedula, sede) != null) throw new IllegalArgumentException("Paciente ya registrado en esta sede.");
        
        Medico medico = buscarMedicoPorCodigo(codigoMedico, sede);
        if (medico == null) throw new IllegalArgumentException("El médico asignado no existe.");

        Paciente p = new Paciente(cedula, nombre, fechaNac, telefono, tieneSeguro, medico, sede);
        
        // Agregar registro inicial a la historia clínica
        p.getHistoriaClinica().agregarObservacion("Paciente registrado. Asignado a Dr/a. " + medico.getNombre());
        
        sede.agregarPaciente(p);
        return p;
    }

    public Medico crearMedico(String codigo, String nombre, LocalDate fechaNac, Especialidad especialidad, Sede sede) {
        if (!esValido(codigo) || !esValido(nombre)) throw new IllegalArgumentException("Datos incompletos: Código y Nombre son obligatorios.");
        if (fechaNac == null) throw new IllegalArgumentException("Fecha de nacimiento obligatoria.");
        if (fechaNac.isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        if (especialidad == null) throw new IllegalArgumentException("Especialidad obligatoria.");

        if (buscarMedicoPorCodigo(codigo, sede) != null) throw new IllegalArgumentException("Código de médico duplicado.");
        Medico m = new Medico(codigo, nombre, fechaNac, especialidad, sede);
        sede.agregarMedico(m);
        return m;
    }

    public Chofer crearChofer(String identificador, String nombre, LocalDate fechaNac, String horario, Sede sede) {
        if (!esValido(identificador) || !esValido(nombre)) throw new IllegalArgumentException("Datos incompletos: ID y Nombre son obligatorios.");
        if (fechaNac == null) throw new IllegalArgumentException("Fecha de nacimiento obligatoria.");
        if (fechaNac.isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        if (!esValido(horario)) throw new IllegalArgumentException("Horario obligatorio.");

        if (buscarChoferPorId(identificador, sede) != null) throw new IllegalArgumentException("ID de chofer duplicado.");
        Chofer c = new Chofer(identificador, nombre, fechaNac, horario, sede);
        sede.agregarChofer(c);
        return c;
    }

    public Paciente buscarPacientePorCedula(String cedula, Sede sede) {
        for (Paciente p : sede.getPacientes()) if (p.getCedula().equals(cedula)) return p;
        return null;
    }
    
    public Medico buscarMedicoPorCodigo(String codigo, Sede sede) {
        for (Medico m : sede.getMedicos()) if (m.getCodigo().equalsIgnoreCase(codigo)) return m;
        return null;
    }

    public Chofer buscarChoferPorId(String id, Sede sede) {
        for (Chofer c : sede.getChoferes()) if (c.getIdentificador().equalsIgnoreCase(id)) return c;
        return null;
    }

    // ================= GESTION DE HABITACIONES =================
    public Habitacion crearHabitacion(int numero, TipoHabitacion tipo, Sede sede) {
        if (numero <= 0) throw new IllegalArgumentException("Número de habitación inválido.");
        if (tipo == null) throw new IllegalArgumentException("Tipo obligatorio.");
        if (buscarHabitacionPorNumero(numero, sede) != null) throw new IllegalArgumentException("Habitación " + numero + " ya existe.");

        Habitacion h = new Habitacion(numero, tipo);
        sede.agregarHabitacion(h);
        return h;
    }

    public Habitacion buscarHabitacionPorNumero(int numero, Sede sede) {
        for (Habitacion h : sede.getHabitaciones()) if (h.getNumero() == numero) return h;
        return null;
    }

    public void ocuparHabitacion(int numero, Paciente paciente, Sede sede) {
        if (paciente == null) throw new IllegalArgumentException("Paciente inválido.");
        
        Habitacion h = buscarHabitacionPorNumero(numero, sede);
        if (h == null) throw new IllegalArgumentException("La habitación " + numero + " no existe.");
        if (h.isOcupada()) throw new IllegalArgumentException("La habitación " + numero + " ya está ocupada.");
        
        // VALIDACION 1 A 1: Verificar si el paciente ya está en OTRA habitación
        for (Habitacion hab : sede.getHabitaciones()) {
            if (hab.isOcupada() && hab.getPacienteActual() != null) {
                if (hab.getPacienteActual().getCedula().equals(paciente.getCedula())) {
                    throw new IllegalArgumentException("El paciente " + paciente.getNombre() + " ya está hospitalizado en la habitación " + hab.getNumero());
                }
            }
        }

        h.ocupar(paciente);
        paciente.getHistoriaClinica().agregarObservacion("Ingreso a hospitalización. Habitación: " + numero + " (" + h.getTipo() + ")");
    }

    public void liberarHabitacion(int numero, Sede sede) {
        Habitacion h = buscarHabitacionPorNumero(numero, sede);
        if (h == null) throw new IllegalArgumentException("La habitación " + numero + " no existe.");
        if (!h.isOcupada()) throw new IllegalArgumentException("La habitación " + numero + " ya está libre.");
        
        if (h.getPacienteActual() != null) {
            h.getPacienteActual().getHistoriaClinica().agregarObservacion("Alta de hospitalización. Liberación de habitación " + numero);
        }
        h.liberar();
    }
    
    public void darAltaPorMedico(String codigoMedico, String cedulaPaciente, Sede sede) {
        Medico m = buscarMedicoPorCodigo(codigoMedico, sede);
        if (m == null) throw new IllegalArgumentException("Médico no encontrado.");
        
        Paciente p = buscarPacientePorCedula(cedulaPaciente, sede);
        if (p == null) throw new IllegalArgumentException("Paciente no encontrado.");
        
        // Verificar si es el médico asignado (opcional, pero recomendado)
        if (!p.getMedicoAsignado().getCodigo().equals(codigoMedico)) {
            // Podríamos lanzar excepción o solo advertencia. Lo dejamos pasar pero anotamos en historia.
            p.getHistoriaClinica().agregarObservacion("Alta procesada por Dr/a. " + m.getNombre() + " (No es su médico tratante principal).");
        } else {
            p.getHistoriaClinica().agregarObservacion("Alta médica autorizada por su médico tratante.");
        }
        
        // Buscar habitación del paciente
        Habitacion habPaciente = null;
        for (Habitacion h : sede.getHabitaciones()) {
            if (h.isOcupada() && h.getPacienteActual() != null && h.getPacienteActual().getCedula().equals(cedulaPaciente)) {
                habPaciente = h;
                break;
            }
        }
        
        if (habPaciente == null) throw new IllegalArgumentException("El paciente no está hospitalizado.");
        
        habPaciente.liberar();
    }
    
    public void transferirPaciente(String cedulaPaciente, int numHabitacionDestino, Sede sede) {
        Paciente p = buscarPacientePorCedula(cedulaPaciente, sede);
        if (p == null) throw new IllegalArgumentException("Paciente no encontrado.");
        
        // Buscar habitación actual
        Habitacion habOrigen = null;
        for (Habitacion h : sede.getHabitaciones()) {
            if (h.isOcupada() && h.getPacienteActual() != null && h.getPacienteActual().getCedula().equals(cedulaPaciente)) {
                habOrigen = h;
                break;
            }
        }
        
        if (habOrigen == null) throw new IllegalArgumentException("El paciente no está hospitalizado actualmente.");
        
        Habitacion habDestino = buscarHabitacionPorNumero(numHabitacionDestino, sede);
        if (habDestino == null) throw new IllegalArgumentException("Habitación destino no existe.");
        if (habDestino.isOcupada()) throw new IllegalArgumentException("Habitación destino ocupada.");
        
        // Transferencia
        habOrigen.liberar();
        habDestino.ocupar(p);
        
        p.getHistoriaClinica().agregarObservacion("Transferencia interna: De Hab. " + habOrigen.getNumero() + " (" + habOrigen.getTipo() + ") a Hab. " + habDestino.getNumero() + " (" + habDestino.getTipo() + ")");
    }

    public void actualizarHistorialPaciente(String codigoMedico, String cedulaPaciente, String detalle, boolean esTratamiento, Sede sede) {
        Medico m = buscarMedicoPorCodigo(codigoMedico, sede);
        if (m == null) throw new IllegalArgumentException("Médico no encontrado.");

        Paciente p = buscarPacientePorCedula(cedulaPaciente, sede);
        if (p == null) throw new IllegalArgumentException("Paciente no encontrado.");

        String prefijo = "Dr/a. " + m.getNombre() + ": ";
        if (esTratamiento) {
            p.getHistoriaClinica().agregarTratamiento(prefijo + detalle);
        } else {
            p.getHistoriaClinica().agregarObservacion(prefijo + detalle);
        }
    }

    // ================= GESTION DE AMBULANCIAS (Delegado a ControlTrafico) =================
    public void crearAmbulancia(String placa, String modelo, Sede sede) {
        if (!esValido(placa)) throw new IllegalArgumentException("Placa obligatoria.");
        if (!esValido(modelo)) throw new IllegalArgumentException("Modelo obligatorio.");
        
        if (buscarAmbulanciaPorPlaca(placa, sede) != null) throw new IllegalArgumentException("Placa duplicada.");
        
        // Se crea automáticamente como "Disponible"
        Ambulancia a = new Ambulancia(placa, modelo, "Disponible");
        sede.agregarAmbulancia(a);
    }

    public void actualizarEstadoAmbulancia(String placa, String nuevoEstado, Sede sede) {
        Ambulancia a = buscarAmbulanciaPorPlaca(placa, sede);
        if (a == null) throw new IllegalArgumentException("Ambulancia no encontrada.");
        if (!esValido(nuevoEstado)) throw new IllegalArgumentException("Estado inválido.");
        
        a.setEstado(nuevoEstado);
    }

    public Ambulancia buscarAmbulanciaPorPlaca(String placa, Sede sede) {
        for (Ambulancia a : sede.getAmbulancias()) if (a.getPlaca().equalsIgnoreCase(placa)) return a;
        return null;
    }
    
    public void asignarChoferAAmbulancia(String placa, String idChofer, Sede sede) {
        new ControlTrafico(sede).asignarChoferAAmbulancia(placa, idChofer);
    }

    public void registrarSalidaAmbulancia(String placa, Sede sede) {
        new ControlTrafico(sede).registrarSalidaAmbulancia(placa);
    }

    public void registrarLlegadaAmbulancia(String placa, double km, Sede sede) {
        new ControlTrafico(sede).registrarLlegadaAmbulancia(placa, km);
    }

    // ================= REPORTES =================
    public String obtenerResumenGeneral() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== RESUMEN GENERAL DEL HOSPITAL =====\n");
        for (Sede s : sedes) {
            sb.append("\nSEDE: ").append(s.getNombre()).append(" (").append(s.getCodigo()).append(")\n");
            sb.append("  > Pacientes: ").append(s.getPacientes().size()).append("\n");
            sb.append("  > Médicos: ").append(s.getMedicos().size()).append("\n");
            sb.append("  > Choferes: ").append(s.getChoferes().size()).append("\n");
            sb.append("  > Habitaciones: ").append(s.getHabitaciones().size()).append("\n");
            sb.append("  > Ambulancias: ").append(s.getAmbulancias().size()).append("\n");
            sb.append("----------------------------------------\n");
        }
        return sb.toString();
    }

    // ================= UTILIDADES =================
    public boolean validarCedula(String cedula) {
         if (cedula == null) return false;
         String trimmed = cedula.trim();
         if (trimmed.length() < 6 || trimmed.length() > 12) return false;
         for (char c : trimmed.toCharArray()) if (!Character.isDigit(c)) return false;
         return true;
     }

     public LocalDate parsearFecha(String fechaStr) {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return LocalDate.parse(fechaStr, fmt);
        } catch (Exception e) {
            return null;
        }
    }
}