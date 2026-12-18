package graph;

import static org.junit.Assert.assertEquals;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for static methods of Graph.
 *
 * <p>Testing strategy for Graph.empty():
 *   partition on the result: it is a graph with no vertices.
 *   Since empty() is static there is only one implementation to test.
 */
public class GraphStaticTest {

    // Testing strategy for Graph.empty()
    //   - result has no vertices

    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals("expected Graph.empty() to have no vertices",
                Collections.emptySet(), Graph.empty().vertices());
    }
}
