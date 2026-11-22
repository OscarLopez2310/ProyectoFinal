package co.edu.uptc.Vista;

import co.edu.uptc.Controlador.Persistencia;
import co.edu.uptc.Controlador.Restaurante;
import co.edu.uptc.Modelo.*;

import javax.swing.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;


public class Main {

    public static void main(String[] args) {

        Restaurante restaurante = new Restaurante();
        Persistencia persistencia = new Persistencia("datos");

        try {

            boolean primeraEjecucion =
                    !persistencia.existeClientes()
                            && !persistencia.existeMesas()
                            && !persistencia.existeReservas()
                            && !persistencia.existeCaterings();

            restaurante.cargarDatos(persistencia);

            if (primeraEjecucion) {
                restaurante.precargarDatos();
                restaurante.guardarDatos(persistencia);
            }

            Menu menu = new Menu(restaurante);
            menu.iniciar();

            restaurante.guardarDatos(persistencia);

            restaurante.guardarDatos(persistencia);
            if (!persistencia.existeMesas()) {
                restaurante.precargarMesas();
                restaurante.guardarDatos(persistencia);
            }

            JOptionPane.showMessageDialog(
                    null,
                    "Datos guardados correctamente."
            );

        } catch (IOException | DatoInvalidoException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Error al cargar o guardar los datos:\n"
                            + e.getMessage(),
                    "Error de persistencia",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}


