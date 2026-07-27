package modelo;

public class Asiento {

    private String fila;
    private int columna;
    private int numeroSala;

    public Asiento() {
    }

    public Asiento(
            String fila,
            int columna,
            int numeroSala
    ) {
        this.fila = fila;
        this.columna = columna;
        this.numeroSala = numeroSala;
    }

    public String getFila() {
        return fila;
    }

    public void setFila(String fila) {
        this.fila = fila;
    }

    public int getColumna() {
        return columna;
    }

    public void setColumna(int columna) {
        this.columna = columna;
    }

    public int getNumeroSala() {
        return numeroSala;
    }

    public void setNumeroSala(int numeroSala) {
        this.numeroSala = numeroSala;
    }

    public String getNumero() {
        return fila + columna;
    }

    @Override
    public String toString() {
        return getNumero();
    }
}