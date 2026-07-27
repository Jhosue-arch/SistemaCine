package com.mycompany.sistemacine;

import controlador.ControladorCine;
import vista.VistaPrincipal;

public class SISTEMACINE {

    public static void main(String[] args) {

        java.awt.EventQueue.invokeLater(() -> {

            ControladorCine controlador = new ControladorCine();

            VistaPrincipal vistaPrincipal
                    = new VistaPrincipal(controlador);

            vistaPrincipal.setVisible(true);
        });
    }
}