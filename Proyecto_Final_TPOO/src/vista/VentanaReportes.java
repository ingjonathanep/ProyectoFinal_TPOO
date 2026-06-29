package vista;

import dao.CitaDAO;
import modelo.Reporte;
 
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

class VentanaReportes extends JFrame {
	 
    private JTextField txtFecha;
    private JLabel lblTotal, lblAtendidas, lblCanceladas, lblNoPresentadas;
    private final CitaDAO citaDAO = new CitaDAO();
 
    public VentanaReportes() {
        setTitle("Reportes Diarios — Administrador");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
    }
 
    private void initComponentes() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
 
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Fecha (YYYY-MM-DD):"), gbc);
        txtFecha = new JTextField(LocalDate.now().toString(), 14);
        gbc.gridx = 1; panel.add(txtFecha, gbc);
 
        JButton btnGenerar = new JButton("Generar Reporte");
        btnGenerar.setBackground(new Color(0, 102, 153));
        btnGenerar.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(btnGenerar, gbc);
 
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Total de citas:"), gbc);
        lblTotal = new JLabel("—"); gbc.gridx = 1; panel.add(lblTotal, gbc);
 
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Atendidas:"), gbc);
        lblAtendidas = new JLabel("—"); gbc.gridx = 1; panel.add(lblAtendidas, gbc);
 
        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Canceladas:"), gbc);
        lblCanceladas = new JLabel("—"); gbc.gridx = 1; panel.add(lblCanceladas, gbc);
 
        gbc.gridx = 0; gbc.gridy = 5; panel.add(new JLabel("No presentadas:"), gbc);
        lblNoPresentadas = new JLabel("—"); gbc.gridx = 1; panel.add(lblNoPresentadas, gbc);
 
        add(panel);
 
        btnGenerar.addActionListener(e -> generarReporte());
    }
 
    private void generarReporte() {
        try {
            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
            int[] datos = citaDAO.reporteDiario(fecha);
 
            lblTotal.setText(String.valueOf(datos[0]));
            lblAtendidas.setText(String.valueOf(datos[1]));
            lblCanceladas.setText(String.valueOf(datos[2]));
            lblNoPresentadas.setText(String.valueOf(datos[3]));
 
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Use YYYY-MM-DD");
        }
    }
}