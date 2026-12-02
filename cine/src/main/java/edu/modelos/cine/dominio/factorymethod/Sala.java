package edu.modelos.cine.dominio.factorymethod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Sala {

    private static final int sillasPorFila = 10;
    private final String id;
    private final Map<String, Silla> sillas = new HashMap<>();
    private final List<String> codigos = new ArrayList<>();

    public Sala(String id, int capacidad) {
        if (capacidad <= 0 || capacidad % sillasPorFila != 0) {
            throw new IllegalArgumentException("Capacidad invalida (multiplo de 10): " + capacidad);
        }
        this.id = id;
        // La sala crea sus sillas (composicion) y recuerda el orden de sus codigos.
        for (int f = 0; f < capacidad / sillasPorFila; f++) {
            for (int n = 1; n <= sillasPorFila; n++) {
                Silla silla = new Silla((char) ('A' + f), n);
                sillas.put(silla.codigo(), silla);
                codigos.add(silla.codigo());
            }
        }
    }

    public abstract String categoria();

    public abstract String tipoSilla();

    public abstract double recargo();

    public String getId() {
        return id;
    }

    public List<String> codigos() {
        return List.copyOf(codigos);
    }

    public Silla buscarSilla(String codigo) {
        Silla silla = codigo == null ? null : sillas.get(codigo.toUpperCase());
        if (silla == null) {
            throw new IllegalArgumentException("La silla no existe en la sala: " + codigo);
        }
        return silla;
    }
}