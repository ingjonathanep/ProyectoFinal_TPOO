package dao;

import conexion.ConexionBD;
import modelo.Especialidad;
import modelo.Medico;

import java.sql.*;
import java.util.ArrayList;


public class MedicoDAO {

    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();

    public boolean registrar(Medico medico, String apellido,
                             String cmp, int idEspec) {
        String sqlUsuario = "INSERT INTO usuarios (dni, nombre, apellido, correo, "
                          + "password, rol) VALUES (?, ?, ?, ?, ?, 'MEDICO')";
        String sqlMedico  = "INSERT INTO medicos (id_usuario, cmp, id_especialidad) "
                          + "VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.conectar();
            conn.setAutoCommit(false);  

            PreparedStatement psU = conn.prepareStatement(
                    sqlUsuario, Statement.RETURN_GENERATED_KEYS);
            psU.setString(1, medico.getDni());
            psU.setString(2, medico.getNombre());
            psU.setString(3, apellido);
            psU.setString(4, medico.getCorreo());
            psU.setString(5, medico.getPassword());
            psU.executeUpdate();

            ResultSet keys = psU.getGeneratedKeys();
            if (!keys.next()) throw new SQLException("No se generó ID de usuario");
            int idUsuario = keys.getInt(1);

            PreparedStatement psM = conn.prepareStatement(sqlMedico);
            psM.setInt(1, idUsuario);
            psM.setString(2, cmp);
            psM.setInt(3, idEspec);
            psM.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLException ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.out.println("Error al registrar médico: " + ex.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
    }

    public boolean actualizar(int idUsuario, String nombre, String apellido,
                              String correo, String cmp, int idEspec) {
        String sqlU = "UPDATE usuarios SET nombre=?, apellido=?, correo=? "
                    + "WHERE id_usuario=?";
        String sqlM = "UPDATE medicos SET cmp=?, id_especialidad=? "
                    + "WHERE id_usuario=?";

        Connection conn = null;
        try {
            conn = ConexionBD.conectar();
            conn.setAutoCommit(false);

            PreparedStatement psU = conn.prepareStatement(sqlU);
            psU.setString(1, nombre);
            psU.setString(2, apellido);
            psU.setString(3, correo);
            psU.setInt(4, idUsuario);
            psU.executeUpdate();

            PreparedStatement psM = conn.prepareStatement(sqlM);
            psM.setString(1, cmp);
            psM.setInt(2, idEspec);
            psM.setInt(3, idUsuario);
            psM.executeUpdate();

            conn.commit();
            return true;
        } catch (SQLException ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.out.println("Error al actualizar médico: " + ex.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
    }

    public boolean eliminar(int idUsuario) {
        String sql = "UPDATE usuarios SET activo = FALSE WHERE id_usuario = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al eliminar médico: " + ex.getMessage());
            return false;
        }
    }

    public ArrayList<Medico> listar() {
        ArrayList<Medico> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.dni, u.nombre, u.apellido, "
                   + "u.correo, m.cmp, e.id_especialidad, e.nombre AS nom_esp, "
                   + "e.descripcion "
                   + "FROM usuarios u "
                   + "JOIN medicos m ON u.id_usuario = m.id_usuario "
                   + "JOIN especialidades e ON m.id_especialidad = e.id_especialidad "
                   + "WHERE u.activo = TRUE AND u.rol = 'MEDICO' "
                   + "ORDER BY u.nombre";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            System.out.println("Error al listar médicos: " + ex.getMessage());
        }
        return lista;
    }

    public ArrayList<Medico> listarPorEspecialidad(int idEspecialidad) {
        ArrayList<Medico> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.dni, u.nombre, u.apellido, "
                   + "u.correo, m.cmp, e.id_especialidad, e.nombre AS nom_esp, "
                   + "e.descripcion "
                   + "FROM usuarios u "
                   + "JOIN medicos m ON u.id_usuario = m.id_usuario "
                   + "JOIN especialidades e ON m.id_especialidad = e.id_especialidad "
                   + "WHERE u.activo = TRUE AND e.id_especialidad = ? "
                   + "ORDER BY u.nombre";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEspecialidad);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            System.out.println("Error al listar médicos por especialidad: " + ex.getMessage());
        }
        return lista;
    }

    public Medico buscarPorIdUsuario(int idUsuario) {
        String sql = "SELECT u.id_usuario, u.dni, u.nombre, u.apellido, "
                   + "u.correo, m.cmp, e.id_especialidad, e.nombre AS nom_esp, "
                   + "e.descripcion "
                   + "FROM usuarios u "
                   + "JOIN medicos m ON u.id_usuario = m.id_usuario "
                   + "JOIN especialidades e ON m.id_especialidad = e.id_especialidad "
                   + "WHERE u.id_usuario = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            System.out.println("Error al buscar médico: " + ex.getMessage());
        }
        return null;
    }

    private Medico mapear(ResultSet rs) throws SQLException {
        Especialidad esp = new Especialidad(
            rs.getInt("id_especialidad"),
            rs.getString("nom_esp"),
            rs.getString("descripcion")
        );
        Medico m = new Medico(rs.getString("cmp"), esp, new ArrayList<>());
        m.setId(rs.getInt("id_usuario"));
        m.setDni(rs.getString("dni"));
        m.setNombre(rs.getString("nombre"));
        m.setCorreo(rs.getString("correo"));
        return m;
    }
}