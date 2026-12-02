package edu.modelos.cine.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.modelos.cine.dominio.factorymethod.Sala;
import edu.modelos.cine.dominio.factorymethod.Silla;
import edu.modelos.cine.dominio.strategy.Formato;

// Una proyeccion: pelicula + sala + formato + hora, con las sillas ocupadas
public class Funcion {

    private final String id;
    private final Pelicula pelicula;
    private final Sala sala;
    private final Formato formato;
    private final LocalDateTime inicio;
    private final Map<String, Silla> ocupadas = new HashMap<>(); // "A1" -> Silla ocupada

    public Funcion(String id, Pelicula pelicula, Sala sala, Formato formato, LocalDateTime inicio) {
        this.id = id;
        this.pelicula = pelicula;
        this.sala = sala;
        this.formato = formato;
        this.inicio = inicio;
    }

    // buscarSilla lanza error si la silla no existe en la sala.
    public boolean estaLibre(String codigo) {
        Silla silla = sala.buscarSilla(codigo);
        return !ocupadas.containsKey(silla.codigo());
    }

    public void ocupar(List<String> codigos) {
        for (String codigo : codigos) {
            Silla silla = sala.buscarSilla(codigo);
            ocupadas.put(silla.codigo(), silla);
        }
    }

    public void liberar(List<String> codigos) {
        for (String codigo : codigos) {
            ocupadas.remove(codigo.toUpperCase());
        }
    }

    public double precioUnitario(double precioBase) {
        return precioBase + sala.recargo() + formato.recargo();
    }

    public List<String> disponibles() {
        List<String> libres = new ArrayList<>();
        for (String codigo : sala.codigos()) {
            if (!ocupadas.containsKey(codigo)) {
                libres.add(codigo);
            }
        }
        return libres;
    }

    public String mostrarSala() {
        String dibujo = "";
        char fila = 'A';
        for (String codigo : sala.codigos()) {
            if (codigo.charAt(0) != fila) { // cambio de fila: salto de linea
                dibujo += "\n";
                fila = codigo.charAt(0);
            }
            dibujo += ocupadas.containsKey(codigo) ? "    " : String.format("%-4s", codigo);
        }
        return dibujo + "\n";
    }

    public String getId() {
        return id;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }

    public Sala getSala() {
        return sala;
    }

    public Formato getFormato() {
        return formato;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }
}