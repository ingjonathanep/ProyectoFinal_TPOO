package dao;

import conexion.ConexionBD;
import modelo.Administrador;
import modelo.Medico;
import modelo.Paciente;
import modelo.Usuario;

import java.sql.*;
import java.util.ArrayList;


public class UsuarioDAO {

   
    public boolean registrarUsuario(Usuario usuario, String apellido, String rol) {

        String sql = "INSERT INTO usuarios (dni, nombre, apellido, correo, password, rol) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getDni());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, apellido);
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getPassword());   
            ps.setString(6, rol);

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar usuario: " + e.getMessage());
            return false;
        }
    }
    
    public Usuario buscarPorDni(String dni) {

        String sql = "SELECT * FROM usuarios WHERE dni = ? AND activo = TRUE";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dni);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return construirUsuarioPorRol(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar usuario por DNI: " + e.getMessage());
        }

        return null;
    }

   
    public Usuario login(String dni, String password) {

        // TODO: cuando implementes hash, comparar con BCrypt.checkpw()
        String sql = "SELECT * FROM usuarios "
                   + "WHERE dni = ? AND password = ? AND activo = TRUE";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dni);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return construirUsuarioPorRol(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error en login: " + e.getMessage());
        }

        return null; 
    }
  
    public boolean actualizarUsuario(int idUsuario, String nombre,
                                     String apellido, String correo) {

        String sql = "UPDATE usuarios SET nombre = ?, apellido = ?, correo = ? "
                   + "WHERE id_usuario = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, apellido);
            ps.setString(3, correo);
            ps.setInt(4, idUsuario);

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar usuario: " + e.getMessage());
            return false;
        }
    }
    
    public boolean actualizarPassword(int idUsuario, String nuevaPass) {

        String sql = "UPDATE usuarios SET password = ? WHERE id_usuario = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevaPass);
            ps.setInt(2, idUsuario);

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar contraseña: " + e.getMessage());
            return false;
        }
    }

  
    public boolean eliminarUsuario(int idUsuario) {

        String sql = "UPDATE usuarios SET activo = FALSE WHERE id_usuario = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar usuario: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Usuario> listarTodos() {

        ArrayList<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE activo = TRUE ORDER BY nombre";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(construirUsuarioPorRol(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar usuarios: " + e.getMessage());
        }

        return lista;
    }

   
    private Usuario construirUsuarioPorRol(ResultSet rs) throws SQLException {

        String rol = rs.getString("rol");
        Usuario usuario;

        switch (rol) {
            case "PACIENTE":               
                usuario = new Paciente(null, null, new ArrayList<>());
                break;

            case "MEDICO":
                usuario = new Medico(null, null, new ArrayList<>());
                break;

            case "ADMINISTRADOR":
            default:
                usuario = new Administrador();
                break;
        }
       
        usuario.setId(rs.getInt("id_usuario"));
        usuario.setDni(rs.getString("dni"));
        usuario.setNombre(rs.getString("nombre"));
        usuario.setCorreo(rs.getString("correo"));
        usuario.setPassword(rs.getString("password"));

        return usuario;
    }
}