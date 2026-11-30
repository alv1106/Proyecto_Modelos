public class PruebaCombos {
    public static void main(String[] args) {
        Combo pedidoCombos = new ComboBase();
        pedidoCombos = new ComboCrispetas(pedidoCombos);
        pedidoCombos = new ComboGaseosa(pedidoCombos);
        pedidoCombos = new ComboCrispetas(pedidoCombos); // Se puede apilar libremente

        System.out.println("Detalle: " + pedidoCombos.descripcion());
        System.out.println("Total combos: " + pedidoCombos.precio());
    }
}