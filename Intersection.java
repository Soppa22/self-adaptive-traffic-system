import java.util.ArrayList;
import java.util.List;

public class Intersection {
    private int id;
    private List<Road> roads = new ArrayList<>(4);

    public Intersection(int id) {
        this.id = id;
    }

    public void addRoadNorth(Road r) {
        roads.add(r);
    }

    public void addRoadEast(Road r) {
        roads.add(r);
    }

    public void addRoadSouth(Road r) {
        roads.add(r);
    }

    public void addRoadWest(Road r) {
        roads.add(r);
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
