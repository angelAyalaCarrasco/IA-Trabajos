public class App {

    public static void main(String[] args) {
        String meta = "12345678 ";
        String inicio = "41372658 ";

        System.out.println("TABLERO INICIAL:\n" + NodeUtils.formatState(inicio));
        System.out.println("TABLERO META:\n" + NodeUtils.formatState(meta));

        SearchTree solucionador = new SearchTree(inicio, meta);

        solucionador.breadthFirstSearch();
        solucionador.deepFirstSearch();
        solucionador.uniformCostSearch();
        solucionador.iterativeDeepeningSearch(45);
    }
}