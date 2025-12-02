import java.util.*;

public class Simulation {
    private int daycount;
    // Simulation fields
    private final PriorityQueue<Event> queue = new PriorityQueue<>();
    private final Random rnd;
    private List<Road> allRoads;
    private List<House> allHouses;
    private List<Intersection> allIntersections;
    private double t;
    private double endTime;

    // Graph + routing tables
    private List<List<Edge>> graph;
    private double[][] distanceMatrix;
    private int[][] nextHop;

    // Report metrics
    private int amountOfAccidents;
    private int amountOfCompletedDrives;
    private double timeOverPredicted;
    private int replannedCars;

    public Simulation(List<Road> allRoads, List<House> allHouses,
            List<Intersection> allIntersections, Long seed) {
        this.daycount = 0;
        this.allRoads = allRoads;
        this.allHouses = allHouses;
        this.allIntersections = allIntersections;
        this.rnd = new Random(seed);
        this.t = 0.0;

        buildGraph();
        computeAllPairsShortestPaths();
    }

    public void updateVisualOutput() {
        System.out.print("\033[H\033[2J");
        System.out.flush();

        System.out.println("--- SELF-ADAPTIVE TRAFFIC SIMULATOR ---");
        printTrafficMapSimple();

        int n = allRoads.size();

        // Clear screen

        // Column headers
        System.out.printf("%-10s %-10s %-15s %-25s %-12s%n",
                "RoadID", "length(m)", "CarsOnRoad", "Base -> Actual Limit(km/h)", "Status");

        // Separator
        System.out.println("----------------------------------------------------------------------");

        // Rows
        for (Road r : allRoads) {
            String status = r.getStatus() ? "Open" : "Closed";

            System.out.printf("%-10s %-10s %-15d %-25s %-12s%n",
                    r.getId(),
                    r.getLength(),
                    r.getCarsOnRoad().size(),
                    r.getBaseSpeedLimit() + " -> " + r.getCurrentSpeedLimit(),
                    status);
        }
        System.out.println("Current Time: " + String.format("%.2f", t) + " of " + String.format("%.2f", this.endTime));
        System.out.println("Amount of traffic accidents: " + this.amountOfAccidents);
        System.out.println("Amount of cars completed route: " + this.amountOfCompletedDrives);
        System.out.println("Amount of cars that had to be replanned: " + this.replannedCars);
        double averageTimeOverPredicted = this.timeOverPredicted / this.amountOfCompletedDrives;
        System.out.println("Average route metric over predicted metric due to accidents and congestion: "
                + ((averageTimeOverPredicted / 3600) * 60 * 1000000));
    }

