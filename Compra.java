import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Compra {
    private final String id;
    private final String funcion;
    private final List<String> sillas;
    private final Tarifa tarifa;
    private final double precioBaseBoleta;
    private final Combo combos;
    private final Integer edadCliente;
    private final String codigoPromocion;
    private final String notas;

    private Compra(Builder builder) {
        this.id = builder.id;
        this.funcion = builder.funcion;
        this.sillas = Collections.unmodifiableList(new ArrayList<>(builder.sillas));
        this.tarifa = builder.tarifa;
        this.precioBaseBoleta = builder.precioBaseBoleta;
        this.combos = builder.combos;
        this.edadCliente = builder.edadCliente;
        this.codigoPromocion = builder.codigoPromocion;
        this.notas = builder.notas;
    }

    public double subtotalBoletas() {
        return sillas.size() * precioBaseBoleta;
    }

    public double totalBoletas() {
        return tarifa.aplicar(subtotalBoletas());
    }

    public double totalCombos() {
        return combos.precio();
    }

    public double calcularTotal() {
        return totalBoletas() + totalCombos();
    }

    public String descripcionCombos() {
        return combos.descripcion();
    }

    public String getId() {
        return id;
    }

    public String getFuncion() {
        return funcion;
    }

    public List<String> getSillas() {
        return sillas;
    }

    public Integer getEdadCliente() {
        return edadCliente;
    }

    public String getCodigoPromocion() {
        return codigoPromocion;
    }

    public String getNotas() {
        return notas;
    }

    public static class Builder {
        private final String id;
        private final String funcion;
        private final List<String> sillas;
        private final Tarifa tarifa;
        private final double precioBaseBoleta;

        private Combo combos = new ComboBase();
        private Integer edadCliente;
        private String codigoPromocion;
        private String notas;

        public Builder(String id, String funcion, List<String> sillas, Tarifa tarifa, double precioBaseBoleta) {
            this.id = Objects.requireNonNull(id, "El id de la compra es obligatorio");
            this.funcion = Objects.requireNonNull(funcion, "La funcion es obligatoria");
            this.sillas = Objects.requireNonNull(sillas, "Las sillas son obligatorias");
            this.tarifa = Objects.requireNonNull(tarifa, "La tarifa es obligatoria");
            if (sillas.isEmpty()) {
                throw new IllegalArgumentException("Debes seleccionar al menos una silla");
            }
            if (precioBaseBoleta < 0) {
                throw new IllegalArgumentException("El precio base no puede ser negativo");
            }
            this.precioBaseBoleta = precioBaseBoleta;
        }

        public Builder combos(Combo combos) {
            this.combos = Objects.requireNonNull(combos, "El combo no puede ser nulo");
            return this;
        }

        public Builder edadCliente(int edadCliente) {
            if (edadCliente < 0) {
                throw new IllegalArgumentException("La edad no puede ser negativa");
            }
            this.edadCliente = edadCliente;
            return this;
        }

        public Builder codigoPromocion(String codigoPromocion) {
            this.codigoPromocion = codigoPromocion;
            return this;
        }

        public Builder notas(String notas) {
            this.notas = notas;
            return this;
        }

        public Compra build() {
            return new Compra(this);
        }
    }
}