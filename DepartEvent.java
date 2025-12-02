import java.util.List;

public class DepartEvent extends Event {
    private final Car car;

    public DepartEvent(double time, Car car) {
        super(time);
        this.car = car;
    }

    @Override
    public void execute(Simulation sim) {
        sim.updateVisualOutput();
        Road road = car.getCurrentRoad();
        // System.out.printf("[%.3f] %s finished road %s\n", time, car, road.getName());
        car.popRoad();

        List<Road> next = car.getNextRoad();
        if (next.isEmpty()) {
            car.endTime = sim.getT();
            double travelTime = car.endTime - car.startTime;
            double predictTime = car.getPredictedTime();
            double addedTime = travelTime - predictTime;
            // System.out.printf("[%.3f] %s has reached its destination, removed, travelling
            // took %s seconds\n", time, car,
            // travelTime);
            sim.addTimeOverPredicted(addedTime);
            sim.addCompletedDrive();

            return;
        }
        Road nextRoad = next.get(0);
        if (!sim.canUseRoad(nextRoad, car)) {
            // next road closed, replan route
            sim.replanCar(car);
            next = car.getNextRoad();
            if (next.isEmpty()) {
                car.popRoad();
                car.endTime = sim.getT();
                return;
            }
            nextRoad = next.get(0);
        }

        // move to road
        car.setCurrentRoad(nextRoad);
        double travel = car.getTimeToTravel();
        sim.schedule(new DepartEvent(time + travel, car));
    }

}
