import java.time.LocalDate;
import java.util.Scanner;

public class MainHospital {

    public static void main(String[] args) {
        Utilitario util = new Utilitario();
        Scanner scanner = new Scanner(System.in);
        int opcion = 0;

        util.crearSede("UIO-01", "Quito Norte");
        util.crearSede("GYE-01", "Guayaquil Centro");

        do {
            System.out.println("\n===== SISTEMA HOSPITALARIO =====");
            System.out.println("1. Gestion de pacientes y atencion medica");
            System.out.println("2. Gestion de ambulancias y traslados");
            System.out.println("3. Administracion");
            System.out.println("4. Salir del sistema");
            System.out.print("Elija una opcion: ");
            
            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException nfe) {
                System.out.println("Error: Debe ingresar un numero entero para la opcion.");
                opcion = 0;
            }

            switch (opcion) {
                case 1:
                    moduloPacientes(util, scanner);
                    break;
                case 2:
                    moduloAmbulancias(util, scanner);
                    break;
                case 3:
                    moduloAdministracion(util, scanner);
                    break;
                case 4:
                    System.out.println("Cerrando el sistema... Gracias por usar el software del hospital.");
                    break;
                default:
                    if (opcion != 0) System.out.println("Opcion no valida. Intente nuevamente.");
            }
        } while (opcion != 4);

