package modelo;

import java.util.ArrayList;

public class Paciente extends Usuario {

    private String seguro;
    private String telefono;

    private ArrayList<Cita> historialCitas;

    @Override
    public void mostrarMenu() {
        System.out.println("Menú Paciente");
    }

	public Paciente(String seguro, String telefono, ArrayList<Cita> historialCitas) {
		super();
		this.seguro = seguro;
		this.telefono = telefono;
		this.historialCitas = historialCitas;
	}

	public String getSeguro() {
		return seguro;
	}

	public void setSeguro(String seguro) {
		this.seguro = seguro;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public ArrayList<Cita> getHistorialCitas() {
		return historialCitas;
	}

	public void setHistorialCitas(ArrayList<Cita> historialCitas) {
		this.historialCitas = historialCitas;
	}
    
	@Override
	public String toString() {
	    return nombre + " [" + dni + "]";
	}
}