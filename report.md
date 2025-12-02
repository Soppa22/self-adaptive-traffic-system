# Assignment 2 4DV504
## Jesper Wingren (jw223rn)

## Task 0
### All code files:
- collections/house_collection.csv
- collections/road_collection.csv
- AccidentEndEvent.java
- AccidentEvent.java
- ArriveEvent.java
- Car.java
- DepartEvent.java
- Edge.java
- Event.java
- House.java
- Intersection.java
- Main.java
- Road.java
- Simulation.java


### How to run the system
- Enter the folder using a terminal
- Run following commands
```shell
javac *.java
java Main
```
- Follow the instructions displayed in the terminal
- Make sure terminal window is big enough to see whole output, example below.
```
--- SELF-ADAPTIVE TRAFFIC SIMULATOR ---
                                        
                                        
i4----r2o---i0------r0o-----i1          
|           |               |           
|           |               |           
r5o         r3o             r4o         
|           |               |           
|           |               |           
i5----r1o---i2------r6o-----i3          
                                        
                                        
                                        
RoadID     length(m)  CarsOnRoad      Base -> Actual Limit(km/h) Status      
----------------------------------------------------------------------
0          3000       23              100 -> 70                 Open        
1          700        8               40 -> 30                  Open        
2          1000       11              60 -> 40                  Open        
3          300        3               30 -> 30                  Open        
4          2000       3               80 -> 80                  Open        
5          1250       3               55 -> 55                  Open        
6          800        12              35 -> 15                  Open        
Current Time: 0,81 of 2,00
Amount of traffic accidents: 2
Amount of cars completed route: 949
Amount of cars that had to be replanned: 192
Average route metric over predicted metric due to accidents and congestion: 14,1481
```

### Programming language
My choice of programming language was **java** due to my knowledge of the language and how i imagined solving the problem.

### Use of AI
I specifically used AI in the coding to create the Dijkstra function to get the shortest paths. Prompted the AI to create a Dijkstra function and then modified the necessary code. I also used AI to help me understand on how to setup a next event time simulation as i had forgot exactly how i was supposed to set that up.

## Task 1
### What does your system do?
My system creates a traffic simulation of a city with 6 intersections and 7 roads. Each intersection has a house connected to it which acts as destinations. The systems main component is the cars, these spawn at random intersections with a random house as destination. The cars then travels via the roads to its destination keeping track of time traveled. Using Dijkstras algorithm it gets the shortest path and stores the planned route. For the self-adaptive part the system changes the speed limit on roads depending on amount of cars.
| Cars on road | Speed change |
| ------------ | ------------ |
| ≥ 20         | −30 km/h     |
| ≥ 10         | −20 km/h     |
| ≥ 5          | −10 km/h     |

It uses these metrics but has a min speed of 10. The speed limit also changes dynamically up if the car amount has decreased.
The system also has traffic accidents that block of the roads. These accidents block the road for a random amount of time, it blocks new cars from going onto the road while it allows for cars currently on that road to leave. When these accidents happens all cars present in the system must recalculate their path without that road as a possibility. This means rerunning the Dijkstra algorithm. To also get some form of metric of the system we have a relative value displayed which displays that there are some delays in the system because of accidents and congestion(speed limit decrease). This compares the predicted time which uses the base speed and planned route to compute with the actual time it took. The value does not have a real value and should be used as 0 for no delays, positive value for delays and negativa values for no delays.


### Why is it a software-intensive system?
It is software intensive because it contains many interacting software components such as: 
- Simulation engine
- Event scheduler
- Car behavior model
- Road congestion model
- Accident generation & road closures
- Route planning module
- Visualization subsystem
The system also handles dynamic, time-dependent and complex states such as cars move, roads change speed, accidents occur, events are scheduled, routes replanned.
This requires internal computation and state management.
It is self-adaptive, models a real world technical system and uses algorithm that are software intensive.
### How did you model managed system?
The managed system in the simulator is the traffic network itself, roads, intersections, houses, cars, and their real-time interactions. I modeled this system as a discrete-event simulation where all state changes occur through scheduled events (ArriveEvent, DepartEvent, AccidentEvent).Below is a description of how the managed system is represented.
#### Structural model:
- **Road(Edge):**
Represents edges in the graph, contains **physical attributes** such as length (m), speed limit (km/h), base and actual travel times, status (open/closed due to accidents)
Contains **dynamic attributes** such as list of cars currently on the road, traffic-dependent speed adaptation and each road knows the intersections it connects.

- **Intersection(Node):**
Represents nodes in the system, stores references to connected roads, provides attachment points for houses.

- **House**
Represents a traffic destination, bound to a specific intersection.

- **Car**
Represents individual agents moving through the system.This stores:
- Current position (road + intersection)
- Planned route (list of roads)
- Start/end travel time
- Predicted travel time
- Dynamically replanned when accidents happen.

