package dao;

import conexion.ConexionBD;
import modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class CitaDAO {

    public int registrar(Cita cita) {
        String sql = "INSERT INTO citas (codigo_confirmacion, id_paciente, id_medico, "
                   + "id_consultorio, fecha, hora, motivo_consulta, estado) "
                   + "VALUES (?, "
                   + "(SELECT id_paciente FROM pacientes WHERE id_usuario = ?), "
                   + "(SELECT id_medico   FROM medicos   WHERE id_usuario = ?), "
                   + "?, ?, ?, ?, 'RESERVADO')";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cita.getCodigoConfirmacion());
            ps.setInt(2, cita.getPaciente().getId());      // id_usuario → subquery → id_paciente
            ps.setInt(3, cita.getMedico().getId());        // id_usuario → subquery → id_medico
            ps.setInt(4, cita.getConsultorio().getIdConsultorio());
            ps.setDate(5, Date.valueOf(cita.getFecha()));
            ps.setTime(6, Time.valueOf(cita.getHora()));
            ps.setString(7, cita.getMotivoConsulta());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);

        } catch (SQLException ex) {
            System.out.println("Error al registrar cita: " + ex.getMessage());
        }
        return -1;
    }

    public boolean validarCitaDuplicada(int idUsuarioPaciente,
                                        int idEspecialidad,
                                        LocalDate fecha) {
        String sql = "SELECT COUNT(*) FROM citas c "
                   + "JOIN pacientes p ON c.id_paciente = p.id_paciente "
                   + "JOIN medicos   m ON c.id_medico   = m.id_medico "
                   + "WHERE p.id_usuario = ? "
                   + "  AND m.id_especialidad = ? "
                   + "  AND c.fecha = ? "
                   + "  AND c.estado IN ('RESERVADO','EN_ATENCION')";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuarioPaciente);
            ps.setInt(2, idEspecialidad);
            ps.setDate(3, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException ex) {
            System.out.println("Error validando duplicado: " + ex.getMessage());
        }
        return false;
    }

    public int contarCitasMedicoEnFecha(int idUsuarioMedico, LocalDate fecha) {
        String sql = "SELECT COUNT(*) FROM citas c "
                   + "JOIN medicos m ON c.id_medico = m.id_medico "
                   + "WHERE m.id_usuario = ? AND c.fecha = ? "
                   + "  AND c.estado NOT IN ('CANCELADO')";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuarioMedico);
            ps.setDate(2, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            System.out.println("Error contando citas: " + ex.getMessage());
        }
        return 0;
    }

    public boolean cancelar(int idCita) {
        String sql = "UPDATE citas SET estado = 'CANCELADO' "
                   + "WHERE id_cita = ? AND estado = 'RESERVADO'";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al cancelar cita: " + ex.getMessage());
            return false;
        }
    }

    public boolean reprogramar(int idCita, LocalDate nuevaFecha,
                               LocalTime nuevaHora, int nuevoIdConsultorio) {
        String sql = "UPDATE citas SET fecha=?, hora=?, id_consultorio=? "
                   + "WHERE id_cita=? AND estado='RESERVADO'";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(nuevaFecha));
            ps.setTime(2, Time.valueOf(nuevaHora));
            ps.setInt(3, nuevoIdConsultorio);
            ps.setInt(4, idCita);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al reprogramar cita: " + ex.getMessage());
            return false;
        }
    }

    public ArrayList<Cita> historialPorPaciente(int idUsuarioPaciente) {
        ArrayList<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.id_cita, c.codigo_confirmacion, c.fecha, c.hora, "
                   + "c.motivo_consulta, c.diagnostico, c.indicaciones, c.estado, "
                   + "u.id_usuario AS id_med, u.nombre AS nom_med, "
                   + "e.nombre AS nom_esp, "
                   + "co.id_consultorio, co.numero, co.piso "
                   + "FROM citas c "
                   + "JOIN pacientes p   ON c.id_paciente = p.id_paciente "
                   + "JOIN medicos   m   ON c.id_medico   = m.id_medico "
                   + "JOIN usuarios  u   ON m.id_usuario  = u.id_usuario "
                   + "JOIN especialidades e ON m.id_especialidad = e.id_especialidad "
                   + "JOIN consultorios co  ON c.id_consultorio  = co.id_consultorio "
                   + "WHERE p.id_usuario = ? "
                   + "ORDER BY c.fecha DESC, c.hora DESC";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuarioPaciente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearResumen(rs));
        } catch (SQLException ex) {
            System.out.println("Error al obtener historial: " + ex.getMessage());
        }
        return lista;
    }

    public ArrayList<Cita> agendaMedicoPorFecha(int idUsuarioMedico, LocalDate fecha) {
        ArrayList<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.id_cita, c.codigo_confirmacion, c.fecha, c.hora, "
                   + "c.motivo_consulta, c.diagnostico, c.indicaciones, c.estado, "
                   + "u.id_usuario AS id_pac, u.nombre AS nom_pac, "
                   + "co.id_consultorio, co.numero, co.piso "
                   + "FROM citas c "
                   + "JOIN pacientes p  ON c.id_paciente = p.id_paciente "
                   + "JOIN usuarios  u  ON p.id_usuario  = u.id_usuario "
                   + "JOIN medicos   m  ON c.id_medico   = m.id_medico "
                   + "JOIN consultorios co ON c.id_consultorio = co.id_consultorio "
                   + "WHERE m.id_usuario = ? AND c.fecha = ? "
                   + "ORDER BY c.hora ASC";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuarioMedico);
            ps.setDate(2, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearAgenda(rs));
        } catch (SQLException ex) {
            System.out.println("Error al obtener agenda: " + ex.getMessage());
        }
        return lista;
    }

    public boolean actualizarEstado(int idCita, EstadoCita estado,
                                    String diagnostico, String indicaciones) {
        String sql = "UPDATE citas SET estado=?, diagnostico=?, indicaciones=? "
                   + "WHERE id_cita=?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setString(2, diagnostico);
            ps.setString(3, indicaciones);
            ps.setInt(4, idCita);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error al cambiar estado de cita: " + ex.getMessage());
            return false;
        }
    }

    public int[] reporteDiario(LocalDate fecha) {
        int[] datos = {0, 0, 0, 0};
        String sql = "SELECT estado, COUNT(*) AS total "
                   + "FROM citas WHERE fecha = ? "
                   + "GROUP BY estado";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String estado = rs.getString("estado");
                int cant = rs.getInt("total");
                datos[0] += cant;
                switch (estado) {
                    case "ATENDIDO":      datos[1] += cant; break;
                    case "CANCELADO":     datos[2] += cant; break;
                    case "NO_PRESENTADO": datos[3] += cant; break;
                }
            }
        } catch (SQLException ex) {
            System.out.println("Error en reporte diario: " + ex.getMessage());
        }
        return datos;
    }

    public Cita buscarPorCodigo(String codigo) {
        String sql = "SELECT c.id_cita, c.codigo_confirmacion, c.fecha, c.hora, "
                   + "c.motivo_consulta, c.diagnostico, c.indicaciones, c.estado, "
                   + "u.id_usuario AS id_med, u.nombre AS nom_med, "
                   + "e.nombre AS nom_esp, "
                   + "co.id_consultorio, co.numero, co.piso "
                   + "FROM citas c "
                   + "JOIN medicos   m  ON c.id_medico  = m.id_medico "
                   + "JOIN usuarios  u  ON m.id_usuario = u.id_usuario "
                   + "JOIN especialidades e ON m.id_especialidad = e.id_especialidad "
                   + "JOIN consultorios co  ON c.id_consultorio  = co.id_consultorio "
                   + "WHERE c.codigo_confirmacion = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearResumen(rs);
        } catch (SQLException ex) {
            System.out.println("Error al buscar cita por código: " + ex.getMessage());
        }
        return null;
    }

    private Cita mapearResumen(ResultSet rs) throws SQLException {
        Medico medico = new Medico(null,
            new Especialidad(0, rs.getString("nom_esp"), null),
            new ArrayList<>());
        medico.setId(rs.getInt("id_med"));
        medico.setNombre(rs.getString("nom_med"));

        Consultorio cons = new Consultorio(
            rs.getInt("id_consultorio"),
            rs.getString("numero"),
            rs.getInt("piso"), true);

        Cita c = new Cita(
            rs.getInt("id_cita"),
            rs.getString("codigo_confirmacion"),
            null,   
            medico,
            cons,
            rs.getDate("fecha").toLocalDate(),
            rs.getTime("hora").toLocalTime(),
            rs.getString("motivo_consulta"),
            rs.getString("diagnostico"),
            rs.getString("indicaciones"),
            EstadoCita.valueOf(rs.getString("estado"))
        );
        return c;
    }

    private Cita mapearAgenda(ResultSet rs) throws SQLException {
        Paciente paciente = new Paciente(null, null, new ArrayList<>());
        paciente.setId(rs.getInt("id_pac"));
        paciente.setNombre(rs.getString("nom_pac"));

        Consultorio cons = new Consultorio(
            rs.getInt("id_consultorio"),
            rs.getString("numero"),
            rs.getInt("piso"), true);

        return new Cita(
            rs.getInt("id_cita"),
            rs.getString("codigo_confirmacion"),
            paciente,
            null,   
            cons,
            rs.getDate("fecha").toLocalDate(),
            rs.getTime("hora").toLocalTime(),
            rs.getString("motivo_consulta"),
            rs.getString("diagnostico"),
            rs.getString("indicaciones"),
            EstadoCita.valueOf(rs.getString("estado"))
        );
    }
}