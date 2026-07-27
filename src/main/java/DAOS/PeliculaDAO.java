package DAOS;

import modelo.Pelicula;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class PeliculaDAO {

    private final File archivo;

    public PeliculaDAO() {
        archivo = new File("peliculas.txt");
    }
    public boolean guardarPelicula(Pelicula pelicula) {

        if (pelicula == null) {
            return false;
        }
        if (buscarPelicula(pelicula.getCodigo()) != null) {
            return false;
        }

        try (
            FileWriter fw = new FileWriter(archivo, true);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            bw.write(convertirALinea(pelicula));
            bw.newLine();

            return true;

        } catch (IOException e) {
            System.out.println("Error al guardar la película: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Pelicula> listarPeliculas() {

        ArrayList<Pelicula> peliculas = new ArrayList<>();

        if (!archivo.exists()) {
            return peliculas;
        }

        try (
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr)
        ) {

            String linea;

            while ((linea = br.readLine()) != null) {

                if (!linea.isBlank()) {
                    Pelicula pelicula = convertirAPelicula(linea);

                    if (pelicula != null) {
                        peliculas.add(pelicula);
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error al listar las películas: " + e.getMessage());
        }

        return peliculas;
    }

    public Pelicula buscarPelicula(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        ArrayList<Pelicula> peliculas = listarPeliculas();

        for (Pelicula pelicula : peliculas) {

            if (pelicula.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return pelicula;
            }
        }

        return null;
    }
    public Pelicula buscarPorTitulo(String titulo) {

        if (titulo == null || titulo.isBlank()) {
            return null;
        }

        ArrayList<Pelicula> peliculas = listarPeliculas();

        for (Pelicula pelicula : peliculas) {

            if (pelicula.getTitulo().equalsIgnoreCase(titulo.trim())) {
                return pelicula;
            }
        }

        return null;
    }
    public boolean modificarPelicula(Pelicula peliculaModificada) {

        if (peliculaModificada == null) {
            return false;
        }

        ArrayList<Pelicula> peliculas = listarPeliculas();
        boolean encontrada = false;

        for (int i = 0; i < peliculas.size(); i++) {

            Pelicula peliculaActual = peliculas.get(i);

            if (peliculaActual.getCodigo().equalsIgnoreCase(
                    peliculaModificada.getCodigo())) {

                peliculas.set(i, peliculaModificada);
                encontrada = true;
                break;
            }
        }

        if (!encontrada) {
            return false;
        }

        return sobrescribirArchivo(peliculas);
    }
    public boolean eliminarPelicula(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return false;
        }

        ArrayList<Pelicula> peliculas = listarPeliculas();
        boolean eliminada = false;

        for (int i = 0; i < peliculas.size(); i++) {

            Pelicula pelicula = peliculas.get(i);

            if (pelicula.getCodigo().equalsIgnoreCase(codigo.trim())) {
                peliculas.remove(i);
                eliminada = true;
                break;
            }
        }

        if (!eliminada) {
            return false;
        }

        return sobrescribirArchivo(peliculas);
    }
    private boolean sobrescribirArchivo(ArrayList<Pelicula> peliculas) {

        try (
            FileWriter fw = new FileWriter(archivo, false);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            for (Pelicula pelicula : peliculas) {
                bw.write(convertirALinea(pelicula));
                bw.newLine();
            }

            return true;

        } catch (IOException e) {
            System.out.println(
                    "Error al actualizar el archivo de películas: "
                    + e.getMessage()
            );

            return false;
        }
    }

    private String convertirALinea(Pelicula pelicula) {

        return limpiarTexto(pelicula.getCodigo()) + ";"
                + limpiarTexto(pelicula.getTitulo()) + ";"
                + limpiarTexto(pelicula.getGenero()) + ";"
                + pelicula.getDuracion() + ";"
                + limpiarTexto(pelicula.getSinopsis());
    }

    private Pelicula convertirAPelicula(String linea) {

        String[] partes = linea.split(";", 5);

        if (partes.length != 5) {
            return null;
        }

        try {

            String codigo = partes[0];
            String titulo = partes[1];
            String genero = partes[2];
            int duracion = Integer.parseInt(partes[3]);
            String sinopsis = partes[4];

            return new Pelicula(
                    codigo,
                    titulo,
                    genero,
                    duracion,
                    sinopsis
            );

        } catch (NumberFormatException e) {
            System.out.println(
                    "La duración de una película no es válida: "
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