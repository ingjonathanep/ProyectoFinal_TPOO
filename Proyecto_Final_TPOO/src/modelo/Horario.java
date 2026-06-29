package modelo;

import java.time.LocalTime;

public class Horario {

    private int idHorario;

    private Medico medico;

    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String diaSemana;       
    
	public Horario(int idHorario, Medico medico, LocalTime horaInicio, LocalTime horaFin, String diaSemana) {
		super();
		this.idHorario = idHorario;
		this.medico = medico;
		this.horaInicio = horaInicio;
		this.horaFin = horaFin;
		this.diaSemana = diaSemana;
	}
	public int getIdHorario() {
		return idHorario;
	}
	public void setIdHorario(int idHorario) {
		this.idHorario = idHorario;
	}
	public Medico getMedico() {
		return medico;
	}
	public void setMedico(Medico medico) {
		this.medico = medico;
	}
	public LocalTime getHoraInicio() {
		return horaInicio;
	}
	public void setHoraInicio(LocalTime horaInicio) {
		this.horaInicio = horaInicio;
	}
	public LocalTime getHoraFin() {
		return horaFin;
	}
	public void setHoraFin(LocalTime horaFin) {
		this.horaFin = horaFin;
	}
	public String getDiaSemana() {
		return diaSemana;
	}
	public void setDiaSemana(String diaSemana) {
		this.diaSemana = diaSemana;
	}
    
    

}