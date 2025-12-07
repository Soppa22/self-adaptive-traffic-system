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
I specifically used AI in the coding to create the Dijkstra function to get the shortest paths. Prompted the AI to create a Dijkstra function in java and then modified the necessary code. I also used AI to help me understand on how to setup a next event time simulation as i had forgot exactly how i was supposed to set that up. Prompted the AI to implement the base classes for a Next-Event simulation.

## Task 1 Managed System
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

All these structural models creates a graph-based network, where intersections = nodes and roads = edges.

#### Dynamical model
The system is modeled as a Discrete-Event System (DES) with main event types
1. **ArriveEvent:**
Triggered at random interval to spawn a car. It selects a random start intersection selects a different random destination house, gets the shortest route via Dijkstra calculations made when initializing system/graph and schedules the first DepartEvent

2. **DepartEvent:** 
Triggered when a car finishes a road. It removes the car from the current road, moves it to the next road if it has one otherwise remove from system and schedules the next DepartEvent for that car if it has not reached its destination.

3. **AccidentEvent:**
Triggered at random intervals. It closes a road for some time and forces dynamic replanning of cars. It also schedules an AccidentEndEvent to reopen the road.

3. **AccidentEndEvent:**
Triggered when a accident is cleared up. Forces dynamic replanning of all cars in the system.

#### Self-Adaptive Features
Monitor:
- Car counts on each road
- Road closures due to accidents
- Travel times vs predicted times
- Congestion levels

Analyze:
- Congestion -> lowers speed limits
- Road closed -> detect invalid route
- Travel-time deviation -> collect statistics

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
- More cars -> lower speed
- Fewer cars -> higher speed (up to base speed)
- These limits directly influence travel time and route choices.

3. Rerouting / Replanning Car Paths
- When a road is closed or congested, cars:
- Recompute their path
- Select new roads
- Avoid problematic areas

4. Car Spawn Rate (Arrival Frequency)
- Initial spawn distribution
- Inter-arrival timing per arrival
- Overall vehicle generation speed

5. Accident Frequency & Duration (Environmental)
- Initial accident rate
- Rate of accidents
- How long the road stays blocked


## Task 2 Environment
1. Traffic Demand
- The exact number of cars entering the system and their destinations are not controllable.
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

## Task 3 Adaptation Goals
### Goal 1 — Keep Average Travel Time Close to Predicted Travel Time

**Non-functional objective:**
Ensure that the real travel time of vehicles does not significantly exceed the predicted travel time.

**Rationale:**
The system dynamically adjusts road speeds based on congestion and road closures caused by accidents. These adaptations aim to minimize delays and keep real travel times close to the expected values. Using Dijkstra to get the shortest path between current position and destination.

**Metrics:**
- Maintain average (actual − predicted) travel time difference to as low as possible.
- The system continuously tracks and updates this difference for each completed trip.

**Why this matters:**
A small deviation indicates that the system reacts correctly to congestion and accidents by replanning routes or reducing speed limits to stabilize flow.

### Goal 2 — Mitigate Road Congestion
**Non-functional objective:**  
Reduce the impact of high traffic volumes on road performance by dynamically adjusting speed limits.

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

The system continuously collects runtime data about traffic conditions, car behavior, and road performance. Monitoring happens internally in the simulation model and is updated only during discrete-event execution.


### What metrics do you monitor during the operation? 

#### Road-level metrics
- Number of cars on each road
- Congestion-adjusted speed limit
- Road status

#### Car-level metrics
- Predicted travel time
- Actual travel time

#### Global simulation metrics
- Total number of accidents
- Total completed routes
- Total replanned routes
- Aggregated delay: (actual − predicted) across all finished cars
- Current simulation time (from the event scheduler)


### How do you collect data (Instrumentation)?

Monitoring is built directly into the model components and triggered only through the four event types in the discrete-event simulation:

#### Road instrumentation
- addCar() and removeCar() update:
  - car count  
  - congestion level  
  - speed limit via updateSpeed()
- Accident events modify:
  - road status  
  - availability in the routing graph

