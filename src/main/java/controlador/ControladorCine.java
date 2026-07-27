package controlador;

import DAOS.BoletoDAO;
import DAOS.ClienteDAO;
import DAOS.FuncionDAO;
import DAOS.PeliculaDAO;
import DAOS.SalaDAO;
import DAOS.UsuarioDAO;
import DAOS.VentaDAO;

import modelo.Boleto;
import modelo.Cliente;
import modelo.Funcion;
import modelo.Pelicula;
import modelo.Sala;
import modelo.Usuario;
import modelo.Venta;

import java.util.ArrayList;

public class ControladorCine {

    private PeliculaDAO peliculaDAO;
    private SalaDAO salaDAO;
    private FuncionDAO funcionDAO;
    private ClienteDAO clienteDAO;
    private VentaDAO ventaDAO;
    private BoletoDAO boletoDAO;
    private UsuarioDAO usuarioDAO;

    public ControladorCine() {

        peliculaDAO = new PeliculaDAO();
        salaDAO = new SalaDAO();
        funcionDAO = new FuncionDAO();
        clienteDAO = new ClienteDAO();
        ventaDAO = new VentaDAO();
        boletoDAO = new BoletoDAO();
        usuarioDAO = new UsuarioDAO();
    }

    // =====================================================
    // USUARIOS
    // =====================================================

    public boolean guardarUsuario(Usuario usuario) {
        return usuarioDAO.guardarUsuario(usuario);
    }

    public ArrayList<Usuario> listarUsuarios() {
        return usuarioDAO.listarUsuarios();
    }

    public Usuario buscarUsuario(String nombreUsuario) {
        return usuarioDAO.buscarUsuario(nombreUsuario);
    }

    public boolean validarInicioSesion(
            String nombreUsuario,
            String clave
    ) {
        return usuarioDAO.validarInicioSesion(
                nombreUsuario,
                clave
        );
    }

    public boolean cambiarClave(
            String nombreUsuario,
            String nuevaClave
    ) {
        return usuarioDAO.cambiarClave(
                nombreUsuario,
                nuevaClave
        );
    }

    public boolean eliminarUsuario(String nombreUsuario) {
        return usuarioDAO.eliminarUsuario(nombreUsuario);
    }

    // =====================================================
    // PELÍCULAS
    // =====================================================

    public boolean guardarPelicula(Pelicula pelicula) {
        return peliculaDAO.guardarPelicula(pelicula);
    }

    public ArrayList<Pelicula> listarPeliculas() {
        return peliculaDAO.listarPeliculas();
    }

    public Pelicula buscarPelicula(String codigo) {
        return peliculaDAO.buscarPelicula(codigo);
    }

    public Pelicula buscarPeliculaPorTitulo(String titulo) {
        return peliculaDAO.buscarPorTitulo(titulo);
    }

    public boolean modificarPelicula(Pelicula pelicula) {
        return peliculaDAO.modificarPelicula(pelicula);
    }

    public boolean eliminarPelicula(String codigo) {
        return peliculaDAO.eliminarPelicula(codigo);
    }

    // =====================================================
    // SALAS
    // =====================================================

    public boolean guardarSala(Sala sala) {
        return salaDAO.guardarSala(sala);
    }

    public ArrayList<Sala> listarSalas() {
        return salaDAO.listarSalas();
    }

    public Sala buscarSala(int numeroSala) {
        return salaDAO.buscarSala(numeroSala);
    }

    public boolean modificarSala(Sala sala) {
        return salaDAO.modificarSala(sala);
    }

    public boolean eliminarSala(int numeroSala) {
        return salaDAO.eliminarSala(numeroSala);
    }

    // =====================================================
    // FUNCIONES
    // =====================================================

    public boolean guardarFuncion(Funcion funcion) {

        if (funcion == null) {
            return false;
        }

        // La película debe existir
        Pelicula pelicula = buscarPelicula(
                funcion.getCodigoPelicula()
        );

        if (pelicula == null) {
            return false;
        }

        // La sala debe existir
        Sala sala = buscarSala(
                funcion.getNumeroSala()
        );

        if (sala == null) {
            return false;
        }

        return funcionDAO.guardarFuncion(funcion);
    }

    public ArrayList<Funcion> listarFunciones() {
        return funcionDAO.listarFunciones();
    }

    public Funcion buscarFuncion(String codigo) {
        return funcionDAO.buscarFuncion(codigo);
    }

    public ArrayList<Funcion> buscarFuncionesPorPelicula(
            String codigoPelicula
    ) {
        return funcionDAO.buscarPorPelicula(codigoPelicula);
    }

    public ArrayList<Funcion> buscarFuncionesPorSala(
            int numeroSala
    ) {
        return funcionDAO.buscarPorSala(numeroSala);
    }

