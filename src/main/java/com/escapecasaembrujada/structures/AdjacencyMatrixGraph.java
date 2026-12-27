package com.escapecasaembrujada.structures;

import java.util.*;

/**
 * Implementation of an undirected weighted graph using an adjacency matrix.
 *
 * @param <T> The type of the vertices.
 */
public class AdjacencyMatrixGraph<T> implements Graph<T> {

    private List<T> vertices;
    private double[][] adjacencyMatrix;
    private int maxVertices;
    private int edgeCount;

    /**
     * Initializes a graph with a maximum number of vertices.
     *
     * @param maxVertices Maximum number of vertices the graph can hold.
     */
    public AdjacencyMatrixGraph(int maxVertices) {
        this.maxVertices = maxVertices;
        this.vertices = new ArrayList<>();
        this.adjacencyMatrix = new double[maxVertices][maxVertices];
        this.edgeCount = 0;

        for (int i = 0; i < maxVertices; i++) {
            for (int j = 0; j < maxVertices; j++) {
                adjacencyMatrix[i][j] = (i == j) ? 0 : Double.POSITIVE_INFINITY;
            }
        }
    }

    /**
     * Adds a vertex to the graph.
     *
     * @param vertex Vertex to be added.
     * @return true if the vertex was added, false if it already exists or max capacity reached.
     */
    @Override
    public boolean addVertex(T vertex) {
        if (vertices.contains(vertex) || vertices.size() >= maxVertices) {
            return false;
        }
        vertices.add(vertex);
        return true;
    }

    /**
     * Adds an undirected edge between two vertices with a weight.
     *
     * @param source      Source vertex.
     * @param destination Destination vertex.
     * @param weight      Weight of the edge.
     * @return true if the edge was added, false if vertices not found or edge already exists.
     */
    @Override
    public boolean addEdge(T source, T destination, double weight) {
        int sourceIndex = vertices.indexOf(source);
        int destIndex = vertices.indexOf(destination);

        if (sourceIndex == -1 || destIndex == -1) return false;

        if (adjacencyMatrix[sourceIndex][destIndex] != Double.POSITIVE_INFINITY) return false;

        adjacencyMatrix[sourceIndex][destIndex] = weight;
        adjacencyMatrix[destIndex][sourceIndex] = weight;
        edgeCount++;
        return true;
    }

    /**
     * Removes a vertex and all its edges from the graph.
     *
     * @param vertex Vertex to remove.
     * @return true if removed, false if vertex not found.
     */
    @Override
    public boolean removeVertex(T vertex) {
        int index = vertices.indexOf(vertex);
        if (index == -1) return false;

        for (int i = 0; i < vertices.size(); i++) {
            if (i != index && adjacencyMatrix[index][i] != Double.POSITIVE_INFINITY) {
                edgeCount--;
            }
        }

        vertices.remove(index);
        int last = vertices.size();

        for (int i = index; i < last; i++) {
            for (int j = 0; j < maxVertices; j++) {
                adjacencyMatrix[i][j] = adjacencyMatrix[i + 1][j];
            }
        }

        for (int i = 0; i < maxVertices; i++) {
            for (int j = index; j < last; j++) {
                adjacencyMatrix[i][j] = adjacencyMatrix[i][j + 1];
            }
        }

        // The old last row and column now hold stale copies: reset them so a new vertex starts unconnected.
        for (int k = 0; k < maxVertices; k++) {
            adjacencyMatrix[last][k] = Double.POSITIVE_INFINITY;
            adjacencyMatrix[k][last] = Double.POSITIVE_INFINITY;
        }
        adjacencyMatrix[last][last] = 0;

        return true;
    }

    /**
     * Removes an edge between two vertices.
     *
     * @param source      Source vertex.
     * @param destination Destination vertex.
     * @return true if removed, false if no such edge exists.
     */
    @Override
    public boolean removeEdge(T source, T destination) {
        int sourceIndex = vertices.indexOf(source);
        int destIndex = vertices.indexOf(destination);

        if (sourceIndex == -1 || destIndex == -1) return false;
        if (adjacencyMatrix[sourceIndex][destIndex] == Double.POSITIVE_INFINITY) return false;

        adjacencyMatrix[sourceIndex][destIndex] = Double.POSITIVE_INFINITY;
        adjacencyMatrix[destIndex][sourceIndex] = Double.POSITIVE_INFINITY;
        edgeCount--;
        return true;
    }

