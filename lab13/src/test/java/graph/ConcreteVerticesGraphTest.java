package graph;

import static org.junit.Assert.assertEquals;

import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 * Inherits all of GraphInstanceTest; adds tests for toString() and Vertex.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Testing strategy for ConcreteVerticesGraph.toString():
     *   - empty graph
     *   - vertices without edges
     *   - vertices with edges
     *
     * Testing strategy for Vertex:
     *   - new vertex has label and no targets
     *   - setTarget: new edge (returns 0), update (returns previous), weight 0 removes
     *   - removeTarget: present / absent
     *   - getTargets returns a defensive copy
     *   - toString has the form "label -> [t (w), ...]" sorted by target
     *   - constructor rejects null label
     */

    @Override
    protected Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // ----- toString -----

    @Test
    public void testToStringEmpty() {
        assertEquals("ConcreteVerticesGraph{[]}", emptyInstance().toString());
    }

    @Test
    public void testToStringVerticesOnly() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals("ConcreteVerticesGraph{[A -> [], B -> []]}", g.toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("A", "C", 2);
        assertEquals("ConcreteVerticesGraph{[A -> [B (3), C (2)], B -> [], C -> []]}",
                g.toString());
    }

    // ----- Vertex -----

    @Test
    public void testVertexInitial() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertEquals(Collections.emptyMap(), v.getTargets());
    }

    @Test
    public void testVertexSetTargetNewUpdateRemove() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 4));
        assertEquals(Map.of("B", 4), v.getTargets());
        assertEquals(4, v.setTarget("B", 6));
        assertEquals(Map.of("B", 6), v.getTargets());
        assertEquals(6, v.setTarget("B", 0));
        assertEquals(Collections.emptyMap(), v.getTargets());
    }

    @Test
    public void testVertexRemoveTarget() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.removeTarget("B");
        v.removeTarget("Z"); // absent: no effect
        assertEquals(Collections.emptyMap(), v.getTargets());
    }

    @Test
    public void testVertexGetTargetsIsCopy() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.getTargets().put("Z", 9);
        assertEquals(Map.of("B", 1), v.getTargets());
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        v.setTarget("C", 2);
        v.setTarget("B", 3);
        assertEquals("A -> [B (3), C (2)]", v.toString());
        assertEquals("X -> []", new Vertex("X").toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }
}
