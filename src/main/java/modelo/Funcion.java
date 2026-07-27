package modelo;

public class Funcion {

    private String codigo;
    private String codigoPelicula;
    private int numeroSala;
    private String fecha;
    private String hora;
    private double precio;

    public Funcion() {
    }

    public Funcion(
            String codigo,
            String codigoPelicula,
            int numeroSala,
            String fecha,
            String hora,
            double precio
    ) {
        this.codigo = codigo;
        this.codigoPelicula = codigoPelicula;
        this.numeroSala = numeroSala;
        this.fecha = fecha;
        this.hora = hora;
        this.precio = precio;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigoPelicula() {
        return codigoPelicula;
    }

    public void setCodigoPelicula(String codigoPelicula) {
        this.codigoPelicula = codigoPelicula;
    }

    public int getNumeroSala() {
        return numeroSala;
    }

    public void setNumeroSala(int numeroSala) {
        this.numeroSala = numeroSala;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    @Override
    public String toString() {
        return codigo + " - " + fecha + " - " + hora;
    }
}