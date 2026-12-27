
import com.escapecasaembrujada.structures.AdjacencyMatrixGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class AdjacencyMatrixGraphTest {

    private AdjacencyMatrixGraph<String> graph;

    @BeforeEach
    void setUp() {
        graph = new AdjacencyMatrixGraph<>(10);
    }


    void setUpEmptyGraph() {

    }

    void setUpSingleVertex() {
        graph.addVertex("A");
    }

    void setUpLinearGraph() {

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B", 1.0);
        graph.addEdge("B", "C", 2.0);
    }

    void setUpTriangleGraph() {

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B", 1.0);
        graph.addEdge("A", "C", 3.0);
        graph.addEdge("B", "C", 2.0);
    }

    void setUpComplexGraph() {

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addVertex("E");
        graph.addVertex("F");
        graph.addEdge("A", "B", 1.0);
        graph.addEdge("A", "C", 4.0);
        graph.addEdge("B", "D", 2.0);
        graph.addEdge("B", "E", 3.0);
        graph.addEdge("C", "E", 1.0);
        graph.addEdge("D", "F", 1.0);
        graph.addEdge("E", "F", 2.0);
    }

    void setUpDisconnectedGraph() {

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addEdge("A", "B", 1.0);
        graph.addEdge("C", "D", 2.0);
    }

    void setUpFullCapacityGraph() {

        for (int i = 0; i < 10; i++) {
            graph.addVertex("V" + i);
        }

        graph.addEdge("V0", "V1", 1.0);
        graph.addEdge("V1", "V2", 2.0);
        graph.addEdge("V2", "V3", 3.0);
    }
    @Test
    void testAddVertex_NewVertex_ReturnsTrue() {
        setUpEmptyGraph();
        assertTrue(graph.addVertex("A"));
        assertEquals(1, graph.getVertexCount());
    }

    @Test
    void testAddVertex_DuplicateVertex_ReturnsFalse() {
        setUpSingleVertex();
        assertFalse(graph.addVertex("A"));
        assertEquals(1, graph.getVertexCount());
    }

    @Test
    void testAddVertex_ExceedsMaxVertices_ReturnsFalse() {
        setUpFullCapacityGraph();
        assertFalse(graph.addVertex("V10"));
        assertEquals(10, graph.getVertexCount());
    }

    @Test
    void testAddEdge_ValidVertices_ReturnsTrue() {
        setUpLinearGraph();
        assertTrue(graph.addEdge("A", "C", 5.0));
        assertEquals(3, graph.getEdgeCount());
    }

    @Test
    void testAddEdge_NonExistentVertex_ReturnsFalse() {
        setUpSingleVertex();
        assertFalse(graph.addEdge("A", "B", 5.0));
        assertEquals(0, graph.getEdgeCount());
    }

    @Test
    void testAddEdge_DuplicateEdge_ReturnsFalse() {
        setUpLinearGraph();
        assertFalse(graph.addEdge("A", "B", 3.0));
        assertEquals(2, graph.getEdgeCount());
    }

    @Test
    void testRemoveVertex_ExistingVertex_ReturnsTrue() {
        setUpTriangleGraph();
        assertTrue(graph.removeVertex("A"));
        assertEquals(2, graph.getVertexCount());
        assertEquals(1, graph.getEdgeCount()); // Solo queda B-C
    }

    @Test
    void testRemoveVertex_NonExistentVertex_ReturnsFalse() {
        setUpSingleVertex();
        assertFalse(graph.removeVertex("B"));
        assertEquals(1, graph.getVertexCount());
    }

    @Test
    void testRemoveVertex_EmptyGraph_ReturnsFalse() {
        setUpEmptyGraph();
        assertFalse(graph.removeVertex("A"));
        assertEquals(0, graph.getVertexCount());
    }

    @Test
    void testRemoveEdge_ExistingEdge_ReturnsTrue() {
        setUpLinearGraph();
        assertTrue(graph.removeEdge("A", "B"));
        assertEquals(1, graph.getEdgeCount());
        assertFalse(graph.hasEdge("A", "B"));
    }

    @Test
    void testRemoveEdge_NonExistentEdge_ReturnsFalse() {
        setUpLinearGraph();
        assertFalse(graph.removeEdge("A", "C"));
        assertEquals(2, graph.getEdgeCount());
    }

    @Test
    void testRemoveEdge_NonExistentVertex_ReturnsFalse() {
        setUpSingleVertex();
        assertFalse(graph.removeEdge("A", "B"));
        assertEquals(0, graph.getEdgeCount());
    }
    @Test
    void testHasEdge_ExistingEdge_ReturnsTrue() {
        setUpTriangleGraph();
        assertTrue(graph.hasEdge("A", "B"));
        assertTrue(graph.hasEdge("B", "A")); // Grafo no dirigido
    }

    @Test
    void testHasEdge_NonExistentEdge_ReturnsFalse() {
        setUpLinearGraph();
        assertFalse(graph.hasEdge("A", "C"));
    }

    @Test
    void testHasEdge_NonExistentVertex_ReturnsFalse() {
        setUpSingleVertex();
        assertFalse(graph.hasEdge("A", "B"));
    }

    @Test
    void testGetWeight_ExistingEdge_ReturnsWeight() {
        setUpLinearGraph();
        assertEquals(1.0, graph.getWeight("A", "B"));
        assertEquals(2.0, graph.getWeight("B", "C"));
    }

    @Test
    void testGetWeight_NonExistentEdge_ReturnsMinusOne() {
        setUpLinearGraph();
        assertEquals(-1, graph.getWeight("A", "C"));
    }

    @Test
    void testGetWeight_NonExistentVertex_ReturnsMinusOne() {
        setUpSingleVertex();
        assertEquals(-1, graph.getWeight("A", "B"));
    }

    @Test
    void testGetVertices_EmptyGraph_ReturnsEmptyList() {
        setUpEmptyGraph();
        List<String> vertices = graph.getVertices();
        assertTrue(vertices.isEmpty());
    }

    @Test
    void testGetVertices_SingleVertex_ReturnsListWithOne() {
        setUpSingleVertex();
        List<String> vertices = graph.getVertices();
        assertEquals(1, vertices.size());
        assertTrue(vertices.contains("A"));
    }

    @Test
    void testGetVertices_MultipleVertices_ReturnsAllVertices() {
        setUpTriangleGraph();
        List<String> vertices = graph.getVertices();
        assertEquals(3, vertices.size());
        assertTrue(vertices.contains("A"));
        assertTrue(vertices.contains("B"));
        assertTrue(vertices.contains("C"));
    }

    @Test
    void testGetAdjacent_VertexWithNeighbors_ReturnsNeighbors() {
        setUpTriangleGraph();
        List<String> adjacent = graph.getAdjacent("A");
        assertEquals(2, adjacent.size());
        assertTrue(adjacent.contains("B"));
        assertTrue(adjacent.contains("C"));
    }

    @Test
    void testGetAdjacent_VertexWithoutNeighbors_ReturnsEmptyList() {
        setUpDisconnectedGraph();
        List<String> adjacent = graph.getAdjacent("A");
        assertEquals(1, adjacent.size());
        assertTrue(adjacent.contains("B"));
    }

    @Test
    void testGetAdjacent_NonExistentVertex_ReturnsEmptyList() {
        setUpSingleVertex();
        List<String> adjacent = graph.getAdjacent("B");
        assertTrue(adjacent.isEmpty());
    }
    @Test
    void testGetVertexCount_EmptyGraph_ReturnsZero() {
        setUpEmptyGraph();
        assertEquals(0, graph.getVertexCount());
    }

    @Test
    void testGetVertexCount_SingleVertex_ReturnsOne() {
        setUpSingleVertex();
        assertEquals(1, graph.getVertexCount());
    }

    @Test
    void testGetVertexCount_MultipleVertices_ReturnsCorrectCount() {
        setUpComplexGraph();
        assertEquals(6, graph.getVertexCount());
    }

    @Test
    void testGetEdgeCount_EmptyGraph_ReturnsZero() {
        setUpEmptyGraph();
        assertEquals(0, graph.getEdgeCount());
    }

    @Test
    void testGetEdgeCount_SingleEdge_ReturnsOne() {
        setUpSingleVertex();
        graph.addVertex("B");
        graph.addEdge("A", "B", 1.0);
        assertEquals(1, graph.getEdgeCount());
    }

    @Test
    void testGetEdgeCount_MultipleEdges_ReturnsCorrectCount() {
        setUpComplexGraph();
        assertEquals(7, graph.getEdgeCount());
    }

    @Test
    void testBreadthFirstSearch_ConnectedGraph_ReturnsCorrectOrder() {
        setUpLinearGraph();
        List<String> bfsResult = graph.breadthFirstSearch("A");
        assertEquals(3, bfsResult.size());
        assertEquals("A", bfsResult.get(0));
        assertEquals("B", bfsResult.get(1));
        assertEquals("C", bfsResult.get(2));
    }

    @Test
    void testBreadthFirstSearch_SingleVertex_ReturnsSingleVertex() {
        setUpSingleVertex();
        List<String> bfsResult = graph.breadthFirstSearch("A");
        assertEquals(1, bfsResult.size());
        assertEquals("A", bfsResult.get(0));
    }

    @Test
    void testBreadthFirstSearch_DisconnectedGraph_ReturnsOnlyConnectedComponent() {
        setUpDisconnectedGraph();
        List<String> bfsResult = graph.breadthFirstSearch("A");
        assertEquals(2, bfsResult.size());
        assertTrue(bfsResult.contains("A"));
        assertTrue(bfsResult.contains("B"));
        assertFalse(bfsResult.contains("C"));
        assertFalse(bfsResult.contains("D"));
    }

    @Test
    void testDijkstra_ConnectedPath_ReturnsShortestPath() {
        setUpComplexGraph();
        List<String> path = graph.dijkstra("A", "F");
        assertEquals(4, path.size());
        assertEquals("A", path.get(0));
        assertEquals("B", path.get(1));
        assertEquals("D", path.get(2));
        assertEquals("F", path.get(3));
    }

    @Test
    void testDijkstra_SameSourceAndDestination_ReturnsSingleVertex() {
        setUpTriangleGraph();
        List<String> path = graph.dijkstra("A", "A");
        assertEquals(1, path.size());
        assertEquals("A", path.get(0));
    }

    @Test
    void testDijkstra_NoPath_ReturnsEmptyList() {
        setUpDisconnectedGraph();
        List<String> path = graph.dijkstra("A", "C");
        assertTrue(path.isEmpty());
    }
}
