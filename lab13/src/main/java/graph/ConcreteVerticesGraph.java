package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * An implementation of Graph that stores a list of mutable Vertex objects,
 * each of which keeps track of its own outgoing edges.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertex labels are the labels
    //   of the Vertex objects in 'vertices', and which has an edge a -> b with weight w
    //   exactly when the Vertex labelled a has b as an outgoing target with weight w.
    //
    // Representation invariant:
    //   - vertices is non-null and contains no null elements
    //   - vertex labels are unique
    //   - every outgoing target of every Vertex is the label of some Vertex in the list
    //   - all outgoing weights are > 0 (enforced by Vertex)
    //
    // Safety from rep exposure:
    //   - 'vertices' is private and final, and never returned
    //   - Vertex objects are never handed to clients
    //   - vertices() returns an unmodifiable fresh copy of the labels;
    //     sources()/targets() return fresh maps of immutable Strings and Integers

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        require(vertices != null, "vertices is null");
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            require(v != null, "null vertex");
            require(labels.add(v.getLabel()), "duplicate vertex label: " + v.getLabel());
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> t : v.getTargets().entrySet()) {
                require(labels.contains(t.getKey()), "dangling target " + t.getKey() + " from " + v.getLabel());
                require(t.getValue() > 0, "non-positive weight from " + v.getLabel());
            }
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Rep invariant violated: " + message);
        }
    }

    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex must not be null");
        }
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        if (weight > 0) {
            add(source);
            add(target);
        }
        Vertex from = find(source);
        int previous = (from == null) ? 0 : from.setTarget(target, weight);
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return (v == null) ? new HashMap<>() : v.getTargets();
    }

    /**
     * @return e.g. "ConcreteVerticesGraph{[A -> [B (3)], B -> []]}"
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("ConcreteVerticesGraph{[");
        for (int i = 0; i < vertices.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(vertices.get(i));
        }
        sb.append("]}");
        return sb.toString();
    }
}

/**
 * A mutable vertex with a label and its outgoing weighted edges.
 * Used internally by ConcreteVerticesGraph.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = a vertex named 'label' with an outgoing edge to each
    //   key t of 'targets', carrying weight targets.get(t).
    //
    // Representation invariant:
    //   - label is non-null
    //   - targets is non-null, contains no null keys, and all weights are > 0
    //
    // Safety from rep exposure:
    //   - fields are private; label is an immutable String
    //   - getTargets() returns a defensive copy, never the internal map

    /**
     * Create a vertex with no outgoing edges.
     *
     * @param label non-null label
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        if (label == null || targets == null) {
            throw new IllegalStateException("Rep invariant violated in Vertex");
        }
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            if (e.getKey() == null || e.getValue() == null || e.getValue() <= 0) {
                throw new IllegalStateException("Rep invariant violated in Vertex: bad edge " + e);
            }
        }
    }

    /** @return the label of this vertex */
    public String getLabel() {
        return label;
    }

    /** @return a copy of this vertex's outgoing edges (target -> weight) */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /**
     * Set the weight of the outgoing edge to target; weight 0 removes it.
     *
     * @return previous weight, or 0 if there was no such edge
     */
    public int setTarget(String target, int weight) {
        Integer previous;
        if (weight == 0) {
            previous = targets.remove(target);
        } else {
            previous = targets.put(target, weight);
        }
        checkRep();
        return previous == null ? 0 : previous;
    }

    /** Remove the outgoing edge to target, if any. */
    public void removeTarget(String target) {
        targets.remove(target);
        checkRep();
    }

    /** @return e.g. "A -> [B (3), C (2)]" with targets sorted by label */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(label).append(" -> [");
        boolean first = true;
        for (Map.Entry<String, Integer> e : new TreeMap<>(targets).entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(e.getKey()).append(" (").append(e.getValue()).append(")");
            first = false;
        }
        return sb.append("]").toString();
    }
}
