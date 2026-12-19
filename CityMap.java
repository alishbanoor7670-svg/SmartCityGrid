/** MODULE 2 - City Map (graph representation). */
public class CityMap {

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n=== MODULE 2: CITY MAP (Graph) ===");
            System.out.println(" 1. Display adjacency list");
            System.out.println(" 2. Display adjacency matrix");
            System.out.println(" 3. Add a road");
            System.out.println(" 4. Remove a road");
            System.out.println(" 5. City statistics");
            System.out.println(" 0. Back");
            int c = Input.integer("Choice: ", 0, 5);
            switch (c) {
                case 1:
                    g.displayAdjacencyList();
                    break;
                case 2:
                    g.displayAdjacencyMatrix();
                    break;
                case 3:
                    addRoad(g);
                    break;
                case 4:
                    removeRoad(g);
                    break;
                case 5:
                    stats(g);
                    break;
                default:
                    return;
            }
        }
    }

    private static void addRoad(CityGraph g) {
        Location a = Input.location(g, "Road starts at");
        if (a == null) {
            return;
        }
        Location b = Input.location(g, "Road ends at");
        if (b == null) {
            return;
        }
        double w = Input.positiveNumber("Length in km: ");
        String err = g.addRoad(a.index, b.index, w);
        System.out.println(err == null
                ? "  Road added: " + a.name + " <-> " + b.name + " (" + CityGraph.fmt(w) + " km)"
                : "  Could not add road: " + err);
    }

    private static void removeRoad(CityGraph g) {
        Location a = Input.location(g, "Road starts at");
        if (a == null) {
            return;
        }
        Location b = Input.location(g, "Road ends at");
        if (b == null) {
            return;
        }
        System.out.println(g.removeRoad(a.index, b.index)
                ? "  Road removed: " + a.name + " <-> " + b.name
                : "  There is no road between these two locations.");
    }

    private static void stats(CityGraph g) {
        System.out.println("\n--- CITY STATISTICS ---");
        System.out.println("Number of locations : " + g.locationCount());
        System.out.println("Number of roads     : " + g.roadCount());
        int best = -1;
        for (int i = 0; i < g.capacity(); i++) {
            if (g.isActive(i) && g.degree(i) > best) {
                best = g.degree(i);
            }
        }
        if (best < 0) {
            System.out.println("Busiest junction    : (no locations)");
            return;
        }
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < g.capacity(); i++) {
            if (g.isActive(i) && g.degree(i) == best) {
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(g.get(i).name);
            }
        }
        System.out.println("Busiest junction    : " + names + "  (" + best + " roads)");
    }
}
