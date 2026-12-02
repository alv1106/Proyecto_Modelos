package edu.modelos.cine.dominio;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import edu.modelos.cine.dominio.factorymethod.ConstruirSala;
import edu.modelos.cine.dominio.factorymethod.ConstruirSalaEstandar;
import edu.modelos.cine.dominio.factorymethod.ConstruirSalaVip;
import edu.modelos.cine.dominio.factorymethod.Sala;
import edu.modelos.cine.dominio.strategy.Formato;

// Catalogo: salas, peliculas y funciones. Solo guarda y busca.
public class Cartelera {

    private final Map<String, Sala> salas = new HashMap<>();
    private final Map<String, Pelicula> peliculas = new HashMap<>();
    private final Map<String, Funcion> funciones = new HashMap<>();
    private final Map<String, ConstruirSala> fabricas = new HashMap<>();   // Factory Method

    public Cartelera() {
        fabricas.put("estandar", new ConstruirSalaEstandar());
        fabricas.put("vip", new ConstruirSalaVip());
    }

    public void crearSala(String tipo, String id, int capacidad) {
        ConstruirSala fabrica = fabricas.get(tipo.toLowerCase());
        if (fabrica == null) {
            throw new IllegalArgumentException("Tipo de sala no existe: " + tipo);
        }
        salas.put(id, fabrica.crearSala(id, capacidad));
    }

    public void agregarPelicula(String id, Pelicula pelicula) {
        peliculas.put(id, pelicula);
    }

    public void programarFuncion(String id, String idPelicula, String idSala,
                                 Formato formato, LocalDateTime inicio) {
        Pelicula pelicula = buscar(peliculas, idPelicula, "Pelicula");
        Sala sala = buscar(salas, idSala, "Sala");
        funciones.put(id, new Funcion(id, pelicula, sala, formato, inicio));
    }

    public Funcion funcion(String id) {
        return buscar(funciones, id, "Funcion");
    }

    // HashMap no tiene orden: se ordena por hora al listar.
    public List<Funcion> listarFunciones() {
        return funciones.values().stream()
                .sorted(Comparator.comparing(Funcion::getInicio))
                .toList();
    }

    public List<Funcion> listarFunciones(LocalDate dia) {
        return listarFunciones().stream()
                .filter(f -> f.getInicio().toLocalDate().equals(dia))
                .toList();
    }

    private <T> T buscar(Map<String, T> mapa, String id, String nombre) {
        T valor = mapa.get(id);
        if (valor == null) {
            throw new NoSuchElementException(nombre + " no existe: " + id);
        }
        return valor;
    }
}