    public boolean modificarFuncion(Funcion funcion) {

        if (funcion == null) {
            return false;
        }

        if (buscarPelicula(funcion.getCodigoPelicula()) == null) {
            return false;
        }

        if (buscarSala(funcion.getNumeroSala()) == null) {
            return false;
        }

        return funcionDAO.modificarFuncion(funcion);
    }

    public boolean eliminarFuncion(String codigo) {
        return funcionDAO.eliminarFuncion(codigo);
    }

    // =====================================================
    // CLIENTES
    // =====================================================

    public boolean guardarCliente(Cliente cliente) {
        return clienteDAO.guardarCliente(cliente);
    }

    public ArrayList<Cliente> listarClientes() {
        return clienteDAO.listarClientes();
    }

    public Cliente buscarCliente(String cedula) {
        return clienteDAO.buscarCliente(cedula);
    }

    public Cliente buscarClientePorCorreo(String correo) {
        return clienteDAO.buscarPorCorreo(correo);
    }

    public ArrayList<Cliente> buscarClientesPorNombre(
            String nombre
    ) {
        return clienteDAO.buscarPorNombre(nombre);
    }

    public boolean modificarCliente(Cliente cliente) {
        return clienteDAO.modificarCliente(cliente);
    }

    public boolean eliminarCliente(String cedula) {
        return clienteDAO.eliminarCliente(cedula);
    }

    // =====================================================
    // VENTAS
    // =====================================================

    public boolean guardarVenta(Venta venta) {

        if (venta == null) {
            return false;
        }

        // El cliente debe existir antes de registrar la venta
        if (buscarCliente(venta.getCedulaCliente()) == null) {
            return false;
        }

        return ventaDAO.guardarVenta(venta);
    }

    public ArrayList<Venta> listarVentas() {
        return ventaDAO.listarVentas();
    }

    public Venta buscarVenta(String codigo) {
        return ventaDAO.buscarVenta(codigo);
    }

    public ArrayList<Venta> buscarVentasPorCliente(
            String cedulaCliente
    ) {
        return ventaDAO.buscarPorCliente(cedulaCliente);
    }

    public ArrayList<Venta> buscarVentasPorFecha(
            String fecha
    ) {
        return ventaDAO.buscarPorFecha(fecha);
    }

    public boolean modificarVenta(Venta venta) {
        return ventaDAO.modificarVenta(venta);
    }

    public boolean cancelarVenta(String codigoVenta) {

        boolean ventaCancelada
                = ventaDAO.cancelarVenta(codigoVenta);

        if (!ventaCancelada) {
            return false;
        }

        // También cancela todos los boletos de la venta
        boletoDAO.cancelarBoletosPorVenta(codigoVenta);

        return true;
    }

    public boolean eliminarVenta(String codigoVenta) {
        return ventaDAO.eliminarVenta(codigoVenta);
    }

    // =====================================================
    // BOLETOS
    // =====================================================

    public boolean guardarBoleto(Boleto boleto) {

        if (boleto == null) {
            return false;
        }

        // La venta debe existir
        if (buscarVenta(boleto.getCodigoVenta()) == null) {
            return false;
        }

        // La función debe existir
        if (buscarFuncion(boleto.getCodigoFuncion()) == null) {
            return false;
        }

        // El asiento debe estar disponible
        if (asientoOcupado(
                boleto.getCodigoFuncion(),
                boleto.getNumeroAsiento()
        )) {
            return false;
        }

        return boletoDAO.guardarBoleto(boleto);
    }

    public ArrayList<Boleto> listarBoletos() {
        return boletoDAO.listarBoletos();
    }

    public Boleto buscarBoleto(String numeroBoleto) {
        return boletoDAO.buscarBoleto(numeroBoleto);
    }

    public ArrayList<Boleto> buscarBoletosPorVenta(
            String codigoVenta
    ) {
        return boletoDAO.buscarPorVenta(codigoVenta);
    }

    public ArrayList<Boleto> buscarBoletosPorFuncion(
            String codigoFuncion
    ) {
        return boletoDAO.buscarPorFuncion(codigoFuncion);
    }

    public boolean asientoOcupado(
            String codigoFuncion,
            String numeroAsiento
    ) {
        return boletoDAO.asientoOcupado(
                codigoFuncion,
                numeroAsiento
        );
    }

    public boolean cancelarBoleto(String numeroBoleto) {
        return boletoDAO.cancelarBoleto(numeroBoleto);
    }

    public boolean cancelarBoletosPorVenta(
            String codigoVenta
    ) {
        return boletoDAO.cancelarBoletosPorVenta(
                codigoVenta
        );
    }

    public boolean eliminarBoleto(String numeroBoleto) {
        return boletoDAO.eliminarBoleto(numeroBoleto);
    }
}