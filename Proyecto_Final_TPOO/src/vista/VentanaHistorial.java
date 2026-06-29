package vista;
import dao.CitaDAO;
import modelo.*;
 
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

class VentanaHistorial extends JFrame {
	 
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private final Paciente paciente;
    private final CitaDAO citaDAO = new CitaDAO();
 
    public VentanaHistorial(Paciente paciente) {
        this.paciente = paciente;
        setTitle("Historial de Citas — " + paciente.getNombre());
        setSize(750, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarHistorial();
    }
 
    private void initComponentes() {
        modeloTabla = new DefaultTableModel(
            new String[]{"id_cita","Código", "Fecha", "Hora", "Médico", "Especialidad", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
 
        JButton btnCancelar = new JButton("Cancelar Cita Seleccionada");
        btnCancelar.setBackground(new Color(180, 0, 0));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.addActionListener(e -> cancelarCita());
 
        JPanel sur = new JPanel();
        sur.add(btnCancelar);
        add(sur, BorderLayout.SOUTH);
    }
 
    private void cargarHistorial() {
        modeloTabla.setRowCount(0);
        ArrayList<Cita> citas = citaDAO.historialPorPaciente(paciente.getId());
        for (Cita c : citas) {
            modeloTabla.addRow(new Object[]{
            	c.getIdCita(),
                c.getCodigoConfirmacion(),
                c.getFecha(),
                c.getHora(),
                c.getMedico() != null ? c.getMedico().getNombre() : "—",
                c.getMedico() != null && c.getMedico().getEspecialidad() != null
                    ? c.getMedico().getEspecialidad().getNombre() : "—",
                c.getEstado().name()
            });
        }
    }
 
    private void cancelarCita() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una cita."); return;
        }
        String estado = (String) modeloTabla.getValueAt(fila, 6);
        if (!estado.equals("RESERVADO")) {
            JOptionPane.showMessageDialog(this, "Solo puedes cancelar citas con estado RESERVADO.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "¿Cancelar esta cita?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
        	int idCita = (int) modeloTabla.getValueAt(fila, 0);
            citaDAO.cancelar(idCita);
            JOptionPane.showMessageDialog(this,
                "Cita cancelada.");
            cargarHistorial();
            
        }
    }
}