package vista;

import modelo.*;
 
import javax.swing.*;
import java.awt.*;

class VentanaPaciente extends JFrame {
 
    private final Paciente paciente;
 
    public VentanaPaciente(Paciente paciente) {
        this.paciente = paciente;
        setTitle("Panel del Paciente — " + paciente.getNombre());
        setSize(420, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
    }
 
    private void initComponentes() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
 
        JLabel bienvenida = new JLabel(
            "Bienvenido, " + paciente.getNombre(), SwingConstants.CENTER);
        bienvenida.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(bienvenida);
 
        JButton btnReservar  = boton("Reservar Cita");
        JButton btnHistorial = boton("Mi Historial de Citas");
        JButton btnPerfil    = boton("Mi Perfil");
        JButton btnSalir     = boton("Cerrar Sesión");
 
        panel.add(btnReservar);
        panel.add(btnHistorial);
        panel.add(btnPerfil);
        panel.add(btnSalir);
 
        add(panel);
 
        btnReservar.addActionListener(e ->
            new VentanaReservaCita(paciente).setVisible(true));
 
        btnHistorial.addActionListener(e ->
            new VentanaHistorial(paciente).setVisible(true));
        
        btnPerfil.addActionListener(e ->
        new VentanaPerfil(paciente).setVisible(true));
        
        btnSalir.addActionListener(e -> {
            dispose();
            new VentanaLogin().setVisible(true);
        });
    }
 
    private JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(new Color(0, 102, 153));
        b.setForeground(Color.WHITE);
        return b;
    }
}