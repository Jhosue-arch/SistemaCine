package modelo;

public class Venta {

    private String codigo;
    private String cedulaCliente;
    private String fecha;
    private double total;
    private String estado;

    public Venta() {
    }

    public Venta(
            String codigo,
            String cedulaCliente,
            String fecha,
            double total,
            String estado
    ) {
        this.codigo = codigo;
        this.cedulaCliente = cedulaCliente;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getCedulaCliente() {
        return cedulaCliente;
    }

    public void setCedulaCliente(String cedulaCliente) {
        this.cedulaCliente = cedulaCliente;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void cancelarVenta() {
        estado = "CANCELADA";
    }

    @Override
    public String toString() {
        return codigo + " - $" + String.format("%.2f", total);
    }
}