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
        House dest = sim.getHouses().get(sim.getRandom().nextInt(sim.getHouses().size()));
        while (dest.getIntersectionForHouse() == startIntersection) {
            // Calculate new destination if its the same as the starting point
            dest = sim.getHouses().get(sim.getRandom().nextInt(sim.getHouses().size()));
        }
        Car car = new Car(startIntersection, dest, time);
        System.out.printf("[%.3f] Spawned %s from %s -> dest %s\n", time, car, startIntersection.getId(), dest);
        double travel = car.getTimeToTravel();
        sim.schedule(new DepartEvent(time + travel, car));

        // schedule next arrival from this house with exponential-ish interval:
        double interArrival = 0.2 + sim.getRandom().nextDouble() * 0.8; // random 0.2..1.0 hours
        sim.schedule(new ArriveEvent(time + interArrival, house));
    }
}
