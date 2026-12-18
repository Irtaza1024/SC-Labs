package graph;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 * Inherits all of GraphInstanceTest; adds tests for toString() and Edge.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Testing strategy for ConcreteEdgesGraph.toString():
     *   - empty graph
     *   - vertices only
     *   - vertices with edges
     *
     * Testing strategy for Edge:
     *   - getters return constructor values
     *   - toString has the form "source -> target (weight)"
     *   - constructor rejects null source, null target, negative weight
     *   - weight 0 is accepted (non-negative)
     */

    @Override
    protected Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // ----- toString -----

    @Test
    public void testToStringEmpty() {
        assertEquals("ConcreteEdgesGraph{vertices=[], edges=[]}", emptyInstance().toString());
    }

    @Test
    public void testToStringVerticesOnly() {
        Graph<String> g = emptyInstance();
        g.add("B");
        g.add("A");
        assertEquals("ConcreteEdgesGraph{vertices=[A, B], edges=[]}", g.toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("B", "C", 4);
        assertEquals("ConcreteEdgesGraph{vertices=[A, B, C], edges=[A -> B (3), B -> C (4)]}",
                g.toString());
    }

    // ----- Edge -----

    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 7);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(7, e.getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (7)", new Edge("A", "B", 7).toString());
    }

    @Test
    public void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }
}
