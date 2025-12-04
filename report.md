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

## Task 4 — Monitoring Design (M of MAPE-K)

The system continuously observes internal state variables to support adaptation decisions.  
Monitoring is integrated directly into the core simulation objects and updated through the discrete-event cycle.

### What metrics are monitored?

**Road metrics**
- **Cars on each road**  
  Stored as a dynamic list inside every Road object.
- **Current speed limit**  
  Compared against the **base speed limit** to measure congestion degradation.
- **Road status**
  Boolean flag updated when accidents occur.

**Car metrics**
- **Predicted travel time**
- **Actual travel time** 

**Global simulation metrics**
- Total number of accidents
- Number of completed routes
- Number of replanned cars
- Average delay (actual − predicted) for all finished cars
- Current simulation time

These are stored and updated inside the Simulation class, which acts as a global monitoring hub.

### How is the system monitored?
Monitoring is implemented through object-oriented instrumentation inside the simulation model.

- **Road objects**  
  - car counts when `addCar()` or `removeCar()` is called,
  - speed limits through `updateSpeed()` when congestion thresholds change,
  - road status when an accident event triggers.

- **Car objects**  
  - start time,
  - end time,
  - predicted travel time,
  - accumulated delay.

- **Event system (DES)**  
  All monitoring updates occur only during four event types:
  - `ArriveEvent`
  - `DepartEvent`
  - `AccidentEvent`
  - `AccidentEndEvent`

  Each event explicitly calls the relevant update functions inside simulation components.  
  For example:
  - A `DepartEvent` collects actual travel time and detects if a car finished its route.
  - An `AccidentEvent` marks a road as closed and triggers global replanning of cars.

- **Simulation class**  
  Centralizes monitoring values, exposing methods like:
  - `addCompletedDrive()`
  - `addTimeOverPredicted()`
  - `updateVisualOutput()`
  - and internal counters for accidents, replanning, and performance metrics.


## Task 5 – Analysis (A of MAPE-K)

The Analysis phase evaluates the monitored data from Task 4 and determines **when** the system should adapt.  
In my simulator, the analysis stage is implemented implicitly inside the `Simulation`, `Road`, and `Event` classes, where monitored values are continuously checked against thresholds or problem conditions.


### What Conditions Indicate a Problem / Need for Adaptation?

The analysis identifies several conditions that signal congestion, performance degradation, or failure in the road network:

#### **1. Congestion Thresholds on Roads**
The system checks the number of cars on each road. Specific thresholds represent increasing congestion:

| Cars on Road | Condition | Meaning |
|--------------|-----------|---------|
| ≥ 5          | Mild congestion | Speed should reduce slightly |
| ≥ 10         | Medium congestion | Route planning may become suboptimal |
| ≥ 20         | Heavy congestion | Vehicles experience slowdowns and delays |

**How it works in code:**  
Each time a car enters or exits a road, the road calls `updateSpeed()`, which checks its own `carsOnRoad.size()` and computes a new speed limit.  
If congestion thresholds are crossed, the effective travel time increases, impacting scheduled `DepartEvent` timings.


#### **2. Road Closure Due to Accidents**
When an accident occurs:
- The road becomes **closed**.
- The Analysis logic detects that cars have routes containing that road.
- This automatically triggers a need to **replan every car's route**.

**How it works in code:**  
The `AccidentEvent` sets `road.isOpen = false`.  
Then it iterates through all cars and flags routes containing that road as invalid.  
This signals the `Simulation.replanCar()` method to compute a new Dijkstra path.


#### **3. Travel Time Deviation (Actual vs Predicted)**
Each car stores:
- **predicted travel time** (computed using base speed limits)
- **actual travel time** (computed by summing travel durations from events)

If the difference becomes significantly positive (delays), it indicates:
- congestion is too high,
- speed limits are being reduced too much,
- too many road closures are forcing inefficient routes.

The simulation aggregates these deviations globally:
- `totalTimeOverPredicted`
- `averageTimeDeviation`

These values help determine if adaptations are effective.


