public class Node implements Comparable<Node> {

    private String configuracion;
    private Node antecesor;
    private int nivel;
    private int costoAcumulado;

    public Node() {
        this(null, null, 0, 0);
    }

    public Node(String configuracion, Node antecesor) {
        this.configuracion = configuracion;
        this.antecesor = antecesor;
        this.costoAcumulado = 0;
        this.nivel = (antecesor != null) ? antecesor.nivel + 1 : 0;
    }

    public Node(String configuracion, Node antecesor, int nivel, int costoAcumulado) {
        this.configuracion = configuracion;
        this.antecesor = antecesor;
        this.nivel = nivel;
        this.costoAcumulado = costoAcumulado;
    }

    public String getState() {
        return configuracion;
    }

    public void setState(String configuracion) {
        this.configuracion = configuracion;
    }

    public Node getParent() {
        return antecesor;
    }

    public void setParent(Node antecesor) {
        this.antecesor = antecesor;
    }

    public int getDepth() {
        return nivel;
    }

    public void setDepth(int nivel) {
        this.nivel = nivel;
    }

    public int getCost() {
        return costoAcumulado;
    }

    public void setCost(int costoAcumulado) {
        this.costoAcumulado = costoAcumulado;
    }

    @Override
    public int compareTo(Node otro) {
        return this.nivel - otro.nivel;
    }
}