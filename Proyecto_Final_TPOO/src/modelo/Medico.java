package modelo;

import java.util.ArrayList;

public class Medico extends Usuario {

    private String cmp;
    private Especialidad especialidad;

    private ArrayList<Cita> agenda;

    @Override
    public void mostrarMenu() {
        System.out.println("Menú Médico");
    }

    public Medico(String cmp, Especialidad especialidad, ArrayList<Cita> agenda) {
		super();
		this.cmp = cmp;
		this.especialidad = especialidad;
		this.agenda = agenda;
	}

	public String getCmp() {
		return cmp;
	}

	public void setCmp(String cmp) {
		this.cmp = cmp;
	}

	public Especialidad getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(Especialidad especialidad) {
		this.especialidad = especialidad;
	}

	public ArrayList<Cita> getAgenda() {
		return agenda;
	}

	public void setAgenda(ArrayList<Cita> agenda) {
		this.agenda = agenda;
	}
	@Override
	public String toString() {
	    String esp = (especialidad != null) ? especialidad.getNombre() : "";
	    return nombre + (esp.isEmpty() ? "" : " — " + esp);
	}
    
}