#### **4. Critical Traffic Volume Patterns**
Burst spawning or cluster arrivals may cause many cars to converge at the same intersections.  
Though not explicitly hard-coded as thresholds, the presence of:
- many simultaneous departures,
- long queues on the same few roads,
is detected through high `carsOnRoad` counts.  

This indirectly triggers speed reductions and route replanning.


###Why Do These Conditions Matter and Trigger Adaptation?

#### **1. Congestion threatens system throughput**
If roads consistently exceed congestion thresholds:
- travel time becomes unrealistic,
- event scheduling becomes overloaded,
- the network risks gridlock.

Adaptation reduces speed proportional to congestion, which:
- smooths flow,
- increases stability,
- prevents sudden traffic waves.


### **2. Accidents instantly invalidate entire planned routes**
Since a closed road is **not passable**, cars must adapt their route or the simulation becomes inconsistent.  
Replanning ensures:
- cars never try to enter closed roads,
- alternative routes are found,
- the system maintains correctness despite failures.


### **3. Travel-time deviation measures adaptation effectiveness**
If actual travel times consistently exceed predicted times, the system identifies:
- poor performance,
- overloaded routes,
- need for change in planning or speed calculation.

This deviation is used as feedback for the adaptation loop.


### **4. Event-driven analysis ensures real-time reaction**
Because the simulator uses a **discrete-event system**, analysis happens at:
- every car arrival,
- every car departure,
- every accident start,
- every accident end.

This ensures the system reacts at the exact moment a problem is detected, making adaptation responsive and efficient.



## Task 6 — Adaptation Strategies (Plan Phase of MAPE-K)

The system uses several adaptation strategies to maintain stable traffic flow, reduce delays, and react to accidents or congestion. Below, each strategy is described with its **Trigger**, **Rationale**, and **Expected Effect**. Together, they form the *Plan* phase of the MAPE-K loop.


1. **Dynamic Speed Limit Adjustment**
### **Trigger**
- A car enters or leaves a road.
- Road congestion crosses thresholds at **5**, **10**, or **20** cars.

### **Rationale**
Congestion reduces traffic efficiency. By lowering speed limits when car density increases, the system slows incoming traffic and reduces the chance of the road becoming overloaded. When congestion decreases, the system raises the speed limit again toward the base value.

### **Expected Effect**
- Prevents sudden overloads and stabilizes flow.
- Smooths out car distribution by making congested roads less attractive.
- Ensures more realistic travel times and system behavior.


2. **Route Replanning (Dijkstra Recompute)**
### **Trigger**
- A road is suddenly closed due to an accident.
- A car attempts to enter a closed road.
- A road becomes severely congested and speed becomes too slow.

### **Rationale**
A closed or highly congested road makes the original shortest path invalid or inefficient. Recomputing routes ensures that cars adapt to the new road network state rather than continuing on a bad or impossible path.

### **Expected Effect**
- Cars avoid blocked or severely slowed areas.
- Load is redistributed in the network.
- Reduces unnecessary waiting and ensures continued movement.


3. **Accident Handling Strategy**
### **Trigger**
- An accident event is generated at a random time.
- The selected road becomes **blocked** immediately.

### **Rationale**
Accidents are simulated failures in the environment. Once a road becomes unusable, all cars must adapt their plans. Existing cars on the road may keep traveling, but new cars cannot enter. A follow-up `AccidentEndEvent` is scheduled automatically.

### **Expected Effect**
- Cars are forced to replan using available roads.
- Traffic continues to flow using alternate routes.
- The system reacts quickly to unplanned failures.


4. **Global Performance Metric Tracking**
### **Trigger**
- A car completes its journey and reaches the destination.

### **Rationale**
The system tracks the difference between **predicted** travel time (ideal case) and **actual** travel time (delays caused by accidents or congestion). This metric allows the system to understand whether its adaptations are working.

Even though the system does not yet react *directly* to this metric, it is foundational for tuning adaptation rules.

### **Expected Effect**
- Provides feedback for future optimization.
- Confirms whether congestion control strategies are effective.
- Allows analysis of overall system health.




## Optional Task: Conflicting Goals and Resolution

### **Conflicting Goals**