#### Car instrumentation
Updated during events:
- At spawn (ArriveEvent): predicted travel time is computed.
- During movement (DepartEvent): car leaves a road and next road is scheduled.
- At completion (DepartEvent when path ends):  
  - actual travel time is recorded  
  - global delay metric is updated

#### Accident instrumentation
- AccidentEvent marks a road as closed and triggers global replanning.
- AccidentEndEvent reopens the road and restores normal routing.

#### Simulation class
Acts as the monitoring hub, maintaining:
- counters for accidents, completed cars, and replanning,
- aggregated delay,
- visual output,
- current simulation time.



## Task 5 – Analysis (A of MAPE-K)

The Analysis phase evaluates the monitored data from Task 4 and determines when the system should adapt.  
In my simulator, the analysis stage is implemented implicitly inside the Simulation, Road, and Event classes, where monitored values are continuously checked against thresholds or problem conditions.


### What Conditions Indicate a Problem / Need for Adaptation?

The analysis identifies several conditions that signal congestion, performance degradation, or failure in the road network:

#### Congestion Thresholds on Roads
The system checks the number of cars on each road. Specific thresholds represent increasing congestion:

| Cars on Road | Condition |
|--------------|-----------|
| ≥ 5          | Mild congestion |
| ≥ 10         | Medium congestion |
| ≥ 20         | Heavy congestion |

**How it works in code:**  
Each time a car enters or exits a road, the road calls updateSpeed(), which checks its own carsOnRoad.size() and computes a new speed limit.  
If congestion thresholds are crossed, the effective travel time increases or decreases, impacting scheduled DepartEvent timings.


#### Road Closure Due to Accidents
When an accident occurs:
- The road becomes **closed**.
- The Analysis logic detects that cars have routes containing that road.
- This automatically triggers a need to **replan every existent car route**.

How it works in code:
The AccidentEvent sets road.isOpen = false.  
Then it calls simulation.recomputeAllPaths method to compute a new Dijkstra path of all cars effectively replanning all cars.


#### Travel Time Deviation (Actual vs Predicted)
Each car stores:
- **predicted travel time**
- **actual travel time**

If the difference becomes significantly positive (delays), it indicates:
- congestion is too high,
- too many road closures are forcing inefficient routes.

The simulation aggregates these deviations globally:
- totalTimeOverPredicted
- averageTimeDeviation

These values help determine if adaptations are effective.


#### Critical Traffic Volume Patterns
Burst spawning or cluster arrivals may cause many cars to converge at the same intersections.  
Though not explicitly set as thresholds, the presence of:
- many simultaneous departures,
- long queues on the same few roads,
is detected through high carsOnRoad counts.  

This triggers speed reductions.


### Why Do These Matter and Trigger Adaptation?

#### Congestion threatens system throughput
If roads consistently exceed congestion thresholds:
- travel time becomes unrealistic,
- event scheduling becomes overloaded,
- the network risks gridlock.

Adaptation reduces speed proportional to congestion, which:
- smooths flow,
- increases stability,


### Accidents instantly invalidate entire planned routes
If a closed road appears cars must adapt their route or the simulation becomes inconsistent.  
Replanning ensures:
- cars never try to enter closed roads,
- alternative routes are found,
- the system maintains correctness despite failures.


### Travel-time deviation measures adaptation effectiveness
If actual travel times consistently exceed predicted times, the system identifies:
- poor performance,
- overloaded routes,
- need for change in planning or speed calculation.

This deviation is used as feedback for the adaptation loop.


### Event-driven analysis ensures real-time reaction
Because the simulator uses a **discrete-event system**, analysis happens at:
- every car arrival,
- every car departure,
- every accident start,
- every accident end.

This ensures the system reacts at the exact moment a problem is detected, making adaptation responsive and efficient.



## Task 6 — Adaptation Strategies (P of MAPE-K)

The system uses several adaptation strategies to maintain stable traffic flow, reduce delays, and react to accidents or congestion. Below, each strategy is described with its **Trigger**, **Rationale**, and **Expected Effect**. Together, they form the **P** phase of the MAPE-K loop.


### **Dynamic Speed Limit Adjustment**
### Trigger
- A car enters or leaves a road.
- Road congestion crosses thresholds at **5**, **10**, or **20** cars.

