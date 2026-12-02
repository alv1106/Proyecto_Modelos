package edu.modelos.cine.dominio.builder;

import java.util.ArrayList;
import java.util.List;

import edu.modelos.cine.dominio.Funcion;
import edu.modelos.cine.dominio.ReglaNegocioException;
import edu.modelos.cine.dominio.adapter.PasarelaPago;
import edu.modelos.cine.dominio.decorator.Combo;
import edu.modelos.cine.dominio.decorator.ComboBase;
import edu.modelos.cine.dominio.strategy.Tarifa;

public class Compra {

    private final String id;
    private final Funcion funcion;
    private final List<String> sillas;
    private final Tarifa tarifa;
    private final double precioBoleta;
    private final Combo combos;
    private final Integer edadCliente; // null si no la informo
    private String estado = "pendiente";
    private boolean pagada = false;

    private Compra(Builder builder) {
        this.id = builder.id;
        this.funcion = builder.funcion;
        this.sillas = builder.sillas;
        this.tarifa = builder.tarifa;
        this.precioBoleta = builder.precioBoleta;
        this.combos = builder.combos;
        this.edadCliente = builder.edadCliente;
    }

    // El descuento de la tarifa aplica a las boletas; los combos se suman aparte.
    public double calcularTotal() {
        return tarifa.aplicar(sillas.size() * precioBoleta) + combos.precio();
    }

    public String descripcionCombos() {
        return combos.descripcion();
    }

    public String nombreTarifa() {
        return tarifa.nombre();
    }

    // Transiciones: pendiente -> confirmada -> utilizada
    // pendiente o confirmada -> cancelada
    // pagar: solo confirmada, una vez
    public void confirmar() {
        if (!estado.equals("pendiente")) {
            throw new ReglaNegocioException("No se puede confirmar una compra " + estado);
        }
        estado = "confirmada";
    }

    public void cancelar() {
        if (!estado.equals("pendiente") && !estado.equals("confirmada")) {
            throw new ReglaNegocioException("No se puede cancelar una compra " + estado);
        }
        funcion.liberar(sillas);
        estado = "cancelada";
    }

    public void usar() {
        if (!estado.equals("confirmada")) {
            throw new ReglaNegocioException("No se puede usar una compra " + estado);
        }
        estado = "utilizada";
    }

    public void pagar(PasarelaPago pasarela) {
        if (!estado.equals("confirmada")) {
            throw new ReglaNegocioException("No se puede pagar una compra " + estado);
        }
        if (pagada) {
            throw new ReglaNegocioException("La compra ya esta pagada");
        }
        if (!pasarela.cobrar(id, calcularTotal())) {
            throw new ReglaNegocioException("Pago rechazado por la pasarela");
        }
        pagada = true;
    }

    public String getId() {
        return id;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public List<String> getSillas() {
        return List.copyOf(sillas);
    }

    public Integer getEdadCliente() {
        return edadCliente;
    }

    public String getEstado() {
        return estado;
    }

    public boolean estaPagada() {
        return pagada;
    }

    public static class Builder {

        // Obligatorios
        private final String id;
        private final Funcion funcion;
        private final List<String> sillas = new ArrayList<>();
        private final Tarifa tarifa;
        private final double precioBoleta;

        // Opcionales
        private Combo combos = new ComboBase();
        private Integer edadCliente;

        public Builder(String id, Funcion funcion, List<String> codigos,
                Tarifa tarifa, double precioBoleta) {
            this.id = id;
            this.funcion = funcion;
            this.tarifa = tarifa;
            this.precioBoleta = precioBoleta;
            // Pasa a mayuscula ("a1" -> "A1") y descarta repetidas
            for (String codigo : codigos) {
                if (codigo == null) {
                    throw new IllegalArgumentException("Silla invalida: null");
                }
                String limpio = codigo.toUpperCase();
                if (!sillas.contains(limpio)) {
                    sillas.add(limpio);
                }
            }
            if (sillas.isEmpty()) {
                throw new IllegalArgumentException("Debes seleccionar al menos una silla");
            }
        }

        public Builder combos(Combo combos) {
            this.combos = combos;
            return this;
        }

        public Builder edadCliente(int edadCliente) {
            if (edadCliente < 0) {
                throw new IllegalArgumentException("La edad no puede ser negativa");
            }
            this.edadCliente = edadCliente;
            return this;
        }

        public Compra build() {
            return new Compra(this);
        }
    }
}