#### Goal 1: *Keep average travel time close to predicted time.*
Demands:  
- Fast roads  
- Minimal detours  
- High throughput

#### Goal 2: *Mitigate congestion and prevent overload.*
Demands:
- Slow down congested roads  
- Reroute cars away from optimal path  
- Possibly increase total travel time

These two goals conflict:  
**Reducing speed to mitigate congestion can increase travel time**, while **keeping travel time low encourages leaving speed limits high**, which can cause gridlock.

---

### **How the System Resolves This Conflict**

#### **Utility-Based Approach (Implicit)**
The system implicitly uses a *priority hierarchy*:

1. **Safety and congestion control come first**  
   (speed limit reduction, accident management)

2. **Travel time minimization comes second**  
   (shortest-path routing)

The logic is:

- If a road is overloaded → reduce speed to prevent collapse  
- If a road is closed → replan route (do not wait for it to open)

#### **Resulting Compromise**
- Travel time increases slightly during congestion (expected).
- Overall throughput improves because cars keep moving.
- The system avoids network-wide collapse or standstill.

This resolves the conflict by **prioritizing long-term flow stability over short-term speed**.


## Task 7 — Adaptation Execution (E of MAPE-K)

This section explains **how the system applies the planned adaptations** at runtime.  
In this traffic simulation, all adaptations are executed through **discrete events** and state-changing methods inside the `Simulation`, `Road`, and `Car` classes.  
The system does not use threads; instead, every adaptation is triggered and executed inside the main event loop.


### **How Adaptation Execution Works**

#### 1. **Dynamic Speed Limit Adjustment**
When the analysis step decides that a road’s speed limit must increase or decrease based on congestion, the execution happens inside:
- `Road.updateSpeedLimit()`

**How it executes:**
- Called whenever a car enters or leaves a road.
- Calculates new speed based on congestion thresholds.
- Directly updates `actualSpeedLimit` for that road.
- This immediately affects scheduled travel times for all new DepartEvents.

**Effect in the simulation:**  
Cars scheduled for future travel will use the updated speed, influencing traffic flow without interrupting ongoing movement.


#### 2. **Replanning Car Routes (Rerouting After Accidents or Closures)**
If the analysis step detects that a planned road is closed or congested, execution happens through:
- `Simulation.replanCar(car)`

**How it executes:**
1. Marks the closed road as unavailable.
2. Calls Dijkstra again to compute a new path.
3. Updates the car’s route (list of roads).
4. Cancels the road that cannot be used.
5. Schedules the next `DepartEvent` based on the new plan.

**Effect:**  
Cars immediately switch to the new valid path on their next movement event.


#### 3. **Road Closure During Accident**
Accidents are executed inside:
- `AccidentEvent.execute()`

**How it executes:**
- Sets `road.setClosed(true)`.
- Prevents new cars from entering.
- Schedules `AccidentEndEvent` that will reopen the road.
- Triggers replanning for all affected cars via `sim.replanCar()`.

**Effect:**  
Road becomes unavailable, forcing global dynamic rerouting.


#### 4. **Reopening the Road After Accident**
The execution step for restoring a road is handled by:
- `AccidentEndEvent.execute()`

**How it executes:**
- Sets `road.setClosed(false)`
- Cars may again select it during route planning.
- Speed limits return to congestion-based control.

**Effect:**  
Traffic gradually redistributes back to normal paths.


#### 5. **Car Movement / Event Execution**
Movement is executed via:
- `DepartEvent.execute(sim)`

**How it executes:**
1. Removes the car from its current road.
2. Adds it to the next road.
3. Schedules the next `DepartEvent` based on the updated speed limit.
4. If at destination, computes metrics and removes the car.

**Effect:**  
Adaptations (speed changes, closures, rerouting) directly influence when the next event is scheduled.


### **Why Execution Works Well in a DES Model**

Because this model is a **discrete-event simulation**, the execution layer:
- Avoids multi-threading complexity  
- Ensures deterministic behavior  
- Makes adaptations happen exactly at the right moments  
- Naturally integrates MAPE-K output into event scheduling  

Every planned change (P) directly modifies:
- Road attributes  
- Car routes  
- Event timings  

