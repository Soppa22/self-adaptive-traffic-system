# Self-Adaptive Traffic Simulator

A terminal-based traffic simulation written in Java that demonstrates a **self-adaptive system** built around the MAPE-K loop (Monitor, Analyze, Plan, Execute over shared Knowledge). Cars travel across a small city road network while the system reacts at runtime to congestion and random traffic accidents by adjusting speed limits and rerouting vehicles.

```
--- SELF-ADAPTIVE TRAFFIC SIMULATOR ---

i4----r2o---i0------r0o-----i1
|           |               |
r5o         r3o             r4o
|           |               |
i5----r1o---i2------r6o-----i3

RoadID     length(m)  CarsOnRoad      Base -> Actual Limit(km/h) Status
----------------------------------------------------------------------
0          3000       23              100 -> 70                 Open
1          700        8               40 -> 30                  Open
...
Current Time: 0,81 of 2,00
Amount of traffic accidents: 2
Amount of cars completed route: 949
Amount of cars that had to be replanned: 192
```

## Features

- **Discrete-event simulation**: a priority-queue based next-event engine drives car arrivals, road departures and accidents.
- **Shortest-path routing**: all-pairs shortest paths are computed with repeated Dijkstra, using travel time as the edge weight.
- **Congestion adaptation**: each road lowers its effective speed limit as more cars enter it and restores it as traffic clears.
- **Accident handling**: accidents randomly close roads for a period of time. The routing tables are rebuilt and affected cars are replanned around the closure, then replanned again once the road reopens.
- **Live terminal view**: an ASCII map plus a table of road status, car counts, speed limits and running metrics.
- **Metrics**: number of accidents, completed trips, replanned cars, and the average deviation between predicted and actual travel time.

## Getting Started

### Requirements

- Java 11 or newer (JDK)

### Run

```bash
javac *.java
```

```bash
java Main
```

Run the commands from the project root so the CSV files in `collections/` can be found. Choose `1` to simulate the next day or `q` to quit.

> **Tip:** Make the terminal window large enough to fit the whole output, and avoid scrolling while the simulation runs, since the view is redrawn continuously.

## Project Structure

| File | Purpose |
| --- | --- |
| `Main.java` | Entry point, menu, and setup of the city layout |
| `Simulation.java` | Event loop, routing (Dijkstra), replanning, metrics and terminal output |
| `Road.java`, `Intersection.java`, `House.java`, `Edge.java` | Road network model |
| `Car.java` | Vehicle with a planned route and predicted travel time |
| `Event.java` | Base class for scheduled events |
| `ArriveEvent.java`, `DepartEvent.java` | Car spawning and movement between roads |
| `AccidentEvent.java`, `AccidentEndEvent.java` | Road closures and reopenings |
| `collections/*.csv` | Road (name, speed limit, length) and destination data |

## How the Adaptation Works

| MAPE-K step | In this project |
| --- | --- |
| **Monitor** | Roads track the number of cars on them, cars record start, end and predicted times, and the simulation counts accidents and replans. |
| **Analyze** | Congestion thresholds (5, 10 and 20 cars) and road closures are detected as events occur. |
| **Plan** | Speed limits are lowered for congested roads, and new shortest paths are computed when the network changes. |
| **Execute** | Updated speed limits are applied to road travel times, and cars are assigned new routes. |
| **Knowledge** | The road graph, distance matrix and next-hop routing table. |

## Customization

- Edit `collections/road_collection.csv` to change road speed limits and lengths.
- The random seed and city layout are set in `initBasicCity()` in `Main.java`.
