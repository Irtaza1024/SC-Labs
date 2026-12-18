package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 - these tests are run against every implementation of Graph<String>
 * through the abstract emptyInstance() factory (see ConcreteEdgesGraphTest and
 * ConcreteVerticesGraphTest).
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    // add(vertex):
    //   - vertex is new / already present (duplicate)
    //   - graph is empty / already has other vertices
    //
    // set(source, target, weight):
    //   - weight is 0 / positive / negative (error)
    //   - edge is new / already exists (update, returns previous weight)
    //   - weight 0 on an existing edge (removes) / on a missing edge (no change)
    //   - source/target already vertices / not yet vertices (they get added)
    //   - self loop (source == target)
    //   - edge direction matters (A->B is not B->A)
    //
    // remove(vertex):
    //   - vertex present / absent
    //   - vertex has no edges / has outgoing edges / has incoming edges
    //
    // vertices():
    //   - empty graph / graph with vertices
    //   - returned set is unmodifiable
    //
    // sources(target) and targets(source):
    //   - vertex absent / vertex present with no edges / with one edge / with many edges
    //   - results reflect updates and removals of edges

    /** Overridden by implementation-specific test classes. */
    protected abstract Graph<String> emptyInstance();

    // ---------- construction / vertices() ----------

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    @Test
    public void testVerticesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        try {
            g.vertices().add("Z");
            throw new AssertionError("expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
        assertEquals(Set.of("A"), g.vertices());
    }

    // ---------- add ----------

    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertTrue(g.add("C"));
        assertEquals(Set.of("A", "B", "C"), g.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertFalse(g.add("A"));
        assertEquals(Set.of("A"), g.vertices());
    }

    // ---------- remove ----------

    @Test
    public void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertTrue(g.remove("A"));
        assertEquals(Set.of("B"), g.vertices());
    }

    @Test
    public void testRemoveMissingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.remove("Z"));
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    public void testRemoveFromEmptyGraph() {
        assertFalse(emptyInstance().remove("A"));
    }

    @Test
    public void testRemoveVertexRemovesOutgoingAndIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "B", 3);
        assertTrue(g.remove("B"));
        assertEquals(Set.of("A", "C"), g.vertices());
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.emptyMap(), g.targets("C"));
    }

    @Test
    public void testRemovedVertexCanBeReadded() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        g.remove("B");
        assertTrue(g.add("B"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("B"));
    }

    // ---------- set ----------

    @Test
    public void testSetNewEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 5));
        assertEquals(Map.of("B", 5), g.targets("A"));
        assertEquals(Map.of("A", 5), g.sources("B"));
    }

    @Test
    public void testSetAddsMissingVertices() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 2));
        assertEquals(Set.of("A", "B"), g.vertices());
    }

    @Test
    public void testSetUpdatesExistingEdgeAndReturnsPrevious() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 9));
        assertEquals(Map.of("B", 9), g.targets("A"));
        assertEquals(Map.of("A", 9), g.sources("B"));
    }

    @Test
    public void testSetZeroRemovesExistingEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 0));
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals("vertices must remain", Set.of("A", "B"), g.vertices());
    }

    @Test
    public void testSetZeroOnMissingEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 0));
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Set.of("A", "B"), g.vertices());
    }

    @Test
    public void testSetIsDirected() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals(Map.of("B", 3), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(0, g.set("B", "A", 7));
        assertEquals(Map.of("A", 7), g.targets("B"));
        assertEquals(Map.of("B", 3), g.targets("A"));
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "A", 4));
        assertEquals(Set.of("A"), g.vertices());
        assertEquals(Map.of("A", 4), g.targets("A"));
        assertEquals(Map.of("A", 4), g.sources("A"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetNegativeWeight() {
        emptyInstance().set("A", "B", -1);
    }

    // ---------- sources / targets ----------

    @Test
    public void testSourcesAndTargetsOfUnknownVertex() {
        Graph<String> g = emptyInstance();
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    @Test
    public void testSourcesAndTargetsOfIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    @Test
    public void testManySourcesAndTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 1);
        g.set("B", "C", 2);
        g.set("C", "D", 3);
        g.set("C", "E", 4);
        Map<String, Integer> expectedSources = new HashMap<>();
        expectedSources.put("A", 1);
        expectedSources.put("B", 2);
        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("D", 3);
        expectedTargets.put("E", 4);
        assertEquals(expectedSources, g.sources("C"));
        assertEquals(expectedTargets, g.targets("C"));
        assertEquals(new HashSet<>(Set.of("A", "B", "C", "D", "E")), g.vertices());
    }

    @Test
    public void testReturnedMapsAreIndependentOfGraph() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        Map<String, Integer> t = g.targets("A");
        try {
            t.put("Z", 99);
        } catch (UnsupportedOperationException ignored) {
            // unmodifiable result is also acceptable
        }
        assertEquals(Map.of("B", 1), g.targets("A"));
    }
}
