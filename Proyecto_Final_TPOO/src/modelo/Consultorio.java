package modelo;

public class Consultorio {
	private int idConsultorio;
    private String numero;
    private int piso;
    private boolean disponible;
    
	public Consultorio(int idConsultorio, String numero, int piso, boolean disponible) {
		super();
		this.idConsultorio = idConsultorio;
		this.numero = numero;
		this.piso = piso;
		this.disponible = disponible;
	}
	public int getIdConsultorio() {
		return idConsultorio;
	}
	public void setIdConsultorio(int idConsultorio) {
		this.idConsultorio = idConsultorio;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public int getPiso() {
		return piso;
	}
	public void setPiso(int piso) {
		this.piso = piso;
	}
	public boolean isDisponible() {
		return disponible;
	}
	public void setDisponible(boolean disponible) {
		this.disponible = disponible;
	}
	@Override
	public String toString() {
	    return "Consultorio " + numero + " (Piso " + piso + ")";
	}
}
