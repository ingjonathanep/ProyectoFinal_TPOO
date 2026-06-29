package vista;

import dao.UsuarioDAO;
import modelo.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDateTime;


public class VentanaLogin extends JFrame {

    private JTextField txtDni;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JLabel lblMensaje;

    private int intentosFallidos = 0;
    private LocalDateTime bloqueadoHasta = null;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public VentanaLogin() {
        setTitle("SiCitaMed — Iniciar Sesión");
        setSize(380, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponentes();
    }
    private void initComponentes() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel lblTitulo = new JLabel("Sistema de Citas Médicas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 14));

        GridBagConstraints cTitulo = new GridBagConstraints();
        cTitulo.gridx = 0;
        cTitulo.gridy = 0;
        cTitulo.gridwidth = 2;
        cTitulo.insets = new Insets(5, 5, 5, 5);
        cTitulo.fill = GridBagConstraints.HORIZONTAL;

        panel.add(lblTitulo, cTitulo);

        JLabel lblDni = new JLabel("DNI:");

        GridBagConstraints cLblDni = new GridBagConstraints();
        cLblDni.gridx = 0;
        cLblDni.gridy = 1;
        cLblDni.insets = new Insets(5, 5, 5, 5);
        cLblDni.fill = GridBagConstraints.HORIZONTAL;

        panel.add(lblDni, cLblDni);

        txtDni = new JTextField(15);

        GridBagConstraints cTxtDni = new GridBagConstraints();
        cTxtDni.gridx = 1;
        cTxtDni.gridy = 1;
        cTxtDni.insets = new Insets(5, 5, 5, 5);
        cTxtDni.fill = GridBagConstraints.HORIZONTAL;

        panel.add(txtDni, cTxtDni);

        JLabel lblPassword = new JLabel("Contraseña:");

        GridBagConstraints cLblPass = new GridBagConstraints();
        cLblPass.gridx = 0;
        cLblPass.gridy = 2;
        cLblPass.insets = new Insets(5, 5, 5, 5);
        cLblPass.fill = GridBagConstraints.HORIZONTAL;

        panel.add(lblPassword, cLblPass);

        txtPassword = new JPasswordField(15);

        GridBagConstraints cTxtPass = new GridBagConstraints();
        cTxtPass.gridx = 1;
        cTxtPass.gridy = 2;
        cTxtPass.insets = new Insets(5, 5, 5, 5);
        cTxtPass.fill = GridBagConstraints.HORIZONTAL;

        panel.add(txtPassword, cTxtPass);

        btnIngresar = new JButton("Ingresar");
        btnIngresar.setBackground(new Color(0, 102, 153));
        btnIngresar.setForeground(Color.WHITE);

        GridBagConstraints cBtn = new GridBagConstraints();
        cBtn.gridx = 0;
        cBtn.gridy = 3;
        cBtn.gridwidth = 2;
        cBtn.insets = new Insets(5, 5, 5, 5);
        cBtn.fill = GridBagConstraints.HORIZONTAL;

        panel.add(btnIngresar, cBtn);

        lblMensaje = new JLabel("", SwingConstants.CENTER);
        lblMensaje.setForeground(Color.RED);

        GridBagConstraints cMsg = new GridBagConstraints();
        cMsg.gridx = 0;
        cMsg.gridy = 4;
        cMsg.gridwidth = 2;
        cMsg.insets = new Insets(5, 5, 5, 5);
        cMsg.fill = GridBagConstraints.HORIZONTAL;

        panel.add(lblMensaje, cMsg);

        add(panel);

        btnIngresar.addActionListener((ActionEvent e) -> intentarLogin());
        txtPassword.addActionListener((ActionEvent e) -> intentarLogin());
    }

    private void intentarLogin() {
        if (bloqueadoHasta != null && LocalDateTime.now().isBefore(bloqueadoHasta)) {
            long minutos = java.time.Duration.between(
                LocalDateTime.now(), bloqueadoHasta).toMinutes() + 1;
            lblMensaje.setText("Cuenta bloqueada. Espere " + minutos + " min.");
            return;
        }

        String dni      = txtDni.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (dni.isEmpty() || password.isEmpty()) {
            lblMensaje.setText("Ingrese DNI y contraseña.");
            return;
        }
        if (!dni.matches("\\d{8}")) {
            lblMensaje.setText("El DNI debe tener 8 dígitos.");
            return;
        }

        Usuario usuario = usuarioDAO.login(dni, password);

        if (usuario == null) {
            intentosFallidos++;
            if (intentosFallidos >= 5) {
                bloqueadoHasta = LocalDateTime.now().plusMinutes(15);
                intentosFallidos = 0;
                lblMensaje.setText("Demasiados intentos. Bloqueado 15 min.");
            } else {
                lblMensaje.setText("Credenciales incorrectas. Intento "
                        + intentosFallidos + "/5");
            }
            txtPassword.setText("");
            return;
        }

        intentosFallidos = 0;
        dispose();
        abrirMenuSegunRol(usuario);
    }

    private void abrirMenuSegunRol(Usuario usuario) {
        if (usuario instanceof Paciente) {
            new VentanaPaciente((Paciente) usuario).setVisible(true);
        } else if (usuario instanceof Medico) {
            new VentanaMedico((Medico) usuario).setVisible(true);
        } else if (usuario instanceof Administrador) {
            new VentanaAdmin((Administrador) usuario).setVisible(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaLogin().setVisible(true));
    }
}