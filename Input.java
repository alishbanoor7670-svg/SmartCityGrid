import java.util.Scanner;

/** Small helper for reading safe input from the console. */
public class Input {
    private static final Scanner SC = new Scanner(System.in);

    /** Arrow used when printing routes. Change to " \u2192 " if your console shows Unicode. */
    public static final String ARROW = " -> ";

    public static String line(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {
            System.out.println("\n(input closed - exiting)");
            System.exit(0);
        }
        return SC.nextLine().trim();
    }

    /** Reads an integer between min and max (repeats until valid). */
    public static int integer(String prompt, int min, int max) {
        while (true) {
            String s = line(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
                // fall through to message
            }
            System.out.println("  Please enter a number from " + min + " to " + max + ".");
        }
    }

    /** Reads a positive decimal number. */
    public static double positiveNumber(String prompt) {
        while (true) {
            String s = line(prompt);
            try {
                double v = Double.parseDouble(s);
                if (v > 0 && !Double.isInfinite(v)) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
                // fall through to message
            }
            System.out.println("  Please enter a positive number (e.g. 2.5).");
        }
    }

    /** Asks for a location name (looked up with our hash table). Empty input cancels (returns null). */
    public static Location location(CityGraph g, String prompt) {
        while (true) {
            String s = line(prompt + " (Enter = cancel): ");
            if (s.isEmpty()) {
                return null;
            }
            Location loc = g.find(s.replace(' ', '_'));
            if (loc != null) {
                return loc;
            }
            System.out.println("  Location not found: " + s + "   (tip: use Module 1 -> Display to see all names)");
        }
    }

    public static boolean yes(String prompt) {
        String s = line(prompt + " (y/n): ").toLowerCase();
        return s.startsWith("y");
    }

    public static void pause() {
        line("\nPress Enter to continue...");
    }
}
