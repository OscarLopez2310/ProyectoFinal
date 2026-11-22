package co.edu.uptc.Modelo;
public class Mesa {//Terminada
    private String idMesa;
    private int capacidad;

    public Mesa(String idMesa, int capacidad) {
        if (idMesa==null|| idMesa.isBlank()){
            throw new DatoInvalidoException("Faltan datos de la mesa");
        }
        if (capacidad<1){
            throw new DatoInvalidoException("La capacidad minima debe ser mayor de cero");
        }
        this.idMesa = idMesa;
        this.capacidad = capacidad;
    }

    public String getIdMesa() {
        return idMesa;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public String toString(){
        return "Mesa: " + idMesa + " | "+" capacidad: " + capacidad;
    }
}
