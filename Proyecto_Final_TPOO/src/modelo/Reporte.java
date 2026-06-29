package modelo;

public class Reporte {

    private int totalCitas;
    private int citasAtendidas;
    private int citasCanceladas;
    private int citasNoPresentadas;       
    
	public Reporte(int totalCitas, int citasAtendidas, int citasCanceladas, int citasNoPresentadas) {
		super();
		this.totalCitas = totalCitas;
		this.citasAtendidas = citasAtendidas;
		this.citasCanceladas = citasCanceladas;
		this.citasNoPresentadas = citasNoPresentadas;
	}
	public int getTotalCitas() {
		return totalCitas;
	}
	public void setTotalCitas(int totalCitas) {
		this.totalCitas = totalCitas;
	}
	public int getCitasAtendidas() {
		return citasAtendidas;
	}
	public void setCitasAtendidas(int citasAtendidas) {
		this.citasAtendidas = citasAtendidas;
	}
	public int getCitasCanceladas() {
		return citasCanceladas;
	}
	public void setCitasCanceladas(int citasCanceladas) {
		this.citasCanceladas = citasCanceladas;
	}
	public int getCitasNoPresentadas() {
		return citasNoPresentadas;
	}
	public void setCitasNoPresentadas(int citasNoPresentadas) {
		this.citasNoPresentadas = citasNoPresentadas;
	}

    
}