public class House {
    private int id;
    private String name;
    private Intersection intersection;

    public House(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addIntersectionToHouse(Intersection i) {
        this.intersection = i;
    }

    public String getName() {
        return this.name;
    }

    public Intersection getIntersectionForHouse() {
        return this.intersection;
    }

    public int getId() {
        return id;
    }

}
