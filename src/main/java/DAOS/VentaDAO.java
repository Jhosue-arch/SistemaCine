package DAOS;

import modelo.Venta;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class VentaDAO {

    private final File archivo;

    public VentaDAO() {
        archivo = new File("ventas.txt");
    }

    public boolean guardarVenta(Venta venta) {

        if (venta == null) {
            return false;
        }

        // Evita guardar dos ventas con el mismo código
        if (buscarVenta(venta.getCodigo()) != null) {
            return false;
        }

        try (
            FileWriter fw = new FileWriter(archivo, true);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            bw.write(convertirALinea(venta));
            bw.newLine();

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al guardar la venta: " + e.getMessage()
            );

            return false;
        }
    }

    public ArrayList<Venta> listarVentas() {

        ArrayList<Venta> ventas = new ArrayList<>();

        if (!archivo.exists()) {
            return ventas;
        }

        try (
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr)
        ) {

            String linea;

            while ((linea = br.readLine()) != null) {

                if (!linea.isBlank()) {

                    Venta venta = convertirAVenta(linea);

                    if (venta != null) {
                        ventas.add(venta);
                    }
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Error al listar las ventas: " + e.getMessage()
            );
        }

        return ventas;
    }

    public Venta buscarVenta(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        ArrayList<Venta> ventas = listarVentas();

        for (Venta venta : ventas) {

            if (venta.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return venta;
            }
        }

        return null;
    }

    public ArrayList<Venta> buscarPorCliente(String cedulaCliente) {

        ArrayList<Venta> resultado = new ArrayList<>();

        if (cedulaCliente == null || cedulaCliente.isBlank()) {
            return resultado;
        }

        ArrayList<Venta> ventas = listarVentas();

        for (Venta venta : ventas) {

            if (venta.getCedulaCliente()
                    .equalsIgnoreCase(cedulaCliente.trim())) {

                resultado.add(venta);
            }
        }

        return resultado;
    }

    public ArrayList<Venta> buscarPorFecha(String fecha) {

        ArrayList<Venta> resultado = new ArrayList<>();

        if (fecha == null || fecha.isBlank()) {
            return resultado;
        }

        ArrayList<Venta> ventas = listarVentas();

        for (Venta venta : ventas) {

            if (venta.getFecha().equalsIgnoreCase(fecha.trim())) {
                resultado.add(venta);
            }
        }

        return resultado;
    }

    public boolean modificarVenta(Venta ventaModificada) {

        if (ventaModificada == null) {
            return false;
        }

        ArrayList<Venta> ventas = listarVentas();
        boolean encontrada = false;

        for (int i = 0; i < ventas.size(); i++) {

            Venta ventaActual = ventas.get(i);

            if (ventaActual.getCodigo().equalsIgnoreCase(
                    ventaModificada.getCodigo())) {

                ventas.set(i, ventaModificada);
                encontrada = true;
                break;
            }
        }

        if (!encontrada) {
            return false;
        }

        return sobrescribirArchivo(ventas);
    }

    public boolean cancelarVenta(String codigo) {

        Venta venta = buscarVenta(codigo);

        if (venta == null) {
            return false;
        }

        venta.cancelarVenta();

        return modificarVenta(venta);
    }

    public boolean eliminarVenta(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return false;
        }

        ArrayList<Venta> ventas = listarVentas();
        boolean eliminada = false;

        for (int i = 0; i < ventas.size(); i++) {

            Venta venta = ventas.get(i);

            if (venta.getCodigo().equalsIgnoreCase(codigo.trim())) {

                ventas.remove(i);
                eliminada = true;
                break;
            }
        }

        if (!eliminada) {
            return false;
        }

        return sobrescribirArchivo(ventas);
    }

    private boolean sobrescribirArchivo(ArrayList<Venta> ventas) {

        try (
            FileWriter fw = new FileWriter(archivo, false);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            for (Venta venta : ventas) {

                bw.write(convertirALinea(venta));
                bw.newLine();
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al actualizar el archivo de ventas: "
                    + e.getMessage()
            );

            return false;
        }
    }

    private String convertirALinea(Venta venta) {

        return limpiarTexto(venta.getCodigo()) + ";"
                + limpiarTexto(venta.getCedulaCliente()) + ";"
                + limpiarTexto(venta.getFecha()) + ";"
                + venta.getTotal() + ";"
                + limpiarTexto(venta.getEstado());
    }

    private Venta convertirAVenta(String linea) {

        String[] partes = linea.split(";", 5);

        if (partes.length != 5) {
            return null;
        }

        try {

            String codigo = partes[0];
            String cedulaCliente = partes[1];
            String fecha = partes[2];
            double total = Double.parseDouble(partes[3]);
            String estado = partes[4];

            return new Venta(
                    codigo,
                    cedulaCliente,
                    fecha,
                    total,
                    estado
            );

        } catch (NumberFormatException e) {

            System.out.println(
                    "Hay datos incorrectos en ventas.txt: "
                    + e.getMessage()
            );

            return null;
        }
    }

    private String limpiarTexto(String texto) {

        if (texto == null) {
            return "";
        }

        return texto
                .replace(";", ",")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }
}