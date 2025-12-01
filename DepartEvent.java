public class DepartEvent extends Event {
    private final Car car;

    public DepartEvent(double time, Car car) {
        super(time);
        this.car = car;
    }

    @Override
    public void execute(Simulation sim) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

}
