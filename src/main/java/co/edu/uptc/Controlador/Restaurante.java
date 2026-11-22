package co.edu.uptc.Controlador;
import co.edu.uptc.Modelo.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
public class Restaurante {
  private ArrayList<Cliente>clientes;
  private ArrayList<Reserva>reservas;
  private ArrayList<Mesa>mesas;
  private ArrayList<Catering>caterings;

    public Restaurante() {
        this.clientes = new ArrayList<>();
        this.reservas = new ArrayList<>();
        this.mesas = new ArrayList<>();
        this.caterings = new ArrayList<>();
    }

    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    public ArrayList<Reserva> getReservas() {
        return reservas;
    }

    public ArrayList<Mesa> getMesas() {
        return mesas;
    }

    public ArrayList<Catering> getCaterings() {
        return caterings;
    }

    public boolean registrarCliente(Cliente clienteNuevo){
        if (clienteNuevo == null) {
            throw new DatoInvalidoException(
                    "El cliente no puede ser nulo."
            );
        }
        for (Cliente c: clientes) {
            if (c.getDocumento().equalsIgnoreCase(clienteNuevo.getDocumento())){
                return false;
            }
        }
        clientes.add(clienteNuevo);
        return true;
    }

    public boolean registrarCatering(Catering cateringNuevo){
        if (cateringNuevo == null) {
            throw new DatoInvalidoException(
                    "El catering no puede ser nulo."
            );
        }
        caterings.add(cateringNuevo);
        return true;
    }

    public boolean registrarMesa(Mesa mesaNueva){
        if (mesaNueva == null) {
            throw new DatoInvalidoException("La mesa no puede ser nula.");
        }
        for (Mesa m: mesas) {
            if (m.getIdMesa().equalsIgnoreCase(mesaNueva.getIdMesa())){
                return false;
            }
        }
        mesas.add(mesaNueva);
        return true;
    }

    public boolean CrearReserva(Reserva reservaNueva) throws MesaOcupadaException{
        for (Reserva r: reservas) {
            if (r.getIdReserva().equalsIgnoreCase(reservaNueva.getIdReserva())){
                return false;
            }
            if(r.getEstadoReserva() == EstadoReserva.CANCELADA){
                continue;
            }
        boolean mismaMesa = r.getMesa().getIdMesa().equals(reservaNueva.getMesa().getIdMesa());
            if (mismaMesa && r.seCruzan(reservaNueva)) {
                throw new MesaOcupadaException(
                        "Conflicto con reserva: " + r.getIdReserva()
                                + " | Mesa: " + r.getMesa().getIdMesa()
                                + " | Inicio: " + r.getFecha_Y_Hora_Reserva()
                                + " | Fin: " + r.getFin()
                                + " | Nueva reserva: "
                                + reservaNueva.getFecha_Y_Hora_Reserva()
                );
            }
        }
        reservas.add(reservaNueva);
        return true;
    }

    public Cliente buscarCliente(String id){
        Cliente cliente = null;
        for (Cliente c: clientes){
            if (c.getDocumento().equalsIgnoreCase(id)){
                cliente = c;
            }
        }
        return cliente;
    }

    public Mesa buscarMesa(String idMesa){
        Mesa mesa = null;
        for (Mesa m: mesas){
            if (m.getIdMesa().equalsIgnoreCase(idMesa)){
                mesa = m;
            }
        }
        return mesa;
    }

