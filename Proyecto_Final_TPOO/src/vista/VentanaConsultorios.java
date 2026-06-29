package vista;


import dao.ConsultorioDAO;
import modelo.Consultorio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

//═══════════════════════════════════════════════════════════════
// VENTANA CONSULTORIOS — Fase 8 (RF21)
//═══════════════════════════════════════════════════════════════
class VentanaConsultorios extends JFrame {

   private JTextField txtNumero, txtPiso;
   private JCheckBox  chkDisponible;
   private JButton    btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
   private JTable     tabla;
   private DefaultTableModel modeloTabla;

   private final ConsultorioDAO dao = new ConsultorioDAO();
   private int idSeleccionado = -1;

   public VentanaConsultorios() {
       setTitle("Gestión de Consultorios");
       setSize(520, 440);
       setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
       setLocationRelativeTo(null);
       initComponentes();
       cargarTabla();
   }

   private void initComponentes() {
       setLayout(new BorderLayout(10, 10));

       JPanel pForm = new JPanel(new GridBagLayout());
       pForm.setBorder(BorderFactory.createTitledBorder("Datos del Consultorio"));
       GridBagConstraints gbc = new GridBagConstraints();
       gbc.insets = new Insets(5, 8, 5, 8);
       gbc.fill = GridBagConstraints.HORIZONTAL;

       // Número
       gbc.gridx = 0; gbc.gridy = 0; pForm.add(new JLabel("Número:"), gbc);
       txtNumero = new JTextField(10);
       gbc.gridx = 1; pForm.add(txtNumero, gbc);

       // Piso
       gbc.gridx = 0; gbc.gridy = 1; pForm.add(new JLabel("Piso:"), gbc);
       txtPiso = new JTextField(5);
       gbc.gridx = 1; pForm.add(txtPiso, gbc);

       // Disponible
       gbc.gridx = 0; gbc.gridy = 2; pForm.add(new JLabel("Disponible:"), gbc);
       chkDisponible = new JCheckBox();
       chkDisponible.setSelected(true);
       gbc.gridx = 1; pForm.add(chkDisponible, gbc);

       // Botones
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

       // Tabla
       modeloTabla = new DefaultTableModel(
           new String[]{"ID", "Número", "Piso", "Disponible"}, 0) {
           @Override public boolean isCellEditable(int r, int c) { return false; }
       };
       tabla = new JTable(modeloTabla);
       tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
       tabla.getColumnModel().getColumn(0).setMaxWidth(40);
       add(new JScrollPane(tabla), BorderLayout.CENTER);

       // Listeners
       btnGuardar.addActionListener(e -> guardar());
       btnActualizar.addActionListener(e -> actualizar());
       btnEliminar.addActionListener(e -> eliminar());
       btnLimpiar.addActionListener(e -> limpiar());
       tabla.getSelectionModel().addListSelectionListener(
           e -> { if (!e.getValueIsAdjusting()) cargarFila(); });
   }

   private void guardar() {
       if (!validar()) return;
       Consultorio c = new Consultorio(0, txtNumero.getText().trim(),
           Integer.parseInt(txtPiso.getText().trim()), chkDisponible.isSelected());
       if (dao.registrar(c)) {
           JOptionPane.showMessageDialog(this, "Consultorio registrado.");
           limpiar(); cargarTabla();
       } else JOptionPane.showMessageDialog(this, "Error al registrar.");
   }

   private void actualizar() {
       if (idSeleccionado == -1) {
           JOptionPane.showMessageDialog(this, "Seleccione un consultorio."); return;
       }
       if (!validar()) return;
       Consultorio c = new Consultorio(idSeleccionado, txtNumero.getText().trim(),
           Integer.parseInt(txtPiso.getText().trim()), chkDisponible.isSelected());
       if (dao.actualizar(c)) {
           JOptionPane.showMessageDialog(this, "Consultorio actualizado.");
           limpiar(); cargarTabla();
       } else JOptionPane.showMessageDialog(this, "Error al actualizar.");
   }

   private void eliminar() {
       if (idSeleccionado == -1) {
           JOptionPane.showMessageDialog(this, "Seleccione un consultorio."); return;
       }
       int ok = JOptionPane.showConfirmDialog(this,
           "¿Eliminar consultorio?", "Confirmar", JOptionPane.YES_NO_OPTION);
       if (ok == JOptionPane.YES_OPTION && dao.eliminar(idSeleccionado)) {
           JOptionPane.showMessageDialog(this, "Eliminado.");
           limpiar(); cargarTabla();
       }
   }

   private void cargarTabla() {
       modeloTabla.setRowCount(0);
       for (Consultorio c : dao.listar()) {
           modeloTabla.addRow(new Object[]{
               c.getIdConsultorio(), c.getNumero(),
               c.getPiso(), c.isDisponible() ? "Sí" : "No"
           });
       }
   }

   private void cargarFila() {
       int fila = tabla.getSelectedRow();
       if (fila == -1) return;
       idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
       txtNumero.setText((String) modeloTabla.getValueAt(fila, 1));
       txtPiso.setText(String.valueOf(modeloTabla.getValueAt(fila, 2)));
       chkDisponible.setSelected("Sí".equals(modeloTabla.getValueAt(fila, 3)));
   }

   private boolean validar() {
       if (txtNumero.getText().trim().isEmpty() || txtPiso.getText().trim().isEmpty()) {
           JOptionPane.showMessageDialog(this, "Número y Piso son obligatorios."); return false;
       }
       try { Integer.parseInt(txtPiso.getText().trim()); }
       catch (NumberFormatException e) {
           JOptionPane.showMessageDialog(this, "El piso debe ser un número."); return false;
       }
       return true;
   }

   private void limpiar() {
       idSeleccionado = -1;
       txtNumero.setText(""); txtPiso.setText("");
       chkDisponible.setSelected(true);
       tabla.clearSelection();
   }

   private JButton btn(String texto, Color color) {
       JButton b = new JButton(texto);
       b.setBackground(color); b.setForeground(Color.WHITE);
       return b;
   }
}
