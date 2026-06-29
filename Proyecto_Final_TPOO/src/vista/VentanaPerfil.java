package vista;

import dao.PacienteDAO;
import dao.UsuarioDAO;
import modelo.Paciente;

import javax.swing.*;
import java.awt.*;

class VentanaPerfil extends JFrame {

    private JTextField txtNombre, txtApellido, txtCorreo, txtTelefono, txtSeguro, txtDni;
    private JButton btnGuardar, btnCambiarPass;

    private final Paciente paciente;
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final UsuarioDAO  usuarioDAO  = new UsuarioDAO();

    public VentanaPerfil(Paciente paciente) {
        this.paciente = paciente;
        setTitle("Mi Perfil — " + paciente.getNombre());
        setSize(420, 380);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarDatos();
    }

    private void initComponentes() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        String[] labels = {"DNI:", "Nombre:", "Apellido:", "Correo:", "Teléfono:", "Seguro:"};
        int fila = 0;
        for (String l : labels) {
            gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
            panel.add(new JLabel(l), gbc);
            fila++;
        }

        txtDni      = campoSoloLectura(panel, gbc, 0);  
        txtNombre   = campo(panel, gbc, 1);
        txtApellido = campo(panel, gbc, 2);
        txtCorreo   = campo(panel, gbc, 3);
        txtTelefono = campo(panel, gbc, 4);
        txtSeguro   = campo(panel, gbc, 5);

        fila = 6;

        btnGuardar = new JButton("Guardar Cambios");
        btnGuardar.setBackground(new Color(0, 128, 0));
        btnGuardar.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
        panel.add(btnGuardar, gbc); fila++;

        gbc.gridy = fila;
        panel.add(new JSeparator(), gbc); fila++;

        btnCambiarPass = new JButton("Cambiar Contraseña");
        btnCambiarPass.setBackground(new Color(100, 100, 180));
        btnCambiarPass.setForeground(Color.WHITE);
        gbc.gridy = fila;
        panel.add(btnCambiarPass, gbc);

        add(new JScrollPane(panel));

        btnGuardar.addActionListener(e -> guardarCambios());
        btnCambiarPass.addActionListener(e -> cambiarPassword());
    }

    private JTextField campo(JPanel p, GridBagConstraints gbc, int fila) {
        JTextField tf = new JTextField(18);
        gbc.gridx = 1; gbc.gridy = fila; gbc.weightx = 1;
        p.add(tf, gbc);
        return tf;
    }

    private JTextField campoSoloLectura(JPanel p, GridBagConstraints gbc, int fila) {
        JTextField tf = new JTextField(18);
        tf.setEditable(false);
        tf.setBackground(new Color(230, 230, 230));
        gbc.gridx = 1; gbc.gridy = fila; gbc.weightx = 1;
        p.add(tf, gbc);
        return tf;
    }

    private void cargarDatos() {
        Paciente actualizado = pacienteDAO.buscarPorIdUsuario(paciente.getId());
        if (actualizado != null) {
            txtDni.setText(actualizado.getDni());
            txtNombre.setText(actualizado.getNombre());
            txtCorreo.setText(actualizado.getCorreo());
            txtTelefono.setText(actualizado.getTelefono() != null ? actualizado.getTelefono() : "");
            txtSeguro.setText(actualizado.getSeguro() != null ? actualizado.getSeguro() : "");
        } else {
            txtDni.setText(paciente.getDni());
            txtNombre.setText(paciente.getNombre());
            txtCorreo.setText(paciente.getCorreo());
            txtTelefono.setText(paciente.getTelefono() != null ? paciente.getTelefono() : "");
            txtSeguro.setText(paciente.getSeguro() != null ? paciente.getSeguro() : "");
        }
    }

    private void guardarCambios() {
        String nombre   = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String correo   = txtCorreo.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String seguro   = txtSeguro.getText().trim();

        if (nombre.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y correo son obligatorios.");
            return;
        }
        if (!correo.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "El correo no tiene un formato válido.");
            return;
        }

        if (pacienteDAO.actualizar(paciente.getId(), nombre, apellido,
                correo, seguro, telefono)) {
            // Actualizar objeto en sesión
            paciente.setNombre(nombre);
            paciente.setCorreo(correo);
            JOptionPane.showMessageDialog(this, "Perfil actualizado correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar cambios.");
        }
    }

    private void cambiarPassword() {
        JPasswordField pfActual = new JPasswordField(15);
        JPasswordField pfNueva  = new JPasswordField(15);
        JPasswordField pfConf   = new JPasswordField(15);

        JPanel pPass = new JPanel(new GridLayout(3, 2, 5, 8));
        pPass.add(new JLabel("Contraseña actual:"));  pPass.add(pfActual);
        pPass.add(new JLabel("Nueva contraseña:"));   pPass.add(pfNueva);
        pPass.add(new JLabel("Confirmar nueva:"));    pPass.add(pfConf);

        int result = JOptionPane.showConfirmDialog(this, pPass,
            "Cambiar Contraseña", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String actual = new String(pfActual.getPassword()).trim();
        String nueva  = new String(pfNueva.getPassword()).trim();
        String conf   = new String(pfConf.getPassword()).trim();

        if (actual.isEmpty() || nueva.isEmpty() || conf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.");
            return;
        }

        // Verificar contraseña actual
        if (usuarioDAO.login(paciente.getDni(), actual) == null) {
            JOptionPane.showMessageDialog(this, "La contraseña actual es incorrecta.");
            return;
        }

        if (!nueva.equals(conf)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas nuevas no coinciden.");
            return;
        }

        if (nueva.length() < 6) {
            JOptionPane.showMessageDialog(this, "La nueva contraseña debe tener mínimo 6 caracteres.");
            return;
        }

        if (usuarioDAO.actualizarPassword(paciente.getId(), nueva)) {
            JOptionPane.showMessageDialog(this, "Contraseña actualizada correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, "Error al cambiar contraseña.");
        }
    }
}