    public Reserva buscarReservas(String idReserva){
        Reserva reserva = null;
        for(Reserva r : reservas){
            if (r.getIdReserva().equalsIgnoreCase(idReserva)){
                reserva = r;
            }
        }
        return reserva;
    }
    public void reprogramarReserva(
            Reserva reserva,
            LocalDateTime fechaNueva,
            Mesa nuevaMesa
    ) throws MesaOcupadaException,
            TransicionInvalidaException {

        if (fechaNueva == null || nuevaMesa == null) {
            throw new DatoInvalidoException(
                    "La fecha y la mesa son obligatorias."
            );
        }

        if (!reservas.contains(reserva)) {
            throw new DatoInvalidoException(
                    "La reserva no está registrada en el restaurante."
            );
        }

        if (reserva.getEstadoReserva() != EstadoReserva.CREADA
                && reserva.getEstadoReserva() != EstadoReserva.CONFIRMADA) {

            throw new TransicionInvalidaException(
                    "No se puede reprogramar una reserva en estado "
                            + reserva.getEstadoReserva()
            );
        }
        Reserva temporal = new Reserva(
                reserva.getIdReserva(),
                reserva.getCliente(),
                nuevaMesa,
                reserva.getServicio(),
                fechaNueva
        );
        for (Reserva r : reservas) {

            if (r == reserva) {
                continue;
            }

            if (r.getEstadoReserva() == EstadoReserva.CANCELADA) {
                continue;
            }

            boolean mismaMesa = r.getMesa().getIdMesa()
                    .equals(nuevaMesa.getIdMesa());

            if (mismaMesa && r.seCruzan(temporal)) {
                throw new MesaOcupadaException(
                        "La mesa " + nuevaMesa.getIdMesa()
                                + " ya está ocupada en ese horario."
                );
            }
        }
        reserva.reprogramar(fechaNueva, nuevaMesa);
    }
    public ArrayList<Reserva> consultarAgenda(
            String idMesa,
            LocalDate fecha) {

        ArrayList<Reserva> agenda = new ArrayList<>();

        for (Reserva r : reservas) {

            boolean mismaMesa = r.getMesa().getIdMesa()
                    .equalsIgnoreCase(idMesa);

            boolean mismaFecha = r.getFecha_Y_Hora_Reserva()
                    .toLocalDate().equals(fecha);

            if (mismaMesa && mismaFecha) {
                agenda.add(r);
            }
        }

        return agenda;
    }
    public ArrayList<Reserva> consultarHistorial(
            String documento) {

        ArrayList<Reserva> historial = new ArrayList<>();

        for (Reserva r : reservas) {

            if (r.getCliente().getDocumento()
                    .equalsIgnoreCase(documento)) {

                historial.add(r);
            }
        }

        return historial;
    }
    public int contarReservas() {
        return reservas.size();
    }
    public int contarReservasPorEstado(EstadoReserva estado) {

        int contador = 0;

        for (Reserva r : reservas) {
            if (r.getEstadoReserva() == estado) {
                contador++;
            }
        }

        return contador;
    }
    public long ingresosEntreFechas(
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        if (fechaInicio == null || fechaFin == null
                || fechaInicio.isAfter(fechaFin)) {
            throw new DatoInvalidoException(
                    "El rango de fechas no es válido."
            );
        }

        long ingresos = 0;

        for (Reserva r : reservas) {

            LocalDate fechaReserva = r.getFecha_Y_Hora_Reserva()
                    .toLocalDate();

            boolean estaCerrada =
                    r.getEstadoReserva() == EstadoReserva.CERRADA;

            boolean dentroDelRango =
                    !fechaReserva.isBefore(fechaInicio)
                            && !fechaReserva.isAfter(fechaFin);

            if (estaCerrada && dentroDelRango) {
                ingresos += r.calcularValor();
            }
        }

        return ingresos;
    }
    public long reportePenalidades() {
        long total = 0;

        for (Reserva r : reservas) {
            total += r.getPenalidad();
        }

        return total;
    }
    public Mesa mesaMasUtilizada() {

        Mesa mesaGanadora = null;
        int mayorCantidad = 0;

        for (Mesa m : mesas) {

            int contador = 0;

            for (Reserva r : reservas) {

                if (r.getMesa().getIdMesa()
                        .equals(m.getIdMesa())
                        && r.getEstadoReserva() != EstadoReserva.CANCELADA) {

                    contador++;
                }
            }

            if (contador > mayorCantidad) {
                mayorCantidad = contador;
                mesaGanadora = m;
            }
        }

        return mesaGanadora;
    }

    public void guardarDatos(Persistencia persistencia)
            throws IOException {

        persistencia.guardarClientes(clientes);
        persistencia.guardarMesas(mesas);
        persistencia.guardarReservas(reservas);
        persistencia.guardarCaterings(caterings);
    }

    public void cargarDatos(Persistencia persistencia)
            throws IOException {

        ArrayList<Cliente> clientesCargados =
                persistencia.cargarClientes();

        ArrayList<Mesa> mesasCargadas =
                persistencia.cargarMesas();

        ArrayList<Reserva> reservasCargadas =
                persistencia.cargarReservas(
                        clientesCargados, mesasCargadas);

        ArrayList<Catering> cateringsCargados =
                persistencia.cargarCaterings();

        this.clientes = clientesCargados;
        this.mesas = mesasCargadas;
        this.reservas = reservasCargadas;
        this.caterings = cateringsCargados;
    }

