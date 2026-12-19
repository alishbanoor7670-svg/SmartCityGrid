import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * MODULE 2 - the city graph.
 * Stored TWICE: as an adjacency list and as an adjacency matrix (kept in sync).
 * Locations are looked up by name through our own HashTable.
 *
 * A deleted location keeps its index number but is marked inactive, so the
 * numbers of all other locations never change.
 */
public class CityGraph {
    public static final double INF = Double.POSITIVE_INFINITY;

    private final ArrayList<Location> locations = new ArrayList<>();
    private final ArrayList<ArrayList<Edge>> adj = new ArrayList<>();
    private double[][] matrix = new double[32][32]; // 0 = no road
    private final HashTable table = new HashTable(31);
    private int roadCount = 0;
    private int activeCount = 0;

    // ---------------------------------------------------------------- basic access

    public HashTable getTable() {
        return table;
    }

    /** Total index slots (including deleted ones). Loop 0..capacity()-1 and check isActive. */
    public int capacity() {
        return locations.size();
    }

    public boolean isActive(int i) {
        return i >= 0 && i < locations.size() && locations.get(i).active;
    }

    public Location get(int i) {
        return locations.get(i);
    }

    public Location find(String name) {
        return table.get(name);
    }

    public ArrayList<Edge> neighbours(int i) {
        return adj.get(i);
    }

    /** Length of the road u-v, or 0 if there is none. */
    public double weight(int u, int v) {
        return matrix[u][v];
    }

    public boolean hasRoad(int u, int v) {
        return matrix[u][v] > 0;
    }

    public int locationCount() {
        return activeCount;
    }

    public int roadCount() {
        return roadCount;
    }

    // ---------------------------------------------------------------- locations

    private void ensureMatrix(int n) {
        if (n > matrix.length) {
            double[][] bigger = new double[n * 2][n * 2];
            for (int i = 0; i < matrix.length; i++) {
                System.arraycopy(matrix[i], 0, bigger[i], 0, matrix.length);
            }
            matrix = bigger;
        }
    }

    /** Adds a location. Returns null if the name is empty or already used. */
    public Location addLocation(String name, char type) {
        name = name.trim().replace(' ', '_');
        if (name.isEmpty() || table.get(name) != null) {
            return null;
        }
        Location loc = new Location(name, Character.toUpperCase(type) == 'H' ? 'H' : 'N', locations.size());
        locations.add(loc);
        adj.add(new ArrayList<>());
        ensureMatrix(locations.size());
        table.put(loc);
        activeCount++;
        return loc;
    }

    /** Deletes a location and every road connected to it. */
    public boolean removeLocation(String name) {
        Location loc = table.get(name);
        if (loc == null) {
            return false;
        }
        ArrayList<Edge> copy = new ArrayList<>(adj.get(loc.index));
        for (Edge e : copy) {
            removeRoad(loc.index, e.to);
        }
        table.remove(name);
        loc.active = false;
        activeCount--;
        return true;
    }

    // ---------------------------------------------------------------- roads

    /** Adds a two-way road. Returns null on success, or an error message. */
    public String addRoad(int u, int v, double w) {
        if (!isActive(u) || !isActive(v)) {
            return "One of the locations does not exist.";
        }
        if (u == v) {
            return "A road must connect two different locations.";
        }
        if (w <= 0) {
            return "Road length must be greater than 0.";
        }
        if (hasRoad(u, v)) {
            return "A road between these locations already exists.";
        }
        adj.get(u).add(new Edge(v, w));
        adj.get(v).add(new Edge(u, w));
        matrix[u][v] = w;
        matrix[v][u] = w;
        roadCount++;
        return null;
    }

    /** Removes a road. Returns false if there was no such road. */
    public boolean removeRoad(int u, int v) {
        if (!isActive(u) || !isActive(v) || !hasRoad(u, v)) {
            return false;
        }
        removeFromList(u, v);
        removeFromList(v, u);
        matrix[u][v] = 0;
        matrix[v][u] = 0;
        roadCount--;
        return true;
    }

