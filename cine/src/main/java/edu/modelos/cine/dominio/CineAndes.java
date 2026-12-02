package edu.modelos.cine.dominio;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import edu.modelos.cine.dominio.adapter.PasarelaPago;
import edu.modelos.cine.dominio.builder.Compra;
import edu.modelos.cine.dominio.observer.ObservadorCompra;

public class CineAndes {

    private final Taquilla taquilla;
    private final PasarelaPago pasarela;
    private final Map<String, Compra> compras = new HashMap<>();
    private final List<ObservadorCompra> observadores = new ArrayList<>();
    private int ultimoNumero = 0;

    public CineAndes(Taquilla taquilla, PasarelaPago pasarela) {
        this.taquilla = taquilla;
        this.pasarela = pasarela;
    }

    public void suscribir(ObservadorCompra observador) {
        observadores.add(observador);
    }

    public Compra crearCompra(String idFuncion, List<String> sillas, List<String> combos,
                              String tipoCliente, Integer edad) {
        String id = "C" + (ultimoNumero + 1);
        Compra compra = taquilla.vender(id, idFuncion, sillas, combos, tipoCliente, edad);
        ultimoNumero++;                // solo se gasta si vender() no fallo
        compras.put(id, compra);
        notificar(compra, "creada");
        return compra;
    }

    public Compra compra(String id) {
        Compra compra = compras.get(id);
        if (compra == null) {
            throw new NoSuchElementException("Compra no existe: " + id);
        }
        return compra;
    }

    public Compra confirmar(String id) {
        Compra compra = compra(id);
        compra.confirmar();
        notificar(compra, "confirmada");
        return compra;
    }

    public Compra cancelar(String id) {
        Compra compra = compra(id);
        compra.cancelar();
        notificar(compra, "cancelada");
        return compra;
    }

    public Compra pagar(String id) {
        Compra compra = compra(id);
        compra.pagar(pasarela);
        notificar(compra, "pagada");
        return compra;
    }

    public Compra usar(String id) {
        Compra compra = compra(id);
        compra.usar();
        notificar(compra, "utilizada");
        return compra;
    }

    private void notificar(Compra compra, String evento) {
        for (ObservadorCompra observador : observadores) {
            observador.alCambiar(compra, evento);
        }
    }
}