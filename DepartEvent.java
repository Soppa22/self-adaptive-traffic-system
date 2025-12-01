import java.util.List;

public class DepartEvent extends Event {
    private final Car car;

    public DepartEvent(double time, Car car) {
        super(time);
        this.car = car;
    }

    @Override
    public void execute(Simulation sim) {
        Road road = car.getCurrentRoad();
        // System.out.printf("[%.3f] %s finished road %s\n", time, car, road.getName());
        car.popRoad();

        List<Road> next = car.getNextRoad();
        if (next.isEmpty()) {
            car.endTime = sim.getT();
            double travelTime = car.endTime - car.startTime;
            travelTime = travelTime * 3600;
            // System.out.printf("[%.3f] %s has reached its destination, removed, travelling
            // took %s seconds\n", time, car,
            // travelTime);
            return;
        }
        Road nextRoad = next.get(0);
        car.setCurrentRoad(nextRoad);
        double travel = car.getTimeToTravel();
        // System.out.printf("[%.3f] %s enters road %s, will take %.3f seconds\n", time,
        // car, nextRoad.getName(),
        // travel * 3600);
        sim.schedule(new DepartEvent(time + travel, car));
    }

}
