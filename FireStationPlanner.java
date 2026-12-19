import java.util.ArrayList;

/** MODULE 6 - Fire Station Planner (Floyd-Warshall, all-pairs shortest paths). */
public class FireStationPlanner {

    private static final double INF = CityGraph.INF;

    public static void run(CityGraph g) {
        int n = g.capacity();
        double[][] d = new double[n][n];
        int[][] next = new int[n][n]; // next[i][j] = first step on the best path i -> j

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                next[i][j] = -1;
                if (i == j) {
                    d[i][j] = 0;
                } else if (g.isActive(i) && g.isActive(j) && g.hasRoad(i, j)) {
                    d[i][j] = g.weight(i, j);
                    next[i][j] = j;
                } else {
                    d[i][j] = INF;
                }
            }
        }
        // Floyd-Warshall: can going through k make i -> j shorter?
        for (int k = 0; k < n; k++) {
            if (!g.isActive(k)) {
                continue;
            }
            for (int i = 0; i < n; i++) {
                if (d[i][k] == INF) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (d[i][k] + d[k][j] < d[i][j]) {
                        d[i][j] = d[i][k] + d[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        while (true) {
            System.out.println("\n=== MODULE 6: FIRE STATION PLANNER (Floyd-Warshall) ===");
            System.out.println(" 1. Distance table (all pairs)");
            System.out.println(" 2. Shortest path between two locations");
            System.out.println(" 3. Recommend the best fire station location");
            System.out.println(" 0. Back");
            int c = Input.integer("Choice: ", 0, 3);
            switch (c) {
                case 1:
                    printTable(g, d);
                    break;
                case 2:
                    printPath(g, d, next);
                    break;
                case 3:
                    recommend(g, d);
                    break;
                default:
                    return;
            }
        }
    }

    private static void printTable(CityGraph g, double[][] d) {
        System.out.println("\n--- SHORTEST DISTANCE BETWEEN EVERY PAIR (km) ---");
        System.out.print("      ");
        for (int j = 0; j < g.capacity(); j++) {
            if (g.isActive(j)) {
                System.out.printf("%5d ", j);
            }
        }
        System.out.println();
        for (int i = 0; i < g.capacity(); i++) {
            if (!g.isActive(i)) {
                continue;
            }
            System.out.printf("%4d  ", i);
            for (int j = 0; j < g.capacity(); j++) {
                if (!g.isActive(j)) {
                    continue;
                }
                if (d[i][j] == INF) {
                    System.out.print("  INF ");
                } else {
                    System.out.printf("%5.1f ", d[i][j]);
                }
            }
            System.out.println();
        }
        System.out.println("\nIndex legend:");
        for (int i = 0; i < g.capacity(); i++) {
            if (g.isActive(i)) {
                System.out.printf("  %2d = %s%n", i, g.get(i).name);
            }
        }
    }

    private static void printPath(CityGraph g, double[][] d, int[][] next) {
        Location a = Input.location(g, "From");
        if (a == null) {
            return;
        }
        Location b = Input.location(g, "To");
        if (b == null) {
            return;
        }
        if (d[a.index][b.index] == INF) {
            System.out.println("\nThere is no route between " + a.name + " and " + b.name + " (INF).");
            return;
        }
        ArrayList<String> names = new ArrayList<>();
        int cur = a.index;
        names.add(g.get(cur).name);
        while (cur != b.index) {
            cur = next[cur][b.index];
            names.add(g.get(cur).name);
        }
        System.out.println("\nShortest path: " + String.join(Input.ARROW, names)
                + " : " + CityGraph.fmt(d[a.index][b.index]) + " km");
    }

    /** Best station = smallest "farthest distance to any other location" (graph centre). */
    private static void recommend(CityGraph g, double[][] d) {
        int count = g.locationCount();
        if (count == 0) {
            System.out.println("There are no locations.");
            return;
        }
        int n = g.capacity();
        double[] ecc = new double[n];
        int[] reach = new int[n];
        for (int i = 0; i < n; i++) {
            if (!g.isActive(i)) {
                continue;
            }
            for (int j = 0; j < n; j++) {
                if (i != j && g.isActive(j) && d[i][j] < INF) {
                    reach[i]++;
                    ecc[i] = Math.max(ecc[i], d[i][j]);
                }
            }
        }
        // Prefer a location that reaches more of the city, then the smaller farthest distance.
        ArrayList<Integer> ranking = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (g.isActive(i)) {
                ranking.add(i);
            }
        }
        ranking.sort((x, y) -> reach[x] != reach[y] ? Integer.compare(reach[y], reach[x])
                : Double.compare(ecc[x], ecc[y]));

        int best = ranking.get(0);
        if (reach[best] < count - 1) {
            System.out.println("\nWarning: the city is not fully connected, so no location can reach everything.");
        }
        System.out.println("\n--- FIRE STATION RECOMMENDATION ---");
        System.out.println("Best location : " + g.get(best).name);
        System.out.println("Its farthest distance to any other location: " + CityGraph.fmt(ecc[best]) + " km");
        System.out.println("\nTop 3 candidates (farthest distance):");
        for (int k = 0; k < Math.min(3, ranking.size()); k++) {
            int i = ranking.get(k);
            System.out.printf("  %d. %-24s %5.1f km%n", k + 1, g.get(i).name, ecc[i]);
        }
    }
}
