package edu.upc.dsa.domain.requests;

/** Resultado de una partida que envía el juego. */
public class PartidaRequest {
    private int jugadorId;
    private int puntuacion;
    private int duracionSegundos;

    public PartidaRequest() {
    }

    public PartidaRequest(int jugadorId, int puntuacion, int duracionSegundos) {
        this.jugadorId = jugadorId;
        this.puntuacion = puntuacion;
        this.duracionSegundos = duracionSegundos;
    }

    public int getJugadorId() { return jugadorId; }
    public void setJugadorId(int jugadorId) { this.jugadorId = jugadorId; }

    public int getPuntuacion() { return puntuacion; }
    public void setPuntuacion(int puntuacion) { this.puntuacion = puntuacion; }

    public int getDuracionSegundos() { return duracionSegundos; }
    public void setDuracionSegundos(int duracionSegundos) { this.duracionSegundos = duracionSegundos; }
}
