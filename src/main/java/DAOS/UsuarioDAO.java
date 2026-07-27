package DAOS;

import modelo.Usuario;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class UsuarioDAO {

    private final File archivo;

    public UsuarioDAO() {
        archivo = new File("usuarios.txt");
    }

    public boolean guardarUsuario(Usuario usuario) {

        if (usuario == null) {
            return false;
        }

        if (usuario.getNombreUsuario() == null
                || usuario.getNombreUsuario().isBlank()) {
            return false;
        }

        if (usuario.getClave() == null
                || usuario.getClave().isBlank()) {
            return false;
        }

        // Evita usuarios repetidos
        if (buscarUsuario(usuario.getNombreUsuario()) != null) {
            return false;
        }

        try (
            FileWriter fw = new FileWriter(archivo, true);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            bw.write(convertirALinea(usuario));
            bw.newLine();

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al guardar el usuario: " + e.getMessage()
            );

            return false;
        }
    }

    public ArrayList<Usuario> listarUsuarios() {

        ArrayList<Usuario> usuarios = new ArrayList<>();

        if (!archivo.exists()) {
            return usuarios;
        }

        try (
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr)
        ) {

            String linea;

            while ((linea = br.readLine()) != null) {

                if (!linea.isBlank()) {

                    Usuario usuario = convertirAUsuario(linea);

                    if (usuario != null) {
                        usuarios.add(usuario);
                    }
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Error al listar los usuarios: " + e.getMessage()
            );
        }

        return usuarios;
    }

    public Usuario buscarUsuario(String nombreUsuario) {

        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            return null;
        }

        ArrayList<Usuario> usuarios = listarUsuarios();

        for (Usuario usuario : usuarios) {

            if (usuario.getNombreUsuario()
                    .equalsIgnoreCase(nombreUsuario.trim())) {

                return usuario;
            }
        }

        return null;
    }

    public boolean validarInicioSesion(
            String nombreUsuario,
            String clave
    ) {

        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            return false;
        }

        if (clave == null || clave.isBlank()) {
            return false;
        }

        Usuario usuario = buscarUsuario(nombreUsuario);

        if (usuario == null) {
            return false;
        }

        return usuario.validarClave(clave);
    }

    public boolean modificarUsuario(Usuario usuarioModificado) {

        if (usuarioModificado == null) {
            return false;
        }

        ArrayList<Usuario> usuarios = listarUsuarios();
        boolean encontrado = false;

        for (int i = 0; i < usuarios.size(); i++) {

            Usuario usuarioActual = usuarios.get(i);

            if (usuarioActual.getNombreUsuario().equalsIgnoreCase(
                    usuarioModificado.getNombreUsuario())) {

                usuarios.set(i, usuarioModificado);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            return false;
        }

        return sobrescribirArchivo(usuarios);
    }

    public boolean cambiarClave(
            String nombreUsuario,
            String nuevaClave
    ) {

        if (nuevaClave == null || nuevaClave.isBlank()) {
            return false;
        }

        Usuario usuario = buscarUsuario(nombreUsuario);

        if (usuario == null) {
            return false;
        }

        usuario.setClave(nuevaClave);

        return modificarUsuario(usuario);
    }

    public boolean eliminarUsuario(String nombreUsuario) {

        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            return false;
        }

        ArrayList<Usuario> usuarios = listarUsuarios();
        boolean eliminado = false;

        for (int i = 0; i < usuarios.size(); i++) {

            Usuario usuario = usuarios.get(i);

            if (usuario.getNombreUsuario()
                    .equalsIgnoreCase(nombreUsuario.trim())) {

                usuarios.remove(i);
                eliminado = true;
                break;
            }
        }

        if (!eliminado) {
            return false;
        }

        return sobrescribirArchivo(usuarios);
    }

    private boolean sobrescribirArchivo(ArrayList<Usuario> usuarios) {

        try (
            FileWriter fw = new FileWriter(archivo, false);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            for (Usuario usuario : usuarios) {

                bw.write(convertirALinea(usuario));
                bw.newLine();
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al actualizar el archivo de usuarios: "
                    + e.getMessage()
            );

            return false;
        }
    }

    private String convertirALinea(Usuario usuario) {

        return limpiarTexto(usuario.getNombreUsuario()) + ";"
                + limpiarTexto(usuario.getClave());
    }

    private Usuario convertirAUsuario(String linea) {

        String[] partes = linea.split(";", 2);

        if (partes.length != 2) {
            return null;
        }

        String nombreUsuario = partes[0];
        String clave = partes[1];

        return new Usuario(
                nombreUsuario,
                clave
        );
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