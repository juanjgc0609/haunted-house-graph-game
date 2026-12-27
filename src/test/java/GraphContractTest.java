import com.escapecasaembrujada.structures.AdjacencyListGraph;
import com.escapecasaembrujada.structures.AdjacencyMatrixGraph;
import com.escapecasaembrujada.structures.Graph;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/** Properties that both graph implementations must share. */
public class GraphContractTest {

    private static final List<Supplier<Graph<Integer>>> IMPLEMENTATIONS = List.of(
            AdjacencyListGraph::new,
            () -> new AdjacencyMatrixGraph<>(200));

    private static double pathCost(Graph<Integer> graph, List<Integer> path) {
        double cost = 0;
        for (int i = 0; i + 1 < path.size(); i++) {
            assertTrue(graph.hasEdge(path.get(i), path.get(i + 1)), "path uses a missing edge");
            cost += graph.getWeight(path.get(i), path.get(i + 1));
        }
        return cost;
    }

    /** Reference shortest distances by Bellman-Ford, independent of both implementations. */
    private static Map<Integer, Double> referenceDistances(int n, List<double[]> edges, int source) {
        Map<Integer, Double> dist = new HashMap<>();
        for (int v = 0; v < n; v++) dist.put(v, Double.POSITIVE_INFINITY);
        dist.put(source, 0.0);
        for (int round = 0; round < n; round++) {
            for (double[] e : edges) {
                int a = (int) e[0], b = (int) e[1];
                if (dist.get(a) + e[2] < dist.get(b)) dist.put(b, dist.get(a) + e[2]);
                if (dist.get(b) + e[2] < dist.get(a)) dist.put(a, dist.get(b) + e[2]);
            }
        }
        return dist;
    }

    @Test
    void dijkstraFindsShortestPathsOnRandomGraphs() {
        Random random = new Random(7);
        for (Supplier<Graph<Integer>> factory : IMPLEMENTATIONS) {
            for (int trial = 0; trial < 300; trial++) {
                Graph<Integer> graph = factory.get();
                int n = 2 + random.nextInt(25);
                for (int v = 0; v < n; v++) graph.addVertex(v);
                List<double[]> edges = new ArrayList<>();
                int m = random.nextInt(n * 3);
                for (int i = 0; i < m; i++) {
                    int a = random.nextInt(n), b = random.nextInt(n);
                    double w = 1 + random.nextInt(20);
                    if (a != b && graph.addEdge(a, b, w)) edges.add(new double[]{a, b, w});
                }
                int source = random.nextInt(n);
                Map<Integer, Double> expected = referenceDistances(n, edges, source);
                for (int target = 0; target < n; target++) {
                    List<Integer> path = graph.dijkstra(source, target);
                    if (expected.get(target).isInfinite()) {
                        assertTrue(path.isEmpty(), "unreachable target must give an empty path");
                    } else {
                        assertEquals(source, path.get(0));
                        assertEquals(target, path.get(path.size() - 1));
                        assertEquals(expected.get(target), pathCost(graph, path), 1e-9,
                                graph.getClass().getSimpleName() + " trial " + trial);
                    }
                }
            }
        }
    }

    @Test
    void removedVertexLeavesNoEdgesBehind() {
        for (Supplier<Graph<Integer>> factory : IMPLEMENTATIONS) {
            Graph<Integer> graph = factory.get();
            for (int v = 0; v < 4; v++) graph.addVertex(v);
            graph.addEdge(0, 3, 1);
            graph.addEdge(1, 3, 2);
            graph.addEdge(0, 1, 3);

            assertTrue(graph.removeVertex(3));
            assertEquals(1, graph.getEdgeCount());
            assertTrue(graph.addVertex(9));
            assertTrue(graph.getAdjacent(9).isEmpty(), graph.getClass().getSimpleName());
            assertFalse(graph.hasEdge(0, 9));
            assertEquals(List.of(1), graph.getAdjacent(0));
        }
    }

    @Test
    void selfLoopsAreRejected() {
        for (Supplier<Graph<Integer>> factory : IMPLEMENTATIONS) {
            Graph<Integer> graph = factory.get();
            graph.addVertex(1);
            assertFalse(graph.addEdge(1, 1, 5), graph.getClass().getSimpleName());
            assertEquals(0, graph.getEdgeCount());
        }
    }

    @Test
    void searchesFromAMissingVertexReturnNothing() {
        for (Supplier<Graph<Integer>> factory : IMPLEMENTATIONS) {
            Graph<Integer> graph = factory.get();
            graph.addVertex(1);
            assertTrue(graph.breadthFirstSearch(42).isEmpty(), graph.getClass().getSimpleName());
            assertTrue(graph.dijkstra(42, 42).isEmpty(), graph.getClass().getSimpleName());
            assertTrue(graph.dijkstra(1, 42).isEmpty(), graph.getClass().getSimpleName());
        }
    }
}