### Rationale
Congestion reduces traffic efficiency. By lowering speed limits when car density increases, the system slows incoming traffic and reduces the chance of the road becoming overloaded. When congestion decreases, the system raises the speed limit again toward the base value.

### Expected Effect
- Prevents sudden overloads and stabilizes flow.
- Ensures more realistic travel times and system behavior.


### **Accident Handling Strategy (Dijkstra Recompute)**
### Trigger
- An accident event is generated at a random time.
- The selected road becomes **closed** immediately.

### Rationale
Accidents are simulated failures in the environment. Once a road becomes unusable, all cars must adapt their plans. Existing cars on the road may keep traveling, but new cars cannot enter. A follow-up AccidentEndEvent is scheduled automatically.

### Expected Effect
- Cars are forced to replan using available roads.
- Traffic continues to flow using alternate routes.
- The system reacts quickly to unplanned failures.


### **Global Performance Metric Tracking**
### Trigger
- A car completes its journey and reaches the destination.

### Rationale
The system tracks the difference between **predicted** travel time (ideal case) and **actual** travel time (delays caused by accidents or congestion). This metric allows the system to understand whether its adaptations are working.


### Expected Effect
- Provides feedback for future optimization.
- Confirms whether congestion control strategies are effective.
- Allows analysis of overall system health.


## Optional Task: Conflicting Goals and Resolution

### **Conflicting Goals**

#### Goal 1: Keep average travel time close to predicted time
Demands:  
- Fast roads  
- Minimal detours  
- High throughput

#### Goal 2: Mitigate congestion and prevent overload.
Demands:
- Slow down congested roads  
- Possibly increase total travel time

These two goals conflict:  
**Reducing speed to mitigate congestion can increase travel time**, while **keeping travel time low encourages leaving speed limits high**, which can cause gridlock.


### **How the System Resolves This Conflict**

#### Utility-Based Approach
The system implicitly uses a **priority hierarchy**:

1. **Safety and congestion control come first**  
   (speed limit reduction, accident management)

2. **Travel time minimization comes second**  
   (shortest-path routing)

The systems logic was build as following:

- If a road is overloaded -> reduce speed to prevent collapse  
- If a road is closed -> replan route (do not wait for it to open)

#### Resulting Compromise
- Travel time increases slightly during congestion.
- Overall throughput improves because cars keep moving.
- The system avoids standstill.

To summarize it resolves the conflict by **prioritizing long-term flow stability over short-term speed**.


## Task 7 — Adaptation Execution (E of MAPE-K)

This section explains how the system applies the planned adaptations at runtime.  
In this traffic simulation, all adaptations are executed through **discrete events** and state-changing methods inside the Simulation, Road, and Car classes. 
The system adaptation is triggered and executed inside the main event loop.


### **How Adaptation Execution Works**

#### Dynamic Speed Limit Adjustment
When the analysis step decides that a road’s speed limit must increase or decrease based on congestion, the execution happens inside:
- Road.updateRoad()

**How it executes:**
- Called whenever a car enters or leaves a road.
- Calculates new speed based on congestion thresholds.
- Directly updates actualSpeedLimit for that road.
- This immediately affects scheduled travel times for all new DepartEvents.

**Effect in the simulation:**  
Cars scheduled for future travel will use the updated speed, influencing traffic flow without interrupting ongoing movement.


#### Replanning Car Routes (Rerouting After Accidents or Closures)
If the analysis step detects that a planned road is closed or congested, execution happens through:
- Simulation.recomputeAllPaths()

**How it executes:**
- Marks the closed road as unavailable.
- Calls Dijkstra again to compute a new path.
- Updates the car’s route (list of roads).
- Schedules the next DepartEvent based on the new plan.

**Effect:**  
Cars immediately switch to the new valid path on their next movement event.


#### Road Closure During Accident
Accidents are executed inside:
- AccidentEvent.execute()

**How it executes:**
- Sets road.setClosed(true).
- Prevents new cars from entering.
- Schedules AccidentEndEvent that will reopen the road.
- Triggers replanning for all affected cars via sim.recomputeAllPaths().

