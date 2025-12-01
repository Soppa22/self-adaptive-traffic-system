import java.util.*;

public class Simulation {

    // Simulation fields
    private final PriorityQueue<Event> queue = new PriorityQueue<>();
    private final Random rnd;
    private List<Road> allRoads;
    private List<House> allHouses;
    private List<Intersection> allIntersections;
    private double t;

    // Graph + routing tables
    private List<List<Edge>> graph;
    private double[][] distanceMatrix;
    private int[][] nextHop;

    public Simulation(List<Road> allRoads, List<House> allHouses,
            List<Intersection> allIntersections, Long seed) {

        this.allRoads = allRoads;
        this.allHouses = allHouses;
        this.allIntersections = allIntersections;
        this.rnd = new Random(seed);
        this.t = 0.0;

        buildGraph();
        computeAllPairsShortestPaths();
    }

    private void buildGraph() {
        int n = allIntersections.size();
        graph = new ArrayList<>();

        for (int i = 0; i < n; i++)
            graph.add(new ArrayList<>());

        System.out.println("Road count: " + allRoads.size());
        for (Road r : allRoads) {
            System.out.println("Building graph for road " + r.getId() + ". With intersections "
                    + r.getIntersections().get(0).getId() + " and " + r.getIntersections().get(1).getId());
            int u = r.getIntersections().get(0).getId();
            int v = r.getIntersections().get(1).getId();
            double w = r.getTimeToTravel();

            graph.get(u).add(new Edge(v, w));
            graph.get(v).add(new Edge(u, w));
        }

        System.out.println("Graph built with " + n + " nodes.");
    }

    // Running diskstra form all intersections
    private void computeAllPairsShortestPaths() {
        int n = graph.size();

        distanceMatrix = new double[n][n];
        nextHop = new int[n][n];

        for (int i = 0; i < n; i++) {
            Arrays.fill(distanceMatrix[i], Double.POSITIVE_INFINITY);
            Arrays.fill(nextHop[i], -1);
        }

        // Run Dijkstra for each node
        for (int start = 0; start < n; start++) {
            dijkstra(start, distanceMatrix[start], nextHop[start]);
        }

        System.out.println("APSP table computed using repeated Dijkstra.");
    }

    private void dijkstra(int start, double[] distRow, int[] nextRow) {
        int n = graph.size();
        boolean[] visited = new boolean[n];

        distRow[start] = 0.0;

        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));

        pq.add(new double[] { start, 0.0 });

        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            int node = (int) cur[0];

            if (visited[node])
                continue;
            visited[node] = true;

            for (Edge e : graph.get(node)) {
                double newDist = distRow[node] + e.weight;

                if (newDist < distRow[e.to]) {
                    distRow[e.to] = newDist;
                    pq.add(new double[] { e.to, newDist });

                    // Set routing table entry
                    if (node == start)
                        nextRow[e.to] = e.to; // first hop
                    else
                        nextRow[e.to] = nextRow[node];
                }
            }
        }
    }

    // Distance only
    public double getDistance(int from, int to) {
        return distanceMatrix[from][to];
    }

    // Full path as list of IDs
    public List<Integer> getPath(int from, int to) {
        List<Integer> path = new ArrayList<>();
        if (nextHop[from][to] == -1)
            return path;

        int current = from;
        while (current != to) {
            path.add(current);
            current = nextHop[current][to];
        }
        path.add(to);
        return path;
    }

    // Simulation engine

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
        System.out.printf("Simulation ended at t=%.3f (end requested %.3f)%n", t, endTime);
    }

    // Getters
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
}
