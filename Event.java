abstract class Event implements Comparable<Event> {
    final double time;

    public Event(double time) {
        this.time = time;
    }

    public abstract void execute(Simulation sim);

    @Override
    public int compareTo(Event e) {
        return Double.compare(this.time, e.time);
    }
}