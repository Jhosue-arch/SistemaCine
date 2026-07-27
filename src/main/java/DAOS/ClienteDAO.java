package DAOS;

import modelo.Cliente;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class ClienteDAO {

    private final File archivo;

    public ClienteDAO() {
        archivo = new File("clientes.txt");
    }

    public boolean guardarCliente(Cliente cliente) {

        if (cliente == null) {
            return false;
        }

        // Evita guardar dos clientes con la misma cédula
        if (buscarCliente(cliente.getCedula()) != null) {
            return false;
        }

        try (
            FileWriter fw = new FileWriter(archivo, true);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            bw.write(convertirALinea(cliente));
            bw.newLine();

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al guardar el cliente: " + e.getMessage()
            );

            return false;
        }
    }

    public ArrayList<Cliente> listarClientes() {

        ArrayList<Cliente> clientes = new ArrayList<>();

        if (!archivo.exists()) {
            return clientes;
        }

        try (
            FileReader fr = new FileReader(archivo);
            BufferedReader br = new BufferedReader(fr)
        ) {

            String linea;

            while ((linea = br.readLine()) != null) {

                if (!linea.isBlank()) {

                    Cliente cliente = convertirACliente(linea);

                    if (cliente != null) {
                        clientes.add(cliente);
                    }
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Error al listar los clientes: " + e.getMessage()
            );
        }

        return clientes;
    }

    public Cliente buscarCliente(String cedula) {

        if (cedula == null || cedula.isBlank()) {
            return null;
        }

        ArrayList<Cliente> clientes = listarClientes();

        for (Cliente cliente : clientes) {

            if (cliente.getCedula().equalsIgnoreCase(cedula.trim())) {
                return cliente;
            }
        }

        return null;
    }

    public Cliente buscarPorCorreo(String correo) {

        if (correo == null || correo.isBlank()) {
            return null;
        }

        ArrayList<Cliente> clientes = listarClientes();

        for (Cliente cliente : clientes) {

            if (cliente.getCorreo().equalsIgnoreCase(correo.trim())) {
                return cliente;
            }
        }

        return null;
    }

    public ArrayList<Cliente> buscarPorNombre(String nombre) {

        ArrayList<Cliente> encontrados = new ArrayList<>();

        if (nombre == null || nombre.isBlank()) {
            return encontrados;
        }

        ArrayList<Cliente> clientes = listarClientes();

        String textoBuscado = nombre.trim().toLowerCase();

        for (Cliente cliente : clientes) {

            String nombreCompleto = cliente.getNombreCompleto().toLowerCase();

            if (nombreCompleto.contains(textoBuscado)) {
                encontrados.add(cliente);
            }
        }

        return encontrados;
    }

    public boolean modificarCliente(Cliente clienteModificado) {

        if (clienteModificado == null) {
            return false;
        }

        ArrayList<Cliente> clientes = listarClientes();
        boolean encontrado = false;

        for (int i = 0; i < clientes.size(); i++) {

            Cliente clienteActual = clientes.get(i);

            if (clienteActual.getCedula().equalsIgnoreCase(
                    clienteModificado.getCedula())) {

                clientes.set(i, clienteModificado);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            return false;
        }

        return sobrescribirArchivo(clientes);
    }

    public boolean eliminarCliente(String cedula) {

        if (cedula == null || cedula.isBlank()) {
            return false;
        }

        ArrayList<Cliente> clientes = listarClientes();
        boolean eliminado = false;

        for (int i = 0; i < clientes.size(); i++) {

            Cliente cliente = clientes.get(i);

            if (cliente.getCedula().equalsIgnoreCase(cedula.trim())) {

                clientes.remove(i);
                eliminado = true;
                break;
            }
        }

        if (!eliminado) {
            return false;
        }

        return sobrescribirArchivo(clientes);
    }

    private boolean sobrescribirArchivo(ArrayList<Cliente> clientes) {

        try (
            FileWriter fw = new FileWriter(archivo, false);
            BufferedWriter bw = new BufferedWriter(fw)
        ) {

            for (Cliente cliente : clientes) {

                bw.write(convertirALinea(cliente));
                bw.newLine();
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error al actualizar el archivo de clientes: "
                    + e.getMessage()
            );

            return false;
        }
    }

    private String convertirALinea(Cliente cliente) {

        return limpiarTexto(cliente.getCedula()) + ";"
                + limpiarTexto(cliente.getNombre()) + ";"
                + limpiarTexto(cliente.getApellido()) + ";"
                + limpiarTexto(cliente.getCorreo());
    }

    private Cliente convertirACliente(String linea) {

        String[] partes = linea.split(";", 4);

        if (partes.length != 4) {
            return null;
        }

        String cedula = partes[0];
        String nombre = partes[1];
        String apellido = partes[2];
        String correo = partes[3];

        return new Cliente(
                cedula,
                nombre,
                apellido,
                correo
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