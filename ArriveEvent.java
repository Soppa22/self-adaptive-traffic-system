import java.util.ArrayList;
import java.util.List;

class ArriveEvent extends Event {
    private final House house;
    private Car car; // null if new car should spawn

    public ArriveEvent(Double time, House house) {
        super(time);
        this.house = house;
        this.car = null;
    }

    // Overloaded constructor to continue an existing car
    public ArriveEvent(Double time, House house, Car car) {
        super(time);
        this.house = house;
        this.car = car;
    }

    @Override
    public void execute(Simulation sim) {
        sim.updateVisualOutput();

        // If car doesn't exist yet → create it
        if (car == null) {
            Intersection startIntersection = sim.getAllIntersections()
                    .get(sim.getRandom().nextInt(sim.getAllIntersections().size()));

            House dest = house;
            while (dest.getIntersectionForHouse() == startIntersection) {
                dest = sim.getHouses().get(sim.getRandom().nextInt(sim.getHouses().size()));
            }

            car = new Car(startIntersection, dest, time);

            // Build initial route
            List<Integer> path = sim.getPath(startIntersection.getId(), dest.getIntersectionForHouse().getId());
            List<Road> carRouteEdges = new ArrayList<>();
            for (int i = 0; i < path.size() - 1; i++) {
                Intersection a = sim.getAllIntersections().get(path.get(i));
                Intersection b = sim.getAllIntersections().get(path.get(i + 1));
                for (Road r : a.getRoadsForIntersection()) {
                    if (b.getRoadsForIntersection().contains(r)) {
                        carRouteEdges.add(r);
                        break;
                    }
                }
            }

            car.setPlannedRoute(carRouteEdges, true);
        }

        // Check first road
        if (car.getPlannedRoute().isEmpty())
            return;

        Road first = car.getPlannedRoute().get(0);

        if (!sim.canUseRoad(first, car)) {
            // road closed → replan the car
            sim.replanCar(car);

            if (car.getPlannedRoute().isEmpty() || !sim.canUseRoad(car.getPlannedRoute().get(0), car)) {
                // Still no valid open road → delay spawn
                sim.schedule(new ArriveEvent(time + 0.05, house));
                return;
            }

            first = car.getPlannedRoute().get(0);
        }

        car.setCurrentRoad(first);

        // Schedule departure
        double travel = car.getTimeToTravel();
        sim.schedule(new DepartEvent(time + travel, car));

        // Schedule next arrival (new car)
        double interArrival = 0.001 + sim.getRandom().nextDouble() * 0.004;
        sim.schedule(new ArriveEvent(time + interArrival, house));
    }
}
