import java.util.ArrayList;

/**
 * MODULE 5 - Emergency Dispatch (Dijkstra with our own Min-Heap).
 * Roads are two-way, so one Dijkstra run starting at the EMERGENCY gives the
 * distance to every hospital at once; the nearest hospital wins.
 */
public class EmergencyDispatch {

    public static void run(CityGraph g) {
        Location emergency = Input.location(g, "Emergency location");
        if (emergency == null) {
            return;
        }

        Result first = dispatch(g, emergency.index, -1, -1);
        if (first == null) {
            System.out.println("\nNo ambulance can reach " + emergency.name
                    + ": there is no hospital on the road network connected to it.");
            return;
        }
        System.out.println("\n--- NEAREST HOSPITAL ---");
        print(g, first);

        if (!Input.yes("\nClose a road and find the new route?")) {
            return;
        }
        Location a = Input.location(g, "Closed road - first end");
        if (a == null) {
            return;
        }
        Location b = Input.location(g, "Closed road - second end");
        if (b == null) {
            return;
        }
        if (!g.hasRoad(a.index, b.index)) {
            System.out.println("  There is no road between " + a.name + " and " + b.name + ".");
            return;
        }

        System.out.println("\n  Road " + a.name + " <-> " + b.name + " is now CLOSED.");
        Result second = dispatch(g, emergency.index, a.index, b.index);
        if (second == null) {
            System.out.println("  With this road closed, " + emergency.name + " can NO LONGER be reached by any hospital.");
        } else {
            System.out.println("\n--- NEW ROUTE (road closed) ---");
            print(g, second);
            double diff = second.distance - first.distance;
            if (diff > 1e-9) {
                System.out.printf("The new route is %.1f km longer than before.%n", diff);
            } else {
                System.out.println("The new route is the same length as before (the closed road was not needed).");
            }
        }

        if (Input.yes("\nKeep this road closed permanently (remove it from the city map)?")) {
            g.removeRoad(a.index, b.index);
            System.out.println("  Road removed from the map.");
        } else {
            System.out.println("  Road re-opened (map unchanged).");
        }
    }

    // ---------------------------------------------------------------- result of one dispatch

    private static class Result {
        final int hospital;
        final double distance;
        final ArrayList<Integer> path; // hospital ... emergency

        Result(int hospital, double distance, ArrayList<Integer> path) {
            this.hospital = hospital;
            this.distance = distance;
            this.path = path;
        }
    }

    /** Finds the nearest hospital, optionally ignoring the road blockU-blockV. Returns null if none reachable. */
    private static Result dispatch(CityGraph g, int emergency, int blockU, int blockV) {
        double[] dist = new double[g.capacity()];
        int[] parent = new int[g.capacity()];
        dijkstra(g, emergency, blockU, blockV, dist, parent);

        int best = -1;
        for (int i = 0; i < g.capacity(); i++) {
            if (g.isActive(i) && g.get(i).isHospital() && dist[i] < CityGraph.INF) {
                if (best == -1 || dist[i] < dist[best]) {
                    best = i;
                }
            }
        }
        if (best == -1) {
            return null;
        }
        // parent[] points back toward the emergency, so walking from the hospital gives the route directly
        ArrayList<Integer> path = new ArrayList<>();
        for (int v = best; v != -1; v = parent[v]) {
            path.add(v);
        }
        return new Result(best, dist[best], path);
    }

    private static void print(CityGraph g, Result r) {
        ArrayList<String> names = new ArrayList<>();
        for (int v : r.path) {
            names.add(g.get(v).name);
        }
        System.out.println("Hospital : " + g.get(r.hospital).name);
        if (r.path.size() == 1) {
            System.out.println("The emergency is AT the hospital - distance 0.0 km.");
        }
        System.out.println("Route    : " + String.join(Input.ARROW, names) + " : " + CityGraph.fmt(r.distance) + " km");
    }

    // ---------------------------------------------------------------- Dijkstra

    /** Standard Dijkstra using our MinHeap. blockU/blockV = a closed road (-1 for none). */
    public static void dijkstra(CityGraph g, int src, int blockU, int blockV, double[] dist, int[] parent) {
        for (int i = 0; i < dist.length; i++) {
            dist[i] = CityGraph.INF;
            parent[i] = -1;
        }
        MinHeap heap = new MinHeap();
        dist[src] = 0;
        heap.push(src, -1, 0);
        while (!heap.isEmpty()) {
            MinHeap.Entry e = heap.pop();
            int u = e.vertex;
            if (e.key > dist[u]) {
                continue; // stale entry
            }
            for (Edge ed : g.neighbours(u)) {
                boolean closed = (u == blockU && ed.to == blockV) || (u == blockV && ed.to == blockU);
                if (closed) {
                    continue;
                }
                double nd = dist[u] + ed.w;
                if (nd < dist[ed.to]) {
                    dist[ed.to] = nd;
                    parent[ed.to] = u;
                    heap.push(ed.to, u, nd);
                }
            }
        }
    }
}