And these modifications immediately affect future simulation steps.



## Task 8 — Knowledge Base (K of MAPE-K)

The Knowledge Base in my self-adaptive traffic simulation stores all persistent information, models, and rules that the system relies on for decision-making throughout the Monitor–Analyze–Plan–Execute loop. It acts as the central repository of static and dynamic knowledge used by the managing system.


### **1. What the Knowledge Base Contains**

#### **1. Static Models (Structural Knowledge)**
These models describe the fixed structure of the environment and do not change during simulation:

- **Road Network Topology (Graph Model):**
  - Intersections (nodes)
  - Roads (edges)
  - Houses attached to intersections
  - Road lengths, base speed limits, and connectivity

This is constructed during simulation initialization and reused for all route planning.

- **Dijkstra Precomputed Shortest-Path Data (Optional Caching):**
  - Some parts of the system cache routes or store previously computed shortest paths for faster replanning.


#### **2. Dynamic Models (Evolving Runtime Knowledge)**

These represent knowledge that changes as the simulation runs:

- **Congestion Levels Per Road**
  - Number of cars currently on each road
  - Updated whenever cars enter or leave a road

- **Actual Speed Limits (Adapted Values)**
  - Computed based on congestion thresholds:
    - ≥5 cars → −10 km/h
    - ≥10 cars → −20 km/h
    - ≥20 cars → −30 km/h  
  - Lower bounded by 10 km/h

- **Road Status (Open or Closed)**
  - Maintained during accidents
  - Used by Dijkstra to disable roads during replanning

- **Accident History**
  - Count of accidents
  - Duration of recent closures
  - Stored in Simulation for runtime analytics

- **Performance Metrics**
  - Actual vs predicted travel time differences
  - Accumulated global statistics
  - Number of cars rerouted due to adaptation
  

#### **3. Behavioral Knowledge / Rules**

The system also stores the *rules* that drive adaptation:

- **Speed Adaptation Rules**  
  Defined threshold-based congestion adaptation logic.

- **Replanning Rules**
  - Triggered when:
    - A road closes
    - A car’s remaining path includes a closed road
  - Dijkstra is run again to find a new shortest open path

- **Accident Handling Rules**
  - When accident occurs → road marked closed
  - When AccidentEndEvent fires → road reopened automatically

- **Simulation Event Rules**
  - How ArriveEvent, DepartEvent, AccidentEvent progress time and update state

These rules form the procedural part of the Knowledge Base.


#### **4. How the Knowledge Base Is Developed**

The Knowledge Base is embedded in the design of the system and emerges through:

##### **A. Code Structures**
- The **Simulation** class stores global counters and performance data.
- Each **Road** object stores congestion, speed, and status.
- Each **Car** object stores route plans, predicted times, and actual times.

##### **B. Event-Driven Updates**
The Knowledge Base evolves through the four core events:

- **ArriveEvent** generates new cars and initializes predicted travel times.
- **DepartEvent** updates congestion, recalculates speed limits, and detects destination completion.
- **AccidentEvent** updates road status and triggers global replanning.
- **AccidentEndEvent** clears closures and restores normal traffic conditions.

##### **C. Continuous Feedback Loop**
As the events update road states and car metrics, this updated runtime knowledge is fed into:

- Monitoring → Metrics collected
- Analysis → Congestion/accident patterns interpreted
- Planning → Speed changes, rerouting decisions
- Execution → Changes applied to cars and roads

Thus, the Knowledge Base constantly supports and evolves with the MAPE-K loop.


### **1. Why the Knowledge Base Matters**
The Knowledge Base:

- Enables accurate decision-making for adaptive behavior.
- Stores the contextual information needed for real-time reaction.
- Provides the model needed for shortest-path planning.
- Tracks history so global performance metrics can be computed.
- Allows the system to adapt to unpredictable events (accidents, congestion).

Without this shared knowledge, the system could not coordinate monitoring, planning, and execution in a meaningful or coherent way.


## References
https://www.hpi.uni-potsdam.de/giese/public/selfadapt/exemplars/model-problem-atrp/