    public void precargarMesas() {

        for (int i = 1; i <= 10; i++) {

            String id = String.format("M%02d", i);
            int capacidad;

            if (i <= 4) {
                capacidad = 4;
            } else if (i <= 8) {
                capacidad = 6;
            } else if (i == 9) {
                capacidad = 10;
            } else {
                capacidad = 12;
            }

            registrarMesa(new Mesa(id, capacidad));
        }
    }

    private void precargarReserva(
            String id,
            String documento,
            String idMesa,
            Servicio servicio,
            LocalDateTime fecha,
            EstadoReserva estado
    ) throws MesaOcupadaException {

        // Evitar duplicar reservas ya existentes
        if (buscarReservas(id) != null) {
            return;
        }

        Cliente cliente = buscarCliente(documento);
        Mesa mesa = buscarMesa(idMesa);

        if (cliente == null || mesa == null) {
            throw new DatoInvalidoException(
                    "Faltan clientes o mesas para la precarga."
            );
        }

        Reserva reserva = new Reserva(
                id,
                cliente,
                mesa,
                servicio,
                fecha,
                estado,
                0L
        );

        CrearReserva(reserva);
    }


    public void precargarDatos() {
        precargarMesas();

        registrarCliente(new Cliente(
                "Ana Torres", "1001", "3001111111",
                LocalDate.of(2015, 3, 10)
        ));

        registrarCliente(new Cliente(
                "Carlos Pérez", "1002", "3002222222",
                LocalDate.of(2021, 6, 15)
        ));

        registrarCliente(new Cliente(
                "Laura Gómez", "1003", "3003333333",
                LocalDate.of(2023, 8, 20)
        ));

        registrarCliente(new Cliente(
                "Miguel Rodríguez", "1004", "3004444444",
                LocalDate.of(2025, 1, 12)
        ));

        if (caterings.size() < 2) {
            registrarCatering(new Catering(
                    15, "Carrera 10 #15-20, Paipa"
            ));
        }

        if (caterings.size() < 2) {
            registrarCatering(new Catering(
                    25, "Calle 20 #8-35, Duitama"
            ));
        }

        LocalDate fechaBase = LocalDate.now().plusDays(2);

        try {
            precargarReserva(
                    "PRE001", "1001", "M01",
                    new AlmuerzoEjecutivo(2),
                    fechaBase.atTime(12, 0),
                    EstadoReserva.CREADA
            );

            precargarReserva(
                    "PRE002", "1002", "M02",
                    new CenaCarta(3),
                    fechaBase.atTime(19, 0),
                    EstadoReserva.CONFIRMADA
            );

            precargarReserva(
                    "PRE003", "1003", "M05",
                    new AlmuerzoEjecutivo(4),
                    fechaBase.plusDays(1).atTime(13, 0),
                    EstadoReserva.CANCELADA
            );

            precargarReserva(
                    "PRE004", "1004", "M06",
                    new CenaCarta(5),
                    fechaBase.plusDays(1).atTime(18, 0),
                    EstadoReserva.CERRADA
            );

            precargarReserva(
                    "PRE005", "1001", "M09",
                    new EventoPrivado(8, TipoEventoPri.BASICO),
                    fechaBase.plusDays(2).atTime(14, 0),
                    EstadoReserva.CONFIRMADA
            );

            precargarReserva(
                    "PRE006", "1002", "M10",
                    new EventoPrivado(12, TipoEventoPri.SUPERIOR),
                    fechaBase.plusDays(3).atTime(15, 0),
                    EstadoReserva.CREADA
            );

            precargarReserva(
                    "PRE007", "1003", "M03",
                    new CenaCarta(2),
                    fechaBase.plusDays(4).atTime(20, 0),
                    EstadoReserva.CANCELADA
            );

            precargarReserva(
                    "PRE008", "1004", "M04",
                    new AlmuerzoEjecutivo(3),
                    fechaBase.plusDays(5).atTime(12, 30),
                    EstadoReserva.CERRADA
            );

            precargarReserva(
                    "PRE009", "1001", "M07",
                    new CenaCarta(4),
                    fechaBase.plusDays(6).atTime(19, 0),
                    EstadoReserva.CONFIRMADA
            );

            precargarReserva(
                    "PRE010", "1002", "M08",
                    new AlmuerzoEjecutivo(5),
                    fechaBase.plusDays(7).atTime(13, 0),
                    EstadoReserva.CREADA
            );

        } catch (MesaOcupadaException e) {
            throw new DatoInvalidoException(
                    "Error al precargar reservas: " + e.getMessage()
            );
        }
    }


}
