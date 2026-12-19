/** One entry of an adjacency list: a road that leads to location 'to'. */
public class Edge {
    public final int to;
    public final double w; // length in km

    public Edge(int to, double w) {
        this.to = to;
        this.w = w;
    }
}