    private void removeFromList(int from, int to) {
        ArrayList<Edge> list = adj.get(from);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).to == to) {
                list.remove(i);
                return;
            }
        }
    }

    /** Every road once (u < v). */
    public ArrayList<Road> allRoads() {
        ArrayList<Road> roads = new ArrayList<>();
        for (int u = 0; u < capacity(); u++) {
            if (!isActive(u)) {
                continue;
            }
            for (Edge e : adj.get(u)) {
                if (u < e.to) {
                    roads.add(new Road(u, e.to, e.w));
                }
            }
        }
        return roads;
    }

    public int degree(int i) {
        return adj.get(i).size();
    }

    // ---------------------------------------------------------------- loading

    /**
     * Reads city.txt. Roads in the file use NAMES, so the hash table is used
     * to turn every name into its graph index.
     */
    public void loadFromFile(String path) throws IOException {
        try (Scanner fs = new Scanner(new File(path))) {
            int n = fs.nextInt();
            int m = fs.nextInt();
            for (int i = 0; i < n; i++) {
                String name = fs.next();
                char type = fs.next().toUpperCase().charAt(0);
                if (addLocation(name, type) == null) {
                    System.out.println("  [warning] duplicate location skipped: " + name);
                }
            }
            for (int i = 0; i < m; i++) {
                String a = fs.next();
                String b = fs.next();
                double w = fs.nextDouble();
                Location la = table.get(a);   // name -> index using the hash table
                Location lb = table.get(b);
                if (la == null || lb == null) {
                    System.out.println("  [warning] road skipped, unknown location: " + a + " - " + b);
                    continue;
                }
                String err = addRoad(la.index, lb.index, w);
                if (err != null) {
                    System.out.println("  [warning] road " + a + " - " + b + " skipped: " + err);
                }
            }
        } catch (NoSuchElementException e) {
            throw new IOException("city.txt is not in the correct format (check the counts and lines).");
        }
    }

    // ---------------------------------------------------------------- display

    public void displayAdjacencyList() {
        System.out.println("\n--- ADJACENCY LIST ---");
        for (int i = 0; i < capacity(); i++) {
            if (!isActive(i)) {
                continue;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("[%2d] %-24s [%s] : ", i, locations.get(i).name, locations.get(i).type));
            if (adj.get(i).isEmpty()) {
                sb.append("(no roads)");
            }
            for (int k = 0; k < adj.get(i).size(); k++) {
                Edge e = adj.get(i).get(k);
                sb.append(locations.get(e.to).name).append("(").append(fmt(e.w)).append(")");
                if (k < adj.get(i).size() - 1) {
                    sb.append(", ");
                }
            }
            System.out.println(sb);
        }
    }

    public void displayAdjacencyMatrix() {
        System.out.println("\n--- ADJACENCY MATRIX (km, '-' = no road) ---");
        System.out.print("      ");
        for (int j = 0; j < capacity(); j++) {
            if (isActive(j)) {
                System.out.printf("%5d ", j);
            }
        }
        System.out.println();
        for (int i = 0; i < capacity(); i++) {
            if (!isActive(i)) {
                continue;
            }
            System.out.printf("%4d  ", i);
            for (int j = 0; j < capacity(); j++) {
                if (!isActive(j)) {
                    continue;
                }
                if (matrix[i][j] > 0) {
                    System.out.printf("%5.1f ", matrix[i][j]);
                } else {
                    System.out.print("    - ");
                }
            }
            System.out.println();
        }
        System.out.println("\nIndex legend:");
        for (int i = 0; i < capacity(); i++) {
            if (isActive(i)) {
                System.out.printf("  %2d = %s%n", i, locations.get(i).name);
            }
        }
    }

    public static String fmt(double d) {
        return String.format("%.1f", d);
    }
}
