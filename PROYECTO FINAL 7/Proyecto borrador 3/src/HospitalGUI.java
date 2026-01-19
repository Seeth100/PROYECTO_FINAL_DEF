import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;

public class HospitalGUI extends JFrame {

    // --- COLORES Y FUENTES CORPORATIVAS ---
    private static final Color COL_PRIMARY = new Color(165, 25, 25);    // Rojo Sangre Profundo
    private static final Color COL_PRIMARY_DARK = new Color(120, 10, 10);
    private static final Color COL_ACCENT = new Color(220, 50, 50);     // Rojo Brillante
    private static final Color COL_BG_MAIN = new Color(245, 247, 250);  // Gris muy claro (Fondo)
    private static final Color COL_SURFACE = Color.WHITE;               // Blanco (Tarjetas)
    private static final Color COL_TEXT_MAIN = new Color(33, 33, 33);
    private static final Color COL_TEXT_SEC = new Color(117, 117, 117);
    
    private static final Font FONT_HEADER = new Font("Roboto", Font.BOLD, 26);
    private static final Font FONT_BODY = new Font("Roboto", Font.PLAIN, 15); // Letra un poco más grande
    private static final Font FONT_BOLD = new Font("Roboto", Font.BOLD, 15);

    // --- LÓGICA ---
    private final Utilitario util;
    private Sede sedeSeleccionada;
    
    // --- COMPONENTES GLOBALES ---
    private final JPanel contentPanel;
    private final CardLayout cardLayout;
    private final JComboBox<String> comboSedes;

    public static void main(String[] args) {
        // Activar antialiasing para fuentes y gráficos
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        SwingUtilities.invokeLater(() -> {
            try { 
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                // Ajustes globales de UI para evitar cortes
                UIManager.put("Button.margin", new Insets(10, 15, 10, 15));
                UIManager.put("TextField.margin", new Insets(5, 5, 5, 5));
            } catch (Exception e) {}
            new HospitalGUI().setVisible(true);
        });
    }

