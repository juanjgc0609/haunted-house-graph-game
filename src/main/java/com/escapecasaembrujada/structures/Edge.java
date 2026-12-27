package com.escapecasaembrujada.structures;

/**
 * Class that represents an edge in the graph
 * @param <T> Data type of the destination vertex
 */
public class Edge<T> {
    private T destination;
    private double weight;

    public Edge(T destination, double weight) {
        this.destination = destination;
        this.weight = weight;

    }

    public T getDestination() {
        return destination;
    }

    public void setDestination(T destination) {
        this.destination = destination;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Edge<?> edge = (Edge<?>) obj;
        return Double.compare(edge.weight, weight) == 0 &&
                destination.equals(edge.destination);
    }

    @Override
    public int hashCode() {
        return destination.hashCode() + Double.hashCode( weight);
    }

    @Override
    public String toString() {
        return "Edge{destination=" + destination + ", weight=" + weight + "}";
    }
}