    /**
     * Checks if an edge exists between two vertices.
     *
     * @param source      Source vertex.
     * @param destination Destination vertex.
     * @return true if edge exists, false otherwise.
     */
    @Override
    public boolean hasEdge(T source, T destination) {
        int sourceIndex = vertices.indexOf(source);
        int destIndex = vertices.indexOf(destination);
        if (sourceIndex == -1 || destIndex == -1) return false;
        return adjacencyMatrix[sourceIndex][destIndex] != Double.POSITIVE_INFINITY;
    }

    /**
     * Gets the weight of the edge between two vertices.
     *
     * @param source      Source vertex.
     * @param destination Destination vertex.
     * @return Edge weight if it exists, -1 otherwise.
     */
    @Override
    public double getWeight(T source, T destination) {
        int sourceIndex = vertices.indexOf(source);
        int destIndex = vertices.indexOf(destination);

        if (sourceIndex == -1 || destIndex == -1) return -1;

        double weight = adjacencyMatrix[sourceIndex][destIndex];
        return weight == Double.POSITIVE_INFINITY ? -1 : weight;
    }

    /**
     * Returns the list of all vertices in the graph.
     *
     * @return List of vertices.
     */
    @Override
    public List<T> getVertices() {
        return new ArrayList<>(vertices);
    }

    /**
     * Returns all adjacent (connected) vertices of a given vertex.
     *
     * @param vertex The vertex to get neighbors for.
     * @return List of adjacent vertices.
     */
    @Override
    public List<T> getAdjacent(T vertex) {
        int index = vertices.indexOf(vertex);
        if (index == -1) return new ArrayList<>();

        List<T> adjacent = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            if (adjacencyMatrix[index][i] != Double.POSITIVE_INFINITY && i != index) {
                adjacent.add(vertices.get(i));
            }
        }
        return adjacent;
    }

    /**
     * Returns the total number of vertices.
     *
     * @return Vertex count.
     */
    @Override
    public int getVertexCount() {
        return vertices.size();
    }

    /**
     * Returns the total number of edges.
     *
     * @return Edge count.
     */
    @Override
    public int getEdgeCount() {
        return edgeCount;
    }

    /**
     * Performs a Breadth-First Search starting from a given vertex.
     *
     * @param startVertex The starting vertex.
     * @return List of vertices visited in BFS order.
     */
    @Override
    public List<T> breadthFirstSearch(T startVertex) {
        List<T> result = new ArrayList<>();
        boolean[] visited = new boolean[vertices.size()];
        Queue<Integer> queue = new LinkedList<>();

        int startIndex = vertices.indexOf(startVertex);
        if (startIndex == -1) return result;

        queue.offer(startIndex);
        visited[startIndex] = true;

        while (!queue.isEmpty()) {
            int currentIndex = queue.poll();
            result.add(vertices.get(currentIndex));

            for (int i = 0; i < vertices.size(); i++) {
                if (!visited[i] && adjacencyMatrix[currentIndex][i] != Double.POSITIVE_INFINITY) {
                    visited[i] = true;
                    queue.offer(i);
                }
            }
        }

        return result;
    }

    /**
     * Finds the shortest path between two vertices using Dijkstra's algorithm.
     *
     * @param source      Starting vertex.
     * @param destination Destination vertex.
     * @return List representing the shortest path, or empty list if unreachable.
     */
    @Override
    public List<T> dijkstra(T source, T destination) {
        int sourceIndex = vertices.indexOf(source);
        int destIndex = vertices.indexOf(destination);
        if (sourceIndex == -1 || destIndex == -1) return new ArrayList<>();

        double[] distances = new double[vertices.size()];
        int[] previous = new int[vertices.size()];
        boolean[] visited = new boolean[vertices.size()];

        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distances[sourceIndex] = 0;

        for (int i = 0; i < vertices.size(); i++) {
            int minIndex = -1;
            double minDistance = Double.POSITIVE_INFINITY;

            for (int j = 0; j < vertices.size(); j++) {
                if (!visited[j] && distances[j] < minDistance) {
                    minDistance = distances[j];
                    minIndex = j;
                }
            }

            if (minIndex == -1) break;
            visited[minIndex] = true;

            if (minIndex == destIndex) break;

            for (int j = 0; j < vertices.size(); j++) {
                if (!visited[j] && adjacencyMatrix[minIndex][j] != Double.POSITIVE_INFINITY) {
                    double newDistance = distances[minIndex] + adjacencyMatrix[minIndex][j];
                    if (newDistance < distances[j]) {
                        distances[j] = newDistance;
                        previous[j] = minIndex;
                    }
                }
            }
        }

        List<T> path = new ArrayList<>();
        int current = destIndex;
        while (current != -1) {
            path.add(0, vertices.get(current));
            current = previous[current];
        }

        return path.get(0).equals(source) ? path : new ArrayList<>();
    }
}
