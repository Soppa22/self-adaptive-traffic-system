
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Road {
    private int id;
    private String name;
    private int speedLimit; // km/h
    private List<Car> cars = new ArrayList<>();
    private Integer roadLength; // in meters
    private double timeToTravelRoad;
    private boolean status; // true if open false if closed
    private List<Intersection> allIntersections = new ArrayList<>(2);
    private int startSpeedLimit;
    private double baseTimeToTravelRoad;

    public Road(int id, String name, int startSpeedLimit, int roadLength) {
        this.id = id;
        this.name = name;
        this.speedLimit = startSpeedLimit;
        this.roadLength = roadLength;
        double speedMS = startSpeedLimit / 3.6; // km/h → m/s
        double seconds = roadLength / speedMS;
        this.timeToTravelRoad = seconds / 3600.0; // convert to hours
        this.baseTimeToTravelRoad = this.timeToTravelRoad;
        this.startSpeedLimit = startSpeedLimit;
        this.status = true;
    }

    public void calculateTimeToTravelRoad() {
        double speedMS = startSpeedLimit / 3.6; // km/h → m/s
        double seconds = roadLength / speedMS;
        this.timeToTravelRoad = seconds / 3600.0; // convert to hours
    }

    // Main road loop
    // Create an update function if cars reached a level decrease speed
    // Find a limit that also higher it aka the previous level
    // Monitor and react
    private void updateRoad() {
        int size = this.cars.size();
        int prevSpeed = this.speedLimit;

        int baseLimit = this.startSpeedLimit;
        int newSpeed = baseLimit;

        if (size >= 20) {
            newSpeed = baseLimit - 30;
        } else if (size >= 10) {
            newSpeed = baseLimit - 20;
        } else if (size >= 5) {
            newSpeed = baseLimit - 10;
        }

        // minimum 10 km/h
        if (newSpeed < 10)
            newSpeed = 10;

        this.speedLimit = newSpeed;
        calculateTimeToTravelRoad();

        if (prevSpeed > newSpeed) {
            // System.out.printf("Road %s decreased speed from %d → %d\n", id, prevSpeed,
            // newSpeed);
        } else if (prevSpeed < newSpeed) {
            // System.out.printf("Road %s increased speed from %d → %d\n", id, prevSpeed,
            // newSpeed);
        }

    }

    public double getBaseTimeToTravel() {
        return this.baseTimeToTravelRoad;
    }

    // Simple getters and setters

    public int getId() {
        return this.id;
    }

    public String getName() {
        if (this.name != null)
            return this.name;
        return "Saknar väg";
    }

    public double getTimeToTravel() {
        return timeToTravelRoad;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public boolean checkIfHouseOnRoad(House house) {
        for (int i = 0; i < allIntersections.size(); i++) {
            if (allIntersections.get(i) == house.getIntersectionForHouse()) {
                return true;
            }
        }
        return false;
    }

    // Methods to update road variables
    // Returns true if possible otherwise false
    public void addCarToRoad(Car car) {
        this.cars.add(car);
        updateRoad();

    }

    // When a car departs from the road
    public void departCarFromRoad(Car car) {
        this.cars.remove(car);
        updateRoad();
        // car.chooseNextRoad();
    }

    public void addIntersectionToRoad(Intersection intersection) {
        allIntersections.add(intersection);
    }

    public List<Intersection> getIntersections() {
        return allIntersections;
    }

    public List<Car> getCarsOnRoad() {
        return cars;
    }

    public int getBaseSpeedLimit() {
        return this.startSpeedLimit;
    }

    public int getCurrentSpeedLimit() {
        return this.speedLimit;
    }

    public int getLength() {
        return this.roadLength;
    }
}
