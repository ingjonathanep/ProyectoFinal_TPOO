package dao;

import conexion.ConexionBD;
import modelo.Especialidad;

import java.sql.*;
import java.util.ArrayList;


public class EspecialidadDAO {

    public boolean registrar(Especialidad e) {
        String sql = "INSERT INTO especialidades (nombre, descripcion) VALUES (?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDescripcion());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al registrar especialidad: " + ex.getMessage());
            return false;
        }
    }

    public boolean actualizar(Especialidad e) {
        String sql = "UPDATE especialidades SET nombre = ?, descripcion = ? "
                   + "WHERE id_especialidad = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDescripcion());
            ps.setInt(3, e.getIdEspecialidad());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al actualizar especialidad: " + ex.getMessage());
            return false;
        }
    }
    
    public boolean eliminar(int idEspecialidad) {
        String sql = "DELETE FROM especialidades WHERE id_especialidad = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEspecialidad);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al eliminar especialidad: " + ex.getMessage());
            return false;
        }
    }

    public ArrayList<Especialidad> listar() {
        ArrayList<Especialidad> lista = new ArrayList<>();
        String sql = "SELECT * FROM especialidades ORDER BY nombre";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException ex) {
            System.out.println("Error al listar especialidades: " + ex.getMessage());
        }
        return lista;
    }

    public Especialidad buscarPorId(int id) {
        String sql = "SELECT * FROM especialidades WHERE id_especialidad = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            System.out.println("Error al buscar especialidad: " + ex.getMessage());
        }
        return null;
    }

    private Especialidad mapear(ResultSet rs) throws SQLException {
        return new Especialidad(
            rs.getInt("id_especialidad"),
            rs.getString("nombre"),
            rs.getString("descripcion")
        );
    }
}