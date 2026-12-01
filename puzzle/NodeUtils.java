import java.util.ArrayList;
import java.util.List;

public class NodeUtils {

    private static final int[] DESPLAZAMIENTO_FILA = {-1, 1, 0, 0};
    private static final int[] DESPLAZAMIENTO_COL = {0, 0, -1, 1};

    private NodeUtils() {
    }

    public static String formatState(String estado) {
        StringBuilder salida = new StringBuilder();
        for (int idx = 0; idx < estado.length(); idx++) {
            salida.append(estado.charAt(idx));
            if (idx % 3 == 2) {
                salida.append('\n');
            } else {
                salida.append(' ');
            }
        }
        return salida.toString();
    }

    public static List<Node> generateChildren(Node padre) {
        List<Node> sucesores = new ArrayList<>(4);
        String tablero = padre.getState();
        int indiceVacio = tablero.indexOf(' ');

        int filaActual = indiceVacio / 3;
        int colActual = indiceVacio % 3;

        for (int dir = 0; dir < 4; dir++) {
            int nuevaFila = filaActual + DESPLAZAMIENTO_FILA[dir];
            int nuevaCol = colActual + DESPLAZAMIENTO_COL[dir];

            if (esPosicionValida(nuevaFila, nuevaCol)) {
                int nuevoIndice = nuevaFila * 3 + nuevaCol;
                String siguienteEstado = permutar(tablero, indiceVacio, nuevoIndice);
                sucesores.add(new Node(siguienteEstado, padre));
            }
        }
        return sucesores;
    }

    private static boolean esPosicionValida(int fila, int col) {
        return fila >= 0 && fila < 3 && col >= 0 && col < 3;
    }

    private static String permutar(String cadena, int posA, int posB) {
        char[] caracteres = cadena.toCharArray();
        char aux = caracteres[posA];
        caracteres[posA] = caracteres[posB];
        caracteres[posB] = aux;
        return new String(caracteres);
    }
}