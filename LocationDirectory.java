import java.util.ArrayList;

/** MODULE 1 - Location Directory (hashing). */
public class LocationDirectory {

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n=== MODULE 1: LOCATION DIRECTORY (Hashing) ===");
            System.out.println(" 1. Search a location");
            System.out.println(" 2. Add a location");
            System.out.println(" 3. Delete a location");
            System.out.println(" 4. Display hash table");
            System.out.println(" 0. Back");
            int c = Input.integer("Choice: ", 0, 4);
            switch (c) {
                case 1:
                    search(g);
                    break;
                case 2:
                    add(g);
                    break;
                case 3:
                    delete(g);
                    break;
                case 4:
                    g.getTable().display();
                    break;
                default:
                    return;
            }
        }
    }

    private static void search(CityGraph g) {
        Location loc = Input.location(g, "Location name to search");
        if (loc == null) {
            return;
        }
        System.out.println("\nName   : " + loc.name);
        System.out.println("Index  : " + loc.index);
        System.out.println("Type   : " + loc.typeName());
        ArrayList<Edge> roads = g.neighbours(loc.index);
        System.out.println("Roads  : " + roads.size());
        for (Edge e : roads) {
            System.out.println("   - " + g.get(e.to).name + "  (" + CityGraph.fmt(e.w) + " km)");
        }
    }

    private static void add(CityGraph g) {
        String name = Input.line("New location name (no spaces, use _): ");
        if (name.isEmpty()) {
            return;
        }
        String t = Input.line("Type - H (hospital) or N (normal): ").toUpperCase();
        char type = t.startsWith("H") ? 'H' : 'N';
        Location loc = g.addLocation(name, type);
        if (loc == null) {
            System.out.println("  Could not add: that name already exists or is invalid.");
        } else {
            System.out.println("  Added " + loc.name + " (" + loc.typeName() + ") as #" + loc.index
                    + ". It has no roads yet - add some in Module 2.");
        }
    }

    private static void delete(CityGraph g) {
        Location loc = Input.location(g, "Location to delete");
        if (loc == null) {
            return;
        }
        if (Input.yes("Delete " + loc.name + " and all " + g.degree(loc.index) + " roads connected to it?")) {
            g.removeLocation(loc.name);
            System.out.println("  Deleted " + loc.name + ".");
        }
    }
}
