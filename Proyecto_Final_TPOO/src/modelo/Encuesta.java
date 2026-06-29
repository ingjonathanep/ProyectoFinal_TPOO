package modelo;

public class Encuesta {

    private int idEncuesta;

    private Cita cita;

    private int calificacion;

    private String comentario;

	public Encuesta(int idEncuesta, Cita cita, int calificacion, String comentario) {
		super();
		this.idEncuesta = idEncuesta;
		this.cita = cita;
		this.calificacion = calificacion;
		this.comentario = comentario;
	}

	public int getIdEncuesta() {
		return idEncuesta;
	}

	public void setIdEncuesta(int idEncuesta) {
		this.idEncuesta = idEncuesta;
	}

	public Cita getCita() {
		return cita;
	}

	public void setCita(Cita cita) {
		this.cita = cita;
	}

	public int getCalificacion() {
		return calificacion;
	}

	public void setCalificacion(int calificacion) {
		this.calificacion = calificacion;
	}

	public String getComentario() {
		return comentario;
	}

	public void setComentario(String comentario) {
		this.comentario = comentario;
	}

    
}