import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Car {
    final UUID id = UUID.randomUUID();
    public double startTime = -1.0; // Starting time
    public double endTime; // Ending time
    public double predictTime = -1.0; // Predicted full time for analyzing
    private double travelTimeForRoad;
    private Intersection currentIntersection;
    private Road currentRoad;
    private House targetHouse;
    private List<Road> plannedRoute = new ArrayList<>(); // this is the following route, should pop if already visited

    public Car(Intersection intersection, House destination, double t) {
        this.currentIntersection = intersection;
        this.targetHouse = destination;
        if (startTime == -1.0)
            this.startTime = t;
        setPredictedTime();

    }

    public void setPredictedTime() {
        if (predictTime == -1.0) {
            this.predictTime = calculateRoute();
        }
    }

    // Return the predicted time for whole route
    private double calculateRoute() {
        // Call dijkstra
        return 0.0;
    }

    public double getTimeToTravel() {
        return this.travelTimeForRoad;
    }

    @Override
    public String toString() {
        return "Car{" + id + " on " + currentRoad.getName() + "}";
    }

}
