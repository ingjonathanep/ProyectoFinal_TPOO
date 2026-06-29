package vista;

import modelo.*;
 
import javax.swing.*;
import java.awt.*;

class VentanaMedico extends JFrame {
	 
    private final Medico medico;
 
    public VentanaMedico(Medico medico) {
        this.medico = medico;
        setTitle("Panel del Médico — " + medico.getNombre());
        setSize(400, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
    }
 
    private void initComponentes() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
 
        JLabel bienvenida = new JLabel(
            "Dr(a). " + medico.getNombre(), SwingConstants.CENTER);
        bienvenida.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(bienvenida);
 
        JButton btnAgenda = boton("Mi Agenda del Día");
        JButton btnSalir  = boton("Cerrar Sesión");
 
        panel.add(btnAgenda);
        panel.add(new JLabel()); // espacio
        panel.add(btnSalir);
 
        add(panel);
 
        btnAgenda.addActionListener(e ->
            new VentanaAgendaMedico(medico).setVisible(true));
 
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
 