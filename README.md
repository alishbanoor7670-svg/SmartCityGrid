# SmartCityGrid - Smart City Network Planner

**Data Structures Lab (CS 216L) - Mini Project** | Language: Java | Type: Individual

> Author: _<Alishba Noor, BSCS-14-F25-2>_

## Description
A console program that plans and manages a city's road network. The city is a weighted graph:
locations (sectors, hospitals, markets, the university) are nodes and two-way roads
(length in km) are edges. The program can look up locations quickly, check the road network,
lay internet cable at the lowest cost, send ambulances by the shortest route and choose the
best place for a new fire station.

The city is stored in `data/city.txt` (18 locations, 31 roads, 3 hospitals - a made-up city based
on areas around Rawalpindi; distances are fictional).

## City graph
![City graph](docs/city_graph.png)

## Project structure
```
SmartCityGrid/
  src/   Main.java, CityGraph.java, HashTable.java, MinHeap.java, DisjointSet.java,
         LocationDirectory.java, CityMap.java, NetworkCheck.java, FibrePlanner.java,
         EmergencyDispatch.java, FireStationPlanner.java, Location.java, Edge.java, Road.java, Input.java
  data/  city.txt
  docs/  city_graph.png, screenshots/
```


## Input file format (`data/city.txt`)
```
<number of locations> <number of roads>
<location name> <H or N>        (one per line)
<from> <to> <distance km>       (one road per line)
```

## Modules and what data structure / algorithm they use
| # | Module | Data structure / algorithm |
|---|--------|----------------------------|
| 1 | Location Directory | Own hash table, polynomial string hash, separate chaining, rehash at load > 0.75 |
| 2 | City Map | Adjacency list + adjacency matrix (kept in sync) |
| 3 | Network Check | BFS (array queue), recursive DFS, connected components |
| 4 | Fibre Network Planner | Kruskal + own Disjoint Set; Prim + own Min-Heap |
| 5 | Emergency Dispatch | Dijkstra + own Min-Heap |
| 6 | Fire Station Planner | Floyd-Warshall (graph centre = smallest farthest distance) |

## Time complexity
V = locations, E = roads, n = entries in the hash table.

| Algorithm / operation | Time | Space |
|-----------------------|------|-------|
| Hash insert / search / delete | O(1) average, O(n) worst case | O(n) |
| Hash rehash | O(n) (amortised O(1) per insert) | O(n) |
| Add / remove road | O(deg) for the list, O(1) for the matrix | O(V + E) list, O(V^2) matrix |
| BFS | O(V + E) | O(V) |
| DFS | O(V + E) | O(V) |
| Connected components | O(V + E) | O(V) |
| Kruskal (sort + Union-Find) | O(E log E) | O(V + E) |
| Prim (binary heap, lazy deletion) | O(E log E) = O(E log V) | O(V + E) |
| Dijkstra (binary heap) | O((V + E) log V) | O(V) |
| Floyd-Warshall | O(V^3) | O(V^2) |
| Busiest junction | O(V) | O(1) |


