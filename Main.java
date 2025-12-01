// Monitoring and react
// Traffic accidents close roads meaning no more cars can arrive to that

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {

    // Store all times (predicted vs actual to get a system analysation)
    // Possibility to add new roads that come to the city?
    public static void main(String[] args) {
        boolean systemRunning = true;
        Scanner scanner = new Scanner(System.in);

        // Set a time to simulate the system usign command line then choose what to do
        System.out.println("Welcome to the city simulator");

        // Setup system roads/intersections
        Simulation simulation = initBasicCity();

        while (systemRunning) {
            boolean closeProgram = choice(scanner, simulation);
            systemRunning = !closeProgram;
        }

        scanner.close();
        // report how the system worked with average times and things
    }

    private static boolean choice(Scanner scanner, Simulation simulation) {
        // Add a day counter
        System.out.println("--- New Day ---");
        System.out.println("1. Continue simulation (24 hours)");
        System.out.println("2. Add new road");
        System.out.println("3. Add new intersection");
        System.out.println("4. Add new house");
        System.out.println("q. Close simulation");
        System.out.print("Please make a choice: ");
        String input = scanner.nextLine();
        switch (input) {
            // 1. Go 24 hours forward
            case "1":
                simulate24Hours(simulation);
                return false;
            // 2. Add new road
            case "2":
                addRoad();
                return false;
            // 3. Add intersection
            case "3":
                addIntersection();
                return false;
            // 4. Add new house
            case "4":
                addHouse();
                return false;
            // 5. Exit program
            case "q":
                // TODO Add reporting here into a document
                System.out.println("Closing simulation");
                return true;

            default:
                System.out.println("Incorrect input!");
                boolean c = choice(scanner, simulation);
                return c;
        }

    }

    // Simulate 24 hours forward
    // Initialize mainloop next event time simulation
    // When a car reaches an intersection then choose which road
    // Setup traffic accidents that randomly happen
    private static void simulate24Hours(Simulation sim) {
        double now = sim.getT(); // should be 0
        Random rnd = sim.getRandom();

        // Schedule initial arrivals for each house
        for (House h : sim.getHouses()) {
            double first = now + rnd.nextDouble() * 0.5; // within first 0.5 hours
            sim.schedule(new ArriveEvent(first, h));
        }

        // Seed first accident
        Road r = sim.getRoads().get(rnd.nextInt(sim.getRoads().size()));
        sim.schedule(new AccidentEvent(now + 0.1 + rnd.nextDouble() * 1.0, r, 0.2 +
                rnd.nextDouble() * 0.8));

        // Run for 24 hours
        // TODO Change this value to make the sim more readable
        sim.run(24.0, 0);
    }

    private static void addRoad() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addRoad'");
    }

    private static void addIntersection() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addIntersection'");
    }

    private static void addHouse() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addHouse'");
    }

    private static Simulation initBasicCity() {
        System.out.println("-- Initializing basic city layout --");
        // Initializing lists for storing
        List<Road> allRoads;
        List<House> allHouses;
        List<Intersection> allIntersections = new ArrayList<>();
        Long seed = (long) 1234566.231231;

        System.out.println("-- Loading all houses and roads from csv files --");
        allRoads = setRoads();
        allHouses = setHouses();
        System.out.println("Loaded houses and roads succesfully");

        // Setting up following layout
        final String cityLayout = "" +
                " i4 --r2-- i0 --r0-- i1\n" +
                " |r5       |r3       |r4\n" +
                " i5 --r1-- i2 --r6-- i3\n";

        System.out.println("-- Creating following layout for city --");
        System.out.println(cityLayout);

        Intersection intersection0 = new Intersection(0);
        intersection0.addRoadEast(allRoads.get(0));
        intersection0.addRoadWest(allRoads.get(2));
        intersection0.addRoadSouth(allRoads.get(3));
        allIntersections.add(intersection0);
        allRoads.get(0).addIntersectionToRoad(intersection0);
        allRoads.get(2).addIntersectionToRoad(intersection0);
        allRoads.get(3).addIntersectionToRoad(intersection0);

        Intersection intersection1 = new Intersection(1);
        intersection1.addRoadWest(allRoads.get(0));
        intersection1.addRoadSouth(allRoads.get(4));
        allIntersections.add(intersection1);
        allRoads.get(0).addIntersectionToRoad(intersection1);
        allRoads.get(4).addIntersectionToRoad(intersection1);

        Intersection intersection2 = new Intersection(2);
        intersection2.addRoadNorth(allRoads.get(3));
        intersection2.addRoadEast(allRoads.get(6));
        intersection2.addRoadWest(allRoads.get(1));
        allIntersections.add(intersection2);
        allRoads.get(3).addIntersectionToRoad(intersection2);
        allRoads.get(6).addIntersectionToRoad(intersection2);
        allRoads.get(1).addIntersectionToRoad(intersection2);

        Intersection intersection3 = new Intersection(3);
        intersection3.addRoadNorth(allRoads.get(4));
        intersection3.addRoadWest(allRoads.get(6));
        allIntersections.add(intersection3);
        allRoads.get(4).addIntersectionToRoad(intersection3);
        allRoads.get(6).addIntersectionToRoad(intersection3);

        Intersection intersection4 = new Intersection(4);
        intersection4.addRoadSouth(allRoads.get(5));
        intersection4.addRoadEast(allRoads.get(2));
        allIntersections.add(intersection4);
        allRoads.get(5).addIntersectionToRoad(intersection4);
        allRoads.get(2).addIntersectionToRoad(intersection4);

        Intersection intersection5 = new Intersection(5);
        intersection5.addRoadNorth(allRoads.get(5));
        intersection5.addRoadEast(allRoads.get(1));
        allIntersections.add(intersection5);
        allRoads.get(5).addIntersectionToRoad(intersection5);
        allRoads.get(1).addIntersectionToRoad(intersection5);

        System.out.println("Layout succesfully created");

        System.out.println("-- Assigning roads to houses --");
        for (int i = 0; i < 6; i++) {
            House h = allHouses.get(i);
            h.addIntersectionToHouse(allIntersections.get(i));
        }
        System.out.println("Assigned house to intersection!");

        Simulation simulation = new Simulation(allRoads, allHouses, allIntersections, seed);
        System.out.println("Succesfully initiated basic city layout");
        return simulation;
    }

    private static List<Road> setRoads() {
        List<Road> allRoads = new ArrayList<>();
        try {
            List<String> lines = java.nio.file.Files
                    .readAllLines(java.nio.file.Paths.get("collections/road_collection.csv"));
            int i = 0;
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || i == 0) {
                    i++;
                    continue;
                }
                String[] parts = line.split(",");
                String name = parts[1].trim();
                int speed = Integer.parseInt(parts[2].trim());
                int length = Integer.parseInt(parts[3].trim());
                Road r = new Road(i - 1, name, speed, length);
                allRoads.add(r);
                i++;
            }
            return allRoads;
        } catch (Exception e) {
            System.err.println("Error when parsing basic roads: " + e);
            return null;
        }
    }

    private static List<House> setHouses() {
        List<House> allHouses = new ArrayList<>();
        try {
            List<String> lines = java.nio.file.Files
                    .readAllLines(java.nio.file.Paths.get("collections/house_collection.csv"));
            int i = 0;
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || i == 0) {
                    i++;
                    continue;
                }
                String[] parts = line.split(",");
                String name = parts[1].trim();
                House h = new House(i - 1, name);
                allHouses.add(h);
                i++;
            }
            return allHouses;
        } catch (Exception e) {
            System.err.println("Error when parsing basic houses: " + e);
            return null;
        }
    }
}