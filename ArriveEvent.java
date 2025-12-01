import java.util.ArrayList;
import java.util.List;

class ArriveEvent extends Event {
    private final House house;

    public ArriveEvent(Double time, House house) {
        super(time);
        this.house = house;
    }

    @Override
    public void execute(Simulation sim) {
        Intersection startIntersection = sim.getAllIntersections()
                .get(sim.getRandom().nextInt(sim.getAllIntersections().size()));
        // House dest =
        // sim.getHouses().get(sim.getRandom().nextInt(sim.getHouses().size()));
        House dest = house;
        while (dest.getIntersectionForHouse() == startIntersection) {
            // Calculate new destination if its the same as the starting point
            dest = sim.getHouses().get(sim.getRandom().nextInt(sim.getHouses().size()));
        }
        Car car = new Car(startIntersection, dest, time);
        List<Integer> path = sim.getPath(startIntersection.getId(), dest.getIntersectionForHouse().getId());
        List<Intersection> carRouteNodes = new ArrayList<>();
        List<Road> carRouteEdges = new ArrayList<>();
        // build node list from path indices
        for (int i = 0; i < path.size(); i++) {
            carRouteNodes.add(sim.getAllIntersections().get(path.get(i)));
        }
        // for each consecutive pair of nodes, find the road that connects them
        for (int i = 0; i < carRouteNodes.size() - 1; i++) {
            Intersection current = carRouteNodes.get(i);
            Intersection next = carRouteNodes.get(i + 1);
            List<Road> roadsForIntersection = current.getRoadsForIntersection();
            for (int j = 0; j < roadsForIntersection.size(); j++) {
                Road r = roadsForIntersection.get(j);
                if (next.getRoadsForIntersection().contains(r)) {
                    carRouteEdges.add(r);
                    break;
                }
            }
        }
        car.setPlannedRoute(carRouteEdges);

        car.setCurrentRoad(carRouteEdges.get(0));

        // System.out.printf("[%.3f] Spawned %s from %s -> dest %s\n", time,
        // car.getId(), startIntersection.getId(),
        // dest.getId());
        double travel = car.getTimeToTravel();
        sim.schedule(new DepartEvent(time + travel, car));

        // schedule next arrival from this house with exponential-ish interval:
        double interArrival = 0.001 + sim.getRandom().nextDouble() * 0.004;

        sim.schedule(new ArriveEvent(time + interArrival, house));
    }
}
