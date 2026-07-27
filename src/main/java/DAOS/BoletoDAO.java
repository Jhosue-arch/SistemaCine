package DAOS;

import modelo.Boleto;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class BoletoDAO {

    private final File archivo;

    public BoletoDAO() {
        archivo = new File("boletos.txt");
    }

    public boolean guardarBoleto(Boleto boleto) {

        if (boleto == null) {
            return false;
        }

        // Evita guardar dos boletos con el mismo número
        if (buscarBoleto(boleto.getNumero()) != null) {
            return false;
        }

        // Evita vender el mismo asiento dos veces en la misma función
        if (asientoOcupado(
                boleto.getCodigoFuncion(),
                boleto.getNumeroAsiento()
        )) {
            return false;
        }

        try (
            FileWriter fw = new FileWriter(archivo, true);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            bw.write(convertirALinea(boleto));
            bw.newLine();

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al guardar el boleto: " + e.getMessage()
            );

            return false;
        }
    }

    public ArrayList<Boleto> listarBoletos() {

        ArrayList<Boleto> boletos = new ArrayList<>();

        if (!archivo.exists()) {
            return boletos;
        }

        try (
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr)
        ) {

            String linea;

            while ((linea = br.readLine()) != null) {

                if (!linea.isBlank()) {

                    Boleto boleto = convertirABoleto(linea);

                    if (boleto != null) {
                        boletos.add(boleto);
                    }
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Error al listar los boletos: " + e.getMessage()
            );
        }

        return boletos;
    }

    public Boleto buscarBoleto(String numero) {

        if (numero == null || numero.isBlank()) {
            return null;
        }

        ArrayList<Boleto> boletos = listarBoletos();

        for (Boleto boleto : boletos) {

            if (boleto.getNumero().equalsIgnoreCase(numero.trim())) {
                return boleto;
            }
        }

        return null;
    }

    public ArrayList<Boleto> buscarPorVenta(String codigoVenta) {

        ArrayList<Boleto> resultado = new ArrayList<>();

        if (codigoVenta == null || codigoVenta.isBlank()) {
            return resultado;
        }

        ArrayList<Boleto> boletos = listarBoletos();

        for (Boleto boleto : boletos) {

            if (boleto.getCodigoVenta()
                    .equalsIgnoreCase(codigoVenta.trim())) {

                resultado.add(boleto);
            }
        }

        return resultado;
    }

    public ArrayList<Boleto> buscarPorFuncion(String codigoFuncion) {

        ArrayList<Boleto> resultado = new ArrayList<>();

        if (codigoFuncion == null || codigoFuncion.isBlank()) {
            return resultado;
        }

        ArrayList<Boleto> boletos = listarBoletos();

        for (Boleto boleto : boletos) {

            if (boleto.getCodigoFuncion()
                    .equalsIgnoreCase(codigoFuncion.trim())) {

                resultado.add(boleto);
            }
        }

        return resultado;
    }

    public boolean asientoOcupado(
            String codigoFuncion,
            String numeroAsiento
    ) {

        if (codigoFuncion == null || codigoFuncion.isBlank()) {
            return false;
        }

        if (numeroAsiento == null || numeroAsiento.isBlank()) {
            return false;
        }

        ArrayList<Boleto> boletos = listarBoletos();

        for (Boleto boleto : boletos) {

            boolean mismaFuncion =
                    boleto.getCodigoFuncion()
                            .equalsIgnoreCase(codigoFuncion.trim());

            boolean mismoAsiento =
                    boleto.getNumeroAsiento()
                            .equalsIgnoreCase(numeroAsiento.trim());

            boolean boletoVendido =
                    boleto.getEstado()
                            .equalsIgnoreCase("VENDIDO");

            if (mismaFuncion && mismoAsiento && boletoVendido) {
                return true;
            }
        }

        return false;
    }

    public boolean modificarBoleto(Boleto boletoModificado) {

        if (boletoModificado == null) {
            return false;
        }

        ArrayList<Boleto> boletos = listarBoletos();
        boolean encontrado = false;

        for (int i = 0; i < boletos.size(); i++) {

            Boleto boletoActual = boletos.get(i);

            if (boletoActual.getNumero().equalsIgnoreCase(
                    boletoModificado.getNumero())) {

                boletos.set(i, boletoModificado);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            return false;
        }

        return sobrescribirArchivo(boletos);
    }

    public boolean cancelarBoleto(String numero) {

        Boleto boleto = buscarBoleto(numero);

        if (boleto == null) {
            return false;
        }

        boleto.cancelarBoleto();

        return modificarBoleto(boleto);
    }

    public boolean cancelarBoletosPorVenta(String codigoVenta) {

        if (codigoVenta == null || codigoVenta.isBlank()) {
            return false;
        }

        ArrayList<Boleto> boletos = listarBoletos();
        boolean encontrado = false;

        for (Boleto boleto : boletos) {

            if (boleto.getCodigoVenta()
                    .equalsIgnoreCase(codigoVenta.trim())) {

                boleto.cancelarBoleto();
                encontrado = true;
            }
        }

        if (!encontrado) {
            return false;
        }

        return sobrescribirArchivo(boletos);
    }

    public boolean eliminarBoleto(String numero) {

        if (numero == null || numero.isBlank()) {
            return false;
        }

        ArrayList<Boleto> boletos = listarBoletos();
        boolean eliminado = false;

        for (int i = 0; i < boletos.size(); i++) {

            Boleto boleto = boletos.get(i);

            if (boleto.getNumero().equalsIgnoreCase(numero.trim())) {

                boletos.remove(i);
                eliminado = true;
                break;
            }
        }

        if (!eliminado) {
            return false;
        }

        return sobrescribirArchivo(boletos);
    }

    private boolean sobrescribirArchivo(ArrayList<Boleto> boletos) {

        try (
            FileWriter fw = new FileWriter(archivo, false);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            for (Boleto boleto : boletos) {

                bw.write(convertirALinea(boleto));
                bw.newLine();
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al actualizar el archivo de boletos: "
                    + e.getMessage()
            );

            return false;
        }
    }

    private String convertirALinea(Boleto boleto) {

        return limpiarTexto(boleto.getNumero()) + ";"
                + limpiarTexto(boleto.getCodigoVenta()) + ";"
                + limpiarTexto(boleto.getCodigoFuncion()) + ";"
                + limpiarTexto(boleto.getNumeroAsiento()) + ";"
                + boleto.getPrecio() + ";"
                + limpiarTexto(boleto.getEstado());
    }

    private Boleto convertirABoleto(String linea) {

        String[] partes = linea.split(";", 6);

        if (partes.length != 6) {
            return null;
        }

        try {

            String numero = partes[0];
            String codigoVenta = partes[1];
            String codigoFuncion = partes[2];
            String numeroAsiento = partes[3];
            double precio = Double.parseDouble(partes[4]);
            String estado = partes[5];

            return new Boleto(
                    numero,
                    codigoVenta,
                    codigoFuncion,
                    numeroAsiento,
                    precio,
                    estado
            );

        } catch (NumberFormatException e) {

            System.out.println(
                    "Hay datos incorrectos en boletos.txt: "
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