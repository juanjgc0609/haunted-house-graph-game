package com.escapecasaembrujada.structures;

import java.util.*;


/**
 * Implementation of an undirected graph using an adjacency list.
 */
public class AdjacencyListGraph<T> implements Graph<T> {

    private Map<T, List<Edge<T>>> adjacencyList;
    private int edgeCount;

    public AdjacencyListGraph(){
        this.adjacencyList = new HashMap<>();
        this.edgeCount = 0;
    }

    /**
     * Adds a vertex to the graph.
     *
     * @param vertex The vertex to be added.
     * @return true if the vertex was added, false if it already exists.
     */
    @Override
    public boolean addVertex(T vertex) {
        if (adjacencyList.containsKey(vertex)) {
            return false;
        }
        adjacencyList.put(vertex, new ArrayList<>());
        return true;
    }

    /**
     * Adds an edge between two vertices with a given weight.
     *
     * @param source The source vertex.
     * @param destination The destination vertex.
     * @param weight The weight of the edge.
     * @return true if the edge was added, false if it already exists, it is a self-loop or vertices are missing.
     */
    @Override
    public boolean addEdge(T source, T destination, double weight) {
        if (!adjacencyList.containsKey(source) || !adjacencyList.containsKey(destination)
                || source.equals(destination)) {
            return false;
        }

        for (Edge<T> edge : adjacencyList.get(source)) {
            if (edge.getDestination().equals(destination)) {
                return false;
            }
        }

        adjacencyList.get(source).add(new Edge<>(destination, weight));
        adjacencyList.get(destination).add(new Edge<>(source, weight)); // Undirected graph
        edgeCount++;
        return true;
    }

    /**
     * Removes a vertex and all its connected edges.
     *
     * @param vertex The vertex to be removed.
     * @return true if removed, false if it does not exist.
     */
    @Override
    public boolean removeVertex(T vertex) {
        if (!adjacencyList.containsKey(vertex)) {
            return false;
        }

        for (T otherVertex : adjacencyList.keySet()) {
            if (!otherVertex.equals(vertex)) {
                removeEdge(otherVertex, vertex);
            }
        }

        adjacencyList.remove(vertex);
        return true;
    }

    /**
     * Removes the edge between two vertices.
     *
     * @param source The source vertex.
     * @param destination The destination vertex.
     * @return true if the edge was removed, false if it did not exist.
     */
    @Override
    public boolean removeEdge(T source, T destination) {
        if (!adjacencyList.containsKey(source) || !adjacencyList.containsKey(destination)) {
            return false;
        }

        boolean removed1 = adjacencyList.get(source).removeIf(edge -> edge.getDestination().equals(destination));
        boolean removed2 = adjacencyList.get(destination).removeIf(edge -> edge.getDestination().equals(source));

        if (removed1 && removed2) {
            edgeCount--;
            return true;
        }
        return false;
    }


    /**
     * Checks if there is an edge between two vertices.
     *
     * @param source The source vertex.
     * @param destination The destination vertex.
     * @return true if the edge exists, false otherwise.
     */
    @Override
    public boolean hasEdge(T source, T destination) {
        if (!adjacencyList.containsKey(source)) {
            return false;
        }

        return adjacencyList.get(source).stream()
                .anyMatch(edge -> edge.getDestination().equals(destination));
    }

    /**
     * Gets the weight of the edge between two vertices.
     *
     * @param source The source vertex.
     * @param destination The destination vertex.
     * @return The weight if the edge exists, -1 otherwise.
     */
    @Override
    public double getWeight(T source, T destination) {
        if (!adjacencyList.containsKey(source)) {
            return -1;
        }

        return adjacencyList.get(source).stream()
                .filter(edge -> edge.getDestination().equals(destination))
                .mapToDouble(Edge::getWeight)
                .findFirst()
                .orElse(-1);
    }


    /**
     * Returns a list of all vertices in the graph.
     *
     * @return A list of vertices.
     */
    @Override
    public List<T> getVertices() {
        return new ArrayList<>(adjacencyList.keySet());
    }

    /**
     * Returns the list of adjacent (neighbor) vertices.
     *
     * @param vertex The vertex whose neighbors are to be found.
     * @return A list of adjacent vertices, or empty list if vertex does not exist.
     */
    @Override
    public List<T> getAdjacent(T vertex) {
        if (!adjacencyList.containsKey(vertex)) {
            return new ArrayList<>();
        }

        return adjacencyList.get(vertex).stream()
                .map(Edge::getDestination)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }


    /**
     * Gets the number of vertices in the graph.
     *
     * @return The number of vertices.
     */
    @Override
    public int getVertexCount() {
        return adjacencyList.size();
    }

    /**
     * Gets the number of edges in the graph.
     *
     * @return The number of edges.
     */
    @Override
    public int getEdgeCount() {
        return edgeCount;
    }


    /**
     * Performs a Breadth-First Search (BFS) starting from a given vertex.
     *
     * @param startVertex The starting vertex.
     * @return A list of vertices visited in BFS order.
     */
    @Override
    public List<T> breadthFirstSearch(T startVertex) {
        List<T> result = new ArrayList<>();
        if (!adjacencyList.containsKey(startVertex)) {
            return result;
        }
        Set<T> visited = new HashSet<>();
        Queue<T> queue = new LinkedList<>();

        queue.offer(startVertex);
        visited.add(startVertex);

        while (!queue.isEmpty()) {
            T current = queue.poll();
            result.add(current);

            for (Edge<T> edge : adjacencyList.get(current)) {
                if (!visited.contains(edge.getDestination())) {
                    visited.add(edge.getDestination());
                    queue.offer(edge.getDestination());
                }
            }
        }

        return result;
    }


    /**
     * Finds the shortest path from a source to a destination using Dijkstra's algorithm.
     *
     * @param source The source vertex.
     * @param destination The destination vertex.
     * @return A list representing the shortest path, or empty if no path exists.
     */
    @Override
    public List<T> dijkstra(T source, T destination) {
        if (!adjacencyList.containsKey(source) || !adjacencyList.containsKey(destination)) {
            return new ArrayList<>();
        }
        Map<T, Double> distances = new HashMap<>();
        Map<T, T> previous = new HashMap<>();
        // Each entry keeps the distance it was queued with. The priority of an element must not change
        // while it is in the heap, so an improved distance is queued again and stale entries are skipped.
        PriorityQueue<Map.Entry<T, Double>> queue = new PriorityQueue<>(Map.Entry.comparingByValue());

        for (T vertex : adjacencyList.keySet()) {
            distances.put(vertex, Double.POSITIVE_INFINITY);
        }
        distances.put(source, 0.0);
        queue.offer(new AbstractMap.SimpleEntry<>(source, 0.0));

        while (!queue.isEmpty()) {
            Map.Entry<T, Double> entry = queue.poll();
            T current = entry.getKey();
            if (entry.getValue() > distances.get(current)) {
                continue;
            }
            if (current.equals(destination)) {
                break;
            }

            for (Edge<T> edge : adjacencyList.get(current)) {
                double newDistance = distances.get(current) + edge.getWeight();

                if (newDistance < distances.get(edge.getDestination())) {
                    distances.put(edge.getDestination(), newDistance);
                    previous.put(edge.getDestination(), current);
                    queue.offer(new AbstractMap.SimpleEntry<>(edge.getDestination(), newDistance));
                }
            }
        }

        List<T> path = new ArrayList<>();
        T current = destination;

        while (current != null) {
            path.add(0, current);
            current = previous.get(current);
        }

        return path.get(0).equals(source) ? path : new ArrayList<>();
    }


}
