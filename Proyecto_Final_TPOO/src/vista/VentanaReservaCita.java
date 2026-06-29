package vista;

import dao.CitaDAO;
import dao.ConsultorioDAO;
import dao.EspecialidadDAO;
import dao.MedicoDAO;
import modelo.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

 class VentanaReservaCita extends JFrame {

    private JComboBox<Especialidad>  cboEspecialidad;
    private JComboBox<Medico>        cboMedico;
    private JTextField               txtFecha; 
    private JTextField               txtHora;  
    private JTextArea                txtMotivo;
    private JButton                  btnReservar;
    private JLabel                   lblCodigo;

    private final Paciente pacienteActual;
    private final CitaDAO        citaDAO        = new CitaDAO();
    private final EspecialidadDAO espDAO        = new EspecialidadDAO();
    private final MedicoDAO       medicoDAO     = new MedicoDAO();
    private final ConsultorioDAO  consultorioDAO= new ConsultorioDAO();

    public VentanaReservaCita(Paciente paciente) {
        this.pacienteActual = paciente;
        setTitle("Reservar Cita — " + paciente.getNombre());
        setSize(460, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarEspecialidades();
    }

    private void initComponentes() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int fila = 0;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        panel.add(new JLabel("Especialidad:"), gbc);
        cboEspecialidad = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(cboEspecialidad, gbc); fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        panel.add(new JLabel("Médico:"), gbc);
        cboMedico = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(cboMedico, gbc); fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        panel.add(new JLabel("Fecha (YYYY-MM-DD):"), gbc);
        txtFecha = new JTextField(LocalDate.now().toString());
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(txtFecha, gbc); fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        panel.add(new JLabel("Hora (HH:mm):"), gbc);
        txtHora = new JTextField("08:00");
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(txtHora, gbc); fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        panel.add(new JLabel("Motivo (opcional):"), gbc);
        txtMotivo = new JTextArea(3, 20);
        txtMotivo.setLineWrap(true);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(new JScrollPane(txtMotivo), gbc); fila++;

        btnReservar = new JButton("Registrar Cita");
        btnReservar.setBackground(new Color(0, 128, 0));
        btnReservar.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
        panel.add(btnReservar, gbc); fila++;

        lblCodigo = new JLabel("", SwingConstants.CENTER);
        lblCodigo.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblCodigo.setForeground(new Color(0, 100, 0));
        gbc.gridy = fila;
        panel.add(lblCodigo, gbc);

        add(panel);

        cboEspecialidad.addActionListener(e -> cargarMedicos());
        btnReservar.addActionListener(e -> reservar());
    }

    private void cargarEspecialidades() {
        cboEspecialidad.removeAllItems();
        for (Especialidad esp : espDAO.listar()) cboEspecialidad.addItem(esp);
        cargarMedicos();
    }

    private void cargarMedicos() {
        cboMedico.removeAllItems();
        Especialidad esp = (Especialidad) cboEspecialidad.getSelectedItem();
        if (esp == null) return;
        ArrayList<Medico> medicos = medicoDAO.listarPorEspecialidad(esp.getIdEspecialidad());
        for (Medico m : medicos) cboMedico.addItem(m);
    }

    private void reservar() {
        Especialidad esp   = (Especialidad) cboEspecialidad.getSelectedItem();
        Medico       medico = (Medico) cboMedico.getSelectedItem();

        if (esp == null || medico == null) {
            JOptionPane.showMessageDialog(this, "Seleccione especialidad y médico."); return;
        }

        LocalDate fecha;
        LocalTime hora;
        try {
            fecha = LocalDate.parse(txtFecha.getText().trim());
            hora  = LocalTime.parse(txtHora.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                "Formato de fecha u hora incorrecto.\nFecha: YYYY-MM-DD  Hora: HH:mm");
            return;
        }

        if (fecha.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "La fecha no puede ser en el pasado."); return;
        }
        int horaInt = hora.getHour();
        if (horaInt < 7 || horaInt >= 20) {
            JOptionPane.showMessageDialog(this, "Las citas son entre 07:00 y 20:00.");
            return;
        }
        if (citaDAO.validarCitaDuplicada(pacienteActual.getId(),
                esp.getIdEspecialidad(), fecha)) {
            JOptionPane.showMessageDialog(this,
                "Ya tienes una cita activa para esta especialidad en esa fecha.");
            return;
        }

        if (citaDAO.contarCitasMedicoEnFecha(medico.getId(), fecha) >= 20) {
            JOptionPane.showMessageDialog(this,
                "El médico ya alcanzó el límite de 20 citas para ese día.");
            return;
        }

        ArrayList<Consultorio> consultorios = consultorioDAO.listarDisponibles();
        if (consultorios.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay consultorios disponibles."); return;
        }
        Consultorio consultorio = consultorios.get(0);

        String codigo = GeneradorToken.generarToken();

        String resumen = String.format(
            "=== RESUMEN DE CITA ===\n\n" +
            "Especialidad : %s\n" +
            "Médico       : %s\n" +
            "Fecha        : %s\n" +
            "Hora         : %s\n" +
            "Consultorio  : %s (Piso %d)\n\n" +
            "¿Confirmar reserva?",
            esp.getNombre(), medico.getNombre(),
            fecha, hora,
            consultorio.getNumero(), consultorio.getPiso()
        );

        int confirm = JOptionPane.showConfirmDialog(this, resumen,
            "Confirmar Cita", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        Cita cita = new Cita(0, codigo, pacienteActual, medico, consultorio,
            fecha, hora, txtMotivo.getText().trim(),
            null, null, EstadoCita.RESERVADO);

        int idCita = citaDAO.registrar(cita);
        if (idCita > 0) {
            lblCodigo.setText("Código: " + codigo);
            JOptionPane.showMessageDialog(this,
                "¡Cita registrada exitosamente!\nCódigo de confirmación: " + codigo);
            txtMotivo.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar la cita.");
        }
    }
}