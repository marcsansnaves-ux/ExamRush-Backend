package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.domain.models.Jugador;
import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.to.RankingTO;
import edu.upc.dsa.exceptions.*;
import edu.upc.dsa.util.PasswordUtils;
import edu.upc.dsa.util.Validaciones;
import org.apache.log4j.Logger;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

/**
 * Implementación en memoria (listas de Java), como el TracksManagerImpl de la plantilla.
 * Es un Singleton: toda la aplicación comparte la misma instancia y los mismos datos.
 */
public class ExamRushManagerImpl implements ExamRushManager {
    private static ExamRushManager instance;
    final static Logger logger = Logger.getLogger(ExamRushManagerImpl.class);

    protected List<Jugador> jugadores;
    protected List<Objeto> objetos;
    protected List<Partida> partidas;
    protected List<Inventario> inventarios;
    private int nextJugadorId;
    private int nextObjetoId;
    private int nextPartidaId;

    private ExamRushManagerImpl() {
        this.jugadores = new LinkedList<>();
        this.objetos = new LinkedList<>();
        this.partidas = new LinkedList<>();
        this.inventarios = new LinkedList<>();
        this.resetIds();
    }

    public static ExamRushManager getInstance() {
        if (instance == null) instance = new ExamRushManagerImpl();
        return instance;
    }

    private void resetIds() {
        this.nextJugadorId = 1;
        this.nextObjetoId = 1;
        this.nextPartidaId = 1;
    }

    // ---------------------------------------------------------------- Jugadores

    @Override
    public synchronized Jugador registrar(String nombre, String email, String password, String password2)
            throws DatosIncorrectosException, EmailYaRegistradoException {
        logger.info("registrar(" + nombre + ", " + email + ")");
        // Validaciones de servidor (mismas reglas que la web)
        Validaciones.validarNombre(nombre);
        Validaciones.validarEmail(email);
        Validaciones.validarPassword(password);
        Validaciones.validarPasswordsIguales(password, password2);

        String emailNormalizado = email.trim().toLowerCase();
        if (this.buscarPorEmail(emailNormalizado) != null) {
            logger.warn("email ya registrado " + emailNormalizado);
            throw new EmailYaRegistradoException("Ya existe una cuenta con ese email.");
        }

        Jugador j = new Jugador(nextJugadorId++, nombre.trim(), emailNormalizado, PasswordUtils.hash(password));
        this.jugadores.add(j);
        logger.info("nuevo jugador " + j);
        return j;
    }

    @Override
    public Jugador login(String email, String password) throws CredencialesIncorrectasException {
        logger.info("login(" + email + ")");
        if (email == null || password == null)
            throw new CredencialesIncorrectasException("Email o contraseña incorrectos.");
        Jugador j = this.buscarPorEmail(email.trim().toLowerCase());
        if (j == null || !j.getPasswordHash().equals(PasswordUtils.hash(password))) {
            logger.warn("login incorrecto " + email);
            throw new CredencialesIncorrectasException("Email o contraseña incorrectos.");
        }
        return j;
    }

    @Override
    public Jugador getJugador(int id) throws JugadorNotFoundException {
        for (Jugador j : this.jugadores) {
            if (j.getId() == id) return j;
        }
        logger.warn("jugador no encontrado " + id);
        throw new JugadorNotFoundException("El jugador " + id + " no existe.");
    }

    private Jugador buscarPorEmail(String email) {
        for (Jugador j : this.jugadores) {
            if (j.getEmail().equals(email)) return j;
        }
        return null;
    }

    // ---------------------------------------------------------------- Tienda

    @Override
    public Objeto addObjeto(String nombre, String descripcion, double precio, int existencias) {
        return this.addObjeto(nombre, descripcion, precio, existencias, null);
    }

    @Override
    public synchronized Objeto addObjeto(String nombre, String descripcion, double precio, int existencias, String ventaja) {
        Objeto o = new Objeto(nextObjetoId++, nombre, descripcion, precio, existencias, ventaja);
        this.objetos.add(o);
        logger.info("nuevo objeto " + o);
        return o;
    }

    @Override
    public List<Objeto> getObjetos() {
        return new ArrayList<>(this.objetos);
    }

    @Override
    public Objeto getObjeto(int id) throws ObjetoNotFoundException {
        for (Objeto o : this.objetos) {
            if (o.getId() == id) return o;
        }
        logger.warn("objeto no encontrado " + id);
        throw new ObjetoNotFoundException("El objeto " + id + " no existe.");
    }

    @Override
    public synchronized Inventario comprar(int jugadorId, int objetoId, int cantidad)
            throws DatosIncorrectosException, JugadorNotFoundException, ObjetoNotFoundException, OperacionNoPermitidaException {
        logger.info("comprar(jugador=" + jugadorId + ", objeto=" + objetoId + ", cantidad=" + cantidad + ")");
        Validaciones.validarId(jugadorId, "jugadorId");
        Validaciones.validarId(objetoId, "objetoId");
        Validaciones.validarCantidad(cantidad);
        Jugador j = this.getJugador(jugadorId);
        Objeto o = this.getObjeto(objetoId);

        if (o.getExistencias() < cantidad)
            throw new OperacionNoPermitidaException("No hay existencias suficientes.");
        double total = o.getPrecio() * cantidad;
        if (j.getSaldo() < total)
            throw new OperacionNoPermitidaException("No tienes saldo suficiente.");

        j.setSaldo(j.getSaldo() - total);
        o.setExistencias(o.getExistencias() - cantidad);

        Inventario inv = this.buscarInventario(jugadorId, objetoId);
        if (inv == null) {
            inv = new Inventario(jugadorId, objetoId, o.getNombre(), 0);
            this.inventarios.add(inv);
        }
        inv.setCantidad(inv.getCantidad() + cantidad);
        return inv;
    }

