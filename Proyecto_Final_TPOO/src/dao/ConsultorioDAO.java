package dao;

import conexion.ConexionBD;
import modelo.Consultorio;

import java.sql.*;
import java.util.ArrayList;

public class ConsultorioDAO {

    public boolean registrar(Consultorio c) {
        String sql = "INSERT INTO consultorios (numero, piso, disponible) "
                   + "VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNumero());
            ps.setInt(2, c.getPiso());
            ps.setBoolean(3, c.isDisponible());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al registrar consultorio: " + ex.getMessage());
            return false;
        }
    }

    public boolean actualizar(Consultorio c) {
        String sql = "UPDATE consultorios SET numero=?, piso=?, disponible=? "
                   + "WHERE id_consultorio=?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNumero());
            ps.setInt(2, c.getPiso());
            ps.setBoolean(3, c.isDisponible());
            ps.setInt(4, c.getIdConsultorio());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al actualizar consultorio: " + ex.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idConsultorio) {
        String sql = "DELETE FROM consultorios WHERE id_consultorio = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idConsultorio);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al eliminar consultorio: " + ex.getMessage());
            return false;
        }
    }

    public ArrayList<Consultorio> listar() {
        ArrayList<Consultorio> lista = new ArrayList<>();
        String sql = "SELECT * FROM consultorios ORDER BY piso, numero";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            System.out.println("Error al listar consultorios: " + ex.getMessage());
        }
        return lista;
    }

    public ArrayList<Consultorio> listarDisponibles() {
        ArrayList<Consultorio> lista = new ArrayList<>();
        String sql = "SELECT * FROM consultorios WHERE disponible = TRUE "
                   + "ORDER BY piso, numero";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            System.out.println("Error al listar consultorios disponibles: " + ex.getMessage());
        }
        return lista;
    }

    public Consultorio buscarPorId(int id) {
        String sql = "SELECT * FROM consultorios WHERE id_consultorio = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            System.out.println("Error al buscar consultorio: " + ex.getMessage());
        }
        return null;
    }

    private Consultorio mapear(ResultSet rs) throws SQLException {
        return new Consultorio(
            rs.getInt("id_consultorio"),
            rs.getString("numero"),
            rs.getInt("piso"),
            rs.getBoolean("disponible")
        );
    }
}