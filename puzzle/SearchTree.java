import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.Stack;

public class SearchTree {

    private static final int TOPE_PASOS_IMPRESION = 60;

    private final Node nodoRaiz;
    private final String estadoObjetivo;

    public SearchTree(String estadoInicial, String estadoObjetivo) {
        this.nodoRaiz = new Node(estadoInicial, null);
        this.estadoObjetivo = estadoObjetivo;
    }

    private boolean alcanzarObjetivo(Node actual) {
        return actual.getState().equals(estadoObjetivo);
    }

    private void mostrarMetricas(String metodo, int nivel, int evaluados, int creados, long tiempoInicio) {
        double duracion = (System.currentTimeMillis() - tiempoInicio) / 1000.0;

        System.out.println("---------------------------------------");
        System.out.println("Algoritmo: " + metodo);
        System.out.println("Profundidad de solución: " + nivel);
        System.out.println("Nodos evaluados: " + evaluados);
        System.out.println("Nodos generados: " + creados);
        System.out.println("Tiempo transcurrido: " + duracion + " segundos");
        System.out.println("---------------------------------------");
    }

    private void imprimirSecuencia(Node nodoFinal) {
        List<Node> camino = new ArrayList<>();
        Node cursor = nodoFinal;

        while (cursor != null) {
            camino.add(cursor);
            cursor = cursor.getParent();
        }
        Collections.reverse(camino);

        System.out.println("Configuración meta alcanzada: " + nodoFinal.getState());

        if (camino.size() > TOPE_PASOS_IMPRESION) {
            System.out.println("Secuencia omitida: consta de " + (camino.size() - 1) + " movimientos.");
            return;
        }

        for (Node paso : camino) {
            System.out.println(NodeUtils.formatState(paso.getState()));
        }
    }

    public void breadthFirstSearch() {
        long tInicio = System.currentTimeMillis();
        int evaluados = 0;
        int generados = 1;

        Set<String> cerrados = new HashSet<>();
        Queue<Node> frontera = new LinkedList<>();
        frontera.offer(nodoRaiz);

        while (!frontera.isEmpty()) {
            Node actual = frontera.poll();
            evaluados++;

            if (cerrados.contains(actual.getState())) {
                continue;
            }
            cerrados.add(actual.getState());

            if (alcanzarObjetivo(actual)) {
                imprimirSecuencia(actual);
                mostrarMetricas("Búsqueda Primero en Anchura (BFS)", actual.getDepth(), evaluados, generados, tInicio);
                return;
            }

            for (Node hijo : NodeUtils.generateChildren(actual)) {
                if (!cerrados.contains(hijo.getState())) {
                    frontera.offer(hijo);
                    generados++;
                }
            }
        }

        System.out.println("No se halló solución mediante búsqueda en anchura.");
    }

    public void deepFirstSearch() {
        long tInicio = System.currentTimeMillis();
        int evaluados = 0;
        int generados = 1;

        Set<String> cerrados = new HashSet<>();
        Stack<Node> pila = new Stack<>();
        pila.push(nodoRaiz);

        while (!pila.isEmpty()) {
            Node actual = pila.pop();
            evaluados++;

            if (cerrados.contains(actual.getState())) {
                continue;
            }
            cerrados.add(actual.getState());

            if (alcanzarObjetivo(actual)) {
                imprimirSecuencia(actual);
                mostrarMetricas("Búsqueda en Profundidad (DFS)", actual.getDepth(), evaluados, generados, tInicio);
                return;
            }

            List<Node> hijos = NodeUtils.generateChildren(actual);
            for (int idx = hijos.size() - 1; idx >= 0; idx--) {
                Node candidato = hijos.get(idx);
                if (!cerrados.contains(candidato.getState())) {
                    pila.push(candidato);
                    generados++;
                }
            }
        }

        System.out.println("No se halló solución mediante búsqueda en profundidad.");
    }

    public void uniformCostSearch() {
        long tInicio = System.currentTimeMillis();
        int evaluados = 0;
        int generados = 1;

        Set<String> cerrados = new HashSet<>();
        PriorityQueue<Node> colaPrioridad = new PriorityQueue<>(new NodePriorityComparator());
        colaPrioridad.offer(nodoRaiz);

        while (!colaPrioridad.isEmpty()) {
            Node actual = colaPrioridad.poll();
            evaluados++;

            if (cerrados.contains(actual.getState())) {
                continue;
            }
            cerrados.add(actual.getState());

            if (alcanzarObjetivo(actual)) {
                imprimirSecuencia(actual);
                mostrarMetricas("Búsqueda de Costo Uniforme (UCS)", actual.getDepth(), evaluados, generados, tInicio);
                return;
            }

            for (Node hijo : NodeUtils.generateChildren(actual)) {
                if (!cerrados.contains(hijo.getState())) {
                    hijo.setCost(actual.getDepth() + 1);
                    colaPrioridad.offer(hijo);
                    generados++;
                }
            }
        }

        System.out.println("No se halló solución mediante costo uniforme.");
    }

    public void iterativeDeepeningSearch(int profundidadMaxima) {
        long tInicio = System.currentTimeMillis();
        int evaluados = 0;
        int generados = 0;

        for (int topeActual = 0; topeActual <= profundidadMaxima; topeActual++) {
            Map<String, Integer> registroProfundidad = new HashMap<>();
            Stack<Node> pila = new Stack<>();

            pila.push(nodoRaiz);
            generados++;
            registroProfundidad.put(nodoRaiz.getState(), nodoRaiz.getDepth());

            while (!pila.isEmpty()) {
                Node actual = pila.pop();
                evaluados++;

                if (alcanzarObjetivo(actual)) {
                    System.out.println("Solución hallada en el límite: " + topeActual);
                    imprimirSecuencia(actual);
                    mostrarMetricas("Búsqueda Iterativa en Profundidad (IDS)", actual.getDepth(), evaluados, generados, tInicio);
                    return;
                }

                if (actual.getDepth() < topeActual) {
                    for (Node hijo : NodeUtils.generateChildren(actual)) {
                        Integer nivelPrevio = registroProfundidad.get(hijo.getState());
                        if (nivelPrevio == null || hijo.getDepth() < nivelPrevio) {
                            registroProfundidad.put(hijo.getState(), hijo.getDepth());
                            pila.push(hijo);
                            generados++;
                        }
                    }
                }
            }

            System.out.println("Sin resultados en límite " + topeActual);
        }

        System.out.println("No se halló solución hasta el límite establecido: " + profundidadMaxima);
    }
}