package dao;

import conexion.ConexionBD;
import modelo.Paciente;

import java.sql.*;
import java.util.ArrayList;


public class PacienteDAO {


    public boolean registrar(Paciente paciente, String apellido) {
        String sqlU = "INSERT INTO usuarios (dni, nombre, apellido, correo, "
                    + "password, rol) VALUES (?, ?, ?, ?, ?, 'PACIENTE')";
        String sqlP = "INSERT INTO pacientes (id_usuario, seguro, telefono) "
                    + "VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.conectar();
            conn.setAutoCommit(false);

            PreparedStatement psU = conn.prepareStatement(
                    sqlU, Statement.RETURN_GENERATED_KEYS);
            psU.setString(1, paciente.getDni());
            psU.setString(2, paciente.getNombre());
            psU.setString(3, apellido);
            psU.setString(4, paciente.getCorreo());
            psU.setString(5, paciente.getPassword());
            psU.executeUpdate();

            ResultSet keys = psU.getGeneratedKeys();
            if (!keys.next()) throw new SQLException("No se generó ID de usuario");
            int idUsuario = keys.getInt(1);

            PreparedStatement psP = conn.prepareStatement(sqlP);
            psP.setInt(1, idUsuario);
            psP.setString(2, paciente.getSeguro());
            psP.setString(3, paciente.getTelefono());
            psP.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLIntegrityConstraintViolationException ex) {
            System.out.println("DNI o correo ya registrado: " + ex.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            return false;
        } catch (SQLException ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.out.println("Error al registrar paciente: " + ex.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
    }

    public boolean actualizar(int idUsuario, String nombre, String apellido,
                              String correo, String seguro, String telefono) {
        String sqlU = "UPDATE usuarios SET nombre=?, apellido=?, correo=? "
                    + "WHERE id_usuario=?";
        String sqlP = "UPDATE pacientes SET seguro=?, telefono=? "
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

            PreparedStatement psP = conn.prepareStatement(sqlP);
            psP.setString(1, seguro);
            psP.setString(2, telefono);
            psP.setInt(3, idUsuario);
            psP.executeUpdate();

            conn.commit();
            return true;
        } catch (SQLException ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.out.println("Error al actualizar paciente: " + ex.getMessage());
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
            System.out.println("Error al eliminar paciente: " + ex.getMessage());
            return false;
        }
    }

    public ArrayList<Paciente> listar() {
        ArrayList<Paciente> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.dni, u.nombre, u.apellido, "
                   + "u.correo, p.seguro, p.telefono "
                   + "FROM usuarios u "
                   + "JOIN pacientes p ON u.id_usuario = p.id_usuario "
                   + "WHERE u.activo = TRUE AND u.rol = 'PACIENTE' "
                   + "ORDER BY u.nombre";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            System.out.println("Error al listar pacientes: " + ex.getMessage());
        }
        return lista;
    }

    public Paciente buscarPorDni(String dni) {
        String sql = "SELECT u.id_usuario, u.dni, u.nombre, u.apellido, "
                   + "u.correo, p.seguro, p.telefono "
                   + "FROM usuarios u "
                   + "JOIN pacientes p ON u.id_usuario = p.id_usuario "
                   + "WHERE u.dni = ? AND u.activo = TRUE";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            System.out.println("Error al buscar paciente por DNI: " + ex.getMessage());
        }
        return null;
    }

    public Paciente buscarPorIdUsuario(int idUsuario) {
        String sql = "SELECT u.id_usuario, u.dni, u.nombre, u.apellido, "
                   + "u.correo, p.seguro, p.telefono "
                   + "FROM usuarios u "
                   + "JOIN pacientes p ON u.id_usuario = p.id_usuario "
                   + "WHERE u.id_usuario = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            System.out.println("Error al buscar paciente: " + ex.getMessage());
        }
        return null;
    }

    private Paciente mapear(ResultSet rs) throws SQLException {
        Paciente p = new Paciente(
            rs.getString("seguro"),
            rs.getString("telefono"),
            new ArrayList<>()
        );
        p.setId(rs.getInt("id_usuario"));
        p.setDni(rs.getString("dni"));
        p.setNombre(rs.getString("nombre"));
        p.setCorreo(rs.getString("correo"));
        return p;
    }
}