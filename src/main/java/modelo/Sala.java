package modelo;

public class Sala {

    private int numero;
    private int filas;
    private int columnas;
    private String tipo;

    public Sala() {
    }

    public Sala(
            int numero,
            int filas,
            int columnas,
            String tipo
    ) {
        this.numero = numero;
        this.filas = filas;
        this.columnas = columnas;
        this.tipo = tipo;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getFilas() {
        return filas;
    }

    public void setFilas(int filas) {
        this.filas = filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public void setColumnas(int columnas) {
        this.columnas = columnas;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getCapacidad() {
        return filas * columnas;
    }

    @Override
    public String toString() {
        return "Sala " + numero + " - " + tipo;
    }
}