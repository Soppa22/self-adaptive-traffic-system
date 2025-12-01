import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

public class Simulation {
    private final PriorityQueue<Event> queue = new PriorityQueue<>();
    private final Random rnd;
    private List<Road> allRoads;
    private List<House> allHouses;
    private List<Intersection> allIntersections;
    private double t;
    private List<List<Edge>> graph; // adjacency list for Dijkstra

    public Simulation(List<Road> allRoads, List<House> allHouses, List<Intersection> allIntersections, Long seed) {
        this.allRoads = allRoads;
        this.allHouses = allHouses;
        this.allIntersections = allIntersections;
        t = 0.0;
        this.rnd = new Random(seed);
        buildGraph();
    }

    public double[] shortestPathFrom(int start) {
        int n = graph.size();
        double[] dist = new double[n];
        boolean[] visited = new boolean[n];

        java.util.Arrays.fill(dist, Double.POSITIVE_INFINITY);
        dist[start] = 0.0;

        java.util.PriorityQueue<int[]> pq = new java.util.PriorityQueue<>(
                java.util.Comparator.comparingDouble(a -> a[1]));
        pq.add(new int[] { start, 0 });

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int node = cur[0];

            if (visited[node])
                continue;
            visited[node] = true;

            for (Edge e : graph.get(node)) {
                double newDist = dist[node] + e.weight;
                if (newDist < dist[e.to]) {
                    dist[e.to] = newDist;
                    pq.add(new int[] { e.to, (int) newDist });
                }
            }
        }
        return dist;
    }

    private void buildGraph() {
        int n = allIntersections.size();
        graph = new java.util.ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new java.util.ArrayList<>());
        }

        // Convert each road into graph edges
        for (Road r : allRoads) {

            Intersection a = r.getFromIntersection();
            Intersection b = r.getToIntersection();

            int u = a.getId(); // must be 0...N-1
            int v = b.getId();
            double w = r.getTimeToTravel(); // distance or travel-time weight

            // Add edges to adjacency list
            graph.get(u).add(new Edge(v, w));
            graph.get(v).add(new Edge(u, w)); // assuming undirected
        }
    }

    public void schedule(Event e) {
        queue.add(e);
    }

    public void run(double endTime) {
        while (!queue.isEmpty()) {
            Event e = queue.poll();
            if (e.time > endTime)
                break;
            t = e.time;
            e.execute(this);
        }
        System.out.printf("Simulation ended at t=%.3f (end requested %.3f)", t, endTime);
    }

    // Getters and setters

    public Random getRandom() {
        return rnd;
    }

    public List<Road> getRoads() {
        return allRoads;
    }

    public List<House> getHouses() {
        return allHouses;
    }

    public List<Intersection> getAllIntersections() {
        return allIntersections;
    }

    public double getT() {
        return t;
    }

    public void addRoad(Road r) {
        allRoads.add(r);
    }

    public void addHouse(House h) {
        allHouses.add(h);
    }

    public void addIntersection(Intersection i) {
        allIntersections.add(i);
    }

}
