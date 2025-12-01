import java.util.ArrayList;
import java.util.List;

public class Intersection {
    private int id;
    private List<Road> roads = new ArrayList<>(4); // Could be implemented visually, north, east, south, west

    public Intersection(int id) {
        this.id = id;
        roads.add(null);
        roads.add(null);
        roads.add(null);
        roads.add(null);
    }

    public void addRoadNorth(Road r) {
        roads.add(0, r);
    }

    public void addRoadEast(Road r) {
        roads.add(1, r);
    }

    public void addRoadSouth(Road r) {
        roads.add(2, r);
    }

    public void addRoadWest(Road r) {
        roads.add(3, r);
    }

    public int getAmountRoads() {
        return roads.size();
    }

    public int getId() {
        return id;
    }

    public List<Road> getRoadsForIntersection() {
        return roads;
    }

    // Possible visual return of the intersection
    public void getVisual() {
        return;
    }
}
