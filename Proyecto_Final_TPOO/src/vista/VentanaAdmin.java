package vista;
import dao.CitaDAO;
import modelo.*;
 
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

class VentanaAdmin extends JFrame {
	 
    private final Administrador admin;
 
    public VentanaAdmin(Administrador admin) {
        this.admin = admin;
        setTitle("Panel Administrador — SiCitaMed");
        setSize(420, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
    }
 
    private void initComponentes() {
        JPanel panel = new JPanel(new GridLayout(7, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
 
        JLabel titulo = new JLabel("Panel de Administración", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(titulo);
 
        JButton[] botones = {
            boton("Gestionar Especialidades"),
            boton("Gestionar Médicos"),
            boton("Gestionar Pacientes"),
            boton("Gestionar Consultorios"),
            boton("Reportes"),
            boton("Cerrar Sesión")
        };
        for (JButton b : botones) panel.add(b);
        add(panel);
 
        botones[0].addActionListener(e -> new VentanaEspecialidades().setVisible(true));
        botones[1].addActionListener(e -> new VentanaMedicos().setVisible(true));
        botones[2].addActionListener(e -> new VentanaPacientes().setVisible(true));
        botones[3].addActionListener(e -> new VentanaConsultorios().setVisible(true));
        botones[4].addActionListener(e -> new VentanaReportes().setVisible(true));
        botones[5].addActionListener(e -> {
            dispose();
            new VentanaLogin().setVisible(true);
        });
    }
 
    private JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(new Color(30, 80, 130));
        b.setForeground(Color.WHITE);
        return b;
    }
}