**Effect:**  
Road becomes unavailable, forcing global dynamic rerouting.


#### Reopening the Road After Accident
The execution step for restoring a road is handled by:
- AccidentEndEvent.execute()

**How it executes:**
- Sets road.setClosed(false)
- Cars may again select it during route planning.
- Triggers replanning for all affected cars via sim.recomputeAllPaths().
- Speed limits return to congestion-based control.

**Effect:**  
Traffic gradually redistributes back to normal paths.


#### Car Movement / Event Execution
Movement is executed via:
- DepartEvent.execute()

**How it executes:**
- Removes the car from its current road.
- Adds it to the next road.
- Schedules the next DepartEvent based on the updated speed limit.
- If at destination, computes metrics and removes the car.

**Effect:**  
Adaptations (speed changes, closures) directly influence when the next event is scheduled.



## Task 8 — Knowledge Base (K of MAPE-K)

The Knowledge Base in my self-adaptive traffic simulation stores all persistent information, models, and rules that the system relies on for decision making throughout the MAPE loop. It acts as the central repository of static and dynamic knowledge used by the managing system.


### What the Knowledge Base Contains

#### Static Models (Structural Knowledge)
These models describe the fixed structure of the environment and do not change during simulation:

- **Road Network Topology (Graph Model):**
  - Intersections (nodes)
  - Roads (edges)
  - Houses attached to intersections
  - Road lengths, base speed limits, and connectivity

This is constructed during simulation initialization and reused for all route planning.



#### Dynamic Models (Evolving Runtime Knowledge)

These represent knowledge that changes as the simulation runs:

- **Congestion Levels Per Road**
  - Number of cars currently on each road
  - Updated whenever cars enter or leave a road

- **Actual Speed Limits (Adapted Values)**
  - Computed based on congestion thresholds:
    - ≥5 cars -> −10 km/h
    - ≥10 cars -> −20 km/h
    - ≥20 cars -> −30 km/h  
  - Lower bounded by 10 km/h

- **Road Status (Open or Closed)**
  - Maintained during accidents
  - Used by Dijkstra to disable roads(edges) during replanning

- **Accident History**
  - Count of accidents
  - Stored in Simulation for runtime analytics

- **Performance Metrics**
  - Actual vs predicted travel time differences
  - Accumulated global statistics
  - Number of cars rerouted due to adaptation
  

#### Behavioral Knowledge / Rules

The system also stores the rules that drive adaptation:

- **Speed Adaptation Rules**  
  Defined threshold-based congestion adaptation logic.

- **Replanning Rules**
  - Triggered when:
    - A road closes
    - A road opens
  - Dijkstra is run again to find a new shortest open path for the cars route

- **Accident Handling Rules**
  - When accident occurs -> road marked closed
  - When AccidentEndEvent fires -> road reopened automatically

- **Simulation Event Rules**
  - How ArriveEvent, DepartEvent, AccidentEvent, AccidentEndEvent progress time and update state

These rules form the procedural part of the Knowledge Base.


#### How the Knowledge Base Is Developed

The Knowledge Base is embedded in the design of the system and emerges through:

##### Code Structures
- The **Simulation** class stores global counters and performance data.
- Each **Road** object stores congestion, speed, and status.
- Each **Car** object stores route plans, predicted times, and actual times.

##### Event-Driven Updates
The Knowledge Base evolves through the four core events:

- **ArriveEvent** generates new cars and initializes predicted travel times.
- **DepartEvent** updates congestion, recalculates speed limits, and detects destination completion.
- **AccidentEvent** updates road status and triggers global replanning.
- **AccidentEndEvent** clears closures, triggers global replanning and restores normal traffic conditions.

##### Continuous Feedback Loop
As the events update road states and car metrics, this updated runtime knowledge is fed into:

- Monitoring -> Metrics collected
- Analysis -> Congestion/accident patterns interpreted
- Planning -> Speed changes, rerouting decisions
- Execution -> Changes applied to cars and roads

Thus, the Knowledge Base constantly supports and evolves with the MAPE-K loop.



## References
Inspiration for the system:

https://www.hpi.uni-potsdam.de/giese/public/selfadapt/exemplars/model-problem-atrp/

