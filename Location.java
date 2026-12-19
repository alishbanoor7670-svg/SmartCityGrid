/**
 * One place in the city (sector, hospital, market, university ...).
 * 'index' is the number of this location inside the graph.
 */
public class Location {
    public final String name;
    public char type;        // 'H' = hospital, 'N' = normal
    public final int index;  // position in the graph (adjacency list / matrix)
    public boolean active = true;

    public Location(String name, char type, int index) {
        this.name = name;
        this.type = type;
        this.index = index;
    }

    public boolean isHospital() {
        return type == 'H';
    }

    public String typeName() {
        return isHospital() ? "Hospital" : "Normal";
    }

    @Override
    public String toString() {
        return name;
    }
}
