package co.edu.uptc.Vista;

import co.edu.uptc.Controlador.Restaurante;
import co.edu.uptc.Modelo.*;

import javax.swing.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class Menu {

    private Restaurante restaurante;

    public Menu(Restaurante restaurante) {
        this.restaurante = restaurante;
    }

    public void iniciar() {

        String opcion;

        do {
            opcion = JOptionPane.showInputDialog(
                    null,
                    "===== RESTAURANTE LA FOGATA =====\n\n"
                            + "1. Registrar cliente\n"
                            + "2. Registrar mesa\n"
                            + "3. Crear reserva\n"
                            + "4. Gestionar reservas\n"
                            + "5. Menu consultas\n"
                            + "6. Menu reportes\n"
                            + "7. Menu catering\n"
                            + "0. Salir\n\n"
                            + "Selecciona una opción:",
                    "LA FOGATA",
                    JOptionPane.PLAIN_MESSAGE
            );

            // Si presiona Cancelar o cierra la ventana
            if (opcion == null) {
                opcion = "0";
            }

            switch (opcion.trim()) {

                case "1":
                    registrarCliente();
                    break;

                case "2":
                    registrarMesa();
                    break;

                case "3":
                    crearReserva();
                    break;

                case "4":
                    gestionarReservas();
                    break;

                case "5":
                    menuConsultas();
                    break;

                case "6":
                    menuReportes();
                    break;

                case "7":
                    menuCatering();
                    break;

                case "0":
                    JOptionPane.showMessageDialog(
                            null, "¡Gracias por usar La Fogata!");
                    break;

                default:
                    JOptionPane.showMessageDialog(
                            null,
                            "Opción inválida. Intenta nuevamente.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
            }

        } while (!opcion.equals("0"));
    }
    private void registrarCliente() {

        try {
            String nombre = JOptionPane.showInputDialog(
                    null, "Nombre del cliente:");

            if (nombre == null) return;

            String documento = JOptionPane.showInputDialog(
                    null, "Documento del cliente:");

            if (documento == null) return;

            String telefono = JOptionPane.showInputDialog(
                    null, "Teléfono del cliente:");

            if (telefono == null) return;

            String fechaTexto = JOptionPane.showInputDialog(
                    null, "Fecha desde que es cliente (AAAA-MM-DD):");

            if (fechaTexto == null) return;

            if (nombre.isBlank() || documento.isBlank() || telefono.isBlank() || fechaTexto.isBlank()) {
                throw new DatoInvalidoException(
                        "Faltan datos para el registro"
                );
            }

            LocalDate fecha = LocalDate.parse(fechaTexto.trim());

            Cliente cliente = new Cliente(
                    nombre.trim(),
                    documento.trim(),
                    telefono.trim(),
                    fecha
            );

            boolean registrado = restaurante.registrarCliente(cliente);

            if (registrado) {
                JOptionPane.showMessageDialog(
                        null, "¡Cliente registrado correctamente!");
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Ya existe un cliente con ese documento.",
                        "Registro rechazado",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Fecha inválida. Usa el formato AAAA-MM-DD.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }catch (DatoInvalidoException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }


    private void registrarMesa() {

        try {
            String id = JOptionPane.showInputDialog(
                    null, "Ingrese el ID de la mesa (Ej: M01):");

            if (id == null) return;

            String capacidadTexto = JOptionPane.showInputDialog(
                    null, "Ingrese la capacidad de la mesa:");

            if (capacidadTexto == null) return;

            if (id.isBlank() || capacidadTexto.isBlank()) {
                throw new DatoInvalidoException(
                        "Faltan datos para el registro"
                );
            }

            int capacidad = Integer.parseInt(capacidadTexto.trim());

            Mesa mesa = new Mesa(id.trim(), capacidad);

            boolean registrada = restaurante.registrarMesa(mesa);

            if (registrada) {
                JOptionPane.showMessageDialog(
                        null, "¡Mesa registrada correctamente!");
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Ya existe una mesa con ese ID.",
                        "Registro rechazado",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "La capacidad debe ser un número entero.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (DatoInvalidoException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }


    private void crearReserva() {

        try {
            String idReserva = JOptionPane.showInputDialog(
                    "ID de la reserva:");

            if (idReserva == null) return;

            String documento = JOptionPane.showInputDialog(
                    "Documento del cliente:");

            if (documento == null) return;

            if (idReserva.isBlank() || documento.isBlank()) {
                throw new DatoInvalidoException(
                        "Faltan datos para el registro");
            }

            Cliente cliente = restaurante.buscarCliente(documento.trim());

            if (cliente == null) {
                JOptionPane.showMessageDialog(
                        null, "El cliente no está registrado.");
                return;
            }

            String[] opciones = {
                    "Almuerzo ejecutivo",
                    "Cena a la carta",
                    "Evento privado"
            };

            int seleccion = JOptionPane.showOptionDialog(
                    null,
                    "Seleccione el servicio:",
                    "Tipo de servicio",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );

            if (seleccion == -1) return;

            Servicio servicio;

            if (seleccion == 2) {

                String[] paquetes = {
                        "Básico - $400.000 (hasta 8 personas)",
                        "Superior - $650.000 (hasta 12 personas)"
                };

                int paqueteSeleccionado = JOptionPane.showOptionDialog(
                        null,
                        "Seleccione el paquete del evento:",
                        "Evento privado",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        paquetes,
                        paquetes[0]
                );

                if (paqueteSeleccionado == -1) return;

                TipoEventoPri tipo;

                if (paqueteSeleccionado == 0) {
                    tipo = TipoEventoPri.BASICO;
                } else {
                    tipo = TipoEventoPri.SUPERIOR;
                }

                String personasTexto = JOptionPane.showInputDialog(
                        "Cantidad de asistentes (máximo "
                                + tipo.getCantPersonas() + "):"
                );

                if (personasTexto == null) return;

                if (personasTexto.isBlank()) {
                    throw new DatoInvalidoException(
                            "Faltan datos para el registro");
                }

                int personas = Integer.parseInt(personasTexto.trim());

                servicio = new EventoPrivado(personas, tipo);

            } else {

                String personasTexto = JOptionPane.showInputDialog(
                        "Cantidad de personas:");

                if (personasTexto == null) return;

                if (personasTexto.isBlank()) {
                    throw new DatoInvalidoException(
                            "Faltan datos para el registro");
                }

                int personas = Integer.parseInt(personasTexto.trim());

                if (seleccion == 0) {
                    servicio = new AlmuerzoEjecutivo(personas);
                } else {
                    servicio = new CenaCarta(personas);
                }
            }

            String idMesa = JOptionPane.showInputDialog(
                    "ID de la mesa: " +
                            "\nTener en cuenta: M01–M04 de 4 puestos · M05–M08 de 6 · M09 de 10 · M10 (terraza) de 12");

            if (idMesa == null) return;

            if (idMesa.isBlank()) {
                throw new DatoInvalidoException(
                        "Faltan datos para el registro");
            }

            Mesa mesa = restaurante.buscarMesa(idMesa.trim());

            if (mesa == null) {
                JOptionPane.showMessageDialog(
                        null, "La mesa no está registrada.");
                return;
            }

            String fechaTexto = JOptionPane.showInputDialog(
                    "Fecha y hora (AAAA-MM-DDTHH:MM):");

            if (fechaTexto == null) return;

            if (fechaTexto.isBlank()) {
                throw new DatoInvalidoException(
                        "Faltan datos para el registro");
            }

            LocalDateTime fecha =
                    LocalDateTime.parse(fechaTexto.trim());

            Reserva reserva = new Reserva(
                    idReserva.trim(),
                    cliente,
                    mesa,
                    servicio,
                    fecha
            );

            long valor = reserva.calcularValor();

            int confirmar = JOptionPane.showConfirmDialog(
                    null,
                    "Servicio: " + servicio.tipo()
                            + "\nMesa: " + mesa.getIdMesa()
                            + "\nFecha: " + fecha
                            + "\nValor de la reserva: $" + valor
                            + "\n\n¿Desea registrarla?",
                    "Confirmar reserva",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmar != JOptionPane.YES_OPTION) {
                return;
            }

            boolean registrada = restaurante.CrearReserva(reserva);

            if (registrada) {
                JOptionPane.showMessageDialog(
                        null, "¡Reserva registrada correctamente!");
            } else {
                JOptionPane.showMessageDialog(
                        null, "Ya existe una reserva con ese ID.");
            }

        } catch (MesaOcupadaException e) {
            JOptionPane.showMessageDialog(
                    null, e.getMessage(),
                    "Mesa ocupada",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    null, "Formato de fecha incorrecto.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    null, "La cantidad debe ser un número entero.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (DatoInvalidoException e) {
            JOptionPane.showMessageDialog(
                    null, e.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    null, e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void gestionarReservas() {

        String id = JOptionPane.showInputDialog(
                "Ingrese el ID de la reserva:");

        if (id == null) return;

        if (id.isBlank()) {
            JOptionPane.showMessageDialog(
                    null, "Debe ingresar el ID de la reserva.");
            return;
        }

        Reserva reserva = restaurante.buscarReservas(id.trim());

        if (reserva == null) {
            JOptionPane.showMessageDialog(
                    null, "No existe una reserva con ese ID.");
            return;
        }

        String[] opciones = {
                "Confirmar",
                "Iniciar",
                "Cerrar",
                "Cancelar",
                "Reprogramar",
                "Volver"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Reserva: " + reserva.getIdReserva()
                        + "\nEstado actual: " + reserva.getEstadoReserva()
                        + "\n\n¿Qué desea hacer?",
                "Gestionar reserva",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        try {
            switch (seleccion) {

                case 0:
                    reserva.confirmar();
                    break;

                case 1:
                    System.out.println("Estado: " + reserva.getEstadoReserva());

                    System.out.println("Fecha de reserva: "
                            + reserva.getFecha_Y_Hora_Reserva().toLocalDate());

                    System.out.println("Fecha actual: " + LocalDate.now());
                    reserva.iniciar();
                    break;

                case 2:
                    reserva.cerrar();
                    break;

                case 3:
                    int respuesta = JOptionPane.showConfirmDialog(
                            null,
                            "¿Está seguro de cancelar la reserva?",
                            "Confirmar cancelación",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (respuesta != JOptionPane.YES_OPTION) return;

                    reserva.cancelar();
                    break;
                case 4:
                    reprogramarReserva(reserva);
                    return;

                default:
                    return;
            }

            JOptionPane.showMessageDialog(
                    null,
                    "Operación realizada correctamente."
                            + "\nEstado actual: " + reserva.getEstadoReserva()
                            + "\nPenalidad: $" + reserva.getPenalidad()
            );

        } catch (TransicionInvalidaException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Transición inválida",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void reprogramarReserva(Reserva reserva) {

        try {
            String fechaTexto = JOptionPane.showInputDialog(
                    "Nueva fecha y hora (AAAA-MM-DDTHH:MM):"
            );

            if (fechaTexto == null) return;

            if (fechaTexto.isBlank()) {
                throw new DatoInvalidoException(
                        "Debe ingresar una fecha."
                );
            }

            LocalDateTime nuevaFecha =
                    LocalDateTime.parse(fechaTexto.trim());

            String idMesa = JOptionPane.showInputDialog(
                    "ID de la nueva mesa:"
            );

            if (idMesa == null) return;

            if (idMesa.isBlank()) {
                throw new DatoInvalidoException(
                        "Debe ingresar el ID de la mesa."
                );
            }

            Mesa nuevaMesa = restaurante.buscarMesa(idMesa.trim());

            if (nuevaMesa == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "La mesa no está registrada."
                );
                return;
            }

            restaurante.reprogramarReserva(
                    reserva,
                    nuevaFecha,
                    nuevaMesa
            );

            JOptionPane.showMessageDialog(
                    null,
                    "¡Reserva reprogramada correctamente!"
                            + "\nNueva fecha: " + nuevaFecha
                            + "\nNueva mesa: " + nuevaMesa.getIdMesa()
            );

        } catch (MesaOcupadaException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Mesa ocupada",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (TransicionInvalidaException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "No se puede reprogramar",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Formato de fecha incorrecto. Use AAAA-MM-DDTHH:MM.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (DatoInvalidoException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void consultarAgenda() {

        try {
            String idMesa = JOptionPane.showInputDialog(
                    "Ingrese el ID de la mesa:");

            if (idMesa == null) return;

            if (idMesa.isBlank()) {
                throw new DatoInvalidoException(
                        "Debe ingresar el ID de la mesa.");
            }

            Mesa mesa = restaurante.buscarMesa(idMesa.trim());

            if (mesa == null) {
                JOptionPane.showMessageDialog(
                        null, "La mesa no está registrada.");
                return;
            }

            String fechaTexto = JOptionPane.showInputDialog(
                    "Ingrese la fecha (AAAA-MM-DD):");

            if (fechaTexto == null) return;

            if (fechaTexto.isBlank()) {
                throw new DatoInvalidoException(
                        "Debe ingresar una fecha.");
            }

            LocalDate fecha = LocalDate.parse(fechaTexto.trim());

            ArrayList<Reserva> agenda =
                    restaurante.consultarAgenda(idMesa.trim(), fecha);

            if (agenda.isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "No hay reservas registradas para la mesa "
                                + idMesa + " en esa fecha.");
                return;
            }

            StringBuilder mensaje = new StringBuilder();

            mensaje.append("AGENDA DE LA MESA ")
                    .append(idMesa)
                    .append("\nFecha: ")
                    .append(fecha)
                    .append("\n\n");

            for (Reserva reserva : agenda) {

                mensaje.append("ID: ")
                        .append(reserva.getIdReserva())
                        .append("\n");

                mensaje.append("Servicio: ")
                        .append(reserva.getServicio().tipo())
                        .append("\n");

                mensaje.append("Inicio: ")
                        .append(reserva.getFecha_Y_Hora_Reserva())
                        .append("\n");

                mensaje.append("Fin: ")
                        .append(reserva.getFin())
                        .append("\n");

                mensaje.append("Estado: ")
                        .append(reserva.getEstadoReserva())
                        .append("\n");

                mensaje.append("-------------------------\n");
            }

            JOptionPane.showMessageDialog(
                    null,
                    mensaje.toString(),
                    "Agenda de mesa",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Formato de fecha incorrecto. Use AAAA-MM-DD.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (DatoInvalidoException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void consultarHistorial() {

        String documento = JOptionPane.showInputDialog(
                "Ingrese el documento del cliente:");

        if (documento == null) return;

        if (documento.isBlank()) {
            JOptionPane.showMessageDialog(
                    null, "Debe ingresar un documento.");
            return;
        }

        Cliente cliente = restaurante.buscarCliente(documento.trim());

        if (cliente == null) {
            JOptionPane.showMessageDialog(
                    null, "El cliente no está registrado.");
            return;
        }

        ArrayList<Reserva> historial =
                restaurante.consultarHistorial(documento.trim());

        if (historial.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, "Este cliente no tiene reservas registradas.");
            return;
        }

        StringBuilder mensaje = new StringBuilder();

        mensaje.append("HISTORIAL DE RESERVAS")
                .append("\nDocumento: ")
                .append(documento.trim())
                .append("\n\n");

        for (Reserva reserva : historial) {

            mensaje.append("ID: ")
                    .append(reserva.getIdReserva())
                    .append("\nServicio: ")
                    .append(reserva.getServicio().tipo())
                    .append("\nMesa: ")
                    .append(reserva.getMesa().getIdMesa())
                    .append("\nFecha: ")
                    .append(reserva.getFecha_Y_Hora_Reserva())
                    .append("\nEstado: ")
                    .append(reserva.getEstadoReserva())
                    .append("\nValor: $")
                    .append(reserva.calcularValor())
                    .append("\n-------------------------\n");
        }

        JOptionPane.showMessageDialog(
                null,
                mensaje.toString(),
                "Historial del cliente",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void menuConsultas() {

        String[] opciones = {
                "Agenda por mesa y fecha",
                "Historial por cliente",
                "Volver"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "¿Qué desea consultar?",
                "Consultar reservas",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        switch (seleccion) {
            case 0:
                consultarAgenda();
                break;

            case 1:
                consultarHistorial();
                break;

            default:
                return;
        }
    }

    private void menuReportes() {

        String[] opciones = {
                "Reservas por estado",
                "Ingresos entre fechas",
                "Penalidades acumuladas",
                "Mesa más utilizada",
                "Volver"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Seleccione el reporte que desea consultar:",
                "Reportes del restaurante",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        switch (seleccion) {

            case 0:
                StringBuilder mensaje = new StringBuilder(
                        "RESERVAS POR ESTADO\n\n"
                );

                for (EstadoReserva estado : EstadoReserva.values()) {
                    mensaje.append(estado)
                            .append(": ")
                            .append(restaurante.contarReservasPorEstado(estado))
                            .append("\n");
                }

                JOptionPane.showMessageDialog(
                        null, mensaje.toString());
                break;

            case 1:
                try {
                    String inicioTexto = JOptionPane.showInputDialog(
                            "Fecha inicial (AAAA-MM-DD):");

                    if (inicioTexto == null) return;

                    String finTexto = JOptionPane.showInputDialog(
                            "Fecha final (AAAA-MM-DD):");

                    if (finTexto == null) return;

                    LocalDate inicio = LocalDate.parse(inicioTexto.trim());
                    LocalDate fin = LocalDate.parse(finTexto.trim());

                    if (fin.isBefore(inicio)) {
                        JOptionPane.showMessageDialog(
                                null,
                                "La fecha final no puede ser anterior a la inicial.");
                        return;
                    }

                    long ingresos = restaurante.ingresosEntreFechas(
                            inicio, fin);

                    JOptionPane.showMessageDialog(
                            null,
                            "INGRESOS ENTRE FECHAS"
                                    + "\nDesde: " + inicio
                                    + "\nHasta: " + fin
                                    + "\n\nTotal: $" + ingresos
                    );

                } catch (DateTimeParseException e) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Formato de fecha incorrecto.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
                break;

            case 2:
                long penalidades = restaurante.reportePenalidades();

                JOptionPane.showMessageDialog(
                        null,
                        "PENALIDADES ACUMULADAS"
                                + "\n\nTotal: $" + penalidades
                );
                break;

            case 3:
                Mesa mesa = restaurante.mesaMasUtilizada();

                if (mesa == null) {
                    JOptionPane.showMessageDialog(
                            null, "No hay mesas con reservas registradas.");
                } else {
                    JOptionPane.showMessageDialog(
                            null,
                            "MESA MÁS UTILIZADA"
                                    + "\n\nMesa: " + mesa.getIdMesa()
                                    + "\nCapacidad: " + mesa.getCapacidad()
                    );
                }
                break;

            default:
                return;
        }
    }


    private void contratarCatering() {

        try {
            String personasTexto = JOptionPane.showInputDialog(
                    "Cantidad de personas para el catering:");

            if (personasTexto == null) return;

            if (personasTexto.isBlank()) {
                throw new DatoInvalidoException(
                        "Debe ingresar la cantidad de personas.");
            }

            int personas = Integer.parseInt(personasTexto.trim());

            String direccion = JOptionPane.showInputDialog(
                    "Dirección donde se prestará el servicio:");

            if (direccion == null) return;

            Catering catering = new Catering(
                    personas,
                    direccion.trim()
            );

            long total = catering.tarifa();
            long anticipo = catering.calcularAnticipo();

            int confirmar = JOptionPane.showConfirmDialog(
                    null,
                    catering.obtenerDescripcionContrato()
                            + "\n\nValor total: $" + total
                            + "\nAnticipo (40%): $" + anticipo
                            + "\nSaldo pendiente: $" + (total - anticipo)
                            + "\n\n¿Desea contratar el servicio?",
                    "Confirmar catering",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmar != JOptionPane.YES_OPTION) {
                return;
            }

            boolean registrado =
                    restaurante.registrarCatering(catering);

            if (registrado) {
                JOptionPane.showMessageDialog(
                        null,
                        "¡Catering contratado correctamente!"
                                + "\n\nValor total: $" + total
                                + "\nAnticipo: $" + anticipo
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "La cantidad de personas debe ser un número entero.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (DatoInvalidoException e) {
            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void consultarCaterings() {

        ArrayList<Catering> caterings = restaurante.getCaterings();

        if (caterings.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay servicios de catering registrados."
            );
            return;
        }

        StringBuilder mensaje = new StringBuilder(
                "CATERINGS CONTRATADOS\n\n"
        );

        int contador = 1;

        for (Catering catering : caterings) {

            mensaje.append("Catering #")
                    .append(contador++)
                    .append("\nDirección: ")
                    .append(catering.getDireccion())
                    .append("\nPersonas: ")
                    .append(catering.getPersonas())
                    .append("\nValor total: $")
                    .append(catering.tarifa())
                    .append("\nAnticipo (40%): $")
                    .append(catering.calcularAnticipo())
                    .append("\n-------------------------\n");
        }

        JOptionPane.showMessageDialog(
                null,
                mensaje.toString(),
                "Consulta de catering",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void menuCatering() {

        String[] opciones = {
                "Contratar catering",
                "Consultar caterings",
                "Volver"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Seleccione una opción:",
                "Gestión de catering",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        switch (seleccion) {

            case 0:
                contratarCatering();
                break;

            case 1:
                consultarCaterings();
                break;

            default:
                return;
        }
    }




}



