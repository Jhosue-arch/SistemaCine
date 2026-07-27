package DAOS;

import modelo.Sala;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class SalaDAO {

    private final File archivo;

    public SalaDAO() {
        archivo = new File("salas.txt");
    }

    public boolean guardarSala(Sala sala) {

        if (sala == null) {
            return false;
        }

        // No permite dos salas con el mismo número
        if (buscarSala(sala.getNumero()) != null) {
            return false;
        }

        try (
            FileWriter fw = new FileWriter(archivo, true);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            bw.write(convertirALinea(sala));
            bw.newLine();

            return true;

        } catch (IOException e) {
            System.out.println(
                    "Error al guardar la sala: " + e.getMessage()
            );

            return false;
        }
    }

    public ArrayList<Sala> listarSalas() {

        ArrayList<Sala> salas = new ArrayList<>();

        if (!archivo.exists()) {
            return salas;
        }

        try (
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr)
        ) {

            String linea;

            while ((linea = br.readLine()) != null) {

                if (!linea.isBlank()) {

                    Sala sala = convertirASala(linea);

                    if (sala != null) {
                        salas.add(sala);
                    }
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Error al listar las salas: " + e.getMessage()
            );
        }

        return salas;
    }

    public Sala buscarSala(int numeroSala) {

        ArrayList<Sala> salas = listarSalas();

        for (Sala sala : salas) {

            if (sala.getNumero() == numeroSala) {
                return sala;
            }
        }

        return null;
    }

    public boolean modificarSala(Sala salaModificada) {

        if (salaModificada == null) {
            return false;
        }

        ArrayList<Sala> salas = listarSalas();
        boolean encontrada = false;

        for (int i = 0; i < salas.size(); i++) {

            Sala salaActual = salas.get(i);

            if (salaActual.getNumero() == salaModificada.getNumero()) {

                salas.set(i, salaModificada);
                encontrada = true;
                break;
            }
        }

        if (!encontrada) {
            return false;
        }

        return sobrescribirArchivo(salas);
    }

    public boolean eliminarSala(int numeroSala) {

        ArrayList<Sala> salas = listarSalas();
        boolean eliminada = false;

        for (int i = 0; i < salas.size(); i++) {

            Sala sala = salas.get(i);

            if (sala.getNumero() == numeroSala) {

                salas.remove(i);
                eliminada = true;
                break;
            }
        }

        if (!eliminada) {
            return false;
        }

        return sobrescribirArchivo(salas);
    }

    private boolean sobrescribirArchivo(ArrayList<Sala> salas) {

        try (
            FileWriter fw = new FileWriter(archivo, false);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            for (Sala sala : salas) {

                bw.write(convertirALinea(sala));
                bw.newLine();
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al actualizar el archivo de salas: "
                    + e.getMessage()
            );

            return false;
        }
    }

    private String convertirALinea(Sala sala) {

        return sala.getNumero() + ";"
                + sala.getFilas() + ";"
                + sala.getColumnas() + ";"
                + limpiarTexto(sala.getTipo());
    }

    private Sala convertirASala(String linea) {

        String[] partes = linea.split(";", 4);

        if (partes.length != 4) {
            return null;
        }

        try {

            int numero = Integer.parseInt(partes[0]);
            int filas = Integer.parseInt(partes[1]);
            int columnas = Integer.parseInt(partes[2]);
            String tipo = partes[3];

            return new Sala(
                    numero,
                    filas,
                    columnas,
                    tipo
            );

        } catch (NumberFormatException e) {

            System.out.println(
                    "Hay datos incorrectos en salas.txt: "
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