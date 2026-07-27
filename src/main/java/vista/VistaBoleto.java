package vista;

import controlador.ControladorCine;

import java.awt.print.PrinterException;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import modelo.Boleto;
import modelo.Cliente;
import modelo.Funcion;
import modelo.Venta;

public class VistaBoleto extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VistaBoleto.class.getName());
    private ControladorCine controlador;
    private Cliente cliente;
    private Venta venta;
    private ArrayList<Boleto> boletos;
    private Funcion funcion;
    private String tituloPelicula;
    private ArrayList<String> asientosSeleccionados;
    
    public VistaBoleto(
        ControladorCine controlador,
        Cliente cliente,
        Venta venta,
        ArrayList<Boleto> boletos,
        Funcion funcion,
        String tituloPelicula,
        ArrayList<String> asientosSeleccionados
) {
    initComponents();

    this.controlador = controlador;
    this.cliente = cliente;
    this.venta = venta;
    this.boletos = boletos;
    this.funcion = funcion;
    this.tituloPelicula = tituloPelicula;

    this.asientosSeleccionados =
            new ArrayList<>(asientosSeleccionados);

    setTitle("Boleto de cine");
    setLocationRelativeTo(null);
    setResizable(false);

    txaBoleto.setEditable(false);
    txaBoleto.setLineWrap(true);
    txaBoleto.setWrapStyleWord(true);
    txaBoleto.setText(crearTextoBoleto());
    txaBoleto.setCaretPosition(0);

    // Listeners manuales
    bntImprimir.addActionListener(e -> imprimirBoleto());
    btnNuevaCompra.addActionListener(e -> nuevaCompra());
    btnMenu.addActionListener(e -> volverMenu());
}
    private String crearTextoBoleto() {

    StringBuilder texto = new StringBuilder();

    texto.append("========================================\n");
    texto.append("             SISTEMA DE CINE\n");
    texto.append("========================================\n\n");

    texto.append("Código de venta: ")
            .append(venta.getCodigo())
            .append("\n");

    texto.append("Fecha de compra: ")
            .append(venta.getFecha())
            .append("\n\n");

    texto.append("----------------------------------------\n");
    texto.append("DATOS DEL CLIENTE\n");
    texto.append("----------------------------------------\n");

    texto.append("Cliente: ")
            .append(cliente.getNombreCompleto())
            .append("\n");

    texto.append("Cédula: ")
            .append(cliente.getCedula())
            .append("\n");

    texto.append("Correo: ")
            .append(cliente.getCorreo())
            .append("\n\n");

    texto.append("----------------------------------------\n");
    texto.append("DATOS DE LA FUNCIÓN\n");
    texto.append("----------------------------------------\n");

    texto.append("Película: ")
            .append(tituloPelicula)
            .append("\n");

    texto.append("Código de función: ")
            .append(funcion.getCodigo())
            .append("\n");

    texto.append("Sala: ")
            .append(funcion.getNumeroSala())
            .append("\n");

    texto.append("Fecha: ")
            .append(funcion.getFecha())
            .append("\n");

    texto.append("Hora: ")
            .append(funcion.getHora())
            .append("\n\n");

    texto.append("----------------------------------------\n");
    texto.append("DETALLE DE BOLETOS\n");
    texto.append("----------------------------------------\n");

    for (Boleto boleto : boletos) {

        texto.append("Boleto: ")
                .append(boleto.getNumero())
                .append(" | Asiento: ")
                .append(boleto.getNumeroAsiento())
                .append(" | Precio: $")
                .append(String.format("%.2f", boleto.getPrecio()))
                .append("\n");
    }

    texto.append("\nAsientos seleccionados: ")
            .append(String.join(", ", asientosSeleccionados))
            .append("\n");

    texto.append("Cantidad de boletos: ")
            .append(boletos.size())
            .append("\n");

    texto.append("Precio unitario: $")
            .append(String.format("%.2f", funcion.getPrecio()))
            .append("\n");

    texto.append("TOTAL: $")
            .append(String.format("%.2f", venta.getTotal()))
            .append("\n\n");

    texto.append("========================================\n");
    texto.append("        GRACIAS POR SU COMPRA\n");
    texto.append("========================================");

    return texto.toString();
}
    private void imprimirBoleto() {

    try {

        boolean impreso = txaBoleto.print();

        if (impreso) {

            JOptionPane.showMessageDialog(
                    this,
                    "Boleto enviado a impresión."
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "La impresión fue cancelada."
            );
        }

    } catch (PrinterException e) {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo imprimir el boleto:\n"
                + e.getMessage(),
                "Error de impresión",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
  private void nuevaCompra() {

    VistaCliente vistaCliente =
            new VistaCliente(controlador);

    vistaCliente.setVisible(true);
    dispose();
}

private void volverMenu() {

    VistaPrincipal vistaPrincipal =
            new VistaPrincipal(controlador);

    vistaPrincipal.setVisible(true);
    dispose();
}


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlBoleto = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        bntImprimir = new javax.swing.JButton();
        btnNuevaCompra = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txaBoleto = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlBoleto.setBackground(new java.awt.Color(204, 204, 255));
        pnlBoleto.setBorder(new javax.swing.border.MatteBorder(null));
        pnlBoleto.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("BOLETO DEL CINE");
        pnlBoleto.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel1.setLayout(new java.awt.GridLayout(1, 3));

        bntImprimir.setText("Imprimir");
        jPanel1.add(bntImprimir);

        btnNuevaCompra.setText("Nueva Compra");
        jPanel1.add(btnNuevaCompra);

        btnMenu.setText("Menu");
        jPanel1.add(btnMenu);

        pnlBoleto.add(jPanel1, java.awt.BorderLayout.PAGE_END);

        txaBoleto.setColumns(20);
        txaBoleto.setRows(5);
        jScrollPane1.setViewportView(txaBoleto);

        pnlBoleto.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlBoleto, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlBoleto, javax.swing.GroupLayout.PREFERRED_SIZE, 525, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bntImprimir;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnNuevaCompra;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlBoleto;
    private javax.swing.JTextArea txaBoleto;
    // End of variables declaration//GEN-END:variables
}
