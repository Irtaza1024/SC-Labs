package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * An implementation of Graph that stores a set of vertices and a list of edges.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex labels are
    //   exactly the strings in 'vertices' and which has, for every Edge e in 'edges',
    //   a directed edge e.getSource() -> e.getTarget() with weight e.getWeight().
    //
    // Representation invariant:
    //   - vertices and edges are non-null; no vertex label is null
    //   - every edge's source and target is in vertices
    //   - every edge has weight > 0 (a weight of 0 means "no edge")
    //   - no two edges share the same (source, target) pair
    //
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - vertices() returns an unmodifiable copy; sources()/targets() return fresh maps
    //   - Edge is immutable (private final fields, only String/int), so Edges in
    //     'edges' can never be changed from outside; no Edge is ever returned to clients
    //   - Strings and Integers are immutable

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        require(vertices != null, "vertices is null");
        require(edges != null, "edges is null");
        for (String v : vertices) {
            require(v != null, "null vertex label");
        }
        Set<List<String>> seen = new HashSet<>();
        for (Edge e : edges) {
            require(e != null, "null edge");
            require(vertices.contains(e.getSource()), "edge source not a vertex: " + e);
            require(vertices.contains(e.getTarget()), "edge target not a vertex: " + e);
            require(e.getWeight() > 0, "edge weight not positive: " + e);
            require(seen.add(List.of(e.getSource(), e.getTarget())), "duplicate edge: " + e);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Rep invariant violated: " + message);
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex must not be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * @return e.g. "ConcreteEdgesGraph{vertices=[A, B], edges=[A -> B (3)]}"
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("ConcreteEdgesGraph{vertices=");
        sb.append(new TreeSet<>(vertices));
        sb.append(", edges=[");
        for (int i = 0; i < edges.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(edges.get(i));
        }
        sb.append("]}");
        return sb.toString();
    }
}

/**
 * An immutable weighted directed edge.
 * Mutable-free: used internally by ConcreteEdgesGraph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = a directed edge from vertex 'source'
    //   to vertex 'target' carrying the given weight.
    //
    // Representation invariant:
    //   - source and target are non-null
    //   - weight >= 0
    //
    // Safety from rep exposure:
    //   - all fields are private and final
    //   - String and int are immutable, so getters can return them directly

    /**
     * Create an edge.
     *
     * @param source source vertex label, non-null
     * @param target target vertex label, non-null
     * @param weight nonnegative weight
     * @throws IllegalArgumentException if source or target is null or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        if (source == null || target == null || weight < 0) {
            throw new IllegalStateException("Rep invariant violated in Edge");
        }
    }

    /** @return the source vertex of this edge */
    public String getSource() {
        return source;
    }

    /** @return the target vertex of this edge */
    public String getTarget() {
        return target;
    }

    /** @return the weight of this edge */
    public int getWeight() {
        return weight;
    }

    /** @return "source -> target (weight)" */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
