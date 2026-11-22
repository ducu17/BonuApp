package com.bonuapp.model;

import java.sql.Timestamp;

public class Busqueda {
    private int id;
    private int usuarioId;
    private String terminoBusqueda;
    private int puntosGenerados;
    private Timestamp fechaBusqueda;

    public Busqueda() {}

    public Busqueda(int usuarioId, String terminoBusqueda, int puntosGenerados) {
        this.usuarioId = usuarioId;
        this.terminoBusqueda = terminoBusqueda;
        this.puntosGenerados = puntosGenerados;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public String getTerminoBusqueda() { return terminoBusqueda; }
    public void setTerminoBusqueda(String terminoBusqueda) { this.terminoBusqueda = terminoBusqueda; }

    public int getPuntosGenerados() { return puntosGenerados; }
    public void setPuntosGenerados(int puntosGenerados) { this.puntosGenerados = puntosGenerados; }

    public Timestamp getFechaBusqueda() { return fechaBusqueda; }
    public void setFechaBusqueda(Timestamp fechaBusqueda) { this.fechaBusqueda = fechaBusqueda; }
}