    public void printTrafficMapSimple() {
        int width = 40;
        int height = 12;
        char[][] grid = new char[height][width];

        // Fill grid with spaces
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                grid[y][x] = ' ';

        // Intersection positions (hardcoded for layout)
        Map<Intersection, int[]> positions = Map.of(
                allIntersections.get(0), new int[] { 12, 2 },
                allIntersections.get(1), new int[] { 28, 2 },
                allIntersections.get(2), new int[] { 12, 8 },
                allIntersections.get(3), new int[] { 28, 8 },
                allIntersections.get(4), new int[] { 0, 2 },
                allIntersections.get(5), new int[] { 0, 8 });

        // Draw intersections
        for (Intersection inter : allIntersections) {
            int[] pos = positions.get(inter);
            int x = pos[0];
            int y = pos[1];

            String interLabel = "i" + inter.getId(); // i0, i1, etc.
            for (int i = 0; i < interLabel.length() && x + i < width; i++)
                grid[y][x + i] = interLabel.charAt(i);
        }

        // Draw roads
        for (Road road : allRoads) {
            Intersection a = road.getIntersections().get(0);
            Intersection b = road.getIntersections().get(1);
            int[] p1 = positions.get(a);
            int[] p2 = positions.get(b);

            String roadLabel = "r" + road.getId() + (road.getStatus() ? "o" : "X"); // e.g., r4O
            // Horizontal road
            if (p1[1] == p2[1]) {
                int y = p1[1];
                for (int x = Math.min(p1[0], p2[0]) + 2; x < Math.max(p1[0], p2[0]); x++)
                    grid[y][x] = '-';
                int labelX = (Math.min(p1[0], p2[0]) + Math.max(p1[0], p2[0])) / 2;
                for (int i = 0; i < roadLabel.length() && labelX + i < width; i++)
                    grid[y][labelX + i] = roadLabel.charAt(i);
            }
            // Vertical road
            else if (p1[0] == p2[0]) {
                int x = p1[0];
                for (int y = Math.min(p1[1], p2[1]) + 1; y < Math.max(p1[1], p2[1]); y++)
                    grid[y][x] = '|';
                int labelY = (Math.min(p1[1], p2[1]) + Math.max(p1[1], p2[1])) / 2;
                for (int i = 0; i < roadLabel.length() && x + i < width; i++)
                    grid[labelY][x + i] = roadLabel.charAt(i);
            }
        }

        // Print the grid
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++)
                System.out.print(grid[y][x]);
            System.out.println();
        }
    }

    public static String formatTime(double hours) {
        int h = (int) hours; // whole hours
        int m = (int) Math.round((hours - h) * 60); // minutes

        if (m == 60) { // handle rounding edge case
            h++;
            m = 0;
        }

        return String.format("%02d:%02d", h, m);
    }

    private String buildIntersectionVisual(int num) {
        Intersection i = allIntersections.get(num);
        Integer id = i.getId();
        String idString = id.toString();
        int lengthOfId = idString.length() + 5;
        String topBotString = "";
        for (int j = 0; j < lengthOfId; j++) {
            topBotString += "*";
        }
        topBotString += "\n";
        String infoRow = "* i" + idString + " *\n";
        String intersectionBox = topBotString + infoRow + topBotString;
        return intersectionBox;
    }

    private String buildRoadVisual(Road r) {
        Integer id = r.getId();
        String idString = id.toString();
        return idString;
    }

    public void buildGraph() {
        int n = allIntersections.size();
        graph = new ArrayList<>();

        for (int i = 0; i < n; i++)
            graph.add(new ArrayList<>());

        // System.out.println("Road count: " + allRoads.size());
        for (Road r : allRoads) {
            // System.out.println("Building graph for road " + r.getId() + ". With
            // intersections "
            // + r.getIntersections().get(0).getId() + " and " +
            // r.getIntersections().get(1).getId());
            int u = r.getIntersections().get(0).getId();
            int v = r.getIntersections().get(1).getId();
            double w;
            if (r.getStatus()) {
                w = r.getTimeToTravel();
            } else {
                w = Double.POSITIVE_INFINITY; // closed → cannot be used
            }

            graph.get(u).add(new Edge(v, w));
            graph.get(v).add(new Edge(u, w));

        }

        // System.out.println("Graph built with " + n + " nodes.");
    }

    // Running diskstra form all intersections
    public void computeAllPairsShortestPaths() {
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

        // System.out.println("APSP table computed using repeated Dijkstra.");
    }

    public void recomputeAllPaths() {
        // System.out.println("Recomputing APSP because network changed...");
        computeAllPairsShortestPaths(); // your existing Dijkstra APSP

        // For every car in the system, rebuild its planned route
        for (Road r : allRoads) {
            for (Car c : new ArrayList<>(r.getCarsOnRoad())) { // you need getCarsOnRoad()

                replanCar(c);
            }
        }
    }

    public void replanCar(Car car) {

        int from = car.getCurrentIntersection().getId();
        int to = car.getDestination().getIntersectionForHouse().getId();

        List<Integer> path = getPath(from, to);

        // Convert integer nodes → real roads
        List<Road> edges = new ArrayList<>();
        List<Intersection> nodes = getAllIntersections();

        for (int i = 0; i < path.size() - 1; i++) {
            Intersection a = nodes.get(path.get(i));
            Intersection b = nodes.get(path.get(i + 1));
            for (Road r : a.getRoadsForIntersection()) {
                if (b.getRoadsForIntersection().contains(r)) {
                    edges.add(r);
                    break;
                }
            }
        }

        if (!edges.isEmpty()) {
            car.setPlannedRoute(edges, false);
            this.replannedCars += 1;
            // System.out.printf("Replanned car %s route: %s → %s (new length %d)\n",
            // car.getId(), from, to, edges.size());
        } else {
            // System.out.printf("WARNING: Car %s cannot find ANY path! Road network may be
            // disconnected.\n",
            // car.getId());
        }
    }

    public boolean canUseRoad(Road r, Car car) {
        // If the road is open normally → allowed
        if (r.getStatus())
            return true;

        // If the road is closed BUT this car is already on it → allow
        if (car.getCurrentRoad() == r)
            return true;

        // Otherwise the road is closed → cannot use it
        return false;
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

    public void run(double endTime, long delayMillis) {
        while (!queue.isEmpty()) {
            Event e = queue.poll();
            if (e.time > endTime)
                break;
            t = e.time;
            e.execute(this);

            // slow down for visualization
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        // System.out.printf("Simulation ended at t=%.3f (end requested %.3f)%n", t,
        // endTime);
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

    public void addAccident() {
        this.amountOfAccidents += 1;
    }

    public void addCompletedDrive() {
        this.amountOfCompletedDrives += 1;
    }

    public void addTimeOverPredicted(double time) {
        this.timeOverPredicted += time;
    }

    public int getDay() {
        return this.daycount;
    }

    public void newDay() {
        this.daycount += 1;
    }

    public void setEndTime(double t) {
        this.endTime = t;
    }

}
