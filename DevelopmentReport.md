# Assignment 2 4DV504 (Development)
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
- Navigate to the folder `src` using a your choice of terminal
- Run following commands
```shell
javac *.java
java Main
```
- Follow the instructions displayed in the terminal
- Make sure terminal window is big enough to see whole output, example below.
- IMPORTANT NOTICE: Do not scroll in the terminal window when running the simulation and it will keep updating the current state of the system and displaying it in a nice way.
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
