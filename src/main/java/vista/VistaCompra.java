package vista;

import controlador.ControladorCine;

import modelo.Boleto;
import modelo.Cliente;
import modelo.Funcion;
import modelo.Pelicula;
import modelo.Sala;
import modelo.Venta;

import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.JOptionPane;
import javax.swing.JToggleButton;

public class VistaCompra extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VistaCompra.class.getName());
    private ControladorCine controlador;
    private Cliente cliente;

    private ArrayList<Pelicula> peliculasCombo;
    private ArrayList<Funcion> funcionesCombo;

    private ArrayList<JToggleButton> botonesAsientos;
    private ArrayList<String> asientosSeleccionados;

    private Funcion funcionSeleccionada;
    
    public VistaCompra(
        ControladorCine controlador,
        Cliente cliente
) {
    initComponents();

    this.controlador = controlador;
    this.cliente = cliente;

    peliculasCombo = new ArrayList<>();
    funcionesCombo = new ArrayList<>();
    botonesAsientos = new ArrayList<>();
    asientosSeleccionados = new ArrayList<>();

    setTitle("Compra de boletos");
    setLocationRelativeTo(null);
    setResizable(false);

    configurarCampos();
    agregarListeners();
    cargarPeliculas();
}

    private void configurarCampos() {

    txtSala.setEditable(false);
    txtFecha.setEditable(false);
    txtHora.setEditable(false);
    txtPrecio.setEditable(false);

    txtAsientosSeleccionados.setEditable(false);
    txtCantidad.setEditable(false);
    txtTotal.setEditable(false);

    txtCantidad.setText("0");
    txtTotal.setText("0.00");
}
    private void agregarListeners() {

    cmbPelicula.addActionListener(
            e -> cargarFuncionesDePelicula()
    );

    cmbFuncion.addActionListener(
            e -> mostrarDatosFuncion()
    );

    btnComprar.addActionListener(
            e -> realizarCompra()
    );

    btnLimpiar.addActionListener(
            e -> limpiarCompra()
    );

    btnRegresar.addActionListener(
            e -> regresarCliente()
    );
}
    private void cargarPeliculas() {

    cmbPelicula.removeAllItems();
    peliculasCombo.clear();

    ArrayList<Pelicula> peliculas =
            controlador.listarPeliculas();

    for (Pelicula pelicula : peliculas) {

        peliculasCombo.add(pelicula);

        cmbPelicula.addItem(
                pelicula.getTitulo()
        );
    }

    if (!peliculasCombo.isEmpty()) {
    cmbPelicula.setSelectedIndex(0);
    } else {

        JOptionPane.showMessageDialog(
                this,
                "No existen películas registradas.",
                "Sin películas",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
    private void cargarFuncionesDePelicula() {

    cmbFuncion.removeAllItems();
    funcionesCombo.clear();

    limpiarDatosFuncion();
    limpiarAsientos();

    int indicePelicula =
            cmbPelicula.getSelectedIndex();

    if (indicePelicula < 0
            || indicePelicula >= peliculasCombo.size()) {
        return;
    }

    Pelicula pelicula =
            peliculasCombo.get(indicePelicula);

    ArrayList<Funcion> funciones =
            controlador.buscarFuncionesPorPelicula(
                    pelicula.getCodigo()
            );

    for (Funcion funcion : funciones) {

        funcionesCombo.add(funcion);

        String textoFuncion =
                funcion.getCodigo()
                + " - "
                + funcion.getFecha()
                + " - "
                + funcion.getHora();

        cmbFuncion.addItem(textoFuncion);
    }

    if (!funcionesCombo.isEmpty()) {
        cmbFuncion.setSelectedIndex(0);
    } else {

        JOptionPane.showMessageDialog(
                this,
                "La película seleccionada no tiene funciones.",
                "Sin funciones",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
    private void mostrarDatosFuncion() {

    int indiceFuncion =
            cmbFuncion.getSelectedIndex();

    if (indiceFuncion < 0
            || indiceFuncion >= funcionesCombo.size()) {

        funcionSeleccionada = null;
        limpiarDatosFuncion();
        limpiarAsientos();
        return;
    }

    funcionSeleccionada =
            funcionesCombo.get(indiceFuncion);

    txtSala.setText(
            String.valueOf(
                    funcionSeleccionada.getNumeroSala()
            )
    );

    txtFecha.setText(
            funcionSeleccionada.getFecha()
    );

    txtHora.setText(
            funcionSeleccionada.getHora()
    );

    txtPrecio.setText(
            String.format(
                    "%.2f",
                    funcionSeleccionada.getPrecio()
            )
    );

    crearAsientos();
}
    private void crearAsientos() {

    limpiarAsientos();

    if (funcionSeleccionada == null) {
        return;
    }

    Sala sala = controlador.buscarSala(
            funcionSeleccionada.getNumeroSala()
    );

    if (sala == null) {

        JOptionPane.showMessageDialog(
                this,
                "No se encontró la sala de esta función.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

        return;
    }

    pnlAsientos.setLayout(
            new GridLayout(
                    sala.getFilas(),
                    sala.getColumnas(),
                    5,
                    5
            )
    );

    for (int fila = 0; fila < sala.getFilas(); fila++) {

        char letraFila = (char) ('A' + fila);

        for (
                int columna = 1;
                columna <= sala.getColumnas();
                columna++
        ) {

            String numeroAsiento =
                    String.valueOf(letraFila) + columna;

            JToggleButton boton =
                    new JToggleButton(numeroAsiento);

            boolean ocupado =
                    controlador.asientoOcupado(
                            funcionSeleccionada.getCodigo(),
                            numeroAsiento
                    );

            if (ocupado) {

                boton.setEnabled(false);
                boton.setText(numeroAsiento + " X");
                boton.setToolTipText("Asiento ocupado");

            } else {

                boton.addActionListener(
                        e -> seleccionarAsiento(boton)
                );
            }

            botonesAsientos.add(boton);
            pnlAsientos.add(boton);
        }
    }

    pnlAsientos.revalidate();
    pnlAsientos.repaint();
}
    private void seleccionarAsiento(
        JToggleButton boton
) {

    String numeroAsiento =
            boton.getText();

    if (boton.isSelected()) {

        if (!asientosSeleccionados.contains(numeroAsiento)) {
            asientosSeleccionados.add(numeroAsiento);
        }

    } else {

        asientosSeleccionados.remove(numeroAsiento);
    }

    actualizarResumen();
}
    private void actualizarResumen() {

    String textoAsientos =
            String.join(", ", asientosSeleccionados);

    txtAsientosSeleccionados.setText(
            textoAsientos
    );

    int cantidad =
            asientosSeleccionados.size();

    txtCantidad.setText(
            String.valueOf(cantidad)
    );

    double total = 0;

    if (funcionSeleccionada != null) {

        total = cantidad
                * funcionSeleccionada.getPrecio();
    }

    txtTotal.setText(
            String.format("%.2f", total)
    );
}
    private void realizarCompra() {

    if (cliente == null) {

        JOptionPane.showMessageDialog(
                this,
                "No existe un cliente seleccionado.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

        return;
    }

    if (funcionSeleccionada == null) {

        JOptionPane.showMessageDialog(
                this,
                "Seleccione una función.",
                "Sin función",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    if (asientosSeleccionados.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Seleccione al menos un asiento.",
                "Sin asientos",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Desea confirmar la compra?",
            "Confirmar compra",
            JOptionPane.YES_NO_OPTION
    );

    if (respuesta != JOptionPane.YES_OPTION) {
        return;
    }

    String codigoVenta =
            generarCodigoVenta();

    double total =
            asientosSeleccionados.size()
            * funcionSeleccionada.getPrecio();

    String fechaVenta =
            LocalDate.now().format(
                    DateTimeFormatter.ofPattern(
                            "dd/MM/yyyy"
                    )
            );

    Venta venta = new Venta(
            codigoVenta,
            cliente.getCedula(),
            fechaVenta,
            total,
            "COMPLETADA"
    );

    boolean ventaGuardada =
            controlador.guardarVenta(venta);

    if (!ventaGuardada) {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo registrar la venta.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

        return;
    }

    ArrayList<Boleto> boletosCreados =
            new ArrayList<>();

    for (String asiento : asientosSeleccionados) {

        String numeroBoleto =
                generarNumeroBoleto();

        Boleto boleto = new Boleto(
                numeroBoleto,
                codigoVenta,
                funcionSeleccionada.getCodigo(),
                asiento,
                funcionSeleccionada.getPrecio(),
                "VENDIDO"
        );

        boolean boletoGuardado =
                controlador.guardarBoleto(boleto);

        if (!boletoGuardado) {

            controlador.cancelarVenta(codigoVenta);

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo registrar uno de los boletos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        boletosCreados.add(boleto);
    }

    JOptionPane.showMessageDialog(
            this,
            "Compra realizada correctamente."
    );
    int indicePelicula = cmbPelicula.getSelectedIndex();

String tituloPelicula = "";

if (indicePelicula >= 0
        && indicePelicula < peliculasCombo.size()) {

    tituloPelicula =
            peliculasCombo.get(indicePelicula).getTitulo();
}

VistaBoleto vistaBoleto = new VistaBoleto(
        controlador,
        cliente,
        venta,
        boletosCreados,
        funcionSeleccionada,
        tituloPelicula,
        new ArrayList<>(asientosSeleccionados)
);

vistaBoleto.setVisible(true);
dispose();
}
    private String generarCodigoVenta() {

    int numero = 1;
    String codigo;

    do {
        codigo = String.format(
                "V%03d",
                numero
        );

        numero++;

    } while (
            controlador.buscarVenta(codigo) != null
    );

    return codigo;
}
    private String generarNumeroBoleto() {

    int numero = 1;
    String codigo;

    do {
        codigo = String.format(
                "B%03d",
                numero
        );

        numero++;

    } while (
            controlador.buscarBoleto(codigo) != null
    );

    return codigo;
}
    private void limpiarCompra() {

    asientosSeleccionados.clear();

    if (!peliculasCombo.isEmpty()) {

        cmbPelicula.setSelectedIndex(0);
        cargarFuncionesDePelicula();

    } else {

        cmbFuncion.removeAllItems();
        limpiarDatosFuncion();
        limpiarAsientos();
    }

    actualizarResumen();
}
    private void limpiarDatosFuncion() {

    funcionSeleccionada = null;

    txtSala.setText("");
    txtFecha.setText("");
    txtHora.setText("");
    txtPrecio.setText("");
}
    private void limpiarAsientos() {

    pnlAsientos.removeAll();

    botonesAsientos.clear();
    asientosSeleccionados.clear();

    actualizarResumen();

    pnlAsientos.revalidate();
    pnlAsientos.repaint();
}
    private void regresarCliente() {

    VistaCliente vistaCliente =
            new VistaCliente(controlador);

    vistaCliente.setVisible(true);
    dispose();
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTextField1 = new javax.swing.JTextField();
        pnlCompra = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        btnComprar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnRegresar = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cmbPelicula = new javax.swing.JComboBox<>();
        cmbFuncion = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtSala = new javax.swing.JTextField();
        txtHora = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtAsientosSeleccionados = new javax.swing.JTextField();
        txtCantidad = new javax.swing.JTextField();
        txtTotal = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        pnlAsientos = new javax.swing.JPanel();

        jTextField1.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlCompra.setBackground(new java.awt.Color(204, 204, 255));
        pnlCompra.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlCompra.setLayout(new java.awt.BorderLayout());

        jLabel1.setBackground(new java.awt.Color(153, 153, 255));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("COMPRA DE BOLETOS");
        pnlCompra.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel1.setLayout(new java.awt.GridLayout(1, 3));

        btnComprar.setText("Comprar");
        jPanel1.add(btnComprar);

        btnLimpiar.setText("Limpiar");
        jPanel1.add(btnLimpiar);

        btnRegresar.setText("Regresar");
        jPanel1.add(btnRegresar);

        pnlCompra.add(jPanel1, java.awt.BorderLayout.PAGE_END);

        jLabel2.setText("Pelicula:");

        jLabel3.setText("Funcion:");

        jLabel4.setText("Sala:");

        txtSala.setEditable(false);
        txtSala.addActionListener(this::txtSalaActionPerformed);

        txtHora.setEditable(false);
        txtHora.addActionListener(this::txtHoraActionPerformed);

        jLabel5.setText("Hora:");

        txtFecha.setEditable(false);
        txtFecha.addActionListener(this::txtFechaActionPerformed);

        jLabel6.setText("Fecha:");

        txtPrecio.setEditable(false);
        txtPrecio.addActionListener(this::txtPrecioActionPerformed);

        jLabel7.setText("Precio:");

        jLabel8.setText("-------------Pantalla-------------");

        jLabel9.setText("Asientos Seleccionados:");

        jLabel10.setText("Cantidad de boletos:");

        jLabel11.setText("Total:");

        txtAsientosSeleccionados.setEditable(false);

        txtCantidad.setEditable(false);

        txtTotal.setEditable(false);

        pnlAsientos.setBackground(new java.awt.Color(153, 153, 255));
        pnlAsientos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        javax.swing.GroupLayout pnlAsientosLayout = new javax.swing.GroupLayout(pnlAsientos);
        pnlAsientos.setLayout(pnlAsientosLayout);
        pnlAsientosLayout.setHorizontalGroup(
            pnlAsientosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 450, Short.MAX_VALUE)
        );
        pnlAsientosLayout.setVerticalGroup(
            pnlAsientosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 232, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(pnlAsientos);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3))
                                .addGap(30, 30, 30)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cmbPelicula, 0, 310, Short.MAX_VALUE)
                                    .addComponent(cmbFuncion, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtAsientosSeleccionados, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(35, 35, 35)
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(115, 115, 115)
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtSala, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel5)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtHora, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(46, 46, 46)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel6)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel7)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(140, 140, 140)
                                .addComponent(jLabel8))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 436, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbPelicula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbFuncion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(txtSala, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txtHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(24, 24, 24)
                .addComponent(jLabel8)
                .addGap(5, 5, 5)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtAsientosSeleccionados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlCompra.add(jPanel2, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 557, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 547, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtSalaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSalaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSalaActionPerformed

    private void txtHoraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHoraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHoraActionPerformed

    private void txtFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaActionPerformed

    private void txtPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioActionPerformed

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnComprar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JComboBox<String> cmbFuncion;
    private javax.swing.JComboBox<String> cmbPelicula;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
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
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JPanel pnlAsientos;
    private javax.swing.JPanel pnlCompra;
    private javax.swing.JTextField txtAsientosSeleccionados;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtHora;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtSala;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