All these structural models creates a graph-based network, where intersections = nodes and roads = edges.

#### Dynamical model
The system is modeled as a Discrete-Event System (DES) with main event types
1. **ArriveEvent:**
Triggered at random interval to spawn a car. It selects a random start intersection selects a different random destination house, gets the shortest route via Dijkstra calculations made when initializing system/graph and schedules the first DepartEvent

2. **DepartEvent:** 
Triggered when a car finishes a road. It removes the car from the current road, moves it to the next road if it has one otherwise remove from system and schedules the next DepartEvent for that car if it has not reached its destination.

3. **AccidentEvent:**
Triggered at random intervals. It closes a road for some time and forces dynamic replanning of cars. It also schedules an EndAccidentEvent to reopen the road.

#### Self-Adaptive Features
Monitor:
- Car counts on each road
- Road closures due to accidents
- Travel times vs predicted times
- Congestion levels

Analyze:
- Congestion → lowers speed limits
- Road closed → detect invalid route
- Travel-time deviation → collect statistics

Plan:
- Replan route when a road is closed
- Adjust travel time due to congestion
- Decide when to reopen roads after accidents

Execute:
- Apply adjusted speed limits
- Update road status
- Move cars along new routes

### What is controllable?
1. Road Status (Open / Closed)
- Roads can be automatically closed when an accident occurs.
- Roads can be reopened after an accident clears.
- This is the key actuator your adaptation loop uses.

2. Dynamic Speed Limits on Each Road
- Each road continuously adjusts its speed limit based on congestion:
- More cars → lower speed
- Fewer cars → higher speed (up to base speed)
- These limits directly influence travel time and route choices.

3. Rerouting / Replanning Car Paths
- When a road is closed or congested, cars:
- Recompute their path
- Select new roads
- Avoid problematic areas

4. Car Spawn Rate (Arrival Frequency)
- Initial spawn distribution
- Inter-arrival timing per house
- Overall vehicle generation speed

5. Accident Frequency & Duration (Environmental)
- Initial accident rate
- Rate of accidents
- How long the road stays blocked


## Task 2
1. Traffic Demand (Workload)
- The number of cars entering the system and their destinations are not controllable.
- Workload fluctuates over time, causing congestion that the system must react to.

2. Road Accidents and Failures
- Road accidents occur randomly and durations differ, we can have some control but in the end its all random.
- The system cannot prevent these events, it can only react by rerouting cars.
- A closed road changes travel times and load distribution dynamically.


3. Road Network Topology (Static Environment)
- The physical layout of intersections and roads is fixed and cannot be changed automatically by the managed system.
- Travel distances and maximum speed limits are determined by topology.

4. Performance Variability
- Road congestion reduces the effective speed limit, causing variable travel times.
- These changes occur due to workload, not because the system chooses them.

5. External Time Flow
- The system reacts to simulated time, but it cannot change the passing of time.
- Event timing is based on the environment and the simulation clock.

## Task 3
### Goal 1 — Keep Average Travel Time Close to Predicted Travel Time

**Non-functional objective:**
Ensure that the real travel time of vehicles does not significantly exceed the predicted (ideal) travel time.

**Rationale:**
The system dynamically adjusts road speeds based on congestion and road closures caused by accidents. These adaptations aim to minimize delays and keep real travel times close to the expected values. Using Dijkstra to get the shortest path between current position and destination.

**Metrics:**
- Maintain average (actual − predicted) travel time difference to as low as possible.
- The system continuously tracks and updates this difference for each completed trip.

**Why this matters:**
A small deviation indicates that the system reacts correctly to congestion and accidents by replanning routes or reducing speed limits to stabilize flow.

### Goal 2 — Mitigate Road Congestion (Prevent Severe Slowdowns)
**Non-functional objective:**  
Reduce the impact of high traffic volumes on road performance by dynamically adjusting speed limits and rerouting cars when necessary.

**Rationale:**  
The system monitors the number of cars on each road and decreases speed limits as congestion increases (thresholds at 5, 10, 20 cars). While roads may still temporarily exceed these numbers, reducing speed limits slows down traffic propagation.

**Metric:**  
- Track the number of cars per road and adjust speed limits dynamically.  
- Replan car routes when roads become closed.
- The system does **not enforce a hard maximum** but aims to keep traffic flowing smoothly.  

**Why this matters:**  
By adapting road speeds and rerouting cars, the system maintains overall throughput and reduces the chance of severe congestion or gridlock, even if individual roads occasionally exceed ideal car counts.

### Goal conflicts
Goal 1 and Goal 2 can conflict, because slowing down roads to reduce congestion may slightly increase travel time.

## Task 4 (M)

## Task 5 (A)

## Task 6 (P)

## Task 7 (E)

## Task 8 (K)