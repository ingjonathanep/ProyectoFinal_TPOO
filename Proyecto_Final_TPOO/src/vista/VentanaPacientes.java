package vista;

import dao.PacienteDAO;
import modelo.Paciente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaPacientes extends JFrame {

    private JTextField txtDni, txtNombre, txtApellido, txtCorreo,
                       txtTelefono, txtSeguro, txtPassword;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private final PacienteDAO dao = new PacienteDAO();
    private int idUsuarioSeleccionado = -1;

    public VentanaPacientes() {
        setTitle("Gestión de Pacientes");
        setSize(720, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarTabla();
    }

    private void initComponentes() {
        setLayout(new BorderLayout(10, 10));

        JPanel pForm = new JPanel(new GridBagLayout());
        pForm.setBorder(BorderFactory.createTitledBorder("Datos del Paciente"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"DNI:", "Nombre:", "Apellido:", "Correo:",
                           "Teléfono:", "Seguro:", "Contraseña:"};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            pForm.add(new JLabel(labels[i]), gbc);
        }

        txtDni       = campo(pForm, gbc, 0);
        txtNombre    = campo(pForm, gbc, 1);
        txtApellido  = campo(pForm, gbc, 2);
        txtCorreo    = campo(pForm, gbc, 3);
        txtTelefono  = campo(pForm, gbc, 4);
        txtSeguro    = campo(pForm, gbc, 5);
        txtPassword  = campo(pForm, gbc, 6);

        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnGuardar    = btn("Guardar",    new Color(0, 128, 0));
        btnActualizar = btn("Actualizar", new Color(0, 102, 204));
        btnEliminar   = btn("Eliminar",   new Color(180, 0, 0));
        btnLimpiar    = btn("Limpiar",    Color.GRAY);
        pBtn.add(btnGuardar); pBtn.add(btnActualizar);
        pBtn.add(btnEliminar); pBtn.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(pForm, BorderLayout.CENTER);
        norte.add(pBtn, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
            new String[]{"ID", "DNI", "Nombre", "Correo", "Teléfono", "Seguro"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        tabla.getSelectionModel().addListSelectionListener(
            e -> { if (!e.getValueIsAdjusting()) cargarFila(); });
    }

    private JTextField campo(JPanel p, GridBagConstraints gbc, int fila) {
        JTextField tf = new JTextField(18);
        gbc.gridx = 1; gbc.gridy = fila;
        p.add(tf, gbc);
        return tf;
    }

    private JButton btn(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color); b.setForeground(Color.WHITE);
        return b;
    }

    private void guardar() {
        if (!validar()) return;
        Paciente p = construir();
        if (dao.registrar(p, txtApellido.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Paciente registrado.");
            limpiar(); cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this,
                "Error: DNI o correo ya registrado, o datos inválidos.");
        }
    }

    private void actualizar() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un paciente."); return;
        }
        if (!validar()) return;
        if (dao.actualizar(idUsuarioSeleccionado,
                txtNombre.getText().trim(), txtApellido.getText().trim(),
                txtCorreo.getText().trim(), txtSeguro.getText().trim(),
                txtTelefono.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Paciente actualizado.");
            limpiar(); cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar.");
        }
    }

    private void eliminar() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un paciente."); return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "¿Desactivar este paciente?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION && dao.eliminar(idUsuarioSeleccionado)) {
            JOptionPane.showMessageDialog(this, "Paciente desactivado.");
            limpiar(); cargarTabla();
        }
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        for (Paciente p : dao.listar()) {
            modeloTabla.addRow(new Object[]{
                p.getId(), p.getDni(), p.getNombre(),
                p.getCorreo(), p.getTelefono(), p.getSeguro()
            });
        }
    }

    private void cargarFila() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) return;
        idUsuarioSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtDni.setText((String) modeloTabla.getValueAt(fila, 1));
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 2));
        txtCorreo.setText((String) modeloTabla.getValueAt(fila, 3));
        txtTelefono.setText((String) modeloTabla.getValueAt(fila, 4));
        txtSeguro.setText((String) modeloTabla.getValueAt(fila, 5));
    }

    private boolean validar() {
        if (txtDni.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "DNI y Nombre son obligatorios."); return false;
        }
        if (!txtDni.getText().trim().matches("\\d{8}")) {
            JOptionPane.showMessageDialog(this, "DNI debe tener 8 dígitos."); return false;
        }
        return true;
    }

    private Paciente construir() {
        Paciente p = new Paciente(
            txtSeguro.getText().trim(),
            txtTelefono.getText().trim(),
            new java.util.ArrayList<>()
        );
        p.setDni(txtDni.getText().trim());
        p.setNombre(txtNombre.getText().trim());
        p.setCorreo(txtCorreo.getText().trim());
        p.setPassword(txtPassword.getText().trim());
        return p;
    }

    private void limpiar() {
        idUsuarioSeleccionado = -1;
        for (JTextField tf : new JTextField[]{txtDni, txtNombre, txtApellido,
                txtCorreo, txtTelefono, txtSeguro, txtPassword}) tf.setText("");
        tabla.clearSelection();
    }
}