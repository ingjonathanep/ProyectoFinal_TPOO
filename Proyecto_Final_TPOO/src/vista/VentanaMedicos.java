package vista;

import dao.EspecialidadDAO;
import dao.MedicoDAO;
import modelo.Especialidad;
import modelo.Medico;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;


public class VentanaMedicos extends JFrame {

    private JTextField txtDni, txtNombre, txtApellido, txtCorreo, txtCmp, txtPassword;
    private JComboBox<Especialidad> cboEspecialidad;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private final MedicoDAO medicoDAO         = new MedicoDAO();
    private final EspecialidadDAO espDAO      = new EspecialidadDAO();
    private int idUsuarioSeleccionado = -1;

    public VentanaMedicos() {
        setTitle("Gestión de Médicos");
        setSize(720, 540);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarEspecialidades();
        cargarTabla();
    }

    private void initComponentes() {
        setLayout(new BorderLayout(10, 10));

        // ── Formulario ──────────────────────────────
        JPanel pForm = new JPanel(new GridBagLayout());
        pForm.setBorder(BorderFactory.createTitledBorder("Datos del Médico"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] etiquetas = {"DNI:", "Nombre:", "Apellido:", "Correo:",
                              "CMP:", "Contraseña:", "Especialidad:"};
        int fila = 0;
        for (String et : etiquetas) {
            gbc.gridx = 0; gbc.gridy = fila;
            pForm.add(new JLabel(et), gbc);
            fila++;
        }

        txtDni       = new JTextField(15); agregarCampo(pForm, gbc, txtDni, 0);
        txtNombre    = new JTextField(15); agregarCampo(pForm, gbc, txtNombre, 1);
        txtApellido  = new JTextField(15); agregarCampo(pForm, gbc, txtApellido, 2);
        txtCorreo    = new JTextField(15); agregarCampo(pForm, gbc, txtCorreo, 3);
        txtCmp       = new JTextField(10); agregarCampo(pForm, gbc, txtCmp, 4);
        txtPassword  = new JTextField(15); agregarCampo(pForm, gbc, txtPassword, 5);
        cboEspecialidad = new JComboBox<>();
        agregarCampo(pForm, gbc, cboEspecialidad, 6);

        // Botones
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnGuardar    = crearBoton("Guardar",    new Color(0, 128, 0));
        btnActualizar = crearBoton("Actualizar", new Color(0, 102, 204));
        btnEliminar   = crearBoton("Eliminar",   new Color(180, 0, 0));
        btnLimpiar    = crearBoton("Limpiar",    Color.GRAY);
        pBtn.add(btnGuardar); pBtn.add(btnActualizar);
        pBtn.add(btnEliminar); pBtn.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(pForm, BorderLayout.CENTER);
        norte.add(pBtn, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        // ── Tabla ───────────────────────────────────
        modeloTabla = new DefaultTableModel(
            new String[]{"ID", "DNI", "Nombre", "Apellido", "CMP", "Especialidad"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // ── Listeners ───────────────────────────────
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        tabla.getSelectionModel().addListSelectionListener(
            e -> { if (!e.getValueIsAdjusting()) cargarFila(); });
    }

    private void agregarCampo(JPanel p, GridBagConstraints gbc, JComponent comp, int fila) {
        gbc.gridx = 1; gbc.gridy = fila;
        p.add(comp, gbc);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        return b;
    }

    private void cargarEspecialidades() {
        cboEspecialidad.removeAllItems();
        for (Especialidad e : espDAO.listar()) cboEspecialidad.addItem(e);
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        // El JOIN en MedicoDAO devuelve apellido en el objeto usuario pero
        // necesitamos mostrarlo: hacemos una query extra por apellido.
        // Por simplicidad mostramos los campos disponibles del modelo.
        for (Medico m : medicoDAO.listar()) {
            modeloTabla.addRow(new Object[]{
                m.getId(), m.getDni(), m.getNombre(), "—",
                m.getCmp(), m.getEspecialidad().getNombre()
            });
        }
    }

    private void guardar() {
        if (!validarCampos()) return;
        Medico m = construirMedico();
        Especialidad esp = (Especialidad) cboEspecialidad.getSelectedItem();
        if (esp == null) { JOptionPane.showMessageDialog(this, "Seleccione especialidad."); return; }

        if (medicoDAO.registrar(m, txtApellido.getText().trim(),
                txtCmp.getText().trim(), esp.getIdEspecialidad())) {
            JOptionPane.showMessageDialog(this, "Médico registrado.");
            limpiar(); cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar. Verifique datos.");
        }
    }

    private void actualizar() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un médico de la tabla."); return;
        }
        if (!validarCampos()) return;
        Especialidad esp = (Especialidad) cboEspecialidad.getSelectedItem();
        if (esp == null) return;

        if (medicoDAO.actualizar(idUsuarioSeleccionado,
                txtNombre.getText().trim(), txtApellido.getText().trim(),
                txtCorreo.getText().trim(), txtCmp.getText().trim(),
                esp.getIdEspecialidad())) {
            JOptionPane.showMessageDialog(this, "Médico actualizado.");
            limpiar(); cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar.");
        }
    }

    private void eliminar() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un médico."); return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "¿Desactivar este médico?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (medicoDAO.eliminar(idUsuarioSeleccionado)) {
                JOptionPane.showMessageDialog(this, "Médico desactivado.");
                limpiar(); cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al desactivar.");
            }
        }
    }

    private void cargarFila() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) return;
        idUsuarioSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtDni.setText((String) modeloTabla.getValueAt(fila, 1));
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 2));
        txtCmp.setText((String) modeloTabla.getValueAt(fila, 4));
    }

    private boolean validarCampos() {
        if (txtDni.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()
            || txtCmp.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "DNI, Nombre y CMP son obligatorios.");
            return false;
        }
        if (!txtDni.getText().trim().matches("\\d{8}")) {
            JOptionPane.showMessageDialog(this, "El DNI debe tener 8 dígitos.");
            return false;
        }
        return true;
    }

    private Medico construirMedico() {
        Medico m = new Medico(txtCmp.getText().trim(), null, new java.util.ArrayList<>());
        m.setDni(txtDni.getText().trim());
        m.setNombre(txtNombre.getText().trim());
        m.setCorreo(txtCorreo.getText().trim());
        m.setPassword(txtPassword.getText().trim());
        return m;
    }

    private void limpiar() {
        idUsuarioSeleccionado = -1;
        txtDni.setText(""); txtNombre.setText(""); txtApellido.setText("");
        txtCorreo.setText(""); txtCmp.setText(""); txtPassword.setText("");
        tabla.clearSelection();
    }
}