        scanner.close();
    }

    private static Sede seleccionarSede(Utilitario util, Scanner scanner) {
        System.out.println(util.obtenerResumenGeneral()); 
        
        System.out.print("Seleccione la sede (numero, 1 para la primera): ");
        try {
            int opcionSede = Integer.parseInt(scanner.nextLine());
            Sede sede = util.obtenerSedePorNumero(opcionSede);
            if (sede == null) {
                throw new IllegalArgumentException("El numero de sede seleccionado no existe.");
            }
            return sede;
        } catch (NumberFormatException nfe) {
            System.out.println("Error: El formato del numero de sede es incorrecto.");
        } catch (IllegalArgumentException iae) {
            System.out.println("Error de seleccion: " + iae.getMessage());
        } catch (Exception e) {
            System.out.println("Ocurrio un error inesperado al seleccionar la sede.");
        }
        return null;
    }


    private static void moduloPacientes(Utilitario util, Scanner scanner) {
        Sede sedeSeleccionada = seleccionarSede(util, scanner);
        if (sedeSeleccionada == null) return;

        int op = 0;
        do {
            System.out.println("\n===== MODULO PACIENTES Y ATENCION (Sede: " + sedeSeleccionada.getNombre() + ") =====");
            System.out.println("1. Ingresar nuevo paciente (Requiere medico)");
            System.out.println("2. Incorporar medico al staff");
            System.out.println("3. Crear / configurar habitacion");
            System.out.println("4. Hospitalizar paciente en una habitacion");
            System.out.println("5. Dar de alta a paciente (liberar habitacion)");
            System.out.println("6. Ver listado de pacientes");
            System.out.println("7. Ver listado de medicos");
            System.out.println("8. Ver habitaciones registradas");
            System.out.println("9. Transferir paciente de habitacion");
            System.out.println("10. Volver al menu principal");
            System.out.print("Elija una opcion: ");
            
            try {
                op = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException nfe) {
                System.out.println("Error: La opcion debe ser numerica.");
                op = 0;
            }

            switch (op) {
                case 1:
                    System.out.println("\n--- Ingreso de paciente ---");
                    try {
                        String cedula = "";
                        while (true) {
                            System.out.print("Cedula: ");
                            cedula = scanner.nextLine();
                            if (util.validarCedula(cedula)) {
                                if (util.buscarPacientePorCedula(cedula, sedeSeleccionada) != null) {
                                    System.out.println("Error: Ya existe un paciente registrado con esta cedula en la sede.");
                                } else {
                                    break;
                                }
                            } else {
                                System.out.println("Cedula invalida. Intente nuevamente.");
                            }
                        }
                        
                        System.out.print("Nombre: ");
                        String nombre = scanner.nextLine();
                        
                        LocalDate fechaNac = null;
                        while (fechaNac == null) {
                            System.out.print("Fecha de nacimiento (dd/mm/aaaa): ");
                            String fechaStr = scanner.nextLine();
                            fechaNac = util.parsearFecha(fechaStr);
                            if (fechaNac == null) {
                                System.out.println("Formato de fecha incorrecto. Use dd/mm/aaaa.");
                            }
                        }

                        System.out.print("Telefono: ");
                        String telefono = scanner.nextLine();
                        
                        System.out.print("Codigo del medico tratante: ");
                        String codMed = scanner.nextLine();
                        
                        Boolean tieneSeguro = null;
                        while (tieneSeguro == null) {
                            System.out.print("Tiene seguro medico? (si/no): ");
                            String respuesta = scanner.nextLine().trim().toLowerCase();
                            if (respuesta.equals("si") || respuesta.equals("s") || respuesta.equals("sí")) {
                                tieneSeguro = Boolean.TRUE;
                            } else if (respuesta.equals("no") || respuesta.equals("n")) {
                                tieneSeguro = Boolean.FALSE;
                            } else {
                                System.out.println("Respuesta no valida. Escriba 'si' o 'no'.");
                            }
                        }
                        util.crearPaciente(cedula, nombre, fechaNac, telefono, tieneSeguro, codMed, sedeSeleccionada);
                        System.out.println("Paciente registrado correctamente.");
                    } catch (Exception e) {
                        System.out.println("Error al registrar paciente: " + e.getMessage());
                    }
                    break;

                case 2:
                    System.out.println("\n--- Registro de medico ---");
                    try {
                        System.out.print("Codigo del medico: ");
                        String codMed = scanner.nextLine();
                        System.out.print("Nombre: ");
                        String nomMed = scanner.nextLine();
                        
                        LocalDate fechaNacMed = null;
                        while (fechaNacMed == null) {
                            System.out.print("Fecha de nacimiento (dd/mm/aaaa): ");
                            String fechaStr = scanner.nextLine();
                            fechaNacMed = util.parsearFecha(fechaStr);
                            if (fechaNacMed == null) {
                                System.out.println("Formato de fecha incorrecto. Use dd/mm/aaaa.");
                            }
                        }

                        System.out.println("Seleccione Especialidad:");
                        Especialidad[] especialidades = Especialidad.obtenerLista();
                        for(int i = 0; i < especialidades.length; i++) {
                            System.out.println((i+1) + ". " + especialidades[i]);
                        }
                        System.out.print("Opcion: ");
                        int opEsp = Integer.parseInt(scanner.nextLine());
                        Especialidad esp = especialidades[opEsp-1];
                        
                        util.crearMedico(codMed, nomMed, fechaNacMed, esp, sedeSeleccionada);
                        System.out.println("Medico registrado correctamente.");
                    } catch (Exception e) {
                        System.out.println("Error al registrar medico: " + e.getMessage());
                    }
                    break;

                case 3:
                    System.out.println("\n--- Configuracion de habitacion ---");
                    try {
                        System.out.print("Numero de habitacion: ");
                        int numHab = Integer.parseInt(scanner.nextLine());
                        
                        System.out.println("Seleccione el area:");
                        TipoHabitacion[] tipos = TipoHabitacion.obtenerLista();
                        for(int j = 0; j < tipos.length; j++) {
                            System.out.println((j+1) + ". " + tipos[j]);
                        }
                        System.out.print("Opcion: ");
                        int opTipo = Integer.parseInt(scanner.nextLine());
                        TipoHabitacion tipo = tipos[opTipo-1];
                        
                        util.crearHabitacion(numHab, tipo, sedeSeleccionada);
                        System.out.println("Habitacion creada correctamente.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 4:
                    System.out.println("\n--- Hospitalizacion de paciente ---");
                    try {
                        System.out.print("Cedula del paciente: ");
                        String cedPac = scanner.nextLine();
                        Paciente p = util.buscarPacientePorCedula(cedPac, sedeSeleccionada);
                        
                        if (p == null) {
                            throw new NullPointerException("No se encontro paciente con esa cedula.");
                        }
                        
                        System.out.print("Numero de habitacion a ocupar: ");
                        int numHabOcupar = Integer.parseInt(scanner.nextLine());
                        
                        util.ocuparHabitacion(numHabOcupar, p, sedeSeleccionada);
                        System.out.println("Paciente hospitalizado correctamente.");
                        
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 5:
                    System.out.println("\n--- Alta de paciente ---");
                    try {
                        System.out.println("1. Alta por numero de habitacion");
                        System.out.println("2. Alta por medico (requiere cedula paciente)");
                        System.out.print("Opcion: ");
                        String opAlta = scanner.nextLine();
                        
                        if (opAlta.equals("1")) {
                            System.out.print("Numero de habitacion a liberar: ");
                            int numHabLib = Integer.parseInt(scanner.nextLine());
                            util.liberarHabitacion(numHabLib, sedeSeleccionada);
                            System.out.println("Habitacion liberada correctamente.");
                        } else if (opAlta.equals("2")) {
                            System.out.print("Codigo del medico que da el alta: ");
                            String codMed = scanner.nextLine();
                            System.out.print("Cedula del paciente: ");
                            String cedPac = scanner.nextLine();
                            util.darAltaPorMedico(codMed, cedPac, sedeSeleccionada);
                            System.out.println("Paciente dado de alta por el medico.");
                        } else {
                            System.out.println("Opcion invalida.");
                        }
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 6:
                    // Listar Pacientes
                    if (sedeSeleccionada.getPacientes().isEmpty()) System.out.println("No hay pacientes.");
                    for (Paciente p : sedeSeleccionada.getPacientes()) System.out.println(p);
                    break;

                case 7:
                    // Listar Medicos
                    if (sedeSeleccionada.getMedicos().isEmpty()) System.out.println("No hay medicos.");
                    for (Medico m : sedeSeleccionada.getMedicos()) System.out.println(m);
                    break;

                case 8:
                    // Listar Habitaciones
                    if (sedeSeleccionada.getHabitaciones().isEmpty()) System.out.println("No hay habitaciones.");
                    for (Habitacion h : sedeSeleccionada.getHabitaciones()) System.out.println(h);
                    break;
                    
                case 9:
                    System.out.println("\n--- Transferencia de paciente ---");
                    try {
                        System.out.print("Cedula del paciente: ");
                        String cedT = scanner.nextLine();
                        System.out.print("Numero de habitacion destino: ");
                        int numHabDest = Integer.parseInt(scanner.nextLine());
                        util.transferirPaciente(cedT, numHabDest, sedeSeleccionada);
                        System.out.println("Paciente transferido exitosamente.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 10:
                    System.out.println("Regresando al menu principal...");
                    break;

                default:
                    if (op != 0) System.out.println("Opcion no valida. Intente nuevamente.");
            }
        } while (op != 10);
    }

    private static void moduloAmbulancias(Utilitario util, Scanner scanner) {
        Sede sedeSeleccionada = seleccionarSede(util, scanner);
        if (sedeSeleccionada == null) return;

        int op = 0;
        do {
            System.out.println("\n===== MODULO AMBULANCIAS (Sede: " + sedeSeleccionada.getNombre() + ") =====");
            System.out.println("1. Registrar nuevo chofer");
            System.out.println("2. Incorporar ambulancia a la flota");
            System.out.println("3. Vincular chofer a una ambulancia");
            System.out.println("4. Registrar servicio de traslado (salida)");
            System.out.println("5. Confirmar retorno de ambulancia");
            System.out.println("6. Ver choferes registrados");
            System.out.println("7. Ver ambulancias registradas");
            System.out.println("8. Volver al menu principal");
            System.out.print("Elija una opcion: ");
            
            try {
                op = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException nfe) {
                System.out.println("Error: Ingrese un numero valido.");
                op = 0;
            }

            switch (op) {
                case 1:
                    System.out.println("\n--- Alta de chofer ---");
                    try {
                        System.out.print("Identificador del chofer: ");
                        String idCh = scanner.nextLine();
                        System.out.print("Nombre: ");
                        String nomCh = scanner.nextLine();
                        
                        LocalDate fechaNacCh = null;
                        while (fechaNacCh == null) {
                            System.out.print("Fecha de nacimiento (dd/mm/aaaa): ");
                            String fechaStr = scanner.nextLine();
                            fechaNacCh = util.parsearFecha(fechaStr);
                            if (fechaNacCh == null) {
                                System.out.println("Formato de fecha incorrecto. Use dd/mm/aaaa.");
                            }
                        }

                        System.out.print("Horario (por ejemplo 08:00-16:00): ");
                        String horario = scanner.nextLine();
                        util.crearChofer(idCh, nomCh, fechaNacCh, horario, sedeSeleccionada);
                        System.out.println("Chofer registrado.");
                    } catch (Exception e) {
                        System.out.println("Error al crear chofer: " + e.getMessage());
                    }
                    break;

                case 2:
                    System.out.println("\n--- Alta de ambulancia ---");
                    try {
                        System.out.print("Placa de la ambulancia: ");
                        String placa = scanner.nextLine();
                        System.out.print("Modelo: ");
                        String modelo = scanner.nextLine();
                        
                        // Se elimina la solicitud de estado, se crea como Disponible por defecto
                        util.crearAmbulancia(placa, modelo, sedeSeleccionada);
                        System.out.println("Ambulancia registrada (Estado: Disponible).");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 3:
                    System.out.println("\n--- Asignacion de chofer ---");
                    try {
                        System.out.print("Placa de la ambulancia: ");
                        String placaAsig = scanner.nextLine();
                        System.out.print("Identificador del chofer: ");
                        String idChofer = scanner.nextLine();
                        util.asignarChoferAAmbulancia(placaAsig, idChofer, sedeSeleccionada);
                        System.out.println("Chofer asignado.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 4:
                    System.out.println("\n--- Registro de servicio de emergencia (SALIDA) ---");
                    try {
                        System.out.print("Placa de la ambulancia: ");
                        String placaSal = scanner.nextLine();
                        
                        util.registrarSalidaAmbulancia(placaSal, sedeSeleccionada);
                        System.out.println("Salida registrada. Ambulancia marcada como OCUPADA.");
                    } catch (IllegalArgumentException iae) {
                        System.out.println("Error logico: " + iae.getMessage());
                    }
                    break;

                case 5:
                    System.out.println("\n--- Retorno de ambulancia (LLEGADA) ---");
                    try {
                        System.out.print("Placa de la ambulancia: ");
                        String placaLleg = scanner.nextLine();
                        
                        System.out.print("Kilometros recorridos en el servicio: ");
                        double km = Double.parseDouble(scanner.nextLine());

                        util.registrarLlegadaAmbulancia(placaLleg, km, sedeSeleccionada);
                        System.out.println("Llegada registrada. Kilometraje actualizado.");
                    } catch (NumberFormatException nfe) {
                        System.out.println("Error: El valor de kilometros debe ser numerico.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 6:
                    // Listar Choferes
                    if (sedeSeleccionada.getChoferes().isEmpty()) System.out.println("No hay choferes.");
                    for (Chofer c : sedeSeleccionada.getChoferes()) System.out.println(c);
                    break;

                case 7:
                    // Listar Ambulancias
                    if (sedeSeleccionada.getAmbulancias().isEmpty()) System.out.println("No hay ambulancias.");
                    for (Ambulancia a : sedeSeleccionada.getAmbulancias()) System.out.println(a);
                    break;

                case 8:
                    System.out.println("Regresando al menu principal...");
                    break;

                default:
                    if (op != 0) System.out.println("Opcion no valida. Intente nuevamente.");
            }
        } while (op != 8);
    }

    private static void moduloAdministracion(Utilitario util, Scanner scanner) {
        int op = 0;
        do {
            System.out.println("\n===== MODULO ADMINISTRACION =====");
            System.out.println("1. Crear sede del hospital");
            System.out.println("2. Consultar sedes registradas");
            System.out.println("3. Resumen general de personas del hospital");
            System.out.println("4. Volver al menu principal");
            System.out.print("Elija una opcion: ");
            
            try {
                op = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException nfe) {
                System.out.println("Error: Opcion invalida, ingrese un numero.");
                op = 0;
            }

            switch (op) {
                case 1:
                    System.out.println("\n--- Creacion de sede ---");
                    try {
                        System.out.print("Codigo de la sede: ");
                        String cod = scanner.nextLine();
                        System.out.print("Nombre de la sede: ");
                        String nomSede = scanner.nextLine();
                        util.crearSede(cod, nomSede);
                        System.out.println("Sede creada.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 2:
                    // Listar Sedes
                    System.out.println(util.obtenerResumenGeneral());
                    break;

                case 3:
                    // Resumen General
                    System.out.println(util.obtenerResumenGeneral());
                    break;

                case 4:
                    System.out.println("Regresando al menu principal...");
                    break;

                default:
                    if (op != 0) System.out.println("Opcion no valida. Intente nuevamente.");
            }
        } while (op != 4);
    }
}