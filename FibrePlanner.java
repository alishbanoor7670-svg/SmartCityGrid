import java.util.ArrayList;

/**
 * MODULE 4 - Fibre Network Planner.
 * Kruskal (own Disjoint Set) and Prim (own Min-Heap) both find the cheapest
 * set of roads that connects everything, so both totals must be equal.
 * If the city is not connected, each area gets its own cable tree (spanning forest).
 */
public class FibrePlanner {

    public static void run(CityGraph g) {
        if (g.locationCount() == 0) {
            System.out.println("There are no locations.");
            return;
        }
        Location office = Input.location(g, "Choose the CENTRAL OFFICE (Prim's start)");
        if (office == null) {
            return;
        }

        ArrayList<Road> kruskal = runKruskal(g);
        ArrayList<Road> prim = runPrim(g, office.index);

        double kTotal = total(kruskal);
        double pTotal = total(prim);

        System.out.println("\n--- KRUSKAL RESULT: selected roads ---");
        printRoads(g, kruskal);
        System.out.println("Kruskal total cable length: " + CityGraph.fmt(kTotal) + " km");

        System.out.println("\n--- PRIM RESULT: selected roads (central office: " + office.name + ") ---");
        printRoads(g, prim);
        System.out.println("Prim total cable length   : " + CityGraph.fmt(pTotal) + " km");

        System.out.println();
        if (Math.abs(kTotal - pTotal) < 1e-9) {
            System.out.println("[OK] Both algorithms give the same total: " + CityGraph.fmt(kTotal) + " km");
        } else {
            System.out.println("[!] Totals differ - this should never happen.");
        }
    }

    // ---------------------------------------------------------------- Kruskal

    private static ArrayList<Road> runKruskal(CityGraph g) {
        ArrayList<Road> roads = g.allRoads();
        roads.sort((r1, r2) -> Double.compare(r1.w, r2.w)); // cheapest road first
        DisjointSet ds = new DisjointSet(g.capacity());
        ArrayList<Road> chosen = new ArrayList<>();

        System.out.println("\n--- KRUSKAL'S ALGORITHM (roads sorted by length) ---");
        for (Road r : roads) {
            String label = String.format("%-24s - %-24s %5.1f km : ", g.get(r.u).name, g.get(r.v).name, r.w);
            if (ds.union(r.u, r.v)) {
                chosen.add(r);
                System.out.println(label + "ACCEPTED (connects two separate groups)");
            } else {
                System.out.println(label + "REJECTED (already connected - would form a cycle)");
            }
        }
        return chosen;
    }

    // ---------------------------------------------------------------- Prim

    private static ArrayList<Road> runPrim(CityGraph g, int startIndex) {
        boolean[] inTree = new boolean[g.capacity()];
        ArrayList<Road> chosen = new ArrayList<>();
        MinHeap heap = new MinHeap();

        System.out.println("\n--- PRIM'S ALGORITHM (min-heap) ---");
        growTree(g, startIndex, inTree, heap, chosen);

        // If the city has other, separate areas, give each its own cable tree.
        for (int i = 0; i < g.capacity(); i++) {
            if (g.isActive(i) && !inTree[i]) {
                System.out.println("  (separate area - new tree starts at " + g.get(i).name + ")");
                growTree(g, i, inTree, heap, chosen);
            }
        }
        return chosen;
    }

    private static void growTree(CityGraph g, int start, boolean[] inTree, MinHeap heap, ArrayList<Road> chosen) {
        heap.push(start, -1, 0);
        while (!heap.isEmpty()) {
            MinHeap.Entry e = heap.pop();
            if (inTree[e.vertex]) {
                continue; // stale entry
            }
            inTree[e.vertex] = true;
            if (e.from != -1) {
                chosen.add(new Road(e.from, e.vertex, e.key));
                System.out.printf("  Added road %s - %s (%.1f km)%n",
                        g.get(e.from).name, g.get(e.vertex).name, e.key);
            }
            for (Edge ed : g.neighbours(e.vertex)) {
                if (!inTree[ed.to]) {
                    heap.push(ed.to, e.vertex, ed.w);
                }
            }
        }
    }

    // ---------------------------------------------------------------- helpers

    private static double total(ArrayList<Road> roads) {
        double t = 0;
        for (Road r : roads) {
            t += r.w;
        }
        return t;
    }

    private static void printRoads(CityGraph g, ArrayList<Road> roads) {
        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);
            System.out.printf("  %2d. %-24s - %-24s %5.1f km%n", i + 1, g.get(r.u).name, g.get(r.v).name, r.w);
        }
        System.out.println("  Roads selected: " + roads.size());
    }
}
