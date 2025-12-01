
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Road {
    private int id;
    private String name;
    private int speedLimit; // km/h
    private int maxCars;
    private List<Car> cars = new ArrayList<>();
    private Integer roadLength; // in meters
    private double timeToTravelRoad;
    private boolean status; // true if open false if closed
    private int speedMultiplier;
    private List<Intersection> allIntersections = new ArrayList<>(2);

    public Road(int id, String name, int startSpeedLimit, int roadLength) {
        this.id = id;
        this.name = name;
        this.speedLimit = startSpeedLimit;
        this.roadLength = roadLength;
        this.timeToTravelRoad = (float) (this.roadLength * (startSpeedLimit / 3.6));
        this.maxCars = (7 / roadLength);
        this.speedMultiplier = 0;
        this.status = true;
    }

    // Main road loop
    // Create an update function if cars reached a level decrease speed
    // Find a limit that also higher it aka the previous level
    // Monitor and react
    private void updateRoad() {
        List<Integer> limits = new ArrayList<>();
        int val = this.maxCars / 3;
        for (int i = 1; i < 4; i++) {
            limits.add(this.maxCars - (val * i));
        }
        int size = this.cars.size();
        // Decrese speed if threshold met
        if (size == limits.get(0)) {
            speedMultiplier = -3;
        } else if (size == limits.get(1)) {
            speedMultiplier = -2;
        } else if (size == limits.get(2)) {
            speedMultiplier = -1;
        }

        // increase speed if previous threshold met
        if (speedMultiplier < 0) {
            if (size == limits.get(2)) {
                speedMultiplier = 0;
            } else if (size == limits.get(1)) {
                speedMultiplier = -1;
            } else if (size == limits.get(0)) {
                speedMultiplier = -2;
            }
        }
        this.speedLimit += (10 * speedMultiplier);
    }

    // Simple getters and setters
    public Map<String, String> getRoadInfo() {
        Map<String, String> returnMap = new java.util.HashMap<String, String>();
        returnMap.put("name", this.name);
        returnMap.put("carsAmount", Integer.toString(this.cars.size()));
        returnMap.put("speedLimit", Integer.toString(this.speedLimit));
        returnMap.put("maxCars", Integer.toString(this.maxCars));
        return returnMap;
    }

    public String getName() {
        return this.name;
    }

    public double getTimeToTravel() {
        return timeToTravelRoad;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = false;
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
    public boolean addCarToRoad(Car car) {
        if (this.maxCars != this.cars.size()) {
            this.cars.add(car);
            updateRoad();
            return true;
        } else {
            System.out.println("Road full");
            return false;
        }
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
}
