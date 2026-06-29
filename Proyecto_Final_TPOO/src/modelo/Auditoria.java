package modelo;

import java.time.LocalDateTime;

public class Auditoria {

    private int id;

    private String usuario;

    private String accion;

    private LocalDateTime fechaHora;

	public Auditoria(int id, String usuario, String accion, LocalDateTime fechaHora) {
		super();
		this.id = id;
		this.usuario = usuario;
		this.accion = accion;
		this.fechaHora = fechaHora;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getAccion() {
		return accion;
	}

	public void setAccion(String accion) {
		this.accion = accion;
	}

	public LocalDateTime getFechaHora() {
		return fechaHora;
	}

	public void setFechaHora(LocalDateTime fechaHora) {
		this.fechaHora = fechaHora;
	}
       
}