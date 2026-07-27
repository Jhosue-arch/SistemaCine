package vista;
import controlador.ControladorCine;
import modelo.Pelicula;
import modelo.Sala;
import modelo.Funcion;

import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import controlador.ControladorCine;

public class VistaAdministracion extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VistaAdministracion.class.getName());
    private ControladorCine controlador;
    private DefaultTableModel modeloPeliculas;
    private DefaultTableModel modeloSalas;
    private DefaultTableModel modeloFunciones;

    
public VistaAdministracion(ControladorCine controlador) {
    initComponents();

    this.controlador = controlador;

    setTitle("Administración del cine");
    setLocationRelativeTo(null);
    setResizable(false);

    configurarTablaPeliculas();
    cargarPeliculas();

    configurarTablaSalas();
    cargarSalas();

    configurarTablaFunciones();
    cargarFunciones();

    // Películas
    btnGuardarPelicula.addActionListener(e -> guardarPelicula());
    btnEliminarPelicula.addActionListener(e -> eliminarPelicula());
    btnLimpiarPelicula.addActionListener(e -> limpiarCamposPelicula());

    // Salas
    btnGuardarSala.addActionListener(e -> guardarSala());
    btnEliminarSala.addActionListener(e -> eliminarSala());
    btnLimpiarSala.addActionListener(e -> limpiarCamposSala());

    // Funciones
    btnGuardarFuncion.addActionListener(e -> guardarFuncion());
    btnEliminarFuncion.addActionListener(e -> eliminarFuncion());
    btnLimpiarFuncion.addActionListener(e -> limpiarCamposFuncion());

    btnRegresar.addActionListener(e -> regresarPrincipal());

    tblPeliculas.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            seleccionarPeliculaTabla();
        }
    });

    tblSalas.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            seleccionarSalaTabla();
        }
    });

    tblFunciones.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            seleccionarFuncionTabla();
        }
    });

    txtCapacidad.setEditable(false);
}

