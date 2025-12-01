class AccidentEndEvent extends Event {
    private final Road road;

    public AccidentEndEvent(double time, Road road) {
        super(time);
        this.road = road;
    }

    @Override
    public void execute(Simulation sim) {
        if (!road.getStatus()) {
            road.setStatus(true);
            // Update all paths again for all cars
            System.out.printf("[%.3f] Accident cleared on %s\n", time, road.getName());

            // Recompute graph + replan ALL cars again
            sim.recomputeAllPaths();
        }
    }
}