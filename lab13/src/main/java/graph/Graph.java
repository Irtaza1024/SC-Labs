package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with labeled vertices.
 * Vertices have distinct labels of immutable type {@code L}.
 * Edges are directed and have a positive weight of type {@code int}.
 *
 * <p>PS2 / Lab 13 - Abstract Data Type.
 *
 * @param <L> type of vertex labels in this graph, must be immutable
 */
public interface Graph<L> {

    /**
     * Create an empty graph.
     *
     * @return a new empty weighted directed graph
     */
    public static Graph<String> empty() {
        return new ConcreteEdgesGraph();
    }

    /**
     * Add a vertex to this graph.
     *
     * @param vertex label for the new vertex
     * @return true if this graph did not already include a vertex with that label;
     *         false if it already did (graph unchanged)
     */
    public boolean add(L vertex);

    /**
     * Add, change, or remove a weighted directed edge in this graph.
     * If weight is nonzero, add an edge or update the weight of that edge;
     * vertices with the given labels are added if they are not already present.
     * If weight is zero, remove the edge if it exists (the graph is otherwise unchanged).
     *
     * @param source label of the source vertex
     * @param target label of the target vertex
     * @param weight nonnegative weight of the edge
     * @return the previous weight of the edge, or zero if there was no such edge
     */
    public int set(L source, L target, int weight);

    /**
     * Remove a vertex from this graph; any edges to or from the vertex are also removed.
     *
     * @param vertex label of the vertex to remove
     * @return true if this graph included a vertex with that label;
     *         otherwise false (graph unchanged)
     */
    public boolean remove(L vertex);

    /**
     * Get all the vertices in this graph.
     *
     * @return the set of labels of vertices in this graph (unmodifiable)
     */
    public Set<L> vertices();

    /**
     * Get the source vertices with directed edges to a target vertex, and the weights of those edges.
     *
     * @param target a label
     * @return a map where the key set is the labels of all vertices with edges to the target,
     *         and the value for each source is the weight of the edge from source to target
     */
    public Map<L, Integer> sources(L target);

    /**
     * Get the target vertices with directed edges from a source vertex, and the weights of those edges.
     *
     * @param source a label
     * @return a map where the key set is the labels of all vertices that the source has edges to,
     *         and the value for each target is the weight of the edge from source to target
     */
    public Map<L, Integer> targets(L source);
}
