/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertices are the
    //     labels of the Vertex objects in vertices, and which has an edge of
    //     weight w from v.getLabel() to t for every Vertex v in vertices and
    //     every entry (t, w) of v.getTargets()
    // Representation invariant:
    //   vertices contains no null
    //   no two vertices in the list have equal labels
    //   every target label of every vertex is the label of some vertex in the
    //     list, so an edge never points at a vertex the graph does not have
    // Safety from rep exposure:
    //   the field is private and final, and Vertex is a package-private class
    //   that is never handed out: vertices() returns an unmodifiable copy of
    //   the labels only, and sources() and targets() build fresh maps out of
    //   copies of each vertex's target map. A client therefore never holds a
    //   reference into the rep, even though Vertex itself is mutable.

    /**
     * Creates an empty graph, with no vertices and no edges.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /**
     * Asserts the representation invariant.
     */
    private void checkRep() {
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            assert vertex != null : "a vertex must not be null";
            assert labels.add(vertex.getLabel())
                    : "duplicate vertex: " + vertex.getLabel();
        }
        for (Vertex vertex : vertices) {
            for (String target : vertex.getTargets().keySet()) {
                assert labels.contains(target)
                        : "edge target is not a vertex: " + target;
            }
        }
    }

    /**
     * @param label a label
     * @return the Vertex in the rep with that label, or null if the graph has
     *         no such vertex
     */
    private Vertex vertexWithLabel(String label) {
        for (Vertex vertex : vertices) {
            if (vertex.getLabel().equals(label)) {
                return vertex;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertexWithLabel(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        if (weight > 0) {
            // the endpoints have to exist before the edge does
            add(source);
            add(target);
        }
        Vertex from = vertexWithLabel(source);
        if (from == null) {
            // weight is zero and the source is not even a vertex, so there is
            // no edge to remove
            return 0;
        }
        int previous = from.setTarget(target, weight);
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex found = vertexWithLabel(vertex);
        if (found == null) {
            return false;
        }
        vertices.remove(found);
        // the outgoing edges went with the vertex, the incoming ones are still
        // recorded on the other vertices
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            labels.add(vertex.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex vertex : vertices) {
            Integer weight = vertex.getTargets().get(target);
            if (weight != null) {
                result.put(vertex.getLabel(), weight);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex vertex = vertexWithLabel(source);
        if (vertex == null) {
            return new HashMap<>();
        }
        return new HashMap<>(vertex.getTargets());
    }

    /**
     * @return a human-readable representation of this graph, of the form
     *         "vertices [a, b, c], edges [a -&gt; b (3), b -&gt; c (2)]", with
     *         the vertices and the edges each in alphabetical order so that
     *         the string depends on the abstract value only and not on the
     *         order things happened to be added in. An empty graph prints as
     *         "vertices [], edges []". This is the same format that
     *         ConcreteEdgesGraph prints, because the two classes represent the
     *         very same abstract values.
     */
    @Override
    public String toString() {
        List<String> sortedVertices = new ArrayList<>();
        List<String> sortedEdges = new ArrayList<>();
        for (Vertex vertex : vertices) {
            sortedVertices.add(vertex.getLabel());
            for (Map.Entry<String, Integer> edge : vertex.getTargets().entrySet()) {
                sortedEdges.add(vertex.getLabel() + " -> " + edge.getKey()
                        + " (" + edge.getValue() + ")");
            }
        }
        Collections.sort(sortedVertices);
        Collections.sort(sortedEdges);
        return "vertices " + sortedVertices + ", edges " + sortedEdges;
    }

}

/**
 * One vertex of a graph, which knows its own label and the weight of every
 * edge that leaves it.
 * Mutable.
 * This class is internal to the rep of ConcreteVerticesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = the vertex labeled label, together with the edges
    //     that leave it: one edge of weight w to the vertex labeled t for
    //     every entry (t, w) of targets
    // Representation invariant:
    //   label is not null
    //   targets contains no null key and no null value
    //   every weight in targets is positive, because a zero weight means that
    //     there is no edge at all
    // Safety from rep exposure:
    //   both fields are private and final, label is a String and so immutable,
    //   and getTargets() returns an unmodifiable copy of the map rather than
    //   the map itself, so a client cannot reach into the rep through it. The
    //   only way to change a vertex is setTarget(), which keeps the invariant.

    /**
     * Creates a vertex with no edges leaving it.
     *
     * @param label label of the new vertex, must not be null
     * @throws IllegalArgumentException if label is null
     */
    Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("a vertex needs a label");
        }
        this.label = label;
        checkRep();
    }

    /**
     * Asserts the representation invariant.
     */
    private void checkRep() {
        assert label != null : "label must not be null";
        for (Map.Entry<String, Integer> target : targets.entrySet()) {
            assert target.getKey() != null : "a target label must not be null";
            assert target.getValue() != null : "a weight must not be null";
            assert target.getValue() > 0 : "a weight must be positive: " + target;
        }
    }

    /**
     * @return the label of this vertex
     */
    String getLabel() {
        return label;
    }

    /**
     * @return an unmodifiable copy of the edges leaving this vertex, mapping
     *         the label of each target to the positive weight of the edge
     */
    Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(new HashMap<>(targets));
    }

    /**
     * Adds, changes or removes an edge leaving this vertex.
     *
     * @param target label of the target vertex, must not be null
     * @param weight new weight of the edge, must be nonnegative; a weight of
     *        zero removes the edge if there is one
     * @return the previous weight of the edge, or zero if there was no edge to
     *         that target
     * @throws IllegalArgumentException if target is null or weight is negative
     */
    int setTarget(String target, int weight) {
        if (target == null) {
            throw new IllegalArgumentException("an edge needs a target");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        Integer previous = weight == 0 ? targets.remove(target)
                                       : targets.put(target, weight);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /**
     * @return a human-readable representation of this vertex, of the form
     *         "a -&gt; {b=3, c=2}", or just the label when no edge leaves it
     */
    @Override
    public String toString() {
        if (targets.isEmpty()) {
            return label;
        }
        return label + " -> " + new java.util.TreeMap<>(targets);
    }

}
