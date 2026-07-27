package modelo;

public class Boleto {

    private String numero;
    private String codigoVenta;
    private String codigoFuncion;
    private String numeroAsiento;
    private double precio;
    private String estado;

    public Boleto() {
    }

    public Boleto(
            String numero,
            String codigoVenta,
            String codigoFuncion,
            String numeroAsiento,
            double precio,
            String estado
    ) {
        this.numero = numero;
        this.codigoVenta = codigoVenta;
        this.codigoFuncion = codigoFuncion;
        this.numeroAsiento = numeroAsiento;
        this.precio = precio;
        this.estado = estado;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getCodigoVenta() {
        return codigoVenta;
    }

    public void setCodigoVenta(String codigoVenta) {
        this.codigoVenta = codigoVenta;
    }

    public String getCodigoFuncion() {
        return codigoFuncion;
    }

    public void setCodigoFuncion(String codigoFuncion) {
        this.codigoFuncion = codigoFuncion;
    }

    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    public void setNumeroAsiento(String numeroAsiento) {
        this.numeroAsiento = numeroAsiento;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void cancelarBoleto() {
        estado = "CANCELADO";
    }

    @Override
    public String toString() {
        return numero + " - Asiento " + numeroAsiento;
    }
}