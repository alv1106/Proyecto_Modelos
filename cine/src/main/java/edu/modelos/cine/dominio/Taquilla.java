package edu.modelos.cine.dominio;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import edu.modelos.cine.dominio.builder.Compra;
import edu.modelos.cine.dominio.decorator.Combo;
import edu.modelos.cine.dominio.decorator.ComboBase;
import edu.modelos.cine.dominio.decorator.ComboCrispetas;
import edu.modelos.cine.dominio.decorator.ComboGaseosa;
import edu.modelos.cine.dominio.decorator.ComboPareja;
import edu.modelos.cine.dominio.strategy.Tarifa;
import edu.modelos.cine.dominio.strategy.TarifaEstudiante;
import edu.modelos.cine.dominio.strategy.TarifaGeneral;
import edu.modelos.cine.dominio.strategy.TarifaPorDia;
import edu.modelos.cine.dominio.strategy.TarifaSocio;

public class Taquilla {

    // Reglas de negocio (documentar en el README)
    private static final double precioBase = 12000;
    private static final int maxBoletas = 4;
    private static final int minutosCierre = 15;

    private final Cartelera cartelera;
    private final DayOfWeek diaDelCine;
    private final Supplier<LocalDateTime> reloj;
    private final Map<String, Function<Combo, Combo>> combos = new HashMap<>(); // Decorator
    private final Map<String, Tarifa> tarifas = new HashMap<>(); // Strateg
    private final Tarifa tarifaPorDia = new TarifaPorDia();

    public Taquilla(Cartelera cartelera, DayOfWeek diaDelCine, Supplier<LocalDateTime> reloj) {
        this.cartelera = cartelera;
        this.diaDelCine = diaDelCine;
        this.reloj = reloj;

        // Combo nuevo = una clase + una linea aqui. Tarifa nueva = igual.
        combos.put("crispetas", ComboCrispetas::new);
        combos.put("gaseosa", ComboGaseosa::new);
        combos.put("pareja", ComboPareja::new);
        tarifas.put("general", new TarifaGeneral());
        tarifas.put("estudiante", new TarifaEstudiante());
        tarifas.put("socio", new TarifaSocio());
    }

    public Compra vender(String idCompra, String idFuncion, List<String> sillas,
            List<String> nombresCombos, String tipoCliente, Integer edad) {

        Funcion funcion = cartelera.funcion(idFuncion);
        Tarifa tarifa = elegirTarifa(tipoCliente, funcion);
        Combo combo = armarCombos(nombresCombos);

        Compra.Builder builder = new Compra.Builder(idCompra, funcion, sillas, tarifa,
                funcion.precioUnitario(precioBase)).combos(combo);
        if (edad != null) {
            builder.edadCliente(edad);
        }
        Compra compra = builder.build();

        validar(compra); // si falla, lanza y no se reserva nada
        funcion.ocupar(compra.getSillas()); // solo llega aqui si todo fue valido
        return compra;
    }

    // Elige QUE tarifa usar (el calculo vive en cada clase Tarifa).
    // Elige QUE tarifa usar (el calculo vive en cada clase Tarifa).
    private Tarifa elegirTarifa(String tipoCliente, Funcion funcion) {
        String tipo = tipoCliente == null ? "general" : tipoCliente.toLowerCase();
        Tarifa tarifa = tarifas.get(tipo);
        if (tarifa == null) {
            throw new IllegalArgumentException("Tipo de cliente no existe: " + tipoCliente);
        }
        if (funcion.getInicio().getDayOfWeek() == diaDelCine) {
            return tarifaPorDia;
        }
        return tarifa;
    }

    private Combo armarCombos(List<String> nombres) {
        List<Function<Combo, Combo>> decoradores = new ArrayList<>();
        for (String nombre : nombres) {
            if (nombre == null) {
                throw new IllegalArgumentException("Combo invalido: null");
            }
            Function<Combo, Combo> decorador = combos.get(nombre.toLowerCase());
            if (decorador == null) {
                throw new IllegalArgumentException("Combo no existe: " + nombre);
            }
            decoradores.add(decorador);
        }
        Combo pedido = new ComboBase();
        for (Function<Combo, Combo> decorador : decoradores) {
            pedido = decorador.apply(pedido);
        }
        return pedido;
    }

    // Son validaciones, no calculos.
    private void validar(Compra compra) {
        Funcion funcion = compra.getFuncion();

        LocalDateTime cierre = funcion.getInicio().minusMinutes(minutosCierre);
        if (!reloj.get().isBefore(cierre)) {
            throw new ReglaNegocioException("La venta de esta funcion ya cerro");
        }
        if (compra.getSillas().size() > maxBoletas) {
            throw new ReglaNegocioException("Maximo " + maxBoletas + " boletas por compra");
        }
        int edadMinima = funcion.getPelicula().edadMinima();
        if (edadMinima > 0) {
            if (compra.getEdadCliente() == null) {
                throw new ReglaNegocioException("Debe indicar la edad del cliente");
            }
            if (compra.getEdadCliente() < edadMinima) {
                throw new ReglaNegocioException("La pelicula es para mayores de " + edadMinima);
            }
        }
        for (String silla : compra.getSillas()) {
            if (!funcion.estaLibre(silla)) {
                throw new ReglaNegocioException("Silla ocupada: " + silla);
            }
        }
    }
}