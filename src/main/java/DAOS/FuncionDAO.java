package DAOS;

import modelo.Funcion;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class FuncionDAO {

    private final File archivo;

    public FuncionDAO() {
        archivo = new File("funciones.txt");
    }

    public boolean guardarFuncion(Funcion funcion) {

        if (funcion == null) {
            return false;
        }

        // Evita funciones con el mismo código
        if (buscarFuncion(funcion.getCodigo()) != null) {
            return false;
        }

        try (
            FileWriter fw = new FileWriter(archivo, true);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            bw.write(convertirALinea(funcion));
            bw.newLine();

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al guardar la función: " + e.getMessage()
            );

            return false;
        }
    }

    public ArrayList<Funcion> listarFunciones() {

        ArrayList<Funcion> funciones = new ArrayList<>();

        if (!archivo.exists()) {
            return funciones;
        }

        try (
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr)
        ) {

            String linea;

            while ((linea = br.readLine()) != null) {

                if (!linea.isBlank()) {

                    Funcion funcion = convertirAFuncion(linea);

                    if (funcion != null) {
                        funciones.add(funcion);
                    }
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Error al listar las funciones: " + e.getMessage()
            );
        }

        return funciones;
    }

    public Funcion buscarFuncion(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        ArrayList<Funcion> funciones = listarFunciones();

        for (Funcion funcion : funciones) {

            if (funcion.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return funcion;
            }
        }

        return null;
    }

    public ArrayList<Funcion> buscarPorPelicula(String codigoPelicula) {

        ArrayList<Funcion> resultado = new ArrayList<>();

        if (codigoPelicula == null || codigoPelicula.isBlank()) {
            return resultado;
        }

        ArrayList<Funcion> funciones = listarFunciones();

        for (Funcion funcion : funciones) {

            if (funcion.getCodigoPelicula()
                    .equalsIgnoreCase(codigoPelicula.trim())) {

                resultado.add(funcion);
            }
        }

        return resultado;
    }

    public ArrayList<Funcion> buscarPorSala(int numeroSala) {

        ArrayList<Funcion> resultado = new ArrayList<>();

        ArrayList<Funcion> funciones = listarFunciones();

        for (Funcion funcion : funciones) {

            if (funcion.getNumeroSala() == numeroSala) {
                resultado.add(funcion);
            }
        }

        return resultado;
    }

    public boolean modificarFuncion(Funcion funcionModificada) {

        if (funcionModificada == null) {
            return false;
        }

        ArrayList<Funcion> funciones = listarFunciones();
        boolean encontrada = false;

        for (int i = 0; i < funciones.size(); i++) {

            Funcion funcionActual = funciones.get(i);

            if (funcionActual.getCodigo().equalsIgnoreCase(
                    funcionModificada.getCodigo())) {

                funciones.set(i, funcionModificada);
                encontrada = true;
                break;
            }
        }

        if (!encontrada) {
            return false;
        }

        return sobrescribirArchivo(funciones);
    }

    public boolean eliminarFuncion(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return false;
        }

        ArrayList<Funcion> funciones = listarFunciones();
        boolean eliminada = false;

        for (int i = 0; i < funciones.size(); i++) {

            Funcion funcion = funciones.get(i);

            if (funcion.getCodigo().equalsIgnoreCase(codigo.trim())) {

                funciones.remove(i);
                eliminada = true;
                break;
            }
        }

        if (!eliminada) {
            return false;
        }

        return sobrescribirArchivo(funciones);
    }

    private boolean sobrescribirArchivo(ArrayList<Funcion> funciones) {

        try (
            FileWriter fw = new FileWriter(archivo, false);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            for (Funcion funcion : funciones) {

                bw.write(convertirALinea(funcion));
                bw.newLine();
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al actualizar el archivo de funciones: "
                    + e.getMessage()
            );

            return false;
        }
    }

    private String convertirALinea(Funcion funcion) {

        return limpiarTexto(funcion.getCodigo()) + ";"
                + limpiarTexto(funcion.getCodigoPelicula()) + ";"
                + funcion.getNumeroSala() + ";"
                + limpiarTexto(funcion.getFecha()) + ";"
                + limpiarTexto(funcion.getHora()) + ";"
                + funcion.getPrecio();
    }

    private Funcion convertirAFuncion(String linea) {

        String[] partes = linea.split(";", 6);

        if (partes.length != 6) {
            return null;
        }

        try {

            String codigo = partes[0];
            String codigoPelicula = partes[1];
            int numeroSala = Integer.parseInt(partes[2]);
            String fecha = partes[3];
            String hora = partes[4];
            double precio = Double.parseDouble(partes[5]);

            return new Funcion(
                    codigo,
                    codigoPelicula,
                    numeroSala,
                    fecha,
                    hora,
                    precio
            );

        } catch (NumberFormatException e) {

            System.out.println(
                    "Hay datos incorrectos en funciones.txt: "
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