package vista;
import dao.CitaDAO;
import modelo.*;
 
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

class VentanaAgendaMedico extends JFrame {
 
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtFecha;
    private final Medico medico;
    private final CitaDAO citaDAO = new CitaDAO();
    private ArrayList<Cita> citasDelDia = new ArrayList<>();
 
    public VentanaAgendaMedico(Medico medico) {
        this.medico = medico;
        setTitle("Agenda — Dr(a). " + medico.getNombre());
        setSize(780, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarAgenda(LocalDate.now());
    }
 
    private void initComponentes() {
        setLayout(new BorderLayout(8, 8));
 
        JPanel pFecha = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pFecha.add(new JLabel("Fecha:"));
        txtFecha = new JTextField(LocalDate.now().toString(), 12);
        JButton btnBuscar = new JButton("Buscar");
        pFecha.add(txtFecha);
        pFecha.add(btnBuscar);
        add(pFecha, BorderLayout.NORTH);
 
        modeloTabla = new DefaultTableModel(
            new String[]{"#", "Hora", "Paciente", "Motivo", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
 
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAtender     = boton("Atender",        new Color(0, 128, 0));
        JButton btnNoPresentado = boton("No Presentado", new Color(180, 100, 0));
        JButton btnCancelar    = boton("Cancelar",       new Color(180, 0, 0));
        pBtn.add(btnAtender); pBtn.add(btnNoPresentado); pBtn.add(btnCancelar);
        add(pBtn, BorderLayout.SOUTH);
 
        btnBuscar.addActionListener(e -> {
            try {
                cargarAgenda(LocalDate.parse(txtFecha.getText().trim()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Formato: YYYY-MM-DD");
            }
        });
 
        btnAtender.addActionListener(e -> cambiarEstado(EstadoCita.ATENDIDO));
        btnNoPresentado.addActionListener(e -> cambiarEstado(EstadoCita.NO_PRESENTADO));
        btnCancelar.addActionListener(e -> cambiarEstado(EstadoCita.CANCELADO));
    }
 
    private void cargarAgenda(LocalDate fecha) {
        modeloTabla.setRowCount(0);
        citasDelDia = citaDAO.agendaMedicoPorFecha(medico.getId(), fecha);
        int i = 1;
        for (Cita c : citasDelDia) {
            modeloTabla.addRow(new Object[]{
                i++,
                c.getHora(),
                c.getPaciente() != null ? c.getPaciente().getNombre() : "—",
                c.getMotivoConsulta() != null ? c.getMotivoConsulta() : "—",
                c.getEstado().name()
            });
        }
    }
 
    private void cambiarEstado(EstadoCita nuevoEstado) {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una cita."); return;
        }
        Cita cita = citasDelDia.get(fila);
        EstadoCita estadoActual = cita.getEstado();
        
        if (estadoActual != EstadoCita.RESERVADO) {
            String mensaje;
            switch (estadoActual) {
                case ATENDIDO:
                    mensaje = "Esta cita ya fue atendida.";
                    break;
                case CANCELADO:
                    mensaje = "Esta cita está cancelada y no puede modificarse.";
                    break;
                case NO_PRESENTADO:
                    mensaje = "Esta cita ya fue marcada como No Presentado.";
                    break;
                default:
                    mensaje = "Esta cita no puede modificarse (estado: " + estadoActual.name() + ").";
            }
            JOptionPane.showMessageDialog(this, mensaje,
                "Acción no permitida", JOptionPane.WARNING_MESSAGE);
            return;
        }
     
        if (nuevoEstado == EstadoCita.ATENDIDO || nuevoEstado == EstadoCita.NO_PRESENTADO) {
            if (cita.getFecha().isAfter(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                    "No puedes marcar como atendida una cita futura.",
                    "Acción no permitida", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        String diagnostico = null;
        String indicaciones = null;
 
        if (nuevoEstado == EstadoCita.ATENDIDO) {
            diagnostico  = JOptionPane.showInputDialog(this, "Diagnóstico:");
            indicaciones = JOptionPane.showInputDialog(this, "Indicaciones médicas:");
            if (diagnostico == null || diagnostico.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El diagnóstico es obligatorio.");
                return;
            }
        }
 
        if (citaDAO.actualizarEstado(cita.getIdCita(), nuevoEstado,
                diagnostico, indicaciones)) {
            JOptionPane.showMessageDialog(this, "Estado actualizado a: " + nuevoEstado.name());
            cargarAgenda(LocalDate.parse(txtFecha.getText().trim()));
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar estado.");
        }
    }
 
    private JButton boton(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color); b.setForeground(Color.WHITE);
        return b;
    }
}