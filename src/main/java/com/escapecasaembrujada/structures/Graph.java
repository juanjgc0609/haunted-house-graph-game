package com.escapecasaembrujada.structures;

import java.util.List;
/**
 * Interface that defines the Graph ADT for the game "Escape from the Haunted House"
 * @param <T> Type of data stored in the vertices
 */
public interface Graph<T> {

    /**
     * Adds a vertex to the graph
     * @param vertex The vertex to add
     * @return true if it was added successfully, false if it already existed
     */
    boolean addVertex(T vertex);

    /**
     * Adds an edge between two vertices
     * @param source Source vertex
     * @param destination Destination vertex
     * @param weight Weight of the edge
     * @return true if it was added successfully
     */
    boolean addEdge(T source, T destination, double weight);

    /**
     * Removes a vertex from the graph
     * @param vertex The vertex to remove
     * @return true if it was removed successfully
     */
    boolean removeVertex(T vertex);

    /**
     * Removes an edge between two vertices
     * @param source Source vertex
     * @param destination Destination vertex
     * @return true if it was removed successfully
     */
    boolean removeEdge(T source, T destination);

    /**
     * Checks if an edge exists between two vertices
     * @param source Source vertex
     * @param destination Destination vertex
     * @return true if the edge exists
     */
    boolean hasEdge(T source, T destination);

    /**
     * Gets the weight of an edge
     * @param source Source vertex
     * @param destination Destination vertex
     * @return The weight of the edge, -1 if it does not exist
     */
    double getWeight(T source, T destination);

    /**
     * Retrieves all vertices in the graph
     * @return List of vertices
     */
    List<T> getVertices();

    /**
     * Retrieves the adjacent vertices of a given vertex
     * @param vertex The vertex
     * @return List of adjacent vertices
     */
    List<T> getAdjacent(T vertex);

    /**
     * Gets the number of vertices
     * @return Number of vertices
     */
    int getVertexCount();

    /**
     * Gets the number of edges
     * @return Number of edges
     */
    int getEdgeCount();

    /**
     * Breadth-First Search (BFS) traversal
     * @param startVertex Starting vertex
     * @return List with the order of visit
     */
    List<T> breadthFirstSearch(T startVertex);

    /**
     * Dijkstra's algorithm to find the shortest path
     * @param source Source vertex
     * @param destination Destination vertex
     * @return List representing the shortest path
     */
    List<T> dijkstra(T source, T destination);


}
