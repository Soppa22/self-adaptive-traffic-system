import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Car {
    final UUID id = UUID.randomUUID();
    public double startTime = -1.0; // Starting time
    public double endTime; // Ending time
    public double predictTime; // Predicted full time for analyzing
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
    }

    public void setPlannedRoute(List<Road> route, boolean first) {
        this.plannedRoute = route;
        if (first) {
            this.predictTime = 0.0;
            for (int i = 0; i < route.size(); i++) {
                this.predictTime += route.get(i).getTimeToTravel();
            }
        }
    }

    public void setCurrentRoad(Road r) {
        this.currentRoad = r;
        r.addCarToRoad(this);
    }

    public void setCurrentIntersection(Intersection intersection) {
        this.currentIntersection = intersection;
    }

    public double getTimeToTravel() {
        this.travelTimeForRoad = currentRoad.getTimeToTravel();

        return this.travelTimeForRoad;
    }

    public Intersection getCurrentIntersection() {
        return currentIntersection;
    }

    @Override
    public String toString() {
        return "Car{" + id + " on " + currentRoad.getName() + "}";
    }

    public Road getCurrentRoad() {
        return this.currentRoad;
    }

    public void popRoad() {
        this.currentRoad.departCarFromRoad(this);
        this.plannedRoute.remove(0);

    }

    public List<Road> getNextRoad() {
        return plannedRoute;
    }

    public House getDestination() {
        return this.targetHouse;
    }

    public UUID getId() {
        return this.id;
    }

    public List<Road> getPlannedRoute() {
        return this.plannedRoute;
    }

    public double getPredictedTime() {
        return this.predictTime;
    }
}
