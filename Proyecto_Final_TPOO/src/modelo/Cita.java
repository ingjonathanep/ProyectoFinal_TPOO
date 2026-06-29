package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Cita {

    private int idCita;

    private String codigoConfirmacion;

    private Paciente paciente;
    private Medico medico;

    private Consultorio consultorio;

    private LocalDate fecha;
    private LocalTime hora;

    private String motivoConsulta;

    private String diagnostico;
    private String indicaciones;

    private EstadoCita estado;

    
    
	public Cita(int idCita, String codigoConfirmacion, Paciente paciente, Medico medico, Consultorio consultorio,
			LocalDate fecha, LocalTime hora, String motivoConsulta, String diagnostico, String indicaciones,
			EstadoCita estado) {
		super();
		this.idCita = idCita;
		this.codigoConfirmacion = codigoConfirmacion;
		this.paciente = paciente;
		this.medico = medico;
		this.consultorio = consultorio;
		this.fecha = fecha;
		this.hora = hora;
		this.motivoConsulta = motivoConsulta;
		this.diagnostico = diagnostico;
		this.indicaciones = indicaciones;
		this.estado = estado;
	}

	public int getIdCita() {
		return idCita;
	}

	public void setIdCita(int idCita) {
		this.idCita = idCita;
	}

	public String getCodigoConfirmacion() {
		return codigoConfirmacion;
	}

	public void setCodigoConfirmacion(String codigoConfirmacion) {
		this.codigoConfirmacion = codigoConfirmacion;
	}

	public Paciente getPaciente() {
		return paciente;
	}

	public void setPaciente(Paciente paciente) {
		this.paciente = paciente;
	}

	public Medico getMedico() {
		return medico;
	}

	public void setMedico(Medico medico) {
		this.medico = medico;
	}

	public Consultorio getConsultorio() {
		return consultorio;
	}

	public void setConsultorio(Consultorio consultorio) {
		this.consultorio = consultorio;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public LocalTime getHora() {
		return hora;
	}

	public void setHora(LocalTime hora) {
		this.hora = hora;
	}

	public String getMotivoConsulta() {
		return motivoConsulta;
	}

	public void setMotivoConsulta(String motivoConsulta) {
		this.motivoConsulta = motivoConsulta;
	}

	public String getDiagnostico() {
		return diagnostico;
	}

	public void setDiagnostico(String diagnostico) {
		this.diagnostico = diagnostico;
	}

	public String getIndicaciones() {
		return indicaciones;
	}

	public void setIndicaciones(String indicaciones) {
		this.indicaciones = indicaciones;
	}

	public EstadoCita getEstado() {
		return estado;
	}

	public void setEstado(EstadoCita estado) {
		this.estado = estado;
	}

    
}