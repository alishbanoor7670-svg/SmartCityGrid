/** A full road (both ends + length). Used by Kruskal's algorithm and MST output. */
public class Road {
    public final int u;
    public final int v;
    public final double w;

    public Road(int u, int v, double w) {
        this.u = u;
        this.v = v;
        this.w = w;
    }
}