    @Override
    public synchronized Inventario devolver(int jugadorId, int objetoId, int cantidad)
            throws DatosIncorrectosException, JugadorNotFoundException, ObjetoNotFoundException, OperacionNoPermitidaException {
        logger.info("devolver(jugador=" + jugadorId + ", objeto=" + objetoId + ", cantidad=" + cantidad + ")");
        Validaciones.validarId(jugadorId, "jugadorId");
        Validaciones.validarId(objetoId, "objetoId");
        Validaciones.validarCantidad(cantidad);
        Jugador j = this.getJugador(jugadorId);
        Objeto o = this.getObjeto(objetoId);

        Inventario inv = this.buscarInventario(jugadorId, objetoId);
        if (inv == null || inv.getCantidad() < cantidad)
            throw new OperacionNoPermitidaException("No puedes devolver más unidades de las que tienes.");

        j.setSaldo(j.getSaldo() + o.getPrecio() * cantidad);
        o.setExistencias(o.getExistencias() + cantidad);
        inv.setCantidad(inv.getCantidad() - cantidad);
        if (inv.getCantidad() == 0) this.inventarios.remove(inv);
        return inv;
    }

    @Override
    public List<Inventario> getInventario(int jugadorId) throws JugadorNotFoundException {
        this.getJugador(jugadorId);
        List<Inventario> resultado = new ArrayList<>();
        for (Inventario inv : this.inventarios) {
            if (inv.getJugadorId() == jugadorId) resultado.add(inv);
        }
        return resultado;
    }

    private Inventario buscarInventario(int jugadorId, int objetoId) {
        for (Inventario inv : this.inventarios) {
            if (inv.getJugadorId() == jugadorId && inv.getObjetoId() == objetoId) return inv;
        }
        return null;
    }

    // ---------------------------------------------------------------- Partidas y ranking

    @Override
    public synchronized Partida registrarPartida(int jugadorId, int puntuacion, int duracionSegundos)
            throws DatosIncorrectosException, JugadorNotFoundException {
        logger.info("registrarPartida(jugador=" + jugadorId + ", puntuacion=" + puntuacion + ")");
        Validaciones.validarId(jugadorId, "jugadorId");
        Validaciones.validarPuntuacion(puntuacion);
        if (duracionSegundos < 1 || duracionSegundos > 300)
            throw new DatosIncorrectosException("La duración debe estar entre 1 y 300 segundos.");
        this.getJugador(jugadorId);

        String fecha = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        Partida p = new Partida(nextPartidaId++, jugadorId, puntuacion, duracionSegundos, calcularNota(puntuacion), fecha);
        this.partidas.add(p);
        return p;
    }

    /**
     * Regla provisional para pasar de puntos a nota de examen.
     * 0-39 -> 0 · 40-59 -> 5 · 60-79 -> 7 · 80-99 -> 9 · 100 o más -> 10
     */
    public static double calcularNota(int puntuacion) {
        if (puntuacion >= 100) return 10.0;
        if (puntuacion >= 80) return 9.0;
        if (puntuacion >= 60) return 7.0;
        if (puntuacion >= 40) return 5.0;
        return 0.0;
    }

    @Override
    public List<Partida> getPartidas(int jugadorId) throws JugadorNotFoundException {
        this.getJugador(jugadorId);
        List<Partida> resultado = new ArrayList<>();
        for (Partida p : this.partidas) {
            if (p.getJugadorId() == jugadorId) resultado.add(p);
        }
        Collections.reverse(resultado); // las más recientes primero
        return resultado.size() > 10 ? new ArrayList<>(resultado.subList(0, 10)) : resultado;
    }

    @Override
    public List<RankingTO> getRanking(int limite) throws DatosIncorrectosException {
        if (limite < 1 || limite > 100) throw new DatosIncorrectosException("El límite debe estar entre 1 y 100.");
        List<Partida> ordenadas = new ArrayList<>(this.partidas);
        Collections.sort(ordenadas, new Comparator<Partida>() {
            @Override
            public int compare(Partida a, Partida b) {
                return Integer.compare(b.getPuntuacion(), a.getPuntuacion());
            }
        });
        List<RankingTO> ranking = new ArrayList<>();
        for (Partida p : ordenadas) {
            if (ranking.size() >= limite) break;
            String nombre;
            try {
                nombre = this.getJugador(p.getJugadorId()).getNombre();
            } catch (JugadorNotFoundException e) {
                continue;
            }
            ranking.add(new RankingTO(ranking.size() + 1, nombre, p.getPuntuacion()));
        }
        return ranking;
    }

    // ---------------------------------------------------------------- Utilidades

    @Override
    public int numJugadores() { return this.jugadores.size(); }

    @Override
    public int numObjetos() { return this.objetos.size(); }

    @Override
    public synchronized void clear() {
        this.jugadores.clear();
        this.objetos.clear();
        this.partidas.clear();
        this.inventarios.clear();
        this.resetIds();
    }
}