    public HospitalGUI() {
        // Inicialización de datos
        util = new Utilitario();
        util.crearSede("UIO-01", "Quito Norte");
        util.crearSede("GYE-01", "Guayaquil Centro");
        sedeSeleccionada = util.obtenerSedePorNumero(1);

        // Configuración Ventana
        setTitle("Hospital Manager Enterprise | v3.0");
        setSize(1440, 900); // Resolución más amplia por defecto
        setMinimumSize(new Dimension(1280, 800));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 1. SIDEBAR (Navegación) ---
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, COL_PRIMARY, 0, getHeight(), COL_PRIMARY_DARK);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(280, getHeight())); // Sidebar más ancho
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 0, 30, 0));

        // Logo Area
        JLabel lblLogo = new JLabel("HOSPITAL PRO");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblSubLogo = new JLabel("System Management");
        lblSubLogo.setForeground(new Color(255, 255, 255, 180));
        lblSubLogo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblLogo);
        sidebar.add(lblSubLogo);
        sidebar.add(Box.createVerticalStrut(50));

        // Botones de Navegación
        ButtonGroup navGroup = new ButtonGroup();
        sidebar.add(crearBotonMenu("PACIENTES", "Pacientes", navGroup));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(crearBotonMenu("MÉDICOS", "Medicos", navGroup));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(crearBotonMenu("HABITACIONES", "Habitaciones", navGroup));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(crearBotonMenu("AMBULANCIAS", "Ambulancias", navGroup));
        sidebar.add(Box.createVerticalGlue()); // Espacio flexible
        sidebar.add(crearBotonMenu("ADMINISTRACIÓN", "Admin", navGroup));

        // --- 2. HEADER (Barra Superior) ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(getWidth(), 70));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 20));
        headerRight.setOpaque(false);
        
        JLabel lblSedeTit = new JLabel("SEDE OPERATIVA:");
        lblSedeTit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSedeTit.setForeground(COL_TEXT_SEC);
        
        comboSedes = new JComboBox<>();
        comboSedes.setFont(FONT_BOLD);
        comboSedes.setBackground(Color.WHITE);
        comboSedes.setFocusable(false);
        comboSedes.setPreferredSize(new Dimension(200, 30)); // Combo más ancho
        actualizarComboSedes();
        comboSedes.addActionListener(e -> cambiarSede());

        headerRight.add(lblSedeTit);
        headerRight.add(comboSedes);
        header.add(headerRight, BorderLayout.EAST);

        // --- 3. CONTENT AREA (Panel Central) ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(COL_BG_MAIN);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30)); // Más margen externo

        // Agregar las vistas (Cards)
        contentPanel.add(crearPanelPacientes(), "Pacientes");
        contentPanel.add(crearPanelMedicos(), "Medicos");
        contentPanel.add(crearPanelHabitaciones(), "Habitaciones");
        contentPanel.add(crearPanelAmbulancias(), "Ambulancias");
        contentPanel.add(crearPanelAdministracion(), "Admin");

        // Ensamblaje final
        add(sidebar, BorderLayout.WEST);
        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.add(header, BorderLayout.NORTH);
        centerContainer.add(contentPanel, BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);
    }

    // =================================================================================
    // MÉTODOS DE CONSTRUCCIÓN DE PANELES (VISTAS)
    // =================================================================================

    private JPanel crearPanelPacientes() {
        JPanel view = new JPanel(new BorderLayout(25, 25));
        view.setOpaque(false);
        view.add(crearTituloSeccion("Gestión de Pacientes", "Registro, admisión y control de historial clínico"), BorderLayout.NORTH);

        // Formulario
        JPanel form = new ModernPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20); // Espaciado generoso entre campos
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField txtCedula = new ModernTextField("Ej: 1712345678");
        JTextField txtNombre = new ModernTextField("Nombre y Apellido");
        JTextField txtFecha = new ModernTextField("dd/mm/aaaa");
        JTextField txtTel = new ModernTextField("Ej: 0991234567");
        JTextField txtCodMed = new ModernTextField("Código Médico Asignado");
        JCheckBox chkSeguro = new JCheckBox("Paciente cuenta con Seguro Privado"); 
        chkSeguro.setFont(FONT_BODY); chkSeguro.setOpaque(false); chkSeguro.setFocusPainted(false);

        addFormRow(form, gbc, 0, "Cédula de Identidad:", txtCedula);
        addFormRow(form, gbc, 1, "Nombre Completo:", txtNombre);
        addFormRow(form, gbc, 2, "Fecha Nacimiento:", txtFecha);
        addFormRow(form, gbc, 3, "Teléfono Contacto:", txtTel);
        addFormRow(form, gbc, 4, "Médico Tratante (Cód):", txtCodMed);
        
        gbc.gridx = 1; gbc.gridy = 5; form.add(chkSeguro, gbc);

        ModernButton btnGuardar = new ModernButton("REGISTRAR PACIENTE", COL_PRIMARY);
        btnGuardar.setPreferredSize(new Dimension(200, 45)); // Botón más grande
        gbc.gridy = 6; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        form.add(btnGuardar, gbc);

        // Tabla/Log
        JTextArea logArea = crearLogArea();
        ModernButton btnListar = new ModernButton("ACTUALIZAR LISTADO", COL_TEXT_SEC);

        // Lógica
        btnGuardar.addActionListener(e -> {
            try {
                LocalDate f = util.parsearFecha(txtFecha.getText());
                if (f == null) throw new Exception("Fecha inválida (dd/mm/aaaa)");
                util.crearPaciente(txtCedula.getText(), txtNombre.getText(), f, txtTel.getText(), chkSeguro.isSelected(), txtCodMed.getText(), sedeSeleccionada);
                mostrarExito("Paciente registrado correctamente.");
                limpiarCampos(txtCedula, txtNombre, txtFecha, txtTel, txtCodMed);
            } catch (Exception ex) { mostrarError(ex.getMessage()); }
        });

        btnListar.addActionListener(e -> {
            logArea.setText("");
            if(sedeSeleccionada.getPacientes().isEmpty()) logArea.append(">> No hay pacientes registrados.\n");
            for(Paciente p : sedeSeleccionada.getPacientes()) logArea.append(p.toString() + "\n--------------------------------\n");
        });

        // Layout Split
        JPanel leftContainer = new JPanel(new BorderLayout()); leftContainer.setOpaque(false);
        leftContainer.add(form, BorderLayout.NORTH);
        
        JPanel rightContainer = new ModernPanel(); rightContainer.setLayout(new BorderLayout(0, 15));
        rightContainer.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel lblDb = new JLabel("Base de Datos de Pacientes"); lblDb.setFont(FONT_BOLD);
        rightContainer.add(lblDb, BorderLayout.NORTH);
        rightContainer.add(new JScrollPane(logArea), BorderLayout.CENTER);
        rightContainer.add(btnListar, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftContainer, rightContainer);
        split.setDividerLocation(550); // Más espacio para el formulario
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(10);
        
        view.add(split, BorderLayout.CENTER);
        return view;
    }

    private JPanel crearPanelMedicos() {
        JPanel view = new JPanel(new BorderLayout(25, 25));
        view.setOpaque(false);
        view.add(crearTituloSeccion("Staff Médico", "Vinculación y gestión de especialistas"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_BOLD);
        tabs.setBackground(Color.WHITE);

        // Tab 1: Registro
        JPanel form = new JPanel(); form.setOpaque(false);
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20); gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtCod = new ModernTextField("Ej: MED-001");
        JTextField txtNom = new ModernTextField("Dr/Dra. Nombre Apellido");
        JTextField txtFec = new ModernTextField("dd/mm/aaaa");
        
        // Combo Especialidades
        JComboBox<Especialidad> cmbEsp = new JComboBox<>(Especialidad.obtenerLista());
        cmbEsp.setBackground(Color.WHITE);

        addFormRow(form, gbc, 0, "Código Médico:", txtCod);
        addFormRow(form, gbc, 1, "Nombre Profesional:", txtNom);
        addFormRow(form, gbc, 2, "Fecha Nacimiento:", txtFec);
        addFormRow(form, gbc, 3, "Especialidad:", cmbEsp);

        ModernButton btnAdd = new ModernButton("VINCULAR MÉDICO", COL_PRIMARY);
        btnAdd.setPreferredSize(new Dimension(200, 45));
        gbc.gridx = 1; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        form.add(btnAdd, gbc);
        
        // Tab 2: Atención (Alta)
        JPanel pAtencion = new JPanel(new GridBagLayout()); pAtencion.setOpaque(false);
        JTextField txtMedCod = new ModernTextField("Código Médico");
        JTextField txtPacCed = new ModernTextField("Cédula Paciente");
        
        // Subpanel Alta
        JPanel pAlta = new JPanel(new FlowLayout(FlowLayout.LEFT)); pAlta.setOpaque(false);
        pAlta.setBorder(BorderFactory.createTitledBorder("Dar de Alta"));
        ModernButton btnAlta = new ModernButton("DAR ALTA MÉDICA", new Color(46, 125, 50));
        pAlta.add(btnAlta);
        
        gbc.gridx=0; gbc.gridy=0; pAtencion.add(new JLabel("Médico:"), gbc); gbc.gridx=1; pAtencion.add(txtMedCod, gbc);
        gbc.gridx=0; gbc.gridy=1; pAtencion.add(new JLabel("Paciente:"), gbc); gbc.gridx=1; pAtencion.add(txtPacCed, gbc);
        gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=2; pAtencion.add(pAlta, gbc);
        
        // Tab 3: Actualizar Historial
        JPanel pHistorial = new JPanel(new GridBagLayout()); pHistorial.setOpaque(false);
        JTextField txtMedCodHist = new ModernTextField("Código Médico");
        JTextField txtPacCedHist = new ModernTextField("Cédula Paciente");
        JTextField txtDetalle = new ModernTextField("Detalle de observación o tratamiento");
        JRadioButton rbObs = new JRadioButton("Observación", true); rbObs.setOpaque(false);
        JRadioButton rbTrat = new JRadioButton("Tratamiento"); rbTrat.setOpaque(false);
        ButtonGroup bgHist = new ButtonGroup(); bgHist.add(rbObs); bgHist.add(rbTrat);
        JPanel pRadioHist = new JPanel(new FlowLayout(FlowLayout.LEFT)); pRadioHist.setOpaque(false);
        pRadioHist.add(rbObs); pRadioHist.add(rbTrat);
        
        ModernButton btnActualizarHist = new ModernButton("ACTUALIZAR HISTORIAL", COL_ACCENT);
        
        GridBagConstraints gbcH = new GridBagConstraints();
        gbcH.insets = new Insets(10, 10, 10, 10); gbcH.fill = GridBagConstraints.HORIZONTAL;
        
        gbcH.gridx=0; gbcH.gridy=0; pHistorial.add(new JLabel("Médico:"), gbcH); gbcH.gridx=1; pHistorial.add(txtMedCodHist, gbcH);
        gbcH.gridx=0; gbcH.gridy=1; pHistorial.add(new JLabel("Paciente:"), gbcH); gbcH.gridx=1; pHistorial.add(txtPacCedHist, gbcH);
        gbcH.gridx=0; gbcH.gridy=2; pHistorial.add(new JLabel("Tipo:"), gbcH); gbcH.gridx=1; pHistorial.add(pRadioHist, gbcH);
        gbcH.gridx=0; gbcH.gridy=3; pHistorial.add(new JLabel("Detalle:"), gbcH); gbcH.gridx=1; pHistorial.add(txtDetalle, gbcH);
        gbcH.gridx=1; gbcH.gridy=4; gbcH.anchor = GridBagConstraints.EAST; gbcH.fill = GridBagConstraints.NONE; pHistorial.add(btnActualizarHist, gbcH);

        tabs.addTab("Registro", form);
        tabs.addTab("Atención Médica", pAtencion);
        tabs.addTab("Actualizar Historial", pHistorial);

        JTextArea log = crearLogArea();
        ModernButton btnVer = new ModernButton("VER STAFF COMPLETO", COL_TEXT_SEC);

        btnAdd.addActionListener(e -> {
            try {
                LocalDate f = util.parsearFecha(txtFec.getText());
                if(f==null) throw new Exception("Fecha inválida");
                util.crearMedico(txtCod.getText(), txtNom.getText(), f, (Especialidad)cmbEsp.getSelectedItem(), sedeSeleccionada);
                mostrarExito("Médico vinculado.");
                limpiarCampos(txtCod, txtNom, txtFec);
            } catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        
        btnAlta.addActionListener(e -> {
            try {
                util.darAltaPorMedico(txtMedCod.getText(), txtPacCed.getText(), sedeSeleccionada);
                mostrarExito("Paciente dado de alta por el médico.");
            } catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        
        btnActualizarHist.addActionListener(e -> {
            try {
                util.actualizarHistorialPaciente(txtMedCodHist.getText(), txtPacCedHist.getText(), txtDetalle.getText(), rbTrat.isSelected(), sedeSeleccionada);
                mostrarExito("Historial actualizado correctamente.");
                txtDetalle.setText("");
            } catch(Exception ex) { mostrarError(ex.getMessage()); }
        });

        btnVer.addActionListener(e -> {
            log.setText("");
            for(Medico m : sedeSeleccionada.getMedicos()) log.append(m.toString() + "\n---\n");
        });

        view.add(crearSplitLayout(tabs, log, btnVer, "Directorio Médico"), BorderLayout.CENTER);
        return view;
    }

    private JPanel crearPanelHabitaciones() {
        JPanel view = new JPanel(new BorderLayout(25, 25));
        view.setOpaque(false);
        view.add(crearTituloSeccion("Gestión Hospitalaria", "Control de camas, ingresos y altas médicas"), BorderLayout.NORTH);

        JPanel containerForms = new JPanel(new GridLayout(1, 2, 20, 0)); // 2 columnas ahora
        containerForms.setOpaque(false);

        // Card 1: Crear
        JPanel pCrear = new ModernPanel(); pCrear.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(5, 10, 5, 10); gbc.fill = GridBagConstraints.HORIZONTAL; gbc.gridx=0;
        
        JLabel lblC = new JLabel("Nueva Habitación"); lblC.setFont(FONT_BOLD); lblC.setForeground(COL_PRIMARY);
        JTextField txtNum = new ModernTextField("Número");
        
        // Menu desplegable de areas (Enum)
        JComboBox<TipoHabitacion> cmbTipo = new JComboBox<>(TipoHabitacion.obtenerLista());
        cmbTipo.setBackground(Color.WHITE);
        
        ModernButton btnC = new ModernButton("CREAR", COL_ACCENT);
        
        gbc.gridy=0; pCrear.add(lblC, gbc);
        gbc.gridy=1; pCrear.add(Box.createVerticalStrut(15), gbc);
        gbc.gridy=2; pCrear.add(txtNum, gbc);
        gbc.gridy=3; pCrear.add(cmbTipo, gbc); 
        gbc.gridy=4; pCrear.add(Box.createVerticalStrut(15), gbc);
        gbc.gridy=5; pCrear.add(btnC, gbc);

        // Card 2: Asignar / Transferir
        JPanel pAsig = new ModernPanel(); pAsig.setLayout(new GridBagLayout());
        
        JLabel lblA = new JLabel("Gestión Paciente"); lblA.setFont(FONT_BOLD); lblA.setForeground(COL_PRIMARY);
        JTextField txtCed = new ModernTextField("Cédula Paciente");
        JTextField txtHab = new ModernTextField("N° Habitación");
        ModernButton btnA = new ModernButton("INGRESAR", COL_PRIMARY);
        ModernButton btnT = new ModernButton("TRANSFERIR", COL_TEXT_SEC);
        
        gbc.gridy=0; pAsig.add(lblA, gbc);
        gbc.gridy=1; pAsig.add(Box.createVerticalStrut(15), gbc);
        gbc.gridy=2; pAsig.add(txtCed, gbc);
        gbc.gridy=3; pAsig.add(txtHab, gbc);
        gbc.gridy=5; pAsig.add(Box.createVerticalStrut(15), gbc);
        gbc.gridy=6; pAsig.add(btnA, gbc);
        gbc.gridy=7; pAsig.add(btnT, gbc);

        containerForms.add(pCrear);
        containerForms.add(pAsig);

        JTextArea log = crearLogArea();
        ModernButton btnMap = new ModernButton("ACTUALIZAR MAPA DE CAMAS", COL_TEXT_SEC);

        // Logica
        btnC.addActionListener(e -> {
            try { util.crearHabitacion(getInt(txtNum), (TipoHabitacion)cmbTipo.getSelectedItem(), sedeSeleccionada); mostrarExito("Creada."); }
            catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnA.addActionListener(e -> {
            try {
                Paciente p = util.buscarPacientePorCedula(txtCed.getText(), sedeSeleccionada);
                if(p==null) throw new Exception("Paciente no encontrado");
                util.ocuparHabitacion(getInt(txtHab), p, sedeSeleccionada);
                mostrarExito("Paciente ingresado.");
            } catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnT.addActionListener(e -> {
            try {
                util.transferirPaciente(txtCed.getText(), getInt(txtHab), sedeSeleccionada);
                mostrarExito("Paciente transferido.");
            } catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnMap.addActionListener(e -> {
            log.setText("");
            for(Habitacion h : sedeSeleccionada.getHabitaciones()) log.append(h.toString() + "\n---\n");
        });

        JPanel bottom = new ModernPanel(); bottom.setLayout(new BorderLayout());
        bottom.setBorder(new EmptyBorder(15, 15, 15, 15));
        bottom.add(new JScrollPane(log), BorderLayout.CENTER);
        bottom.add(btnMap, BorderLayout.SOUTH);

        JPanel mainContent = new JPanel(new BorderLayout(0, 25)); mainContent.setOpaque(false);
        mainContent.add(containerForms, BorderLayout.NORTH);
        mainContent.add(bottom, BorderLayout.CENTER);

        view.add(mainContent, BorderLayout.CENTER);
        return view;
    }

    private JPanel crearPanelAmbulancias() {
        JPanel view = new JPanel(new BorderLayout(25, 25));
        view.setOpaque(false);
        view.add(crearTituloSeccion("Flota de Ambulancias", "Gestión de vehículos, choferes y emergencias"), BorderLayout.NORTH);

        // Panel Izquierdo: Formularios
        JPanel leftPanel = new JPanel(); leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        // Form Chofer
        JPanel pChof = new ModernPanel(); pChof.setLayout(new GridBagLayout());
        pChof.setBorder(BorderFactory.createTitledBorder(new EmptyBorder(10,10,10,10), "Nuevo Chofer"));
        ((TitledBorder)pChof.getBorder()).setTitleFont(FONT_BOLD);
        
        GridBagConstraints gbc = new GridBagConstraints(); gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8,10,8,10);
        JTextField cId = new ModernTextField("ID"); JTextField cNom = new ModernTextField("Nombre");
        JTextField cFec = new ModernTextField("Fecha Nac."); JTextField cHor = new ModernTextField("Horario");
        ModernButton btnChof = new ModernButton("REGISTRAR CHOFER", COL_ACCENT);
        
        gbc.gridx=0; gbc.gridy=0; pChof.add(new JLabel("ID:"), gbc); gbc.gridx=1; pChof.add(cId, gbc);
        gbc.gridx=0; gbc.gridy=1; pChof.add(new JLabel("Nombre:"), gbc); gbc.gridx=1; pChof.add(cNom, gbc);
        gbc.gridx=0; gbc.gridy=2; pChof.add(new JLabel("Fecha:"), gbc); gbc.gridx=1; pChof.add(cFec, gbc);
        gbc.gridx=0; gbc.gridy=3; pChof.add(new JLabel("Horario:"), gbc); gbc.gridx=1; pChof.add(cHor, gbc);
        gbc.gridx=0; gbc.gridy=4; gbc.gridwidth=2; pChof.add(btnChof, gbc);

        // Form Ambulancia
        JPanel pAmb = new ModernPanel(); pAmb.setLayout(new GridBagLayout());
        pAmb.setBorder(BorderFactory.createTitledBorder(new EmptyBorder(10,10,10,10), "Nueva Ambulancia"));
        ((TitledBorder)pAmb.getBorder()).setTitleFont(FONT_BOLD);
        
        JTextField aPlaca = new ModernTextField("Placa"); JTextField aMod = new ModernTextField("Modelo");
        // Eliminado selector de estado, ahora es automático
        ModernButton btnAmb = new ModernButton("REGISTRAR UNIDAD", COL_ACCENT);

        gbc.gridwidth=1;
        gbc.gridx=0; gbc.gridy=0; pAmb.add(new JLabel("Placa:"), gbc); gbc.gridx=1; pAmb.add(aPlaca, gbc);
        gbc.gridx=0; gbc.gridy=1; pAmb.add(new JLabel("Modelo:"), gbc); gbc.gridx=1; pAmb.add(aMod, gbc);
        gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=2; pAmb.add(btnAmb, gbc);

        leftPanel.add(pChof); leftPanel.add(Box.createVerticalStrut(20)); leftPanel.add(pAmb);

        // Panel Derecho: Operaciones y Log
        JPanel rightPanel = new JPanel(new BorderLayout(0, 20)); rightPanel.setOpaque(false);
        
        JPanel pOps = new ModernPanel(); pOps.setLayout(new GridBagLayout());
        pOps.setBorder(new EmptyBorder(15,15,15,15));
        
        GridBagConstraints gOps = new GridBagConstraints(); gOps.insets = new Insets(10,10,10,10); gOps.fill = GridBagConstraints.HORIZONTAL;
        JTextField oPlaca = new ModernTextField("Placa Unidad"); 
        JTextField oChof = new ModernTextField("ID Chofer"); 
        ModernButton btnVinc = new ModernButton("VINCULAR", COL_PRIMARY);
        ModernButton btnSal = new ModernButton("SALIDA", COL_PRIMARY);
        JTextField oKm = new ModernTextField("KM Retorno"); 
        ModernButton btnRet = new ModernButton("RETORNO", new Color(46, 125, 50));
        
        // Nuevo: Modificar Estado
        JTextField oPlacaEstado = new ModernTextField("Placa Unidad");
        String[] estados = {"Disponible", "Ocupada", "Mantenimiento", "Fuera de Servicio"};
        JComboBox<String> cmbEstado = new JComboBox<>(estados);
        cmbEstado.setBackground(Color.WHITE);
        ModernButton btnEstado = new ModernButton("CAMBIAR ESTADO", COL_TEXT_SEC);

        gOps.gridx=0; gOps.gridy=0; pOps.add(oPlaca, gOps); gOps.gridx=1; pOps.add(oChof, gOps); gOps.gridx=2; pOps.add(btnVinc, gOps);
        gOps.gridx=0; gOps.gridy=1; gOps.gridwidth=3; pOps.add(new JSeparator(), gOps);
        gOps.gridwidth=1;
        gOps.gridx=0; gOps.gridy=2; pOps.add(new JLabel("Control de Salida:"), gOps); gOps.gridx=1; gOps.gridwidth=2; pOps.add(btnSal, gOps);
        gOps.gridwidth=1;
        gOps.gridx=0; gOps.gridy=3; pOps.add(new JLabel("Control de Retorno:"), gOps); gOps.gridx=1; pOps.add(oKm, gOps); gOps.gridx=2; pOps.add(btnRet, gOps);
        
        gOps.gridx=0; gOps.gridy=4; gOps.gridwidth=3; pOps.add(new JSeparator(), gOps);
        gOps.gridwidth=1;
        gOps.gridx=0; gOps.gridy=5; pOps.add(new JLabel("Gestión Estado:"), gOps); 
        gOps.gridx=1; pOps.add(oPlacaEstado, gOps); 
        gOps.gridx=2; pOps.add(cmbEstado, gOps);
        gOps.gridx=2; gOps.gridy=6; pOps.add(btnEstado, gOps);

        JTextArea log = crearLogArea();
        ModernButton btnVer = new ModernButton("VER FLOTA Y CHOFERES", COL_TEXT_SEC);

        rightPanel.add(pOps, BorderLayout.NORTH);
        
        JPanel logPanel = new ModernPanel(); logPanel.setLayout(new BorderLayout());
        logPanel.setBorder(new EmptyBorder(15,15,15,15));
        logPanel.add(new JScrollPane(log), BorderLayout.CENTER);
        logPanel.add(btnVer, BorderLayout.SOUTH);
        
        rightPanel.add(logPanel, BorderLayout.CENTER);

        // Logica
        btnChof.addActionListener(e -> {
            try { util.crearChofer(cId.getText(), cNom.getText(), util.parsearFecha(cFec.getText()), cHor.getText(), sedeSeleccionada); mostrarExito("Chofer creado."); }
            catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnAmb.addActionListener(e -> {
            try { util.crearAmbulancia(aPlaca.getText(), aMod.getText(), sedeSeleccionada); mostrarExito("Ambulancia creada (Disponible)."); }
            catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnVinc.addActionListener(e -> {
            try { util.asignarChoferAAmbulancia(oPlaca.getText(), oChof.getText(), sedeSeleccionada); mostrarExito("Vinculado."); }
            catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnSal.addActionListener(e -> {
            try { util.registrarSalidaAmbulancia(oPlaca.getText(), sedeSeleccionada); mostrarExito("Salida registrada."); }
            catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnRet.addActionListener(e -> {
            try { util.registrarLlegadaAmbulancia(oPlaca.getText(), getDouble(oKm), sedeSeleccionada); mostrarExito("Retorno registrado."); }
            catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnEstado.addActionListener(e -> {
            try { 
                util.actualizarEstadoAmbulancia(oPlacaEstado.getText(), (String)cmbEstado.getSelectedItem(), sedeSeleccionada); 
                mostrarExito("Estado actualizado."); 
            } catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnVer.addActionListener(e -> {
            log.setText("=== CHOFERES ===\n");
            for(Chofer c : sedeSeleccionada.getChoferes()) log.append(c.toString()+"\n");
            log.append("\n=== AMBULANCIAS ===\n");
            for(Ambulancia a : sedeSeleccionada.getAmbulancias()) log.append(a.toString()+"\n");
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(450); split.setOpaque(false); split.setBorder(null);
        view.add(split, BorderLayout.CENTER);
        return view;
    }

    private JPanel crearPanelAdministracion() {
        JPanel view = new JPanel(new BorderLayout(25, 25));
        view.setOpaque(false);
        view.add(crearTituloSeccion("Administración Global", "Configuración de sedes y reportes"), BorderLayout.NORTH);

        JPanel pCrear = new ModernPanel();
        pCrear.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));
        JTextField txtCod = new ModernTextField("Cód. Sede"); txtCod.setPreferredSize(new Dimension(200, 45));
        JTextField txtNom = new ModernTextField("Nombre Sede"); txtNom.setPreferredSize(new Dimension(300, 45));
        ModernButton btnC = new ModernButton("INAUGURAR SEDE", COL_PRIMARY);
        pCrear.add(txtCod); pCrear.add(txtNom); pCrear.add(btnC);

        JTextArea log = crearLogArea();
        ModernButton btnRep = new ModernButton("GENERAR REPORTE EJECUTIVO", COL_ACCENT);

        btnC.addActionListener(e -> {
            try {
                util.crearSede(txtCod.getText(), txtNom.getText());
                mostrarExito("Sede creada.");
                actualizarComboSedes();
            } catch(Exception ex) { mostrarError(ex.getMessage()); }
        });
        btnRep.addActionListener(e -> log.setText(util.obtenerResumenGeneral()));

        view.add(pCrear, BorderLayout.NORTH);
        
        JPanel bottom = new ModernPanel(); bottom.setLayout(new BorderLayout());
        bottom.setBorder(new EmptyBorder(15,15,15,15));
        bottom.add(new JScrollPane(log), BorderLayout.CENTER);
        bottom.add(btnRep, BorderLayout.SOUTH);
        
        view.add(bottom, BorderLayout.CENTER);
        return view;
    }

    // =================================================================================
    // UTILIDADES UI Y HELPERS
    // =================================================================================

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(COL_TEXT_MAIN);
        panel.add(lbl, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private JTextArea crearLogArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        area.setForeground(new Color(220, 220, 220));
        area.setBackground(new Color(45, 45, 50));
        area.setBorder(new EmptyBorder(15, 15, 15, 15));
        area.setEditable(false);
        return area;
    }

    private JPanel crearSplitLayout(JComponent left, JComponent right, JButton btnAction, String titleRight) {
        JPanel rightContainer = new ModernPanel();
        rightContainer.setLayout(new BorderLayout(0, 15));
        rightContainer.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel lbl = new JLabel(titleRight); lbl.setFont(FONT_BOLD);
        rightContainer.add(lbl, BorderLayout.NORTH);
        rightContainer.add(new JScrollPane(right), BorderLayout.CENTER);
        if (btnAction != null) rightContainer.add(btnAction, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, rightContainer);
        split.setDividerLocation(550);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(10);
        
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearTituloSeccion(String titulo, String subtitulo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel lblT = new JLabel(titulo); lblT.setFont(FONT_HEADER); lblT.setForeground(COL_PRIMARY);
        JLabel lblS = new JLabel(subtitulo); lblS.setFont(FONT_BODY); lblS.setForeground(COL_TEXT_SEC);
        p.add(lblT, BorderLayout.NORTH);
        p.add(lblS, BorderLayout.SOUTH);
        p.setBorder(new EmptyBorder(0, 0, 25, 0)); // Más espacio abajo del título
        return p;
    }

    private JToggleButton crearBotonMenu(String texto, String cardName, ButtonGroup group) {
        JToggleButton btn = new JToggleButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(new Color(255, 255, 255, 220));
        btn.setBackground(COL_PRIMARY);
        btn.setBorder(new EmptyBorder(15, 40, 15, 10)); // Más padding izquierdo
        btn.setMaximumSize(new Dimension(280, 55)); // Botones más altos
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
        });

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(Color.WHITE); }
            public void mouseExited(MouseEvent e) { if(!btn.isSelected()) btn.setForeground(new Color(255, 255, 255, 220)); }
        });

        group.add(btn);
        return btn;
    }

    private void actualizarComboSedes() {
        comboSedes.removeAllItems();
        int i = 1;
        while (true) {
            Sede s = util.obtenerSedePorNumero(i);
            if (s == null) break;
            comboSedes.addItem(s.getNombre());
            i++;
        }
    }

    private void cambiarSede() {
        int index = comboSedes.getSelectedIndex();
        if (index >= 0) sedeSeleccionada = util.obtenerSedePorNumero(index + 1);
    }

    private int getInt(JTextField f) throws Exception {
        try { return Integer.parseInt(f.getText().trim()); } catch(Exception e) { throw new Exception("Valor numérico inválido en " + f.getName()); }
    }
    private double getDouble(JTextField f) throws Exception {
        try { return Double.parseDouble(f.getText().trim()); } catch(Exception e) { throw new Exception("Valor numérico inválido"); }
    }
    private void mostrarExito(String msg) { JOptionPane.showMessageDialog(this, msg, "Operación Exitosa", JOptionPane.INFORMATION_MESSAGE); }
    private void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void limpiarCampos(JTextField... fields) { for(JTextField f : fields) f.setText(""); }

    // =================================================================================
    // CLASES INTERNAS PARA COMPONENTES PERSONALIZADOS (LOOK & FEEL PROFESIONAL)
    // =================================================================================

    // Panel con sombra y bordes redondeados (Card)
    static class ModernPanel extends JPanel {
        public ModernPanel() {
            setOpaque(false);
            setBackground(COL_SURFACE);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0,0,0,15)); // Sombra más sutil
            g2.fillRoundRect(4, 4, getWidth()-8, getHeight()-8, 20, 20); 
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth()-5, getHeight()-5, 20, 20); 
            g2.dispose();
        }
    }

    // Botón Moderno Flat
    static class ModernButton extends JButton {
        private final Color colorBase;
        public ModernButton(String text, Color bg) {
            super(text);
            this.colorBase = bg;
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(12, 25, 12, 25)); // Más padding interno
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { setForeground(Color.WHITE); repaint(); }
                public void mouseExited(MouseEvent e) { repaint(); }
            });
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isPressed()) g2.setColor(colorBase.darker());
            else if (getModel().isRollover()) g2.setColor(colorBase.brighter());
            else g2.setColor(colorBase);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            super.paintComponent(g);
            g2.dispose();
        }
    }

    // TextField con estilo
    static class ModernTextField extends JTextField {
        private final String placeholder;
        public ModernTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            // Padding interno generoso para que el texto no toque los bordes
            setBorder(new EmptyBorder(10, 15, 10, 15)); 
            setForeground(COL_TEXT_MAIN);
            setPreferredSize(new Dimension(200, 45)); // Altura fija cómoda
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            g2.setColor(new Color(210, 210, 210)); // Borde gris suave
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            
            if (getText().isEmpty() && !isFocusOwner()) {
                g2.setColor(new Color(150, 150, 150));
                g2.setFont(getFont().deriveFont(Font.ITALIC));
                // Ajuste vertical del placeholder
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, 15, y);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}