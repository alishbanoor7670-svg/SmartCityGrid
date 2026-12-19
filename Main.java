import java.io.File;
import java.io.IOException;

/**
 * SmartCityGrid - Smart City Network Planner
 * Data Structures Lab (CS 216L) mini project.
 *
 * Run from the project root folder (the one that contains src/ and data/).
 * Optional: pass a different city file as the first argument.
 */
public class Main {
    public static final String PROJECT_NAME = "SmartCityGrid";

    public static void main(String[] args) {
        CityGraph city = new CityGraph();
        String path = findCityFile(args);
        try {
            city.loadFromFile(path);
        } catch (IOException e) {
            System.out.println("Could not load the city file: " + e.getMessage());
            return;
        }
        System.out.println("Loaded " + city.locationCount() + " locations and " + city.roadCount()
                + " roads from " + path);

        while (true) {
            System.out.println("\n==================================================");
            System.out.println("   " + PROJECT_NAME + "  -  Smart City Network Planner");
            System.out.println("==================================================");
            System.out.println(" 1. Location Directory   (Hashing)");
            System.out.println(" 2. City Map             (Graph representation)");
            System.out.println(" 3. Network Check        (BFS / DFS)");
            System.out.println(" 4. Fibre Network Planner(Kruskal / Prim)");
            System.out.println(" 5. Emergency Dispatch   (Dijkstra)");
            System.out.println(" 6. Fire Station Planner (Floyd-Warshall)");
            System.out.println(" 0. Exit");
            int choice = Input.integer("Choose a module: ", 0, 6);
            switch (choice) {
                case 1:
                    LocationDirectory.run(city);
                    break;
                case 2:
                    CityMap.run(city);
                    break;
                case 3:
                    NetworkCheck.run(city);
                    break;
                case 4:
                    FibrePlanner.run(city);
                    Input.pause();
                    break;
                case 5:
                    EmergencyDispatch.run(city);
                    Input.pause();
                    break;
                case 6:
                    FireStationPlanner.run(city);
                    break;
                default:
                    System.out.println("Goodbye!");
                    return;
            }
        }
    }

    /** Looks for city.txt in a few usual places so it works from VS Code, Eclipse or the terminal. */
    private static String findCityFile(String[] args) {
        String[] candidates = {
            args.length > 0 ? args[0] : "data/city.txt",
            "data/city.txt",
            "../data/city.txt",
            "city.txt"
        };
        for (String c : candidates) {
            if (new File(c).isFile()) {
                return c;
            }
        }
        return Input.line("city.txt not found. Type the full path to it: ");
    }
}
