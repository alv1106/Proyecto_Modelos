import java.util.List;

public class PruebaBuilder {
    public static void main(String[] args) {
        Tarifa tarifaPrueba = precio -> precio * 0.8; // Simula 20% de descuento sin tocar otras clases

        // 1. Compra con campos opcionales y combos
        Combo combos = new ComboGaseosa(new ComboCrispetas(new ComboBase()));
        Compra compraCompleta = new Compra.Builder(
                "CMP-001",
                "Dune Parte 2 - 19:30",
                List.of("A1", "A2"),
                tarifaPrueba,
                15000.0
            )
            .combos(combos)
            .edadCliente(20)
            .codigoPromocion("CINE20")
            .notas("Fila central")
            .build();

        System.out.println("=== COMPRA COMPLETA ===");
        System.out.println("ID: " + compraCompleta.getId());
        System.out.println("Funcion: " + compraCompleta.getFuncion());
        System.out.println("Sillas: " + compraCompleta.getSillas());
        System.out.println("Combos: " + compraCompleta.descripcionCombos());
        System.out.println("Total boletas: " + compraCompleta.totalBoletas());
        System.out.println("Total combos: " + compraCompleta.totalCombos());
        System.out.println("Total final: " + compraCompleta.calcularTotal());
        System.out.println("Edad: " + compraCompleta.getEdadCliente());
        System.out.println("Promo: " + compraCompleta.getCodigoPromocion());
        System.out.println("Notas: " + compraCompleta.getNotas());

        // 2. Compra solo con campos obligatorios
        Compra compraMinima = new Compra.Builder(
                "CMP-002",
                "Intensamente 2 - 16:00",
                List.of("B5"),
                precio -> precio,
                12000.0
            ).build();

        System.out.println("\n=== COMPRA MINIMA ===");
        System.out.println("ID: " + compraMinima.getId());
        System.out.println("Combos por defecto: " + compraMinima.descripcionCombos());
        System.out.println("Total final: " + compraMinima.calcularTotal());

        // 3. Validacion cuando no se envian sillas
        try {
            new Compra.Builder("CMP-003", "Dune Parte 2 - 19:30", List.of(), tarifaPrueba, 15000.0).build();
        } catch (IllegalArgumentException e) {
            System.out.println("\nError controlado correctamente: " + e.getMessage());
        }
    }
}