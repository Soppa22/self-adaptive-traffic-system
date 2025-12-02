import java.util.ArrayList;

class AccidentEvent extends Event {
    private final Road road;
    private final double duration;

    public AccidentEvent(double time, Road road, double duration) {
        super(time);
        this.road = road;
        this.duration = duration;
    }

    @Override
    public void execute(Simulation sim) {
        sim.updateVisualOutput();
        if (road.getStatus()) {
            sim.addAccident();
            road.setStatus(false);
            sim.buildGraph();
            sim.computeAllPairsShortestPaths();

            // System.out.printf("[%.3f] Accident on %s! Blocking for %.3f hours\n", time,
            // road.getName(), duration);
            // Recompute paths for all cars NOT currently on this road
            for (Road r : sim.getRoads()) {
                for (Car c : new ArrayList<>(r.getCarsOnRoad())) {
                    if (c.getCurrentRoad() != road) {
                        sim.replanCar(c);
                    }
                }
            }
            // schedule end of accident
            sim.schedule(new AccidentEndEvent(time + duration, road));
            // System.out.println("Ending accident on road " + road.getId() + " at time " +
            // (time + duration));
        }
        // schedule a future random accident somewhere else
        double nextAccidentDelay = 0.1 + sim.getRandom().nextDouble() * 0.3; // 0.5 to 1.0 hours
        Road r = sim.getRoads().get(sim.getRandom().nextInt(sim.getRoads().size()));
        double dur = 0.1 + sim.getRandom().nextDouble() * 0.3; // 0.1 to 1.0 hours
        sim.schedule(new AccidentEvent(time + nextAccidentDelay, r, dur));
    }

}