private void configurarTablaPeliculas() {

    modeloPeliculas = new DefaultTableModel(
            new Object[]{
                "Código",
                "Título",
                "Género",
                "Duración",
                "Sinopsis"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    tblPeliculas.setModel(modeloPeliculas);

    // Solo permite seleccionar una fila
    tblPeliculas.setSelectionMode(
            javax.swing.ListSelectionModel.SINGLE_SELECTION
    );
}
private void cargarPeliculas() {

    modeloPeliculas.setRowCount(0);

    ArrayList<Pelicula> peliculas =
            controlador.listarPeliculas();

    for (Pelicula pelicula : peliculas) {

        Object[] fila = {
            pelicula.getCodigo(),
            pelicula.getTitulo(),
            pelicula.getGenero(),
            pelicula.getDuracion(),
            pelicula.getSinopsis()
        };

        modeloPeliculas.addRow(fila);
    }
}
private void guardarPelicula() {
    String codigo = txtCodigoPelicula.getText().trim();
    String titulo = txtTitulo.getText().trim();
    String genero = txtGenero.getText().trim();
    String textoDuracion = txtDuracion.getText().trim();
    String sinopsis = txaSinopsis.getText().trim();
    if (codigo.isEmpty()
            || titulo.isEmpty()
            || genero.isEmpty()
            || textoDuracion.isEmpty()
            || sinopsis.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Complete todos los datos de la película.",
                "Campos incompletos",
                JOptionPane.WARNING_MESSAGE
        );
        return;
    }
    int duracion;
    try {
        duracion = Integer.parseInt(textoDuracion);
        if (duracion <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "La duración debe ser mayor que cero.",
                    "Duración incorrecta",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
                this,
                "La duración debe ser un número entero.",
                "Dato incorrecto",
                JOptionPane.ERROR_MESSAGE
        );
        return;
    }
    Pelicula pelicula = new Pelicula(
            codigo,
            titulo,
            genero,
            duracion,
            sinopsis
    );
    boolean guardada =
            controlador.guardarPelicula(pelicula);

    if (guardada) {

        JOptionPane.showMessageDialog(
                this,
                "Película guardada correctamente."
        );

        cargarPeliculas();
        limpiarCamposPelicula();

    } else {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo guardar la película.\n"
                + "Puede que el código ya exista.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
private void seleccionarPeliculaTabla() {

    int filaSeleccionada =
            tblPeliculas.getSelectedRow();

    if (filaSeleccionada == -1) {
        return;
    }
    txtCodigoPelicula.setText(
            modeloPeliculas.getValueAt(
                    filaSeleccionada,
                    0
            ).toString()
    );
    txtTitulo.setText(
            modeloPeliculas.getValueAt(
                    filaSeleccionada,
                    1
            ).toString()
    );
    txtGenero.setText(
            modeloPeliculas.getValueAt(
                    filaSeleccionada,
                    2
            ).toString()
    );
    txtDuracion.setText(
            modeloPeliculas.getValueAt(
                    filaSeleccionada,
                    3
            ).toString()
    );
    txaSinopsis.setText(
            modeloPeliculas.getValueAt(
                    filaSeleccionada,
                    4
            ).toString()
    );
    txtCodigoPelicula.setEditable(false);
}
private void eliminarPelicula() {
    int filaSeleccionada =
            tblPeliculas.getSelectedRow();
    if (filaSeleccionada == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Seleccione una película de la tabla.",
                "Sin selección",
                JOptionPane.WARNING_MESSAGE
        );
        return;
    }
    String codigo =
            txtCodigoPelicula.getText().trim();
    int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Desea eliminar la película seleccionada?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
    );
    if (respuesta != JOptionPane.YES_OPTION) {
        return;
    }
    boolean eliminada =
            controlador.eliminarPelicula(codigo);
    if (eliminada) {
        JOptionPane.showMessageDialog(
                this,
                "Película eliminada correctamente."
        );
        cargarPeliculas();
        limpiarCamposPelicula();
    } else {
        JOptionPane.showMessageDialog(
                this,
                "No se pudo eliminar la película.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
private void limpiarCamposPelicula() {
    txtCodigoPelicula.setText("");
    txtTitulo.setText("");
    txtGenero.setText("");
    txtDuracion.setText("");
    txaSinopsis.setText("");
    txtCodigoPelicula.setEditable(true);
    tblPeliculas.clearSelection();
    txtCodigoPelicula.requestFocus();
}
private void regresarPrincipal() {
    VistaPrincipal vistaPrincipal =
            new VistaPrincipal(controlador);
    vistaPrincipal.setVisible(true);
    dispose();
}

private void configurarTablaSalas() {

    modeloSalas = new DefaultTableModel(
            new Object[]{
                "Número",
                "Filas",
                "Columnas",
                "Capacidad",
                "Tipo"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    tblSalas.setModel(modeloSalas);

    tblSalas.setSelectionMode(
            javax.swing.ListSelectionModel.SINGLE_SELECTION
    );
}
private void cargarSalas() {

    modeloSalas.setRowCount(0);

    ArrayList<Sala> salas = controlador.listarSalas();

    for (Sala sala : salas) {

        Object[] fila = {
            sala.getNumero(),
            sala.getFilas(),
            sala.getColumnas(),
            sala.getCapacidad(),
            sala.getTipo()
        };

        modeloSalas.addRow(fila);
    }
}
private void guardarSala() {

    String textoNumero = txtNumero.getText().trim();
    String textoFilas = txtFilas.getText().trim();
    String textoColumnas = txtColumnas.getText().trim();
    String tipo = txtTipo.getText().trim();

    if (textoNumero.isEmpty()
            || textoFilas.isEmpty()
            || textoColumnas.isEmpty()
            || tipo.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Complete todos los datos de la sala.",
                "Campos incompletos",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    int numero;
    int filas;
    int columnas;

    try {
        numero = Integer.parseInt(textoNumero);
        filas = Integer.parseInt(textoFilas);
        columnas = Integer.parseInt(textoColumnas);

        if (numero <= 0 || filas <= 0 || columnas <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "El número, las filas y las columnas deben ser mayores que cero.",
                    "Datos incorrectos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                this,
                "Número, filas y columnas deben contener números enteros.",
                "Datos incorrectos",
                JOptionPane.ERROR_MESSAGE
        );

        return;
    }

    Sala sala = new Sala(
            numero,
            filas,
            columnas,
            tipo
    );

    boolean guardada = controlador.guardarSala(sala);

    if (guardada) {

        JOptionPane.showMessageDialog(
                this,
                "Sala guardada correctamente."
        );

        cargarSalas();
        limpiarCamposSala();

    } else {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo guardar la sala.\n"
                + "Puede que el número ya exista.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
private void seleccionarSalaTabla() {

    int filaSeleccionada = tblSalas.getSelectedRow();

    if (filaSeleccionada == -1) {
        return;
    }

    txtNumero.setText(
            modeloSalas.getValueAt(filaSeleccionada, 0).toString()
    );

    txtFilas.setText(
            modeloSalas.getValueAt(filaSeleccionada, 1).toString()
    );

    txtColumnas.setText(
            modeloSalas.getValueAt(filaSeleccionada, 2).toString()
    );

    txtCapacidad.setText(
            modeloSalas.getValueAt(filaSeleccionada, 3).toString()
    );

    txtTipo.setText(
            modeloSalas.getValueAt(filaSeleccionada, 4).toString()
    );

    txtNumero.setEditable(false);
}

private void eliminarSala() {

    int filaSeleccionada = tblSalas.getSelectedRow();

    if (filaSeleccionada == -1) {

        JOptionPane.showMessageDialog(
                this,
                "Seleccione una sala de la tabla.",
                "Sin selección",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    int numero;

    try {
        numero = Integer.parseInt(
                txtNumero.getText().trim()
        );

    } catch (NumberFormatException e) {
        return;
    }

    int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Desea eliminar la sala seleccionada?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
    );

    if (respuesta != JOptionPane.YES_OPTION) {
        return;
    }

    boolean eliminada = controlador.eliminarSala(numero);

    if (eliminada) {

        JOptionPane.showMessageDialog(
                this,
                "Sala eliminada correctamente."
        );

        cargarSalas();
        limpiarCamposSala();

    } else {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo eliminar la sala.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
private void limpiarCamposSala() {

    txtNumero.setText("");
    txtFilas.setText("");
    txtColumnas.setText("");
    txtCapacidad.setText("");
    txtTipo.setText("");

    txtNumero.setEditable(true);

    tblSalas.clearSelection();

    txtNumero.requestFocus();
}

private void configurarTablaFunciones() {

    modeloFunciones = new DefaultTableModel(
            new Object[]{
                "Código",
                "Película",
                "Sala",
                "Fecha",
                "Hora",
                "Precio"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    tblFunciones.setModel(modeloFunciones);

    tblFunciones.setSelectionMode(
            javax.swing.ListSelectionModel.SINGLE_SELECTION
    );
}
private void cargarFunciones() {

    modeloFunciones.setRowCount(0);

    ArrayList<Funcion> funciones =
            controlador.listarFunciones();

    for (Funcion funcion : funciones) {

        Pelicula pelicula = controlador.buscarPelicula(
                funcion.getCodigoPelicula()
        );

        String tituloPelicula;

        if (pelicula != null) {
            tituloPelicula = pelicula.getTitulo();
        } else {
            tituloPelicula = funcion.getCodigoPelicula();
        }

        Object[] fila = {
            funcion.getCodigo(),
            tituloPelicula,
            funcion.getNumeroSala(),
            funcion.getFecha(),
            funcion.getHora(),
            funcion.getPrecio()
        };

        modeloFunciones.addRow(fila);
    }
}

private void guardarFuncion() {

    String codigo = txtCodigoFuncion.getText().trim();
    String codigoPelicula = txtPelicula.getText().trim();
    String textoSala = txtSala.getText().trim();
    String fecha = txtFecha.getText().trim();
    String hora = txtHora.getText().trim();
    String textoPrecio = txtPrecio.getText().trim();

    if (codigo.isEmpty()
            || codigoPelicula.isEmpty()
            || textoSala.isEmpty()
            || fecha.isEmpty()
            || hora.isEmpty()
            || textoPrecio.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Complete todos los datos de la función."
        );

        return;
    }

    int numeroSala;
    double precio;

    try {
        numeroSala = Integer.parseInt(textoSala);
        precio = Double.parseDouble(textoPrecio);

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                this,
                "La sala debe ser un número entero y el precio un número válido."
        );

        return;
    }

    if (controlador.buscarPelicula(codigoPelicula) == null) {

        JOptionPane.showMessageDialog(
                this,
                "No existe una película con ese código."
        );

        return;
    }

    if (controlador.buscarSala(numeroSala) == null) {

        JOptionPane.showMessageDialog(
                this,
                "No existe una sala con ese número."
        );

        return;
    }

    Funcion funcion = new Funcion(
            codigo,
            codigoPelicula,
            numeroSala,
            fecha,
            hora,
            precio
    );

    if (controlador.guardarFuncion(funcion)) {

        JOptionPane.showMessageDialog(
                this,
                "Función guardada correctamente."
        );

        cargarFunciones();
        limpiarCamposFuncion();

    } else {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo guardar la función."
        );
    }
}
private void seleccionarFuncionTabla() {

    int fila = tblFunciones.getSelectedRow();

    if (fila == -1) {
        return;
    }

    String codigo = modeloFunciones.getValueAt(fila, 0).toString();

    Funcion funcion = controlador.buscarFuncion(codigo);

    if (funcion == null) {
        return;
    }

    txtCodigoFuncion.setText(funcion.getCodigo());
    txtPelicula.setText(funcion.getCodigoPelicula());
    txtSala.setText(
            String.valueOf(funcion.getNumeroSala())
    );
    txtFecha.setText(funcion.getFecha());
    txtHora.setText(funcion.getHora());
    txtPrecio.setText(
            String.valueOf(funcion.getPrecio())
    );

    txtCodigoFuncion.setEditable(false);
}


private void eliminarFuncion() {

    int filaSeleccionada =
            tblFunciones.getSelectedRow();

    if (filaSeleccionada == -1) {

        JOptionPane.showMessageDialog(
                this,
                "Seleccione una función de la tabla.",
                "Sin selección",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    String codigo =
            txtCodigoFuncion.getText().trim();

    int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Desea eliminar la función seleccionada?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
    );

    if (respuesta != JOptionPane.YES_OPTION) {
        return;
    }

    boolean eliminada =
            controlador.eliminarFuncion(codigo);

    if (eliminada) {

        JOptionPane.showMessageDialog(
                this,
                "Función eliminada correctamente."
        );

        cargarFunciones();
        limpiarCamposFuncion();

    } else {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo eliminar la función.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
private void limpiarCamposFuncion() {

    txtCodigoFuncion.setText("");
    txtPelicula.setText("");
    txtSala.setText("");
    txtFecha.setText("");
    txtHora.setText("");
    txtPrecio.setText("");

    txtCodigoFuncion.setEditable(true);

    tblFunciones.clearSelection();

    txtCodigoFuncion.requestFocus();
}
    /*
*}
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlAdministracion = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblSalas = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtFilas = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        txtColumnas = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtCapacidad = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        txtTipo = new javax.swing.JTextField();
        btnGuardarSala = new javax.swing.JButton();
        btnLimpiarSala = new javax.swing.JButton();
        btnEliminarSala = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblFunciones = new javax.swing.JTable();
        jLabel7 = new javax.swing.JLabel();
        txtCodigoFuncion = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtPelicula = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtSala = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        btnGuardarFuncion = new javax.swing.JButton();
        btnLimpiarFuncion = new javax.swing.JButton();
        btnEliminarFuncion = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        txtHora = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPeliculas = new javax.swing.JTable();
        btnGuardarPelicula = new javax.swing.JButton();
        btnEliminarPelicula = new javax.swing.JButton();
        btnLimpiarPelicula = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtCodigoPelicula = new javax.swing.JTextField();
        txtTitulo = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtGenero = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtDuracion = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        txaSinopsis = new javax.swing.JTextArea();
        btnRegresar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlAdministracion.setBackground(new java.awt.Color(204, 204, 255));
        pnlAdministracion.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlAdministracion.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Panel de Administracion");

        jTabbedPane1.setBackground(new java.awt.Color(153, 153, 255));

        jPanel2.setBackground(new java.awt.Color(153, 153, 255));

        tblSalas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Numero", "Filas", "Columnas", "Capacidad", "Tipo"
            }
        ));
        jScrollPane2.setViewportView(tblSalas);

        jLabel11.setText("Numero:");

        txtNumero.addActionListener(this::txtNumeroActionPerformed);

        jLabel14.setText("Filas:");

        txtFilas.addActionListener(this::txtFilasActionPerformed);

        jLabel15.setText("Columnas:");

        txtColumnas.addActionListener(this::txtColumnasActionPerformed);

        jLabel16.setText("Capacidad:");

        txtCapacidad.setEditable(false);
        txtCapacidad.addActionListener(this::txtCapacidadActionPerformed);

        jLabel17.setText("Tipo:");

        txtTipo.addActionListener(this::txtTipoActionPerformed);

        btnGuardarSala.setText("Guardar");

        btnLimpiarSala.setText("Limpiar");

        btnEliminarSala.setText("Eliminar");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNumero)
                    .addComponent(txtFilas)
                    .addComponent(txtColumnas)
                    .addComponent(txtCapacidad)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11)
                            .addComponent(jLabel14)
                            .addComponent(jLabel15)
                            .addComponent(jLabel16)
                            .addComponent(jLabel17))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(txtTipo)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 27, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(btnGuardarSala, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnLimpiarSala, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(27, 27, 27))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(btnEliminarSala, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(69, 69, 69)))))
                .addGap(12, 12, 12))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtFilas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtColumnas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel16)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnGuardarSala)
                            .addComponent(btnLimpiarSala))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEliminarSala)
                        .addGap(6, 6, 6))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 386, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Salas", jPanel2);

        jPanel3.setBackground(new java.awt.Color(153, 153, 255));

        tblFunciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Codigo", "Pelicula", "Sala", "Fecha", "Hora", "Precio"
            }
        ));
        jScrollPane3.setViewportView(tblFunciones);

        jLabel7.setText("Codigo:");

        txtCodigoFuncion.addActionListener(this::txtCodigoFuncionActionPerformed);

        jLabel8.setText("Pelicula:");

        txtPelicula.addActionListener(this::txtPeliculaActionPerformed);

        jLabel9.setText("Sala:");

        txtSala.addActionListener(this::txtSalaActionPerformed);

        jLabel10.setText("Fecha:");

        txtFecha.addActionListener(this::txtFechaActionPerformed);

        btnGuardarFuncion.setText("Guardar");

        btnLimpiarFuncion.setText("Limpiar");

        btnEliminarFuncion.setText("Eliminar");

        jLabel12.setText("Hora:");

        txtHora.addActionListener(this::txtHoraActionPerformed);

        jLabel13.setText("Precio:");

        txtPrecio.addActionListener(this::txtPrecioActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCodigoFuncion)
                            .addComponent(txtPelicula)
                            .addComponent(txtSala)
                            .addComponent(txtFecha)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel8)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel12)
                                    .addComponent(jLabel13))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(txtHora)
                            .addComponent(txtPrecio))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 27, Short.MAX_VALUE)
                        .addComponent(btnGuardarFuncion, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLimpiarFuncion, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(70, 70, 70)
                        .addComponent(btnEliminarFuncion, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCodigoFuncion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPelicula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtSala, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarFuncion)
                    .addComponent(btnLimpiarFuncion))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnEliminarFuncion)
                .addGap(24, 24, 24))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 390, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Funciones", jPanel3);

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));

        tblPeliculas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Codigo", "Titulo", "Genero", "Duracion", "Sinopsis"
            }
        ));
        jScrollPane1.setViewportView(tblPeliculas);
        if (tblPeliculas.getColumnModel().getColumnCount() > 0) {
            tblPeliculas.getColumnModel().getColumn(4).setHeaderValue("Sinopsis");
        }

        btnGuardarPelicula.setText("Guardar");

        btnEliminarPelicula.setText("Eliminar");

        btnLimpiarPelicula.setText("Limpiar");

        jLabel2.setText("Codigo:");

        txtCodigoPelicula.addActionListener(this::txtCodigoPeliculaActionPerformed);

        txtTitulo.addActionListener(this::txtTituloActionPerformed);

        jLabel3.setText("Titulo:");

        txtGenero.addActionListener(this::txtGeneroActionPerformed);

        jLabel4.setText("Genero:");

        txtDuracion.addActionListener(this::txtDuracionActionPerformed);

        jLabel5.setText("Duracion:");

        jLabel6.setText("Sinopsis:");

        txaSinopsis.setColumns(20);
        txaSinopsis.setRows(5);
        jScrollPane4.setViewportView(txaSinopsis);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtCodigoPelicula)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel5)
                                    .addComponent(jLabel6)
                                    .addComponent(txtTitulo)
                                    .addComponent(txtGenero)
                                    .addComponent(txtDuracion)
                                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap())
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(btnGuardarPelicula, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnLimpiarPelicula, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(21, 21, 21))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEliminarPelicula, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(72, 72, 72))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCodigoPelicula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtGenero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDuracion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnGuardarPelicula)
                            .addComponent(btnLimpiarPelicula))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEliminarPelicula))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Peliculas", jPanel1);

        btnRegresar.setText("Regresar");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnRegresar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTabbedPane1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlAdministracion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlAdministracion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 433, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRegresar, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodigoPeliculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoPeliculaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoPeliculaActionPerformed

    private void txtTituloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTituloActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTituloActionPerformed

    private void txtGeneroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGeneroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGeneroActionPerformed

    private void txtDuracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDuracionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDuracionActionPerformed

    private void txtCodigoFuncionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoFuncionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoFuncionActionPerformed

    private void txtPeliculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPeliculaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPeliculaActionPerformed

    private void txtSalaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSalaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSalaActionPerformed

    private void txtFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaActionPerformed

    private void txtHoraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHoraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHoraActionPerformed

    private void txtPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioActionPerformed

    private void txtNumeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNumeroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNumeroActionPerformed

    private void txtFilasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFilasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFilasActionPerformed

    private void txtColumnasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtColumnasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtColumnasActionPerformed

    private void txtCapacidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCapacidadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCapacidadActionPerformed

    private void txtTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTipoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTipoActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminarFuncion;
    private javax.swing.JButton btnEliminarPelicula;
    private javax.swing.JButton btnEliminarSala;
    private javax.swing.JButton btnGuardarFuncion;
    private javax.swing.JButton btnGuardarPelicula;
    private javax.swing.JButton btnGuardarSala;
    private javax.swing.JButton btnLimpiarFuncion;
    private javax.swing.JButton btnLimpiarPelicula;
    private javax.swing.JButton btnLimpiarSala;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JPanel pnlAdministracion;
    private javax.swing.JTable tblFunciones;
    private javax.swing.JTable tblPeliculas;
    private javax.swing.JTable tblSalas;
    private javax.swing.JTextArea txaSinopsis;
    private javax.swing.JTextField txtCapacidad;
    private javax.swing.JTextField txtCodigoFuncion;
    private javax.swing.JTextField txtCodigoPelicula;
    private javax.swing.JTextField txtColumnas;
    private javax.swing.JTextField txtDuracion;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtFilas;
    private javax.swing.JTextField txtGenero;
    private javax.swing.JTextField txtHora;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtPelicula;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtSala;
    private javax.swing.JTextField txtTipo;
    private javax.swing.JTextField txtTitulo;
    // End of variables declaration//GEN-END:variables
}
