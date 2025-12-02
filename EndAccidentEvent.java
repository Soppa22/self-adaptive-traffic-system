class AccidentEndEvent extends Event {
    private final Road road;

    public AccidentEndEvent(double time, Road road) {
        super(time);
        this.road = road;
    }

    @Override
    public void execute(Simulation sim) {
        if (!road.getStatus()) {
            sim.updateVisualOutput();
            // Update all paths again for all cars
            // System.out.printf("[%.3f] Accident cleared on %s\n", time, road.getName());

            // Recompute graph + replan ALL cars again
            road.setStatus(true);
            sim.buildGraph(); // ADD THIS
            sim.computeAllPairsShortestPaths();
            sim.recomputeAllPaths(); // you already have this

        }
    }
}